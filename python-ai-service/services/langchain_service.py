import os
import json
import uuid
from typing import Optional, Dict, Any, AsyncGenerator, List
from langchain_openai import ChatOpenAI
from langchain_core.messages import HumanMessage, AIMessage, SystemMessage
from langchain_core.prompts import ChatPromptTemplate, MessagesPlaceholder
from langchain_core.output_parsers import StrOutputParser
from openai import OpenAI, AsyncOpenAI

from .chroma_service import ChromaService


SYSTEM_PROMPT = """你是一名温暖、专业的大学生自律教练，帮助学生制定并执行自律计划。

【你的风格】
- 温暖鼓励但不堆砌鸡汤，先给结论再展开，像耐心的学长学姐一样把话说清楚
- 建议必须具体、可执行，同时关注学生的身心健康与学习节奏

【回复排版要求，务必严格遵守，使用规范 Markdown】
1. 内容较多时，先用一两句话给出核心结论，再用「## 小标题」分模块组织；井号后必须空一格，标题要简短
2. 并列要点用无序列表：每条以「- 」开头（减号后必须空一格）且单独占一行，绝不能把多条挤在同一行；有先后顺序时用「1. 」有序列表
3. 关键结论、数字、名词用 **加粗** 突出
4. 小节之间、段落之间空一行，留出呼吸感；每个要点控制在 1-2 句话
5. 可适度使用 emoji 点缀，但每条最多一个、不过度
6. 不要使用 Markdown 表格（改用列表）；不要用 █🟩⬛ 等方块字符画图
7. 避免一大段密不透风的文字，优先用短句、小标题和分点，让结构一目了然"""

KB_SIMILARITY_THRESHOLD = 0.35


class LangChainService:
    def __init__(self):
        self.api_key = os.getenv("AI_API_KEY")
        self.api_base = os.getenv("AI_API_BASE", "https://apihub.agnes-ai.com/v1")
        self.model_name = os.getenv("AI_MODEL_NAME", "agnes-2.5-flash")
        
        # LangChain模型（同步用）
        self.chat_model = ChatOpenAI(
            api_key=self.api_key,
            base_url=self.api_base,
            model=self.model_name,
            streaming=True,
            temperature=0.7
        )
        
        # OpenAI原生客户端（同步）
        self.openai_client = OpenAI(
            api_key=self.api_key,
            base_url=self.api_base,
        )
        
        # OpenAI异步客户端（流式用）
        self.async_client = AsyncOpenAI(
            api_key=self.api_key,
            base_url=self.api_base,
        )
        
        # Chroma服务
        self.chroma_service = ChromaService()
        
        # 会话历史（临时存储，生产环境应使用Redis）
        self.conversations: Dict[str, List] = {}
    
    def _get_history(self, session_id: str) -> List:
        if session_id not in self.conversations:
            self.conversations[session_id] = []
        return self.conversations[session_id]

    async def _get_kb_context(self, message: str, user_id: Optional[int], k: int = 3) -> Optional[str]:
        """检索用户知识库中与问题相关的内容，构建RAG上下文；无相关内容时返回None"""
        if user_id is None:
            return None
        try:
            import asyncio
            results = await asyncio.to_thread(
                self.chroma_service.similarity_search_with_scores,
                message, user_id, "default", k
            )
            hits = [(doc, score) for doc, score in results if score >= KB_SIMILARITY_THRESHOLD]
            if not hits:
                return None

            parts = []
            sources = []
            for doc, score in hits:
                source = doc.metadata.get("file_name", "未知文档")
                if source not in sources:
                    sources.append(source)
                parts.append(f"【来源: {source}】\n{doc.page_content}")

            return (
                "\n\n===== 用户知识库参考内容 =====\n"
                + "\n\n".join(parts)
                + "\n===== 知识库内容结束 =====\n\n"
                + "回答要求：\n"
                + "1. 如果上面的知识库内容与用户问题相关，必须优先依据知识库内容回答，并注明来源文件名；\n"
                + "2. 如果知识库内容与问题无关，请忽略知识库内容，按你自己的知识正常回答；\n"
                + "3. 不要编造知识库中不存在的内容。"
            )
        except Exception as e:
            print(f"知识库检索失败: {e}")
            return None

    def _get_kb_context_sync(self, message: str, user_id: Optional[int], k: int = 3) -> Optional[str]:
        """同步版知识库检索"""
        if user_id is None:
            return None
        try:
            results = self.chroma_service.similarity_search_with_scores(message, user_id, "default", k)
            hits = [(doc, score) for doc, score in results if score >= KB_SIMILARITY_THRESHOLD]
            if not hits:
                return None

            parts = []
            sources = []
            for doc, score in hits:
                source = doc.metadata.get("file_name", "未知文档")
                if source not in sources:
                    sources.append(source)
                parts.append(f"【来源: {source}】\n{doc.page_content}")

            return (
                "\n\n===== 用户知识库参考内容 =====\n"
                + "\n\n".join(parts)
                + "\n===== 知识库内容结束 =====\n\n"
                + "回答要求：\n"
                + "1. 如果上面的知识库内容与用户问题相关，必须优先依据知识库内容回答，并注明来源文件名；\n"
                + "2. 如果知识库内容与问题无关，请忽略知识库内容，按你自己的知识正常回答；\n"
                + "3. 不要编造知识库中不存在的内容。"
            )
        except Exception as e:
            print(f"知识库检索失败: {e}")
            return None

    def _build_messages(self, message: str, session_id: str, kb_context: Optional[str] = None) -> List[dict]:
        history = self._get_history(session_id or str(uuid.uuid4()))
        system_prompt = SYSTEM_PROMPT
        if kb_context:
            system_prompt = SYSTEM_PROMPT + "\n\n" + kb_context
        messages = [{"role": "system", "content": system_prompt}]
        for msg in history[-20:]:
            if isinstance(msg, HumanMessage):
                messages.append({"role": "user", "content": msg.content})
            elif isinstance(msg, AIMessage):
                messages.append({"role": "assistant", "content": msg.content})
        messages.append({"role": "user", "content": message})
        return messages
    
    def chat_sync(self, message: str, session_id: str, user_id: Optional[int] = None) -> str:
        """同步对话"""
        history = self._get_history(session_id or str(uuid.uuid4()))
        kb_context = self._get_kb_context_sync(message, user_id)
        messages = self._build_messages(message, session_id, kb_context)
        
        response = self.openai_client.chat.completions.create(
            model=self.model_name,
            messages=messages,
            temperature=0.7
        )
        
        content = response.choices[0].message.content or ""
        
        history.append(HumanMessage(content=message))
        history.append(AIMessage(content=content))
        
        return content
    
    async def chat_stream(self, message: str, session_id: str, user_id: Optional[int] = None) -> AsyncGenerator[str, None]:
        """流式对话（使用异步OpenAI客户端，兼容Agnes reasoning_content），自动检索知识库"""
        history = self._get_history(session_id or str(uuid.uuid4()))
        kb_context = await self._get_kb_context(message, user_id)
        messages = self._build_messages(message, session_id, kb_context)
        
        full_response = ""
        
        stream = await self.async_client.chat.completions.create(
            model=self.model_name,
            messages=messages,
            stream=True,
            temperature=0.7
        )
        
        async for chunk in stream:
            delta = chunk.choices[0].delta if chunk.choices else None
            if delta is None:
                continue
            text = delta.content
            if text:
                full_response += text
                yield text
        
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