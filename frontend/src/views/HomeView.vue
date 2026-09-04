<template>
  <div class="home">
    <!-- 顶部欢迎区 -->
    <div class="welcome-section">
      <div class="welcome-text">
        <h1>{{ greeting }}，今天也要加油哦 ✨</h1>
        <p class="welcome-sub">坚持打卡，成为更好的自己</p>
      </div>
      <div class="welcome-date">
        <div class="date-box">
          <span class="date-day">{{ currentDate }}</span>
          <span class="date-week">{{ currentWeek }}</span>
        </div>
      </div>
    </div>

    <!-- 统计卡片（真实数据） -->
    <div class="stats-grid" v-if="!statsLoading">
      <div class="stat-card">
        <div class="stat-icon green">
          <svg viewBox="0 0 24 24" width="24" height="24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M9 11l3 3L22 4"/><path d="M21 12v7a2 2 0 01-2 2H5a2 2 0 01-2-2V5a2 2 0 012-2h11"/>
          </svg>
        </div>
        <div class="stat-info">
          <span class="stat-value">{{ stats.todayCompleted }}/{{ stats.todayTotal }}</span>
          <span class="stat-label">今日完成</span>
        </div>
      </div>

      <div class="stat-card">
        <div class="stat-icon orange">
          <svg viewBox="0 0 24 24" width="24" height="24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M22 12h-4l-3 9L9 3l-3 9H2"/>
          </svg>
        </div>
        <div class="stat-info">
          <span class="stat-value">{{ userStore.userInfo.continuousDays || 0 }}</span>
          <span class="stat-label">连续打卡</span>
        </div>
      </div>

      <div class="stat-card">
        <div class="stat-icon purple">
          <svg viewBox="0 0 24 24" width="24" height="24" fill="none" stroke="currentColor" stroke-width="2">
            <polygon points="12 2 15.09 8.26 22 9.27 17 14.14 18.18 21.02 12 17.77 5.82 21.02 7 14.14 2 9.27 8.91 8.26 12 2"/>
          </svg>
        </div>
        <div class="stat-info">
          <span class="stat-value">{{ userStore.userInfo.totalScore || 0 }}</span>
          <span class="stat-label">自律积分</span>
        </div>
      </div>

      <div class="stat-card">
        <div class="stat-icon blue">
          <svg viewBox="0 0 24 24" width="24" height="24" fill="none" stroke="currentColor" stroke-width="2">
            <line x1="18" y1="20" x2="18" y2="10"/><line x1="12" y1="20" x2="12" y2="4"/><line x1="6" y1="20" x2="6" y2="14"/>
          </svg>
        </div>
        <div class="stat-info">
          <span class="stat-value">TOP {{ stats.rank || '--' }}%</span>
          <span class="stat-label">排名</span>
        </div>
      </div>
    </div>

    <!-- 骨架屏 -->
    <div class="stats-grid" v-else>
      <div class="stat-card skeleton" v-for="i in 4" :key="i"><div class="sk-line"></div></div>
    </div>

    <!-- 今日任务 -->
    <div class="section">
      <div class="section-header">
        <h2>今日任务</h2>
        <button class="add-btn" @click="showAddTask = true">
          <svg viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" stroke-width="2">
            <line x1="12" y1="5" x2="12" y2="19"/><line x1="5" y1="12" x2="19" y2="12"/>
          </svg>
        </button>
      </div>

      <div class="task-tabs">
        <button
          v-for="tab in tabs"
          :key="tab.key"
          :class="['tab-btn', { active: activeTab === tab.key }]"
          @click="activeTab = tab.key"
        >
          {{ tab.label }}
          <span class="tab-count">{{ tab.count }}</span>
        </button>
      </div>

      <div class="task-list" v-if="!tasksLoading">
        <template v-if="filteredTasks.length > 0">
          <transition-group name="list" tag="div">
            <div
              v-for="task in filteredTasks"
              :key="task.id"
              class="task-item"
              :class="{ completed: task.punched }"
            >
              <div class="task-check" :class="{ done: task.punched }">
                <svg v-if="task.punched" viewBox="0 0 24 24" width="20" height="20" fill="var(--primary-color)" stroke="none">
                  <path d="M9 16.17L4.83 12l-1.42 1.41L9 19 21 7l-1.41-1.41z"/>
                </svg>
              </div>
              <div class="task-content">
                <span class="task-name">{{ task.name }}</span>
                <span class="task-time">{{ task.time }}</span>
              </div>
              <div class="task-score">+{{ task.score }}</div>
              <div class="task-action">
                <button
                  class="punch-btn"
                  :class="{ punched: task.punched, loading: punchingId === task.id }"
                  :disabled="task.punched || punchingId === task.id"
                  @click="handlePunch(task)"
                >
                  {{ punchingId === task.id ? '打卡中...' : (task.punched ? '已打卡' : '打卡') }}
                </button>
              </div>
            </div>
          </transition-group>
        </template>
        <div v-else class="empty-state">
          <p>暂无任务，点击右上角 + 添加你的第一个任务吧！</p>
        </div>
      </div>
      <div class="task-list" v-else>
        <div class="task-item skeleton-item" v-for="i in 3" :key="i"><div class="sk-line long"></div></div>
      </div>
    </div>

    <!-- 最近记录 -->
    <div class="section">
      <div class="section-header">
        <h2>最近记录</h2>
        <router-link to="/records" class="view-all">查看全部 →</router-link>
      </div>

      <div class="record-list" v-if="recentRecords.length > 0">
        <div v-for="record in recentRecords" :key="record.id" class="record-item">
          <div class="record-dot" :class="record.type"></div>
          <div class="record-content">
            <span class="record-text">{{ record.content }}</span>
            <span class="record-time">{{ record.time }}</span>
          </div>
          <div class="record-score">+{{ record.score }}</div>
        </div>
      </div>
      <div v-else class="empty-state">
        <p>还没有打卡记录，完成今天的任务开始吧！</p>
      </div>
    </div>

    <!-- 连续加成提示 -->
    <div class="bonus-banner" v-if="bonusInfo">
      <span class="bonus-icon">🎯</span>
      <span>{{ bonusInfo }}</span>
    </div>

    <!-- AI推荐 -->
    <div class="ai-section">
      <div class="ai-card">
        <div class="ai-icon">
          <svg viewBox="0 0 24 24" width="32" height="32" fill="none" stroke="var(--primary-color)" stroke-width="1.5">
            <circle cx="12" cy="12" r="10"/><path d="M12 8v8"/><path d="M8 12h8"/>
          </svg>
        </div>
        <div class="ai-content">
          <h3>AI 智能助手</h3>
          <p>让AI帮你制定自律计划，分析打卡数据</p>
        </div>
        <router-link to="/ai" class="ai-btn">开始体验</router-link>
      </div>
    </div>

    <!-- 添加任务弹窗 -->
    <transition name="modal">
      <div v-if="showAddTask" class="modal-overlay" @click.self="showAddTask = false">
        <div class="modal-content">
          <div class="modal-header">
            <h3>添加新任务</h3>
            <button class="close-btn" @click="showAddTask = false">×</button>
          </div>
          <div class="modal-body">
            <div class="form-group">
              <label>任务名称</label>
              <input v-model="newTask.name" class="form-input" placeholder="例如：早读打卡">
            </div>
            <div class="form-row">
              <div class="form-group">
                <label>任务类型</label>
                <select v-model="newTask.type" class="form-select">
                  <option value="学习">学习</option>
                  <option value="生活">生活</option>
                  <option value="自律">自律</option>
                  <option value="运动">运动</option>
                </select>
              </div>
              <div class="form-group">
                <label>积分</label>
                <input v-model.number="newTask.score" type="number" class="form-input" min="1" max="100">
              </div>
            </div>
            <div class="form-group">
              <label>打卡时间</label>
              <input v-model="newTask.time" class="form-input" placeholder="例如：07:00-08:00">
            </div>
          </div>
          <div class="modal-footer">
            <button class="btn btn-secondary" @click="showAddTask = false">取消</button>
            <button class="btn btn-primary" :loading="addingTask" @click="handleAddTask">确认添加</button>
          </div>
        </div>
      </div>
    </transition>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import {
  getTodayTasks,
  getTodayPunchRecords,
  punchTaskApi,
  createTask,
  getPunchStats
} from '@/api/task'

