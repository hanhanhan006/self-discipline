import { get, post } from './request'

// 用户登录
export function login(data: { studentId: string; password: string }) {
  return post('/auth/login', data)
}

// 用户注册
export function register(data: any) {
  return post('/auth/register', data)
}

// 获取用户信息
export function getUserInfo() {
  return get('/user/info')
}

// 更新用户信息
export function updateUserInfo(data: any) {
  return post('/user/update', data)
}

// 修改密码
export function changePassword(data: { oldPassword: string; newPassword: string }) {
  return post('/user/change-password', data)
}

// 获取用户统计数据
export function getUserStats() {
  return get('/user/stats')
}