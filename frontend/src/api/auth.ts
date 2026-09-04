import { get, post } from './request'
import type { UserInfo } from '@/types/user'

// ========== 登录 / 注册 / 登出 ==========

// 登录（未注册用户自动注册）
export function login(data: { studentId: string; password: string }) {
  return post('/auth/login', data)
}

// 注册（单独接口，注册后需再调登录获取 token）
export function register(data: { studentId: string; name?: string; password: string }) {
  return post('/auth/register', data)
}

// 登出（token 进入服务端黑名单）
export function logout() {
  return post('/auth/logout')
}

// ========== 个人中心 ==========

// 获取当前登录用户信息
export function getUserInfo() {
  return get('/user/info')
}

// 更新个人信息（姓名/班级/专业/手机/头像）
export function updateUserInfo(data: Partial<UserInfo>) {
  return post('/user/update', data)
}

// 修改密码
export function changePassword(data: { oldPassword: string; newPassword: string }) {
  return post('/user/change-password', data)
}

// 获取自律统计（积分/连续打卡/最高连续）
export function getUserStats() {
  return get('/user/stats')
}

// 上传头像（返回相对 URL /file/avatar/xxx.png）
export function uploadAvatar(file: File) {
  const formData = new FormData()
  formData.append('file', file)
  return post('/file/upload/avatar', formData, {
    headers: {
      'Content-Type': 'multipart/form-data'
    },
    timeout: 60000
  })
}