const userStore = useUserStore()

// ========== 状态 ==========
const showAddTask = ref(false)
const activeTab = ref('all')
const tasksLoading = ref(true)
const statsLoading = ref(true)
const addingTask = ref(false)
const punchingId = ref<number | null>(null)

// 任务列表（从后端加载）
const tasks = ref<any[]>([])
// 今日已打卡的 taskId 集合
const punchedTaskIds = ref<Set<number>>(new Set())

// 最近记录
const recentRecords = ref<any[]>([])

// 统计数据
const stats = ref({
  todayCompleted: 0,
  todayTotal: 0,
  rank: null as number | null
})

// 加成信息
const bonusInfo = ref('')

// 新任务表单
const newTask = ref({ name: '', type: '学习', score: 10, time: '' })

// ========== 计算属性 ==========
const greeting = computed(() => {
  const hour = new Date().getHours()
  if (hour < 6) return '夜深了'
  if (hour < 12) return '早上好'
  if (hour < 14) return '中午好'
  if (hour < 18) return '下午好'
  return '晚上好'
})

const currentDate = computed(() => {
  const now = new Date()
  return `${now.getMonth() + 1}月${now.getDate()}日`
})

const currentWeek = computed(() => {
  const days = ['周日', '周一', '周二', '周三', '周四', '周五', '周六']
  return days[new Date().getDay()]
})

