from fastapi import FastAPI, HTTPException, Depends, Header, UploadFile, File, Form
from fastapi.middleware.cors import CORSMiddleware
from fastapi.responses import StreamingResponse
from pydantic import BaseModel
from typing import Optional, List, Dict, Any
import os
from dotenv import load_dotenv
import json

from services.langchain_service import LangChainService
from services.chroma_service import ChromaService
from services.dashscope_service import DashScopeService

load_dotenv()

app = FastAPI(title="Self-Discipline AI Service", version="0.1.0")

# CORS配置
app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

# 内部鉴权token
INTERNAL_TOKEN = os.getenv("INTERNAL_TOKEN", "internal-ai-service-token-2024")

# 服务实例
langchain_service = LangChainService()
chroma_service = ChromaService()
dashscope_service = DashScopeService()


def verify_internal_token(x_internal_token: str = Header(...)):
    if x_internal_token != INTERNAL_TOKEN:
        raise HTTPException(status_code=401, detail="Unauthorized")
    return x_internal_token


class ChatRequest(BaseModel):
    message: str
    sessionId: Optional[str] = ""
    userId: Optional[int] = None


class DocumentIngestRequest(BaseModel):
    fileUrl: str
    userId: int
    knowledgeBaseId: Optional[str] = "default"


class RAGQueryRequest(BaseModel):
    question: str
    userId: int
    knowledgeBaseId: Optional[str] = "default"


class PlanGenerateRequest(BaseModel):
    keywords: str


class ImageValidateRequest(BaseModel):
    imageUrl: str
    referenceImageUrl: Optional[str] = None


@app.get("/health")
async def health_check():
    return {"status": "healthy"}


@app.post("/api/internal/chat/sync")
async def chat_sync(request: ChatRequest, token: str = Depends(verify_internal_token)):
    try:
        response = langchain_service.chat_sync(request.message, request.sessionId, request.userId)
        return {"response": response}
    except Exception as e:
        raise HTTPException(status_code=500, detail=str(e))


@app.post("/api/ai/chat/stream")
async def chat_stream_public(request: ChatRequest):
    """前端直接调用的流式接口（不需要内部token）"""
    try:
        async def event_generator():
            async for chunk in langchain_service.chat_stream(request.message, request.sessionId, request.userId):
                yield f"data: {json.dumps({'content': chunk})}\n\n"
            yield "data: [DONE]\n\n"
        
        return StreamingResponse(
            event_generator(),
            media_type="text/event-stream",
            headers={
                "Cache-Control": "no-cache",
                "Connection": "keep-alive",
                "X-Accel-Buffering": "no"
            }
        )
    except Exception as e:
        raise HTTPException(status_code=500, detail=str(e))


@app.post("/api/internal/chat/stream")
async def chat_stream(request: ChatRequest, token: str = Depends(verify_internal_token)):
    try:
        async def event_generator():
            async for chunk in langchain_service.chat_stream(request.message, request.sessionId, request.userId):
                yield json.dumps({"content": chunk}) + "\n"
            yield "[DONE]\n"
        
        return StreamingResponse(
            event_generator(),
            media_type="text/event-stream",
            headers={
                "Cache-Control": "no-cache",
                "Connection": "keep-alive",
                "X-Accel-Buffering": "no"
            }
        )
    except Exception as e:
        raise HTTPException(status_code=500, detail=str(e))


@app.post("/api/internal/rag/document/ingest")
async def document_ingest(request: DocumentIngestRequest, token: str = Depends(verify_internal_token)):
    try:
        result = await chroma_service.ingest_document(
            request.fileUrl, 
            request.userId, 
            request.knowledgeBaseId
        )
        return {"success": True, "chunks": result}
    except Exception as e:
        raise HTTPException(status_code=500, detail=str(e))


@app.post("/api/internal/rag/document/upload")
async def document_upload(
    file: UploadFile = File(...),
    userId: int = Form(...),
    docId: str = Form(""),
    knowledgeBaseId: str = Form("default"),
    token: str = Depends(verify_internal_token)
):
    """接收上传的文档，解析、切分并写入知识库"""
    try:
        content = await file.read()
        chunks = await chroma_service.ingest_upload(
            file.filename, content, userId, knowledgeBaseId, docId
        )
        return {"success": True, "docId": docId, "fileName": file.filename, "chunks": chunks}
    except HTTPException:
        raise
    except Exception as e:
        raise HTTPException(status_code=500, detail=str(e))


@app.get("/api/internal/rag/documents")
async def documents_list(
    userId: int,
    knowledgeBaseId: str = "default",
    token: str = Depends(verify_internal_token)
):
    try:
        return chroma_service.list_documents(userId, knowledgeBaseId)
    except Exception as e:
        raise HTTPException(status_code=500, detail=str(e))


@app.delete("/api/internal/rag/document/{doc_id}")
async def document_delete(
    doc_id: str,
    userId: int,
    knowledgeBaseId: str = "default",
    token: str = Depends(verify_internal_token)
):
    try:
        ok = chroma_service.delete_document(userId, knowledgeBaseId, doc_id)
        return {"success": ok}
    except Exception as e:
        raise HTTPException(status_code=500, detail=str(e))


@app.post("/api/internal/rag/query")
async def rag_query(request: RAGQueryRequest, token: str = Depends(verify_internal_token)):
    try:
        response = await langchain_service.rag_query(
            request.question, 
            request.userId, 
            request.knowledgeBaseId
        )
        return {"response": response}
    except Exception as e:
        raise HTTPException(status_code=500, detail=str(e))


@app.post("/api/internal/graph/run")
async def graph_run(request: Dict[str, Any], token: str = Depends(verify_internal_token)):
    try:
        task_id = await langchain_service.run_graph(request)
        return {"taskId": task_id}
    except Exception as e:
        raise HTTPException(status_code=500, detail=str(e))


@app.get("/api/internal/graph/status/{task_id}")
async def graph_status(task_id: str, token: str = Depends(verify_internal_token)):
    try:
        status = await langchain_service.get_graph_status(task_id)
        return status
    except Exception as e:
        raise HTTPException(status_code=500, detail=str(e))


@app.post("/api/internal/image/validate")
async def image_validate(request: ImageValidateRequest, token: str = Depends(verify_internal_token)):
    try:
        from services.image_service import ImageService
        image_service = ImageService()
        result = image_service.validate_image(request.imageUrl, request.referenceImageUrl)
        return result
    except Exception as e:
        raise HTTPException(status_code=500, detail=str(e))


@app.post("/api/internal/plan/generate")
async def plan_generate(request: PlanGenerateRequest, token: str = Depends(verify_internal_token)):
    try:
        result = langchain_service.generate_plan(request.keywords)
        return result
    except Exception as e:
        raise HTTPException(status_code=500, detail=str(e))


@app.post("/api/internal/report/generate")
async def report_generate(request: Dict[str, Any], token: str = Depends(verify_internal_token)):
    try:
        user_id = request.get("userId")
        result = await langchain_service.generate_report(user_id)
        return result
    except Exception as e:
        raise HTTPException(status_code=500, detail=str(e))


if __name__ == "__main__":
    import uvicorn
    uvicorn.run(app, host="0.0.0.0", port=8000)