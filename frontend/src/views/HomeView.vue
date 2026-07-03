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

    <!-- 统计卡片 -->
    <div class="stats-grid">
      <div class="stat-card">
        <div class="stat-icon green">
          <svg viewBox="0 0 24 24" width="24" height="24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M9 11l3 3L22 4"/>
            <path d="M21 12v7a2 2 0 01-2 2H5a2 2 0 01-2-2V5a2 2 0 012-2h11"/>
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
          <span class="stat-value">{{ stats.continuous }}</span>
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
          <span class="stat-value">{{ stats.score }}</span>
          <span class="stat-label">自律积分</span>
        </div>
      </div>

      <div class="stat-card">
        <div class="stat-icon blue">
          <svg viewBox="0 0 24 24" width="24" height="24" fill="none" stroke="currentColor" stroke-width="2">
            <line x1="18" y1="20" x2="18" y2="10"/>
            <line x1="12" y1="20" x2="12" y2="4"/>
            <line x1="6" y1="20" x2="6" y2="14"/>
          </svg>
        </div>
        <div class="stat-info">
          <span class="stat-value">TOP {{ stats.rank }}%</span>
          <span class="stat-label">排名</span>
        </div>
      </div>
    </div>

    <!-- 今日任务 -->
    <div class="section">
      <div class="section-header">
        <h2>今日任务</h2>
        <button class="add-btn" @click="showAddTask = true">
          <svg viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" stroke-width="2">
            <line x1="12" y1="5" x2="12" y2="19"/>
            <line x1="5" y1="12" x2="19" y2="12"/>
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

      <div class="task-list">
        <transition-group name="list" tag="div">
          <div 
            v-for="task in filteredTasks" 
            :key="task.id" 
            class="task-item"
            :class="{ completed: task.completed }"
          >
            <div class="task-check" @click="toggleTask(task)">
              <svg v-if="task.completed" viewBox="0 0 24 24" width="20" height="20" fill="var(--primary-color)" stroke="none">
                <path d="M9 16.17L4.83 12l-1.42 1.41L9 19 21 7l-1.41-1.41z"/>
              </svg>
            </div>
            <div class="task-content">
              <span class="task-name">{{ task.name }}</span>
              <span class="task-time">{{ task.time }}</span>
            </div>
            <div class="task-score">+{{ task.score }}</div>
            <div class="task-action">
              <button class="punch-btn" @click="punchTask(task)">
                打卡
              </button>
            </div>
          </div>
        </transition-group>
      </div>
    </div>

    <!-- 最近记录 -->
    <div class="section">
      <div class="section-header">
        <h2>最近记录</h2>
        <router-link to="/records" class="view-all">查看全部 →</router-link>
      </div>

      <div class="record-list">
        <div v-for="record in recentRecords" :key="record.id" class="record-item">
          <div class="record-dot" :class="record.type"></div>
          <div class="record-content">
            <span class="record-text">{{ record.content }}</span>
            <span class="record-time">{{ record.time }}</span>
          </div>
          <div class="record-score">+{{ record.score }}</div>
        </div>
      </div>
    </div>

    <!-- AI推荐 -->
    <div class="ai-section">
      <div class="ai-card">
        <div class="ai-icon">
          <svg viewBox="0 0 24 24" width="32" height="32" fill="none" stroke="var(--primary-color)" stroke-width="1.5">
            <circle cx="12" cy="12" r="10"/>
            <path d="M12 8v8"/>
            <path d="M8 12h8"/>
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
            <button class="btn btn-primary" @click="addTask">确认添加</button>
          </div>
        </div>
      </div>
    </transition>
  </div>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'

const showAddTask = ref(false)
const activeTab = ref('all')

const newTask = ref({
  name: '',
  type: '学习',
  score: 10,
  time: ''
})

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

const stats = ref({
  todayCompleted: 3,
  todayTotal: 5,
  continuous: 7,
  score: 1250,
  rank: 15
})

const tabs = computed(() => [
  { key: 'all', label: '全部', count: tasks.value.length },
  { key: 'pending', label: '待完成', count: tasks.value.filter(t => !t.completed).length },
  { key: 'completed', label: '已完成', count: tasks.value.filter(t => t.completed).length }
])

const tasks = ref([
  { id: 1, name: '早读打卡', time: '07:00-08:00', score: 20, completed: true, type: '学习' },
  { id: 2, name: '背单词50个', time: '09:00-10:00', score: 20, completed: true, type: '学习' },
  { id: 3, name: '运动健身', time: '17:00-18:00', score: 10, completed: true, type: '运动' },
  { id: 4, name: '晚自习', time: '19:00-21:00', score: 20, completed: false, type: '学习' },
  { id: 5, name: '早睡打卡', time: '23:00前', score: 15, completed: false, type: '自律' }
])

const filteredTasks = computed(() => {
  if (activeTab.value === 'pending') return tasks.value.filter(t => !t.completed)
  if (activeTab.value === 'completed') return tasks.value.filter(t => t.completed)
  return tasks.value
})

const recentRecords = ref([
  { id: 1, content: '完成早读打卡', time: '今天 07:30', score: 20, type: '学习' },
  { id: 2, content: '完成背单词任务', time: '今天 09:15', score: 20, type: '学习' },
  { id: 3, content: '完成运动健身', time: '今天 17:30', score: 10, type: '运动' }
])

const toggleTask = (task: any) => {
  task.completed = !task.completed
}

const punchTask = (task: any) => {
  task.completed = true
}

