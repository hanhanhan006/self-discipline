from celery import Celery
import os
from dotenv import load_dotenv

load_dotenv()

# 创建Celery应用
celery_app = Celery(
    'self_discipline_ai',
    broker=os.getenv('REDIS_URL', 'redis://localhost:6379/0'),
    backend=os.getenv('REDIS_URL', 'redis://localhost:6379/0')
)

# 配置
celery_app.conf.update(
    task_serializer='json',
    accept_content=['json'],
    result_serializer='json',
    timezone='Asia/Shanghai',
    enable_utc=True,
    task_track_started=True,
    task_time_limit=3600,  # 1小时超时
    task_soft_time_limit=3000,  # 50分钟软超时
)

# 自动发现任务
celery_app.autodiscover_tasks(['tasks'])