const tabs = computed(() => [
  { key: 'all', label: '全部', count: tasks.value.length },
  { key: 'pending', label: '待完成', count: tasks.value.filter(t => !t.punched).length },
  { key: 'completed', label: '已完成', count: tasks.value.filter(t => t.punched).length }
])

const filteredTasks = computed(() => {
  if (activeTab.value === 'pending') return tasks.value.filter((t: any) => !t.punched)
  if (activeTab.value === 'completed') return tasks.value.filter((t: any) => t.punched)
  return tasks.value
})

// 将后端任务数据转换为前端展示格式
function transformTask(t: any): any {
  const stripSeconds = (time: string) => time ? time.substring(0, 5) : ''
  return {
    id: t.id,
    name: t.taskName,
    time: t.startTime && t.endTime
      ? `${stripSeconds(t.startTime)}-${stripSeconds(t.endTime)}`
      : stripSeconds(t.startTime) || '',
    score: t.weight || 10,
    type: getTypeName(t.taskTypeId),
    punched: punchedTaskIds.value.has(t.id)
  }
}

function getTypeName(typeId?: number): string {
  const map: Record<number, string> = { 1: '学习', 2: '生活', 3: '自律', 5: '运动' }
  return map[typeId ?? 0] || '学习'
}

function getRecordType(typeId?: number): string {
  return getTypeName(typeId)
}

// ========== 数据加载 ==========

/** 加载今日任务 */
async function loadTodayTasks() {
  try {
    const res = await getTodayTasks()
    if (res.code === 200 && res.data) {
      tasks.value = (res.data as any[]).map(transformTask)
    }
  } catch (e) {
    console.error('加载任务失败', e)
  } finally {
    tasksLoading.value = false
  }
}

