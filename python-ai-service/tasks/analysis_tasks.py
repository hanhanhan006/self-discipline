import requests
import json
from datetime import datetime
from celery_config import celery_app
from services.langchain_service import LangChainService


@celery_app.task(bind=True, name='tasks.generate_daily_analysis')
def generate_daily_analysis(self, user_id: int):
    """生成每日自律分析"""
    try:
        langchain_service = LangChainService()
        
        # 这里应该从Java后端获取用户数据
        # 暂时模拟数据
        user_data = {
            "userId": user_id,
            "punchRecords": [],
            "tasks": []
        }
        
        # 生成分析报告
        prompt = f"""为用户{user_id}生成每日自律分析报告。

今日数据：
- 打卡任务数：{len(user_data.get('punchRecords', []))}
- 完成任务数：{len([r for r in user_data.get('punchRecords', []) if r.get('status') == 1])}

请生成简短的分析报告，包括：
1. 今日完成情况
2. 改进建议
3. 鼓励话语"""
        
        response = langchain_service.chat_sync(prompt, f"daily_{user_id}_{datetime.now().strftime('%Y%m%d')}", user_id)
        
        # 回调Java后端
        callback_url = "http://localhost:8080/api/internal/callback/ai-result"
        payload = {
            "userId": user_id,
            "analysisType": "daily",
            "result": response,
            "date": datetime.now().strftime('%Y-%m-%d')
        }
        
        requests.post(callback_url, json=payload, timeout=10)
        
        return {"status": "success", "userId": user_id}
        
    except Exception as e:
        return {"status": "error", "message": str(e)}


@celery_app.task(bind=True, name='tasks.generate_weekly_report')
def generate_weekly_report(self, user_id: int):
    """生成周度自律报告"""
    try:
        langchain_service = LangChainService()
        
        prompt = f"""为用户{user_id}生成本周自律报告。

请分析：
1. 本周打卡完成率
2. 连续打卡天数
3. 积分获得情况
4. 短板项目
5. 下周建议"""
        
        response = langchain_service.chat_sync(prompt, f"weekly_{user_id}_{datetime.now().strftime('%Y%W')}", user_id)
        
        # 回调Java后端
        callback_url = "http://localhost:8080/api/internal/callback/ai-result"
        payload = {
            "userId": user_id,
            "analysisType": "weekly",
            "result": response,
            "week": datetime.now().strftime('%Y-W%W')
        }
        
        requests.post(callback_url, json=payload, timeout=10)
        
        return {"status": "success", "userId": user_id}
        
    except Exception as e:
        return {"status": "error", "message": str(e)}


@celery_app.task(bind=True, name='tasks.generate_class_report')
def generate_class_report(self, class_id: str):
    """生成班级学风分析报告"""
    try:
        langchain_service = LangChainService()
        
        prompt = f"""为班级{class_id}生成学风分析报告。

请分析：
1. 班级整体打卡完成率
2. 学生自律平均分
3. 高发问题
4. 管理建议
5. 风险预警"""
        
        response = langchain_service.chat_sync(prompt, f"class_{class_id}_{datetime.now().strftime('%Y%m%d')}", None)
        
        # 回调Java后端
        callback_url = "http://localhost:8080/api/internal/callback/ai-result"
        payload = {
            "classId": class_id,
            "analysisType": "class",
            "result": response,
            "date": datetime.now().strftime('%Y-%m-%d')
        }
        
        requests.post(callback_url, json=payload, timeout=10)
        
        return {"status": "success", "classId": class_id}
        
    except Exception as e:
        return {"status": "error", "message": str(e)}