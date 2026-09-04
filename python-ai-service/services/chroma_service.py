import os
import json
import hashlib
import re
from collections import Counter
from typing import List, Optional, Dict, Any
import numpy as np
from langchain_core.documents import Document
from langchain_text_splitters import RecursiveCharacterTextSplitter


class LocalEmbeddings:
    """本地嵌入（jieba分词 + 哈希TF-IDF向量），不依赖外部API"""

    def __init__(self, dim: int = 4096):
        self.dim = dim
        try:
            import jieba
            self._jieba = jieba
        except ImportError:
            self._jieba = None

    def _tokenize(self, text: str) -> List[str]:
        text = text.lower()
        tokens = re.findall(r"[a-z0-9]+", text)
        if self._jieba is not None:
            tokens.extend(w.strip() for w in self._jieba.cut(text) if w.strip())
        elif not tokens:
            tokens = text.split()
        return tokens

    def _embed_one(self, text: str) -> List[float]:
        vec = np.zeros(self.dim, dtype=np.float32)
        tokens = self._tokenize(text)
        if not tokens:
            return vec.tolist()
        for token, count in Counter(tokens).items():
            h = int(hashlib.md5(token.encode("utf-8")).hexdigest(), 16)
            idx = h % self.dim
            sign = 1.0 if (h >> 64) % 2 == 0 else -1.0
            vec[idx] += sign * (1.0 + np.log(count))
        norm = np.linalg.norm(vec)
        if norm > 0:
            vec /= norm
        return vec.tolist()

    def embed_documents(self, texts: List[str]) -> List[List[float]]:
        return [self._embed_one(t) for t in texts]

    def embed_query(self, text: str) -> List[float]:
        return self._embed_one(text)


