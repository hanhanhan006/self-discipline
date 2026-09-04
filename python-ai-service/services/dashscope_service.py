import os
from typing import List, Optional
from openai import OpenAI


class DashScopeService:
    def __init__(self):
        self.api_key = os.getenv("AI_API_KEY")
        self.api_base = os.getenv("AI_API_BASE", "https://apihub.agnes-ai.com/v1")
        self.chat_model_name = os.getenv("AI_MODEL_NAME", "agnes-2.5-flash")
        self.embedding_model_name = os.getenv("AI_EMBEDDING_MODEL", "text-embedding-v2")
        
        # OpenAI兼容客户端
        self.client = OpenAI(
            api_key=self.api_key,
            base_url=self.api_base
        )
    
    def chat(self, messages: List[dict], model: Optional[str] = None) -> str:
        """同步对话"""
        response = self.client.chat.completions.create(
            model=model or self.chat_model_name,
            messages=messages
        )
        return response.choices[0].message.content
    
    def chat_stream(self, messages: List[dict], model: Optional[str] = None):
        """流式对话"""
        stream = self.client.chat.completions.create(
            model=model or self.chat_model_name,
            messages=messages,
            stream=True
        )
        
        for chunk in stream:
            if chunk.choices[0].delta.content:
                yield chunk.choices[0].delta.content
    
    def get_embeddings(self, texts: List[str], model: Optional[str] = None) -> List[List[float]]:
        """获取文本嵌入向量"""
        response = self.client.embeddings.create(
            model=model or self.embedding_model_name,
            input=texts
        )
        return [item.embedding for item in response.data]
    
    def get_single_embedding(self, text: str, model: Optional[str] = None) -> List[float]:
        """获取单个文本的嵌入向量"""
        embeddings = self.get_embeddings([text], model)
        return embeddings[0]
