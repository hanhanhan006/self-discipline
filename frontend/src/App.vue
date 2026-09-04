<template>
  <div class="app-layout">
    <!-- 左侧导航栏（登录页隐藏） -->
    <aside v-if="!isLoginPage" class="sidebar" :class="{ collapsed: sidebarCollapsed }">
      <div class="sidebar-logo">
        <div class="logo-icon">
          <svg viewBox="0 0 24 24" width="28" height="28" fill="none" stroke="currentColor" stroke-width="2">
            <circle cx="12" cy="12" r="10"/>
            <path d="M12 6v6l4 2"/>
          </svg>
        </div>
        <div class="logo-text">
          <span class="logo-title">自律打卡</span>
          <span class="logo-subtitle">成就更好的自己</span>
        </div>
      </div>

      <nav class="sidebar-nav">
        <router-link to="/" class="nav-item" :class="{ active: $route.path === '/' }">
          <div class="nav-icon">
            <svg viewBox="0 0 24 24" width="22" height="22" fill="none" stroke="currentColor" stroke-width="1.8">
              <path d="M3 9l9-7 9 7v11a2 2 0 01-2 2H5a2 2 0 01-2-2z"/>
              <polyline points="9 22 9 12 15 12 15 22"/>
            </svg>
          </div>
          <span class="nav-label">首页</span>
        </router-link>

        <router-link to="/tasks" class="nav-item" :class="{ active: $route.path === '/tasks' }">
          <div class="nav-icon">
            <svg viewBox="0 0 24 24" width="22" height="22" fill="none" stroke="currentColor" stroke-width="1.8">
              <path d="M9 11l3 3L22 4"/>
              <path d="M21 12v7a2 2 0 01-2 2H5a2 2 0 01-2-2V5a2 2 0 012-2h11"/>
            </svg>
          </div>
          <span class="nav-label">打卡</span>
        </router-link>

        <router-link to="/records" class="nav-item" :class="{ active: $route.path === '/records' }">
          <div class="nav-icon">
            <svg viewBox="0 0 24 24" width="22" height="22" fill="none" stroke="currentColor" stroke-width="1.8">
              <rect x="3" y="4" width="18" height="18" rx="2" ry="2"/>
              <line x1="16" y1="2" x2="16" y2="6"/>
              <line x1="8" y1="2" x2="8" y2="6"/>
              <line x1="3" y1="10" x2="21" y2="10"/>
            </svg>
          </div>
          <span class="nav-label">记录</span>
        </router-link>

        <router-link to="/statistics" class="nav-item" :class="{ active: $route.path === '/statistics' }">
          <div class="nav-icon">
            <svg viewBox="0 0 24 24" width="22" height="22" fill="none" stroke="currentColor" stroke-width="1.8">
              <line x1="18" y1="20" x2="18" y2="10"/>
              <line x1="12" y1="20" x2="12" y2="4"/>
              <line x1="6" y1="20" x2="6" y2="14"/>
            </svg>
          </div>
          <span class="nav-label">统计</span>
        </router-link>

        <router-link to="/ai" class="nav-item" :class="{ active: $route.path === '/ai' }">
          <div class="nav-icon">
            <svg viewBox="0 0 24 24" width="22" height="22" fill="none" stroke="currentColor" stroke-width="1.8">
              <path d="M12 2a10 10 0 110 20 10 10 0 010-20z"/>
              <path d="M12 8v8"/>
              <path d="M8 12h8"/>
            </svg>
          </div>
          <span class="nav-label">AI助手</span>
        </router-link>
      </nav>

      <!-- 折叠按钮 -->
      <button class="collapse-btn" @click="toggleSidebar" :title="sidebarCollapsed ? '展开导航' : '折叠导航'">
        <svg viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="currentColor" stroke-width="2"
          :style="{ transform: sidebarCollapsed ? 'rotate(180deg)' : 'none', transition: 'transform 0.3s' }">
          <polyline points="15 18 9 12 15 6"/>
        </svg>
      </button>

      <div class="sidebar-footer">
        <div class="user-avatar" @click.stop="showUserMenu = !showUserMenu" :title="userName">
          <img v-if="avatarSrc" :src="avatarSrc" alt="头像">
          <span v-else>{{ userInitial }}</span>
        </div>
        <span class="user-name">{{ userName }}</span>
        <transition name="fade">
          <div v-if="showUserMenu" class="user-menu">
            <div class="user-menu-item" @click="goProfile">个人中心</div>
            <div class="user-menu-item logout" @click="handleLogout">退出登录</div>
          </div>
        </transition>
      </div>
    </aside>

    <!-- 主内容区 -->
    <main class="main-content" :class="{ 'no-sidebar': isLoginPage }">
      <router-view v-slot="{ Component }">
        <transition name="page" mode="out-in">
          <keep-alive :include="cachedViews">
            <component :is="Component" />
          </keep-alive>
        </transition>
      </router-view>
    </main>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onBeforeUnmount } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { getTaskList } from '@/api/task'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const showUserMenu = ref(false)