class ChromaService:
    def __init__(self):
        self.api_key = os.getenv("AI_API_KEY")
        self.api_base = os.getenv("AI_API_BASE", "https://apihub.agnes-ai.com/v1")
        self.embedding_model = os.getenv("AI_EMBEDDING_MODEL", "text-embedding-v2")
        self.chroma_persist_dir = os.getenv("CHROMA_PERSIST_DIR", "./chroma_db")
        os.makedirs(self.chroma_persist_dir, exist_ok=True)

        provider = os.getenv("AI_EMBEDDING_PROVIDER", "dashscope")
        if provider == "dashscope":
            from langchain_openai import OpenAIEmbeddings
            # 阿里百炼 DashScope OpenAI兼容模式，text-embedding-v2 单批最多10条
            self.embeddings = OpenAIEmbeddings(
                api_key=os.getenv("DASHSCOPE_API_KEY"),
                base_url=os.getenv("DASHSCOPE_BASE_URL", "https://dashscope.aliyuncs.com/compatible-mode/v1"),
                model=os.getenv("AI_EMBEDDING_MODEL", "text-embedding-v2"),
                chunk_size=10,
                check_embedding_ctx_length=False
            )
        elif provider == "openai":
            from langchain_openai import OpenAIEmbeddings
            self.embeddings = OpenAIEmbeddings(
                api_key=self.api_key,
                base_url=self.api_base,
                model=self.embedding_model
            )
        else:
            self.embeddings = LocalEmbeddings()

        self.text_splitter = RecursiveCharacterTextSplitter(
            chunk_size=500,
            chunk_overlap=50,
            length_function=len,
        )

        self._cache: Dict[str, Dict[str, Any]] = {}

    def _get_collection_name(self, user_id: int, knowledge_base_id: str) -> str:
        return f"user_{user_id}_kb_{knowledge_base_id}"

    def _get_collection_path(self, collection_name: str) -> str:
        return os.path.join(self.chroma_persist_dir, f"{collection_name}.json")

    def _load_collection(self, collection_name: str) -> Dict[str, Any]:
        if collection_name in self._cache:
            return self._cache[collection_name]
        path = self._get_collection_path(collection_name)
        if os.path.exists(path):
            with open(path, "r", encoding="utf-8") as f:
                data = json.load(f)
            self._cache[collection_name] = data
            return data
        return {"ids": [], "documents": [], "metadatas": [], "embeddings": []}

    def _save_collection(self, collection_name: str, data: Dict[str, Any]):
        self._cache[collection_name] = data
        path = self._get_collection_path(collection_name)
        with open(path, "w", encoding="utf-8") as f:
            json.dump(data, f, ensure_ascii=False)

    def _cosine_similarity(self, query_vec: List[float], doc_vecs: List[List[float]]) -> List[float]:
        q = np.array(query_vec, dtype=np.float32)
        d = np.array(doc_vecs, dtype=np.float32)
        q_norm = q / (np.linalg.norm(q) + 1e-8)
        d_norm = d / (np.linalg.norm(d, axis=1, keepdims=True) + 1e-8)
        similarities = np.dot(d_norm, q_norm)
        return similarities.tolist()

    async def ingest_document(self, file_url: str, user_id: int, knowledge_base_id: str = "default") -> int:
        import httpx

        async with httpx.AsyncClient() as client:
            response = await client.get(file_url)
            file_content = response.content

        text = self._parse_file(file_url, file_content)
        chunks = self.text_splitter.split_text(text)

        collection_name = self._get_collection_name(user_id, knowledge_base_id)
        data = self._load_collection(collection_name)

        new_ids = [f"{collection_name}_chunk_{len(data['ids']) + i}" for i in range(len(chunks))]
        new_metadatas = [{"user_id": user_id, "knowledge_base_id": knowledge_base_id}] * len(chunks)

        texts_to_embed = chunks
        batch_size = 25
        all_embeddings = []
        for i in range(0, len(texts_to_embed), batch_size):
            batch = texts_to_embed[i:i + batch_size]
            emb = self.embeddings.embed_documents(batch)
            all_embeddings.extend(emb)

        data["ids"].extend(new_ids)
        data["documents"].extend(chunks)
        data["metadatas"].extend(new_metadatas)
        data["embeddings"].extend(all_embeddings)

        self._save_collection(collection_name, data)
        return len(chunks)

    async def ingest_upload(self, filename: str, file_content: bytes, user_id: int,
                            knowledge_base_id: str = "default", doc_id: str = "") -> int:
        """直接从上传的文件内容构建知识库（不通过URL下载）"""
        import asyncio
        return await asyncio.to_thread(
            self._ingest_sync, filename, file_content, user_id, knowledge_base_id, doc_id
        )

    def _ingest_sync(self, filename: str, file_content: bytes, user_id: int,
                     knowledge_base_id: str, doc_id: str) -> int:
        text = self._parse_file(filename, file_content)
        if not text or not text.strip():
            raise ValueError("文档内容为空或无法解析")

        chunks = self.text_splitter.split_text(text)

        collection_name = self._get_collection_name(user_id, knowledge_base_id)
        data = self._load_collection(collection_name)

        new_ids = [f"{collection_name}_{doc_id}_chunk_{i}" for i in range(len(chunks))]
        new_metadatas = [{
            "user_id": user_id,
            "knowledge_base_id": knowledge_base_id,
            "doc_id": str(doc_id),
            "file_name": filename
        }] * len(chunks)

        batch_size = 25
        all_embeddings = []
        for i in range(0, len(chunks), batch_size):
            batch = chunks[i:i + batch_size]
            emb = self.embeddings.embed_documents(batch)
            all_embeddings.extend(emb)

        data["ids"].extend(new_ids)
        data["documents"].extend(chunks)
        data["metadatas"].extend(new_metadatas)
        data["embeddings"].extend(all_embeddings)

        self._save_collection(collection_name, data)
        return len(chunks)

    def list_documents(self, user_id: int, knowledge_base_id: str = "default") -> List[Dict[str, Any]]:
        collection_name = self._get_collection_name(user_id, knowledge_base_id)
        data = self._load_collection(collection_name)

        docs: Dict[str, Dict[str, Any]] = {}
        for meta in data["metadatas"]:
            doc_id = str(meta.get("doc_id", ""))
            if not doc_id:
                continue
            if doc_id not in docs:
                docs[doc_id] = {
                    "docId": doc_id,
                    "fileName": meta.get("file_name", ""),
                    "chunkCount": 0
                }
            docs[doc_id]["chunkCount"] += 1
        return list(docs.values())

    def delete_document(self, user_id: int, knowledge_base_id: str, doc_id: str) -> bool:
        collection_name = self._get_collection_name(user_id, knowledge_base_id)
        data = self._load_collection(collection_name)

        doc_id = str(doc_id)
        keep = [i for i, m in enumerate(data["metadatas"]) if str(m.get("doc_id", "")) != doc_id]
        if len(keep) == len(data["ids"]):
            return False

        data["ids"] = [data["ids"][i] for i in keep]
        data["documents"] = [data["documents"][i] for i in keep]
        data["metadatas"] = [data["metadatas"][i] for i in keep]
        data["embeddings"] = [data["embeddings"][i] for i in keep]

        self._save_collection(collection_name, data)
        return True

    def _parse_file(self, filename: str, file_content: bytes) -> str:
        name = (filename or "").lower()

        if name.endswith(".pdf"):
            text = self._parse_pdf(file_content)
            if not text or not text.strip():
                # 文本提取不到 → 扫描版/图片型PDF，用视觉模型OCR识别
                text = self._ocr_pdf(file_content)
            if not text or not text.strip():
                raise ValueError("无法从PDF中提取到文本内容，OCR识别也失败，请确认文件是否为有效文档")
            return text

        elif name.endswith(".docx"):
            import docx
            import io
            doc = docx.Document(io.BytesIO(file_content))
            text = "\n".join([para.text for para in doc.paragraphs])
            if not text.strip():
                tables_text = []
                for table in doc.tables:
                    for row in table.rows:
                        tables_text.append("\t".join(cell.text for cell in row.cells))
                text = "\n".join(tables_text)
            return text

        else:
            return file_content.decode("utf-8", errors="ignore")

    def _parse_pdf(self, file_content: bytes) -> str:
        """优先PyMuPDF提取，失败时回退PyPDF2"""
        try:
            import pymupdf
            doc = pymupdf.open(stream=file_content, filetype="pdf")
            pages = [page.get_text() for page in doc]
            doc.close()
            text = "\n".join(pages)
            if text.strip():
                return text
        except Exception:
            pass

        import PyPDF2
        import io
        pdf_reader = PyPDF2.PdfReader(io.BytesIO(file_content))
        return "".join((page.extract_text() or "") for page in pdf_reader.pages)

    def _ocr_pdf(self, file_content: bytes) -> str:
        """扫描版PDF：页面渲染为图片后用百炼视觉模型(qwen-vl)识别文字"""
        try:
            import pymupdf
            import base64
            from openai import OpenAI

            api_key = os.getenv("DASHSCOPE_API_KEY")
            base_url = os.getenv("DASHSCOPE_BASE_URL", "https://dashscope.aliyuncs.com/compatible-mode/v1")
            ocr_model = os.getenv("AI_OCR_MODEL", "qwen-vl-plus")
            max_pages = int(os.getenv("AI_OCR_MAX_PAGES", "20"))

            if not api_key:
                print("OCR跳过：未配置DASHSCOPE_API_KEY")
                return ""

            client = OpenAI(api_key=api_key, base_url=base_url, timeout=120.0)
            doc = pymupdf.open(stream=file_content, filetype="pdf")
            texts = []
            try:
                for i, page in enumerate(doc):
                    if i >= max_pages:
                        break
                    pix = page.get_pixmap(dpi=150)
                    b64 = base64.b64encode(pix.tobytes("png")).decode("ascii")
                    resp = client.chat.completions.create(
                        model=ocr_model,
                        messages=[{
                            "role": "user",
                            "content": [
                                {"type": "image_url",
                                 "image_url": {"url": f"data:image/png;base64,{b64}"}},
                                {"type": "text",
                                 "text": "请提取图片中的全部文字内容，按原有结构输出，不要添加任何解释或总结。"}
                            ]
                        }]
                    )
                    page_text = (resp.choices[0].message.content or "").strip()
                    if page_text:
                        texts.append(page_text)
            finally:
                doc.close()
            return "\n".join(texts)
        except Exception as e:
            print(f"OCR识别失败: {e}")
            return ""

    def similarity_search_with_scores(self, query: str, user_id: int, knowledge_base_id: str = "default", k: int = 3) -> List[tuple]:
        """检索并返回 (Document, 相似度分数)"""
        collection_name = self._get_collection_name(user_id, knowledge_base_id)
        data = self._load_collection(collection_name)

        if not data["ids"]:
            return []

        query_embedding = self.embeddings.embed_query(query)
        similarities = self._cosine_similarity(query_embedding, data["embeddings"])

        k = min(k, len(similarities))
        top_indices = np.argsort(similarities)[::-1][:k]

        results = []
        for idx in top_indices:
            doc = Document(
                page_content=data["documents"][idx],
                metadata=data["metadatas"][idx] if idx < len(data["metadatas"]) else {}
            )
            results.append((doc, float(similarities[idx])))
        return results

    def similarity_search(self, query: str, user_id: int, knowledge_base_id: str = "default", k: int = 3) -> List[Document]:
        return [doc for doc, _ in self.similarity_search_with_scores(query, user_id, knowledge_base_id, k)]

    def delete_collection(self, user_id: int, knowledge_base_id: str = "default"):
        collection_name = self._get_collection_name(user_id, knowledge_base_id)
        path = self._get_collection_path(collection_name)
        if os.path.exists(path):
            os.remove(path)
        self._cache.pop(collection_name, None)