/** 加载今日已打卡记录，标记哪些任务已完成 */
async function loadTodayPunches() {
  try {
    const res = await getTodayPunchRecords()
    if (res.code === 200 && res.data) {
      const records = res.data as any[]
      // 收集已打卡的任务ID
      punchedTaskIds.value = new Set(records.map((r: any) => r.taskId))
      // 更新任务的打卡状态
      tasks.value.forEach(t => { t.punched = punchedTaskIds.value.has(t.id) })

      // 构建最近记录（最多5条）
      recentRecords.value = records.slice(0, 5).map((r: any) => {
        const typeName = getRecordType(r.taskTypeId)
        return {
          id: r.id,
          content: `完成${r.taskName || '打卡'}打卡`,
          time: r.punchTime ? formatTimeShort(r.punchTime) : '',
          score: r.scoreEarned || 0,
          type: typeName
        }
      })
    }
  } catch (e) {
    console.error('加载打卡记录失败', e)
  }
}

/** 加载统计数据 */
async function loadStats() {
  try {
    const res = await getPunchStats('week')
    if (res.code === 200 && res.data) {
      const d = res.data as any
      stats.value.todayTotal = tasks.value.length
      stats.value.todayCompleted = punchedTaskIds.value.size
      // 排名暂时用完成率模拟
      stats.value.rank = d.avgRate ? Math.max(5, 100 - d.avgRate) : null

      // 加成提示
      const streak = userStore.userInfo.continuousDays || 0
      bonusInfo.value = streak >= 30 ? '当前连续30天+，每次打卡额外 +20% 积分 🔥'
        : streak >= 7 ? '当前连续7天+，每次打卡额外 +10% 积分 ⚡'
        : ''
    }
  } catch (e) {
    console.error('加载统计失败', e)
  } finally {
    statsLoading.value = false
  }
}

function formatTimeShort(isoStr: string): string {
  if (!isoStr) return ''
  try {
    const d = new Date(isoStr)
    const h = String(d.getHours()).padStart(2, '0')
    const m = String(d.getMinutes()).padStart(2, '0')
    return `今天 ${h}:${m}`
  } catch {
    return isoStr
  }
}

// ========== 操作方法 ==========

/** 打卡 */
async function handlePunch(task: any) {
  punchingId.value = task.id
  try {
    const res = await punchTaskApi({ taskId: task.id })
    if (res.code === 200) {
      const data = res.data as any
      const record = data.record || {}
      const bonusMsg = data.bonusInfo || ''

      ElMessage.success(`打卡成功！+${record.scoreEarned || task.score}分${bonusMsg ? '，' + bonusMsg : ''}`)

      // 更新本地状态
      punchedTaskIds.value.add(task.id)
      task.punched = true
      stats.value.todayCompleted = punchedTaskIds.value.size

      // 刷新用户积分
      await userStore.fetchUserInfo()

      // 刷新最近记录
      await loadTodayPunches()
    }
  } catch (e: any) {
    // 错误由 request.ts 统一处理，这里兜底
    if (e?.message && !e.message.includes('401')) {
      ElMessage.error(e.message || '打卡失败')
    }
  } finally {
    punchingId.value = null
  }
}

/** 添加任务 */
async function handleAddTask() {
  if (!newTask.value.name.trim()) {
    ElMessage.warning('请输入任务名称')
    return
  }

  addingTask.value = true
  try {
    const TYPE_ID_MAP: Record<string, number> = { '学习': 1, '生活': 2, '自律': 3, '运动': 5 }
    await createTask({
      taskName: newTask.value.name.trim(),
      taskTypeId: TYPE_ID_MAP[newTask.value.type] || 1,
      weight: newTask.value.score,
      startTime: newTask.value.time.split('-')[0] || null,
      endTime: newTask.value.time.split('-')[1] || null,
      status: 1
    })

    ElMessage.success('任务添加成功')
    showAddTask.value = false
    newTask.value = { name: '', type: '学习', score: 10, time: '' }

    // 刷新任务列表
    await loadTodayTasks()
  } catch (e) {
    console.error('创建任务失败', e)
  } finally {
    addingTask.value = false
  }
}