// 侧边栏折叠状态（持久化到 localStorage）
const sidebarCollapsed = ref(localStorage.getItem('sidebarCollapsed') === 'true')
function toggleSidebar() {
  sidebarCollapsed.value = !sidebarCollapsed.value
  localStorage.setItem('sidebarCollapsed', String(sidebarCollapsed.value))
}

// ===== 打卡提醒（浏览器 Notification）=====
const reminderEnabled = ref(localStorage.getItem('reminderEnabled') !== 'false')
let reminderTimer: number | null = null
const remindedToday = new Set<string>()

async function checkReminders() {
  if (!reminderEnabled.value || !userStore.isLoggedIn) return
  if (!('Notification' in window) || Notification.permission !== 'granted') return

  const now = new Date()
  const currentTime = String(now.getHours()).padStart(2, '0') + ':' + String(now.getMinutes()).padStart(2, '0')
  const todayKey = '_date_' + now.toDateString()

  // 跨天重置已提醒集合
  if (remindedToday.size > 0 && !remindedToday.has(todayKey)) {
    remindedToday.clear()
    remindedToday.add(todayKey)
  }

  try {
    const result = await getTaskList()
    const tasks = (result && result.data) || []
    for (const task of tasks) {
      if (!task.startTime || remindedToday.has(String(task.id))) continue
      // 仅提醒每日重复任务（cycleType 为空或 daily）
      if (task.cycleType && task.cycleType !== 'daily') continue
      if (task.startTime === currentTime) {
        new Notification('打卡提醒', { body: '该打卡了：' + task.taskName })
        remindedToday.add(String(task.id))
      }
    }
  } catch (e) {
    console.error('检查打卡提醒失败:', e)
  }
}

function startReminder() {
  if (reminderTimer) return
  checkReminders()
  reminderTimer = window.setInterval(checkReminders, 60000)
}

function stopReminder() {
  if (reminderTimer) {
    clearInterval(reminderTimer)
    reminderTimer = null
  }
}

// 仅缓存 AI 助手页（组件名需与 AiView 的 defineOptions.name 一致）；登出后清空，避免残留上一账号会话
const cachedViews = computed(() => (userStore.isLoggedIn ? ['AiChat'] : []))

const isLoginPage = computed(() => route.name === 'login')

const userName = computed(() => userStore.userInfo.name || '未登录')

const userInitial = computed(() => {
  const name = userStore.userInfo.name
  return name ? name.charAt(0).toUpperCase() : '我'
})

// 头像为相对路径（/file/avatar/xxx.png）时拼接 /api 前缀走 vite 代理
const avatarSrc = computed(() => {
  const url = userStore.userInfo.avatarUrl
  if (!url) return ''
  return /^https?:\/\//.test(url) ? url : `/api${url}`
})

const goProfile = () => {
  showUserMenu.value = false
  router.push('/profile')
}

const handleLogout = async () => {
  showUserMenu.value = false
  await userStore.logoutAction()
  router.push('/login')
}

// 点击侧边栏用户区域外部时收起菜单
const onDocumentClick = (e: MouseEvent) => {
  const footer = document.querySelector('.sidebar-footer')
  if (footer && !footer.contains(e.target as Node)) {
    showUserMenu.value = false
  }
}

onMounted(() => {
  document.addEventListener('click', onDocumentClick)
  // 刷新页面时同步最新用户信息（积分/头像等可能已变化）
  if (userStore.isLoggedIn) {
    userStore.fetchUserInfo().catch(() => {})
    // 请求浏览器通知权限并启动打卡提醒
    if ('Notification' in window && Notification.permission === 'default') {
      Notification.requestPermission().catch(() => {})
    }
    startReminder()
  }
})

onBeforeUnmount(() => {
  document.removeEventListener('click', onDocumentClick)
  stopReminder()
})
</script>

<style scoped>
.app-layout {
  display: flex;
  min-height: 100vh;
  background: var(--bg-color);
}

