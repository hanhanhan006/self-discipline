import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import type { UserInfo } from '@/types/user'
import { login as loginApi, logout as logoutApi, getUserInfo } from '@/api/auth'

/** localStorage 中存储 token 的 key */
const TOKEN_KEY = 'token'
/** localStorage 中存储用户信息的 key */
const USER_INFO_KEY = 'userInfo'

function readStoredUserInfo(): UserInfo | null {
  try {
    const raw = localStorage.getItem(USER_INFO_KEY)
    return raw ? (JSON.parse(raw) as UserInfo) : null
  } catch {
    return null
  }
}

function emptyUserInfo(): UserInfo {
  return {
    id: 0,
    studentId: '',
    name: '',
    className: '',
    major: '',
    phone: '',
    avatarUrl: '',
    role: 0,
    totalScore: 0,
    continuousDays: 0,
    maxContinuousDays: 0
  }
}

export const useUserStore = defineStore('user', () => {
  const token = ref<string>(localStorage.getItem(TOKEN_KEY) || '')
  const userInfo = ref<UserInfo>(readStoredUserInfo() || emptyUserInfo())

  const isLoggedIn = computed(() => !!token.value)

  function persistUserInfo() {
    localStorage.setItem(USER_INFO_KEY, JSON.stringify(userInfo.value))
  }

  function setUserInfo(info: Partial<UserInfo>) {
    userInfo.value = { ...emptyUserInfo(), ...userInfo.value, ...info }
    persistUserInfo()
  }

  /** 登录（未注册自动注册），成功后持久化 token 与用户信息 */
  async function loginAction(studentId: string, password: string) {
    const res = await loginApi({ studentId, password })
    const { token: newToken, user } = res.data
    token.value = newToken
    localStorage.setItem(TOKEN_KEY, newToken)
    setUserInfo(user)
    return user as UserInfo
  }

  /** 拉取最新用户信息（进入应用/个人中心时刷新） */
  async function fetchUserInfo() {
    if (!token.value) return null
    const res = await getUserInfo()
    setUserInfo(res.data)
    return res.data as UserInfo
  }

  /** 本地更新用户信息（编辑保存、头像上传成功后同步） */
  function updateLocalUser(info: Partial<UserInfo>) {
    setUserInfo(info)
  }

  /** 退出登录：吊销服务端 token 后清理本地状态 */
  async function logoutAction() {
    try {
      await logoutApi()
    } catch {
      // 登出接口失败（如 token 已过期）不阻塞本地清理
    } finally {
      token.value = ''
      userInfo.value = emptyUserInfo()
      localStorage.removeItem(TOKEN_KEY)
      localStorage.removeItem(USER_INFO_KEY)
    }
  }

  return {
    token,
    userInfo,
    isLoggedIn,
    setUserInfo,
    loginAction,
    fetchUserInfo,
    updateLocalUser,
    logoutAction
  }
})
