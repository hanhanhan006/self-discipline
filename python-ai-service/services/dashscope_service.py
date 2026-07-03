import os
from typing import List, Optional
import dashscope
from dashscope import TextEmbedding


class DashScopeService:
    def __init__(self):
        self.dashscope_api_key = os.getenv("DASHSCOPE_API_KEY")
        dashscope.api_key = self.dashscope_api_key
        
        self.chat_model_name = os.getenv("DASHSCOPE_CHAT_MODEL", "qwen-turbo")
        self.embedding_model_name = os.getenv("DASHSCOPE_EMBEDDING_MODEL", "text-embedding-v2")
    
    def chat(self, messages: List[dict], model: Optional[str] = None) -> str:
        """同步对话"""
        from dashscope import Generation
        
        response = Generation.call(
            model=model or self.chat_model_name,
            messages=messages,
            result_format='message'
        )
        
        if response.status_code == 200:
            return response.output.choices[0].message.content
        else:
            raise Exception(f"DashScope API error: {response.message}")
    
    def chat_stream(self, messages: List[dict], model: Optional[str] = None):
        """流式对话"""
        from dashscope import Generation
        
        responses = Generation.call(
            model=model or self.chat_model_name,
            messages=messages,
            result_format='message',
            stream=True,
            incremental_output=True
        )
        
        for response in responses:
            if response.status_code == 200:
                yield response.output.choices[0].message.content
            else:
                raise Exception(f"DashScope API error: {response.message}")
    
    def get_embeddings(self, texts: List[str], model: Optional[str] = None) -> List[List[float]]:
        """获取文本嵌入向量"""
        response = TextEmbedding.call(
            model=model or self.embedding_model_name,
            input=texts
        )
        
        if response.status_code == 200:
            return [item['embedding'] for item in response.output['embeddings']]
        else:
            raise Exception(f"DashScope Embedding error: {response.message}")
    
    def get_single_embedding(self, text: str, model: Optional[str] = None) -> List[float]:
        """获取单个文本的嵌入向量"""
        embeddings = self.get_embeddings([text], model)
        return embeddings[0]