const addTask = () => {
  if (newTask.value.name) {
    tasks.value.push({
      id: tasks.value.length + 1,
      ...newTask.value,
      completed: false
    })
    showAddTask.value = false
    newTask.value = { name: '', type: '学习', score: 10, time: '' }
  }
}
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

.add-btn:hover {
  transform: scale(1.1);
}

/* 任务标签 */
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

.tab-btn:hover {
  background: var(--border-light);
}

.tab-btn.active {
  background: var(--primary-color);
  color: white;
}

.tab-count {
  font-size: var(--font-size-xs);
  opacity: 0.8;
}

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

.task-item:hover {
  background: var(--border-light);
}

.task-item.completed {
  opacity: 0.6;
}

.task-item.completed .task-name {
  text-decoration: line-through;
  color: var(--text-placeholder);
}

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
}

.task-check:hover {
  border-color: var(--primary-color);
}

.task-item.completed .task-check {
  background: var(--primary-color);
  border-color: var(--primary-color);
}

.task-content {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.task-name {
  font-size: var(--font-size-base);
  font-weight: 500;
  color: var(--text-primary);
}

.task-time {
  font-size: var(--font-size-sm);
  color: var(--text-placeholder);
  margin-top: 4px;
}

.task-score {
  font-size: var(--font-size-base);
  font-weight: 600;
  color: var(--primary-color);
  margin-right: 16px;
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
}

.punch-btn:hover {
  transform: scale(1.05);
  box-shadow: 0 4px 12px rgba(0, 201, 167, 0.3);
}

.task-item.completed .punch-btn {
  background: var(--bg-color);
  color: var(--text-placeholder);
}

/* 记录列表 */
.view-all {
  font-size: var(--font-size-sm);
  color: var(--primary-color);
  text-decoration: none;
}

.view-all:hover {
  text-decoration: underline;
}

.record-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.record-item {
  display: flex;
  align-items: center;
  padding: 12px 0;
  border-bottom: 1px solid var(--border-light);
}

.record-item:last-child {
  border-bottom: none;
}

.record-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  margin-right: 16px;
}

.record-dot.学习 { background: #409EFF; }
.record-dot.运动 { background: #00C9A7; }
.record-dot.生活 { background: #FFA500; }
.record-dot.自律 { background: #9966FF; }

.record-content {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.record-text {
  font-size: var(--font-size-base);
  color: var(--text-primary);
}

.record-time {
  font-size: var(--font-size-sm);
  color: var(--text-placeholder);
  margin-top: 4px;
}

.record-score {
  font-size: var(--font-size-base);
  font-weight: 600;
  color: var(--primary-color);
}

/* AI推荐 */
.ai-section {
  margin-bottom: 24px;
}

.ai-card {
  background: white;
  border-radius: var(--radius-md);
  padding: 24px;
  display: flex;
  align-items: center;
  gap: 20px;
  box-shadow: var(--shadow-sm);
}

.ai-icon {
  flex-shrink: 0;
}

.ai-content {
  flex: 1;
}

.ai-content h3 {
  font-size: var(--font-size-lg);
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: 4px;
}

.ai-content p {
  font-size: var(--font-size-sm);
  color: var(--text-placeholder);
}

.ai-btn {
  padding: 10px 24px;
  border-radius: var(--radius-full);
  background: var(--primary-gradient);
  color: white;
  font-size: var(--font-size-base);
  font-weight: 500;
  text-decoration: none;
  transition: all 0.2s;
}

.ai-btn:hover {
  transform: scale(1.05);
  box-shadow: 0 4px 12px rgba(0, 201, 167, 0.3);
}

/* 弹窗 */
.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
}

.modal-content {
  background: white;
  border-radius: var(--radius-lg);
  width: 100%;
  max-width: 480px;
  box-shadow: var(--shadow-lg);
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 24px;
  border-bottom: 1px solid var(--border-light);
}

.modal-header h3 {
  font-size: var(--font-size-lg);
  font-weight: 600;
}

.close-btn {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  border: none;
  background: var(--bg-color);
  color: var(--text-secondary);
  font-size: 20px;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
}

.close-btn:hover {
  background: var(--border-light);
}

.modal-body {
  padding: 24px;
}

.form-group {
  margin-bottom: 16px;
}

.form-group label {
  display: block;
  font-size: var(--font-size-sm);
  font-weight: 500;
  color: var(--text-secondary);
  margin-bottom: 8px;
}

.form-input, .form-select {
  width: 100%;
  padding: 12px 16px;
  border: 1px solid var(--border-color);
  border-radius: var(--radius-md);
  font-size: var(--font-size-base);
  color: var(--text-primary);
  background: white;
  transition: all 0.2s;
  outline: none;
}

.form-input:focus, .form-select:focus {
  border-color: var(--primary-color);
  box-shadow: 0 0 0 3px rgba(0, 201, 167, 0.1);
}

.form-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
}

.modal-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  padding: 16px 24px;
  border-top: 1px solid var(--border-light);
}

/* 过渡动画 */
.list-enter-active,
.list-leave-active {
  transition: all 0.3s ease;
}

.list-enter-from,
.list-leave-to {
  opacity: 0;
  transform: translateX(-20px);
}

.modal-enter-active,
.modal-leave-active {
  transition: opacity 0.2s ease;
}

.modal-enter-from,
.modal-leave-to {
  opacity: 0;
}

/* 响应式 */
@media (max-width: 768px) {
  .stats-grid {
    grid-template-columns: repeat(2, 1fr);
  }
  
  .welcome-section {
    flex-direction: column;
    align-items: flex-start;
    gap: 16px;
  }
  
  .ai-card {
    flex-direction: column;
    text-align: center;
  }
}
</style>