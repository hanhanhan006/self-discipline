<template>
  <div class="tasks-page">
    <!-- 顶部操作栏 -->
    <div class="page-header">
      <div class="header-left">
        <h1>打卡任务</h1>
        <span class="task-count">共 {{ tasks.length }} 个任务</span>
      </div>
      <button class="btn btn-primary" @click="showAddTask = true">
        <svg viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" stroke-width="2">
          <line x1="12" y1="5" x2="12" y2="19"/>
          <line x1="5" y1="12" x2="19" y2="12"/>
        </svg>
        添加任务
      </button>
    </div>

    <!-- 分类筛选 -->
    <div class="filter-bar">
      <button 
        v-for="filter in filters" 
        :key="filter.key"
        :class="['filter-btn', { active: activeFilter === filter.key }]"
        @click="activeFilter = filter.key"
      >
        {{ filter.label }}
      </button>
    </div>

    <!-- 任务网格 -->
    <div class="task-grid">
      <div 
        v-for="task in filteredTasks" 
        :key="task.id" 
        class="task-card"
      >
        <div class="card-header">
          <span class="task-name">{{ task.name }}</span>
          <span class="task-tag" :class="task.type">{{ task.type }}</span>
        </div>
        
        <div class="card-body">
          <div class="info-row">
            <svg viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="currentColor" stroke-width="2">
              <circle cx="12" cy="12" r="10"/>
              <polyline points="12 6 12 12 16 14"/>
            </svg>
            <span>{{ task.time }}</span>
          </div>
          <div class="info-row">
            <svg viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="currentColor" stroke-width="2">
              <polygon points="12 2 15.09 8.26 22 9.27 17 14.14 18.18 21.02 12 17.77 5.82 21.02 7 14.14 2 9.27 8.91 8.26 12 2"/>
            </svg>
            <span>{{ task.score }}分</span>
          </div>
          <div class="info-row">
            <svg viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M22 12h-4l-3 9L9 3l-3 9H2"/>
            </svg>
            <span>连续{{ task.continuous }}天</span>
          </div>
        </div>

        <div class="card-footer">
          <button class="btn btn-primary btn-sm" @click="punchTask(task)">打卡</button>
          <button class="btn btn-secondary btn-sm">详情</button>
        </div>
      </div>

      <!-- 添加任务卡片 -->
      <div class="task-card add-card" @click="showAddTask = true">
        <svg viewBox="0 0 24 24" width="48" height="48" fill="none" stroke="var(--text-placeholder)" stroke-width="1.5">
          <line x1="12" y1="5" x2="12" y2="19"/>
          <line x1="5" y1="12" x2="19" y2="12"/>
        </svg>
        <span>添加新任务</span>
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
const activeFilter = ref('all')

const filters = [
  { key: 'all', label: '全部' },
  { key: '学习', label: '学习' },
  { key: '生活', label: '生活' },
  { key: '自律', label: '自律' },
  { key: '运动', label: '运动' }
]

const newTask = ref({
  name: '',
  type: '学习',
  score: 10,
  time: ''
})

const tasks = ref([
  { id: 1, name: '早读打卡', type: '学习', time: '07:00-08:00', score: 20, continuous: 7 },
  { id: 2, name: '背单词', type: '学习', time: '09:00-10:00', score: 20, continuous: 5 },
  { id: 3, name: '运动健身', type: '生活', time: '17:00-18:00', score: 10, continuous: 3 },
  { id: 4, name: '晚自习', type: '学习', time: '19:00-21:00', score: 20, continuous: 10 },
  { id: 5, name: '早睡打卡', type: '自律', time: '23:00前', score: 15, continuous: 2 },
  { id: 6, name: '喝水打卡', type: '生活', time: '全天', score: 5, continuous: 15 }
])

const filteredTasks = computed(() => {
  if (activeFilter.value === 'all') return tasks.value
  return tasks.value.filter(t => t.type === activeFilter.value)
})

