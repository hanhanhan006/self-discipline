import { get, post, put, del } from './request'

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

// 打卡
export function punchTask(data: any) {
  return post('/task/punch', data)
}

// 获取打卡记录
export function getPunchRecords(params?: any) {
  return get('/task/records', params)
}

// 获取今日任务
export function getTodayTasks() {
  return get('/task/today')
}

// 获取任务统计
export function getTaskStats() {
  return get('/task/stats')
}