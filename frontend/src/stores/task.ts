import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useTaskStore = defineStore('task', () => {
  const tasks = ref([
    { id: 1, name: '早读打卡', type: '学习', time: '07:00-08:00', score: 20, continuous: 7 },
    { id: 2, name: '背单词', type: '学习', time: '09:00-10:00', score: 20, continuous: 5 },
    { id: 3, name: '运动健身', type: '生活', time: '17:00-18:00', score: 10, continuous: 3 },
    { id: 4, name: '晚自习', type: '学习', time: '19:00-21:00', score: 20, continuous: 10 },
    { id: 5, name: '早睡打卡', type: '自律', time: '23:00前', score: 15, continuous: 2 }
  ])

  const todayTasks = ref([
    { id: 1, name: '早读打卡', time: '07:00-08:00', status: '完成' },
    { id: 2, name: '背单词', time: '09:00-10:00', status: '完成' },
    { id: 3, name: '运动健身', time: '17:00-18:00', status: '进行中' },
    { id: 4, name: '晚自习', time: '19:00-21:00', status: '待完成' },
    { id: 5, name: '早睡打卡', time: '23:00前', status: '待完成' }
  ])

  const addTask = (task: any) => {
    tasks.value.push({
      id: tasks.value.length + 1,
      ...task
    })
  }

  const updateTask = (id: number, updates: any) => {
    const index = tasks.value.findIndex(task => task.id === id)
    if (index !== -1) {
      tasks.value[index] = { ...tasks.value[index], ...updates }
    }
  }

  const deleteTask = (id: number) => {
    tasks.value = tasks.value.filter(task => task.id !== id)
  }

  return {
    tasks,
    todayTasks,
    addTask,
    updateTask,
    deleteTask
  }
})