const punchTask = (task: any) => {
  alert(`打卡成功：${task.name}`)
}

const addTask = () => {
  if (newTask.value.name) {
    tasks.value.push({
      id: tasks.value.length + 1,
      ...newTask.value,
      continuous: 0
    })
    showAddTask.value = false
    newTask.value = { name: '', type: '学习', score: 10, time: '' }
  }
}
</script>

<style scoped>
.tasks-page {
  max-width: 1000px;
  margin: 0 auto;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.header-left {
  display: flex;
  align-items: baseline;
  gap: 12px;
}

.header-left h1 {
  font-size: var(--font-size-2xl);
  font-weight: 600;
  color: var(--text-primary);
}

.task-count {
  font-size: var(--font-size-sm);
  color: var(--text-placeholder);
}

.btn {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 10px 20px;
  border-radius: var(--radius-full);
  font-size: var(--font-size-base);
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s;
  border: none;
}

.btn-primary {
  background: var(--primary-gradient);
  color: white;
  box-shadow: 0 4px 12px rgba(0, 201, 167, 0.3);
}

.btn-primary:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 16px rgba(0, 201, 167, 0.4);
}

.btn-secondary {
  background: var(--bg-color);
  color: var(--text-secondary);
  border: 1px solid var(--border-color);
}

.btn-secondary:hover {
  background: var(--border-light);
}

.btn-sm {
  padding: 8px 16px;
  font-size: var(--font-size-sm);
}

/* 筛选栏 */
.filter-bar {
  display: flex;
  gap: 8px;
  margin-bottom: 24px;
}

.filter-btn {
  padding: 8px 16px;
  border-radius: var(--radius-full);
  border: none;
  background: white;
  color: var(--text-secondary);
  font-size: var(--font-size-sm);
  cursor: pointer;
  transition: all 0.2s;
  box-shadow: var(--shadow-sm);
}

.filter-btn:hover {
  background: var(--bg-color);
}

.filter-btn.active {
  background: var(--primary-color);
  color: white;
}

/* 任务网格 */
.task-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 20px;
}

.task-card {
  background: white;
  border-radius: var(--radius-md);
  padding: 20px;
  box-shadow: var(--shadow-sm);
  transition: all 0.2s;
}

.task-card:hover {
  transform: translateY(-4px);
  box-shadow: var(--shadow-md);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
  padding-bottom: 16px;
  border-bottom: 1px solid var(--border-light);
}

.task-name {
  font-size: var(--font-size-md);
  font-weight: 600;
  color: var(--text-primary);
}

.task-tag {
  padding: 4px 12px;
  border-radius: var(--radius-full);
  font-size: var(--font-size-xs);
  font-weight: 500;
}

.task-tag.学习 { background: rgba(64, 158, 255, 0.1); color: #409EFF; }
.task-tag.生活 { background: rgba(0, 201, 167, 0.1); color: #00C9A7; }
.task-tag.自律 { background: rgba(153, 102, 255, 0.1); color: #9966FF; }
.task-tag.运动 { background: rgba(255, 165, 0, 0.1); color: #FFA500; }

.card-body {
  display: flex;
  flex-direction: column;
  gap: 10px;
  margin-bottom: 16px;
}

.info-row {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: var(--font-size-sm);
  color: var(--text-secondary);
}

.info-row svg {
  color: var(--primary-color);
}

.card-footer {
  display: flex;
  gap: 12px;
}

.card-footer .btn {
  flex: 1;
}

/* 添加卡片 */
.add-card {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 12px;
  border: 2px dashed var(--border-color);
  background: transparent;
  cursor: pointer;
  min-height: 200px;
}

.add-card:hover {
  border-color: var(--primary-color);
  background: rgba(0, 201, 167, 0.02);
}

.add-card span {
  font-size: var(--font-size-sm);
  color: var(--text-placeholder);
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
.modal-enter-active, .modal-leave-active {
  transition: opacity 0.2s ease;
}
.modal-enter-from, .modal-leave-to {
  opacity: 0;
}
</style>