import { get, post, put, del } from './request'

// ========== 任务 CRUD ==========

// 获取任务列表
export function getTaskList(params?: any) {
  return get('/task/list', params)
}

// 获取任务详情
export function getTaskDetail(id: number) {
  return get(`/task/detail/${id}`)
}

// 创建任务
export function createTask(data: any) {
  return post('/task/create', data)
}

// 更新任务
export function updateTask(id: number, data: any) {
  return put(`/task/update/${id}`, data)
}

// 删除任务
export function deleteTask(id: number) {
  return del(`/task/delete/${id}`)
}

// ========== 打卡相关 ==========

/** 打卡（核心入口） */
export function punchTaskApi(data: { taskId: number }) {
  return post('/punch/record', data)
}

/** 今日打卡记录 */
export function getTodayPunchRecords() {
  return get('/punch/today')
}

/** 打卡记录列表（支持日期筛选 + 分页） */
export function getPunchRecords(params: { startDate?: string; endDate?: string; page?: number; pageSize?: number }) {
  return get('/punch/records', params)
}

/** 打卡统计聚合（首页/统计页共用） range: week | month | year */
export function getPunchStats(range: string = 'week') {
  return get('/punch/stats', { range })
}

// ========== 任务查询 ==========

// 获取今日任务
export function getTodayTasks() {
  return get('/task/today')
}

// 获取任务统计（委托到 punch stats）
export function getTaskStats(range: string = 'week') {
  return get('/task/stats', { range })
}
