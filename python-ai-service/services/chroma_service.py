import os
from typing import List, Optional
import chromadb
from chromadb.config import Settings
from langchain_community.vectorstores import Chroma
from langchain_community.embeddings import DashScopeEmbeddings
from langchain_core.documents import Document
from langchain_text_splitters import RecursiveCharacterTextSplitter


class ChromaService:
    def __init__(self):
        self.dashscope_api_key = os.getenv("DASHSCOPE_API_KEY")
        self.chroma_persist_dir = os.getenv("CHROMA_PERSIST_DIR", "./chroma_db")
        
        # 初始化Embedding模型
        self.embeddings = DashScopeEmbeddings(
            dashscope_api_key=self.dashscope_api_key,
            model="text-embedding-v2"
        )
        
        # 初始化Chroma客户端
        self.client = chromadb.PersistentClient(path=self.chroma_persist_dir)
        
        # 文本分割器
        self.text_splitter = RecursiveCharacterTextSplitter(
            chunk_size=500,
            chunk_overlap=50,
            length_function=len,
        )
    
    def _get_collection_name(self, user_id: int, knowledge_base_id: str) -> str:
        """获取集合名称，按用户隔离"""
        return f"user_{user_id}_kb_{knowledge_base_id}"
    
    async def ingest_document(self, file_url: str, user_id: int, knowledge_base_id: str = "default") -> int:
        """文档向量化入库"""
        import httpx
        
        # 下载文件
        async with httpx.AsyncClient() as client:
            response = await client.get(file_url)
            file_content = response.content
        
        # 根据文件类型解析内容
        text = self._parse_file(file_url, file_content)
        
        # 文本分割
        chunks = self.text_splitter.split_text(text)
        
        # 获取集合名称
        collection_name = self._get_collection_name(user_id, knowledge_base_id)
        
        # 获取或创建集合
        collection = self.client.get_or_create_collection(
            name=collection_name,
            metadata={"user_id": user_id, "knowledge_base_id": knowledge_base_id}
        )
        
        # 生成ID
        ids = [f"{collection_name}_chunk_{i}" for i in range(len(chunks))]
        
        # 添加文档
        collection.add(
            documents=chunks,
            ids=ids,
            metadatas=[{"user_id": user_id, "knowledge_base_id": knowledge_base_id}] * len(chunks)
        )
        
        return len(chunks)
    
    def _parse_file(self, file_url: str, file_content: bytes) -> str:
        """解析文件内容"""
        if file_url.endswith(".pdf"):
            import PyPDF2
            import io
            
            pdf_reader = PyPDF2.PdfReader(io.BytesIO(file_content))
            text = ""
            for page in pdf_reader.pages:
                text += page.extract_text()
            return text
        
        elif file_url.endswith(".docx"):
            import docx
            import io
            
            doc = docx.Document(io.BytesIO(file_content))
            text = "\n".join([para.text for para in doc.paragraphs])
            return text
        
        else:
            # 默认作为文本文件处理
            return file_content.decode("utf-8")
    
    def similarity_search(self, query: str, user_id: int, knowledge_base_id: str = "default", k: int = 3) -> List[Document]:
        """相似度搜索"""
        collection_name = self._get_collection_name(user_id, knowledge_base_id)
        
        try:
            collection = self.client.get_collection(name=collection_name)
        except Exception:
            return []
        
        # 查询
        results = collection.query(
            query_texts=[query],
            n_results=k,
            where={"user_id": user_id}
        )
        
        # 转换为Document对象
        documents = []
        for i, doc in enumerate(results["documents"][0]):
            documents.append(Document(
                page_content=doc,
                metadata=results["metadatas"][0][i] if results["metadatas"] else {}
            ))
        
        return documents
    
    def delete_collection(self, user_id: int, knowledge_base_id: str = "default"):
        """删除集合"""
        collection_name = self._get_collection_name(user_id, knowledge_base_id)
        try:
            self.client.delete_collection(name=collection_name)
        except Exception:
            pass