/* 侧边栏 */
.sidebar {
  width: 72px;
  background: white;
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 20px 0;
  position: fixed;
  left: 0;
  top: 0;
  bottom: 0;
  z-index: 100;
  box-shadow: 2px 0 12px rgba(0, 0, 0, 0.04);
}

/* 折叠状态：只隐藏文字，其他样式保持不变 */
.sidebar.collapsed .logo-text,
.sidebar.collapsed .nav-label,
.sidebar.collapsed .user-name {
  opacity: 0;
  height: 0;
  overflow: hidden;
  margin: 0;
  padding: 0;
  font-size: 0;
}
.sidebar.collapsed .logo-icon {
  margin-bottom: 43px;
}

/* 折叠按钮 */
.collapse-btn {
  width: 36px;
  height: 36px;
  border: none;
  border-radius: var(--radius-md);
  background: transparent;
  color: var(--text-placeholder);
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 8px;
  transition: all 0.2s;
}
.collapse-btn:hover {
  background: rgba(0, 201, 167, 0.08);
  color: var(--primary-color);
}

.sidebar-logo {
  display: flex;
  flex-direction: column;
  align-items: center;
  margin-bottom: 32px;
  padding: 0 8px;
}

.logo-icon {
  width: 48px;
  height: 48px;
  background: var(--primary-gradient);
  border-radius: var(--radius-md);
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  margin-bottom: 8px;
}

.logo-text {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.logo-title {
  font-size: var(--font-size-xs);
  font-weight: 600;
  color: var(--text-primary);
}

.logo-subtitle {
  font-size: 10px;
  color: var(--text-placeholder);
  white-space: nowrap;
}

/* 导航项 */
.sidebar-nav {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 8px;
  padding: 0 8px;
  width: 100%;
}

.nav-item {
  position: relative;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 12px 8px;
  min-height: 64px;
  border-radius: var(--radius-md);
  text-decoration: none;
  color: var(--text-placeholder);
  transition: all 0.3s ease;
}

.nav-item:hover {
  color: var(--primary-color);
  background: rgba(0, 201, 167, 0.08);
}

.nav-item.active {
  color: var(--primary-color);
  background: rgba(0, 201, 167, 0.1);
}

.nav-item.active::before {
  content: '';
  position: absolute;
  left: 0;
  top: 50%;
  transform: translateY(-50%);
  width: 3px;
  height: 20px;
  background: var(--primary-color);
  border-radius: 0 2px 2px 0;
}

.nav-icon {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  margin-bottom: 0;
}

.nav-label {
  margin-top: 34px;
  font-size: 11px;
  font-weight: 500;
}

/* 用户头像 */
.sidebar-footer {
  position: relative;
  padding: 0 8px;
  display: flex;
  flex-direction: column;
  align-items: center;
}

.user-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background: var(--primary-gradient);
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-size: var(--font-size-base);
  font-weight: 600;
  cursor: pointer;
  transition: transform 0.2s;
  overflow: hidden;
}

.user-avatar:hover {
  transform: scale(1.05);
}

.user-avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  display: block;
}

.user-name {
  margin-top: 6px;
  font-size: 11px;
  font-weight: 500;
  color: var(--text-secondary);
  max-width: 56px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.user-avatar:hover {
  transform: scale(1.05);
}

.user-menu {
  position: absolute;
  bottom: 50px;
  left: 0;
  right: 0;
  background: white;
  border-radius: var(--radius-md);
  box-shadow: var(--shadow-lg);
  padding: 8px;
  min-width: 120px;
}

.user-menu-item {
  padding: 10px 16px;
  border-radius: var(--radius-sm);
  font-size: var(--font-size-sm);
  color: var(--text-secondary);
  cursor: pointer;
  transition: all 0.2s;
}

.user-menu-item:hover {
  background: var(--bg-color);
  color: var(--primary-color);
}

.user-menu-item.logout {
  color: #ff6b6b;
}

/* 主内容区 */
.main-content {
  flex: 1;
  margin-left: 72px;
  padding: 24px;
  min-height: 100vh;
}

/* 登录页等全屏页面无侧边栏 */
.main-content.no-sidebar {
  margin-left: 0;
}

/* 页面过渡动画 */
.page-enter-active,
.page-leave-active {
  transition: opacity 0.2s ease, transform 0.2s ease;
}

.page-enter-from {
  opacity: 0;
  transform: translateY(10px);
}

.page-leave-to {
  opacity: 0;
  transform: translateY(-10px);
}

.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.2s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>