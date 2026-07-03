import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useUserStore = defineStore('user', () => {
  const userInfo = ref({
    id: 0,
    studentId: '',
    name: '',
    className: '',
    major: '',
    avatarUrl: '',
    role: 0,
    totalScore: 0,
    continuousDays: 0,
    maxContinuousDays: 0
  })

  const isLoggedIn = ref(false)

  const setUserInfo = (info: any) => {
    userInfo.value = info
    isLoggedIn.value = true
  }

  const logout = () => {
    userInfo.value = {
      id: 0,
      studentId: '',
      name: '',
      className: '',
      major: '',
      avatarUrl: '',
      role: 0,
      totalScore: 0,
      continuousDays: 0,
      maxContinuousDays: 0
    }
    isLoggedIn.value = false
  }

  return {
    userInfo,
    isLoggedIn,
    setUserInfo,
    logout
  }
})