// ========== 生命周期 ==========
onMounted(async () => {
  // 并行加载所有数据
  await Promise.all([
    loadTodayTasks(),
    loadTodayPunches(),
    userStore.fetchUserInfo()
  ])
  // 统计依赖任务和打卡数据，等它们加载完
  await loadStats()
})
</script>

<style scoped>
.home {
  max-width: 900px;
  margin: 0 auto;
}

/* 欢迎区 */
.welcome-section {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.welcome-text h1 {
  font-size: var(--font-size-2xl);
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: 8px;
}

.welcome-sub {
  color: var(--text-placeholder);
  font-size: var(--font-size-base);
}

.date-box {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 12px 20px;
  background: white;
  border-radius: var(--radius-md);
  box-shadow: var(--shadow-sm);
}

.date-day {
  font-size: var(--font-size-xl);
  font-weight: 600;
  color: var(--primary-color);
}

.date-week {
  font-size: var(--font-size-sm);
  color: var(--text-placeholder);
}

/* 统计卡片 */
.stats-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
  margin-bottom: 32px;
}

.stat-card {
  background: white;
  border-radius: var(--radius-md);
  padding: 20px;
  display: flex;
  align-items: center;
  gap: 16px;
  box-shadow: var(--shadow-sm);
  transition: transform 0.2s, box-shadow 0.2s;
}

.stat-card:hover {
  transform: translateY(-2px);
  box-shadow: var(--shadow-md);
}

