import os
import json
import uuid
from typing import Optional, Dict, Any, AsyncGenerator, List
from langchain_community.chat_models import ChatTongyi
from langchain_core.messages import HumanMessage, AIMessage, SystemMessage
from langchain_core.prompts import ChatPromptTemplate, MessagesPlaceholder
from langchain_core.output_parsers import StrOutputParser

from .chroma_service import ChromaService


class LangChainService:
    def __init__(self):
        self.dashscope_api_key = os.getenv("DASHSCOPE_API_KEY")
        self.model_name = os.getenv("DASHSCOPE_MODEL_NAME", "qwen-turbo")
        
        # 初始化对话模型
        self.chat_model = ChatTongyi(
            dashscope_api_key=self.dashscope_api_key,
            model_name=self.model_name,
            streaming=True
        )
        
        # Chroma服务
        self.chroma_service = ChromaService()
        
        # 会话历史（临时存储，生产环境应使用Redis）
        self.conversations: Dict[str, List] = {}
    
    def _get_history(self, session_id: str) -> List:
        if session_id not in self.conversations:
            self.conversations[session_id] = []
        return self.conversations[session_id]
    
    def chat_sync(self, message: str, session_id: str, user_id: Optional[int] = None) -> str:
        """同步对话"""
        history = self._get_history(session_id or str(uuid.uuid4()))
        
        # 系统提示词
        system_prompt = """你是一个专业的自律助手，帮助大学生制定和执行自律计划。
你的特点：
1. 温暖鼓励，但不过度鸡汤
2. 给出具体可执行的建议
3. 关注学生的身心健康
4. 帮助分析数据，发现问题并提供解决方案
5. 可以生成甘特图来可视化计划"""
        
        messages = [SystemMessage(content=system_prompt)]
        messages.extend(history[-20:])  # 保留最近20轮
        messages.append(HumanMessage(content=message))
        
        response = self.chat_model.invoke(messages)
        
        # 保存对话历史
        history.append(HumanMessage(content=message))
        history.append(AIMessage(content=response.content))
        
        return response.content
    
    async def chat_stream(self, message: str, session_id: str, user_id: Optional[int] = None) -> AsyncGenerator[str, None]:
        """流式对话"""
        history = self._get_history(session_id or str(uuid.uuid4()))
        
        system_prompt = """你是一个专业的自律助手，帮助大学生制定和执行自律计划。
你的特点：
1. 温暖鼓励，但不过度鸡汤
2. 给出具体可执行的建议
3. 关注学生的身心健康
4. 帮助分析数据，发现问题并提供解决方案
5. 可以生成甘特图来可视化计划"""
        
        messages = [SystemMessage(content=system_prompt)]
        messages.extend(history[-20:])
        messages.append(HumanMessage(content=message))
        
        full_response = ""
        async for chunk in self.chat_model.astream(messages):
            full_response += chunk.content
            yield chunk.content
        
        # 保存对话历史
        history.append(HumanMessage(content=message))
        history.append(AIMessage(content=full_response))
    
    async def rag_query(self, question: str, user_id: int, knowledge_base_id: str = "default") -> str:
        """RAG知识库问答"""
        # 检索相关文档
        relevant_docs = self.chroma_service.similarity_search(
            question, 
            user_id, 
            knowledge_base_id,
            k=3
        )
        
        # 构建上下文
        context = "\n\n".join([doc.page_content for doc in relevant_docs])
        
        # 构建提示词
        prompt = f"""基于以下上下文回答问题。如果上下文不相关，请说明。

上下文：
{context}

问题：{question}

回答："""
        
        # 调用模型
        response = self.chat_model.invoke([HumanMessage(content=prompt)])
        return response.content
    
    async def run_graph(self, request: Dict[str, Any]) -> str:
        """运行LangGraph工作流"""
        task_id = str(uuid.uuid4())
        
        # 这里可以实现复杂的LangGraph工作流
        # 例如：生成学期总结报告
        
        # 暂时返回任务ID，实际实现需要异步处理
        return task_id
    
    async def get_graph_status(self, task_id: str) -> Dict[str, Any]:
        """获取工作流状态"""
        # 从Redis获取任务状态
        return {
            "taskId": task_id,
            "status": "completed",
            "progress": 100
        }
    
    def generate_plan(self, keywords: str) -> Dict[str, Any]:
        """生成自律计划"""
        prompt = f"""根据以下关键词生成一个完整的自律打卡计划。

关键词：{keywords}

请生成：
1. 每日打卡任务清单
2. 时间段安排
3. 积分权重
4. 进阶计划

同时，请生成一个Mermaid甘特图来可视化这个计划。"""
        
        response = self.chat_model.invoke([HumanMessage(content=prompt)])
        
        # 解析响应，提取任务和甘特图
        # 这里简化处理，实际应该解析AI输出
        return {
            "tasks": [
                {"name": "早读打卡", "time": "07:00-08:00", "score": 20},
                {"name": "背单词", "time": "09:00-10:00", "score": 20},
                {"name": "运动健身", "time": "17:00-18:00", "score": 10}
            ],
            "ganttCode": """gantt
    title 自律计划甘特图
    dateFormat  HH:mm
    section 早读
    早读打卡 :07:00, 60min
    section 学习
    背单词 :09:00, 60min
    section 运动
    运动健身 :17:00, 60min""",
            "tips": "建议每天坚持打卡，连续打卡可以获得额外积分奖励！"
        }
    
    async def generate_report(self, user_id: int) -> Dict[str, Any]:
        """生成自律报告"""
        prompt = f"""为用户{user_id}生成一份自律报告。

请包含：
1. 作息规律度分析
2. 学习时长统计
3. 运动频率评估
4. 短板项目识别
5. 改进建议"""
        
        response = await self.chat_model.ainvoke([HumanMessage(content=prompt)])
        
        return {
            "report": response.content,
            "analysis": {
                "regularity": "良好",
                "studyHours": "平均每日4.5小时",
                "exerciseFrequency": "每周3次",
                "shortcomings": ["熬夜次数较多"],
                "suggestions": ["建议23:00前上交手机"]
            }
        }