.stat-icon {
  width: 48px;
  height: 48px;
  border-radius: var(--radius-md);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.stat-icon.green { background: rgba(0, 201, 167, 0.1); color: #00C9A7; }
.stat-icon.orange { background: rgba(255, 165, 0, 0.1); color: #FFA500; }
.stat-icon.purple { background: rgba(153, 102, 255, 0.1); color: #9966FF; }
.stat-icon.blue { background: rgba(64, 158, 255, 0.1); color: #409EFF; }

.stat-info {
  display: flex;
  flex-direction: column;
}

.stat-value {
  font-size: var(--font-size-xl);
  font-weight: 600;
  color: var(--text-primary);
}

.stat-label {
  font-size: var(--font-size-sm);
  color: var(--text-placeholder);
}

/* 区块 */
.section {
  background: white;
  border-radius: var(--radius-md);
  padding: 24px;
  margin-bottom: 24px;
  box-shadow: var(--shadow-sm);
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.section-header h2 {
  font-size: var(--font-size-lg);
  font-weight: 600;
  color: var(--text-primary);
}

.add-btn {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background: var(--primary-gradient);
  border: none;
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: transform 0.2s;
}
.add-btn:hover { transform: scale(1.1); }

/* 标签 */
.task-tabs {
  display: flex;
  gap: 8px;
  margin-bottom: 20px;
}

.tab-btn {
  padding: 8px 16px;
  border-radius: var(--radius-full);
  border: none;
  background: var(--bg-color);
  color: var(--text-secondary);
  font-size: var(--font-size-sm);
  cursor: pointer;
  transition: all 0.2s;
  display: flex;
  align-items: center;
  gap: 6px;
}
.tab-btn:hover { background: var(--border-light); }
.tab-btn.active { background: var(--primary-color); color: white; }
.tab-count { font-size: var(--font-size-xs); opacity: 0.8; }

/* 任务列表 */
.task-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.task-item {
  display: flex;
  align-items: center;
  padding: 16px;
  background: var(--bg-color);
  border-radius: var(--radius-md);
  transition: all 0.2s;
}
.task-item:hover { background: var(--border-light); }
.task-item.completed { opacity: 0.55; }
.task-item.completed .task-name { text-decoration: line-through; color: var(--text-placeholder); }

.task-check {
  width: 24px;
  height: 24px;
  border: 2px solid var(--border-color);
  border-radius: 50%;
  margin-right: 16px;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.2s;
  flex-shrink: 0;
}
.task-check.done {
  background: var(--primary-color);
  border-color: var(--primary-color);
}

.task-content {
  flex: 1;
  display: flex;
  flex-direction: column;
}
.task-name { font-size: var(--font-size-base); font-weight: 500; color: var(--text-primary); }
.task-time { font-size: var(--font-size-sm); color: var(--text-placeholder); margin-top: 4px; }

.task-score {
  font-size: var(--font-size-base);
  font-weight: 600;
  color: var(--primary-color);
  margin-right: 16px;
  flex-shrink: 0;
}

.punch-btn {
  padding: 8px 20px;
  border-radius: var(--radius-full);
  border: none;
  background: var(--primary-gradient);
  color: white;
  font-size: var(--font-size-sm);
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s;
  white-space: nowrap;
  flex-shrink: 0;
}
.punch-btn:hover:not(:disabled):not(.punched) { transform: scale(1.05); box-shadow: 0 4px 12px rgba(0, 201, 167, 0.3); }
.punch-btn:disabled { cursor: not-allowed; opacity: 0.6; }
.punch-btn.punched, .task-item.completed .punch-btn {
  background: var(--bg-color); color: var(--text-placeholder); border: 1px solid var(--border-color);
}
.punch-btn.loading { opacity: 0.7; }

/* 记录 */
.view-all { font-size: var(--font-size-sm); color: var(--primary-color); text-decoration: none; }
.view-all:hover { text-decoration: underline; }

.record-list { display: flex; flex-direction: column; gap: 16px; }
.record-item {
  display: flex; align-items: center; padding: 12px 0;
  border-bottom: 1px solid var(--border-light);
}
.record-item:last-child { border-bottom: none; }
.record-dot {
  width: 8px; height: 8px; border-radius: 50%; margin-right: 16px; flex-shrink: 0;
}
.record-dot.学习 { background: #409EFF; }
.record-dot.运动 { background: #00C9A7; }
.record-dot.生活 { background: #FFA500; }
.record-dot.自律 { background: #9966FF; }
.record-content { flex: 1; display: flex; flex-direction: column; }
.record-text { font-size: var(--font-size-base); color: var(--text-primary); }
.record-time { font-size: var(--font-size-sm); color: var(--text-placeholder); margin-top: 4px; }
.record-score { font-size: var(--font-size-base); font-weight: 600; color: var(--primary-color); }

/* 加成横幅 */
.bonus-banner {
  display: flex; align-items: center; gap: 8px;
  padding: 12px 20px; margin-bottom: 24px;
  background: linear-gradient(135deg, #FFF7E6 0%, #FFFBE6 100%);
  border: 1px solid #FFE58F;
  border-radius: var(--radius-md);
  font-size: 14px; color: #D48806;
}
.bonus-icon { font-size: 18px; }

/* AI 推荐 */
.ai-section { margin-bottom: 24px; }
.ai-card {
  background: white; border-radius: var(--radius-md); padding: 24px;
  display: flex; align-items: center; gap: 20px; box-shadow: var(--shadow-sm);
}
.ai-icon { flex-shrink: 0; }
.ai-content { flex: 1; }
.ai-content h3 { font-size: var(--font-size-lg); font-weight: 600; color: var(--text-primary); margin-bottom: 4px; }
.ai-content p { font-size: var(--font-size-sm); color: var(--text-placeholder); }
.ai-btn {
  padding: 10px 24px; border-radius: var(--radius-full);
  background: var(--primary-gradient); color: white;
  font-size: var(--font-size-base); font-weight: 500; text-decoration: none; transition: all 0.2s;
}
.ai-btn:hover { transform: scale(1.05); box-shadow: 0 4px 12px rgba(0, 201, 167, 0.3); }

/* 空状态 */
.empty-state {
  text-align: center; padding: 32px 0; color: var(--text-placeholder);
}
.empty-state p { font-size: var(--font-size-base); }

/* 弹窗 */
.modal-overlay {
  position: fixed; top: 0; left: 0; right: 0; bottom: 0;
  background: rgba(0, 0, 0, 0.5); display: flex;
  align-items: center; justify-content: center; z-index: 1000;
}
.modal-content {
  background: white; border-radius: var(--radius-lg);
  width: 100%; max-width: 480px; box-shadow: var(--shadow-lg);
}
.modal-header {
  display: flex; justify-content: space-between; align-items: center;
  padding: 20px 24px; border-bottom: 1px solid var(--border-light);
}
.modal-header h3 { font-size: var(--font-size-lg); font-weight: 600; }
.close-btn {
  width: 32px; height: 32px; border-radius: 50%; border: none;
  background: var(--bg-color); color: var(--text-secondary);
  font-size: 20px; cursor: pointer; display: flex; align-items: center; justify-content: center;
}
.close-btn:hover { background: var(--border-light); }
.modal-body { padding: 24px; }
.form-group { margin-bottom: 16px; }
.form-group label { display: block; font-size: var(--font-size-sm); font-weight: 500; color: var(--text-secondary); margin-bottom: 8px; }
.form-input, .form-select {
  width: 100%; padding: 12px 16px; border: 1px solid var(--border-color);
  border-radius: var(--radius-md); font-size: var(--font-size-base);
  color: var(--text-primary); background: white; transition: all 0.2s; outline: none;
}
.form-input:focus, .form-select:focus { border-color: var(--primary-color); box-shadow: 0 0 0 3px rgba(0, 201, 167, 0.1); }
.form-row { display: grid; grid-template-columns: 1fr 1fr; gap: 16px; }
.modal-footer { display: flex; justify-content: end; gap: 12px; padding: 16px 24px; border-top: 1px solid var(--border-light); }

.btn {
  display: inline-flex; align-items: center; gap: 8px;
  padding: 10px 20px; border-radius: var(--radius-full);
  font-size: var(--font-size-base); font-weight: 500; cursor: pointer; transition: all 0.2s; border: none;
}
.btn-primary { background: var(--primary-gradient); color: white; box-shadow: 0 4px 12px rgba(0, 201, 167, 0.3); }
.btn-primary:hover:not(:disabled) { transform: translateY(-2px); }
.btn-secondary { background: var(--bg-color); color: var(--text-secondary); border: 1px solid var(--border-color); }
.btn-secondary:hover { background: var(--border-light); }

/* 过渡动画 */
.list-enter-active, .list-leave-active { transition: all 0.3s ease; }
.list-enter-from, .list-leave-to { opacity: 0; transform: translateX(-20px); }
.modal-enter-active, .modal-leave-active { transition: opacity 0.2s ease; }
.modal-enter-from, .modal-leave-to { opacity: 0; }

/* 骨架屏 */
.skeleton { background: linear-gradient(90deg, #f0f0f0 25%, #e0e0e0 50%, #f0f0f0 75%); background-size: 200% 100%; animation: shimmer 1.5s infinite; border-radius: var(--radius-md); }
.skeleton-item { height: 56px; border-radius: var(--radius-md); }
.sk-line { height: 20px; border-radius: 4px; background: inherit; }
.sk-line.long { width: 70%; }
@keyframes shimmer { 0% { background-position: 200% 0; } 100% { background-position: -200% 0; } }

@media (max-width: 768px) {
  .stats-grid { grid-template-columns: repeat(2, 1fr); }
  .welcome-section { flex-direction: column; align-items: flex-start; gap: 16px; }
  .ai-card { flex-direction: column; text-align: center; }
}
</style>
