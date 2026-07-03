<template>
  <div class="records-page">
    <div class="page-header">
      <h1>打卡记录</h1>
      <button class="btn btn-secondary">
        <svg viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="currentColor" stroke-width="2">
          <path d="M21 15v4a2 2 0 01-2 2H5a2 2 0 01-2-2v-4"/>
          <polyline points="7 10 12 15 17 10"/>
          <line x1="12" y1="15" x2="12" y2="3"/>
        </svg>
        导出记录
      </button>
    </div>

    <!-- 筛选栏 -->
    <div class="filter-section">
      <div class="date-filter">
        <input type="date" v-model="startDate" class="date-input">
        <span class="date-separator">至</span>
        <input type="date" v-model="endDate" class="date-input">
      </div>
      <div class="type-filter">
        <select v-model="typeFilter" class="select-input">
          <option value="all">全部类型</option>
          <option value="学习">学习</option>
          <option value="生活">生活</option>
          <option value="自律">自律</option>
          <option value="运动">运动</option>
        </select>
      </div>
    </div>

    <!-- 统计卡片 -->
    <div class="stats-row">
      <div class="stat-item">
        <span class="stat-value green">{{ stats.totalDays }}</span>
        <span class="stat-label">打卡天数</span>
      </div>
      <div class="stat-item">
        <span class="stat-value orange">{{ stats.totalCount }}</span>
        <span class="stat-label">打卡次数</span>
      </div>
      <div class="stat-item">
        <span class="stat-value purple">{{ stats.totalScore }}</span>
        <span class="stat-label">获得积分</span>
      </div>
      <div class="stat-item">
        <span class="stat-value blue">{{ stats.avgRate }}%</span>
        <span class="stat-label">完成率</span>
      </div>
    </div>

    <!-- 记录列表 -->
    <div class="records-list">
      <div v-for="group in groupedRecords" :key="group.date" class="record-group">
        <div class="group-header">
          <span class="group-date">{{ group.date }}</span>
          <span class="group-count">{{ group.records.length }}条记录</span>
        </div>
        
        <div class="group-items">
          <div v-for="record in group.records" :key="record.id" class="record-item">
            <div class="record-icon" :class="record.type">
              <svg v-if="record.type === '学习'" viewBox="0 0 24 24" width="20" height="20" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M2 3h6a4 4 0 014 4v14a3 3 0 00-3-3H2z"/>
                <path d="M22 3h-6a4 4 0 00-4 4v14a3 3 0 013-3h7z"/>
              </svg>
              <svg v-else-if="record.type === '运动'" viewBox="0 0 24 24" width="20" height="20" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M22 12h-4l-3 9L9 3l-3 9H2"/>
              </svg>
              <svg v-else viewBox="0 0 24 24" width="20" height="20" fill="none" stroke="currentColor" stroke-width="2">
                <circle cx="12" cy="12" r="10"/>
                <polyline points="12 6 12 12 16 14"/>
              </svg>
            </div>
            <div class="record-content">
              <span class="record-name">{{ record.taskName }}</span>
              <span class="record-time">{{ record.time }}</span>
            </div>
            <div class="record-status" :class="record.status">
              {{ record.status === 'passed' ? '已通过' : record.status === 'pending' ? '审核中' : '待审核' }}
            </div>
            <div class="record-score">+{{ record.score }}</div>
          </div>
        </div>
      </div>
    </div>

    <!-- 分页 -->
    <div class="pagination">
      <button class="page-btn" disabled>上一页</button>
      <button class="page-btn active">1</button>
      <button class="page-btn">2</button>
      <button class="page-btn">3</button>
      <button class="page-btn">下一页</button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'

const startDate = ref('')
const endDate = ref('')
const typeFilter = ref('all')

const stats = ref({
  totalDays: 28,
  totalCount: 156,
  totalScore: 1250,
  avgRate: 85
})

const records = ref([
  { id: 1, taskName: '早读打卡', type: '学习', time: '07:30', date: '2024-03-20', status: 'passed', score: 20 },
  { id: 2, taskName: '背单词', type: '学习', time: '09:15', date: '2024-03-20', status: 'passed', score: 20 },
  { id: 3, taskName: '运动健身', type: '运动', time: '17:30', date: '2024-03-20', status: 'pending', score: 10 },
  { id: 4, taskName: '晚自习', type: '学习', time: '21:00', date: '2024-03-19', status: 'passed', score: 20 },
  { id: 5, taskName: '早睡打卡', type: '自律', time: '22:45', date: '2024-03-19', status: 'passed', score: 15 },
  { id: 6, taskName: '喝水打卡', type: '生活', time: '18:00', date: '2024-03-19', status: 'passed', score: 5 }
])

const groupedRecords = computed(() => {
  const groups: any[] = []
  const dateMap = new Map()
  
  records.value.forEach(record => {
    if (!dateMap.has(record.date)) {
      dateMap.set(record.date, [])
    }
    dateMap.get(record.date).push(record)
  })
  
  dateMap.forEach((records, date) => {
    groups.push({ date, records })
  })
  
  return groups
})
</script>

<style scoped>
.records-page {
  max-width: 900px;
  margin: 0 auto;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.page-header h1 {
  font-size: var(--font-size-2xl);
  font-weight: 600;
  color: var(--text-primary);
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

.btn-secondary {
  background: white;
  color: var(--text-secondary);
  border: 1px solid var(--border-color);
}

.btn-secondary:hover {
  background: var(--bg-color);
}

/* 筛选栏 */
.filter-section {
  display: flex;
  gap: 16px;
  margin-bottom: 24px;
  flex-wrap: wrap;
}

.date-filter {
  display: flex;
  align-items: center;
  gap: 12px;
}

.date-input, .select-input {
  padding: 10px 16px;
  border: 1px solid var(--border-color);
  border-radius: var(--radius-md);
  font-size: var(--font-size-sm);
  color: var(--text-primary);
  background: white;
  outline: none;
}

.date-input:focus, .select-input:focus {
  border-color: var(--primary-color);
}

.date-separator {
  color: var(--text-placeholder);
}

/* 统计行 */
.stats-row {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
  margin-bottom: 24px;
}

.stat-item {
  background: white;
  border-radius: var(--radius-md);
  padding: 20px;
  text-align: center;
  box-shadow: var(--shadow-sm);
}

.stat-value {
  display: block;
  font-size: var(--font-size-2xl);
  font-weight: 600;
}

.stat-value.green { color: #00C9A7; }
.stat-value.orange { color: #FFA500; }
.stat-value.purple { color: #9966FF; }
.stat-value.blue { color: #409EFF; }

.stat-label {
  font-size: var(--font-size-sm);
  color: var(--text-placeholder);
  margin-top: 4px;
}

/* 记录列表 */
.records-list {
  display: flex;
  flex-direction: column;
  gap: 24px;
  margin-bottom: 32px;
}

.group-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.group-date {
  font-size: var(--font-size-md);
  font-weight: 600;
  color: var(--text-primary);
}

.group-count {
  font-size: var(--font-size-sm);
  color: var(--text-placeholder);
}

.group-items {
  background: white;
  border-radius: var(--radius-md);
  box-shadow: var(--shadow-sm);
  overflow: hidden;
}

.record-item {
  display: flex;
  align-items: center;
  padding: 16px 20px;
  border-bottom: 1px solid var(--border-light);
  transition: background 0.2s;
}

.record-item:last-child {
  border-bottom: none;
}

.record-item:hover {
  background: var(--bg-color);
}

.record-icon {
  width: 40px;
  height: 40px;
  border-radius: var(--radius-md);
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 16px;
}

.record-icon.学习 { background: rgba(64, 158, 255, 0.1); color: #409EFF; }
.record-icon.生活 { background: rgba(0, 201, 167, 0.1); color: #00C9A7; }
.record-icon.自律 { background: rgba(153, 102, 255, 0.1); color: #9966FF; }
.record-icon.运动 { background: rgba(255, 165, 0, 0.1); color: #FFA500; }

.record-content {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.record-name {
  font-size: var(--font-size-base);
  font-weight: 500;
  color: var(--text-primary);
}

.record-time {
  font-size: var(--font-size-sm);
  color: var(--text-placeholder);
  margin-top: 2px;
}

.record-status {
  padding: 4px 12px;
  border-radius: var(--radius-full);
  font-size: var(--font-size-xs);
  font-weight: 500;
  margin-right: 16px;
}

.record-status.passed { background: rgba(0, 201, 167, 0.1); color: #00C9A7; }
.record-status.pending { background: rgba(255, 165, 0, 0.1); color: #FFA500; }

.record-score {
  font-size: var(--font-size-base);
  font-weight: 600;
  color: var(--primary-color);
}

/* 分页 */
.pagination {
  display: flex;
  justify-content: center;
  gap: 8px;
}

.page-btn {
  padding: 8px 16px;
  border: 1px solid var(--border-color);
  border-radius: var(--radius-md);
  background: white;
  color: var(--text-secondary);
  font-size: var(--font-size-sm);
  cursor: pointer;
  transition: all 0.2s;
}

.page-btn:hover:not(:disabled) {
  border-color: var(--primary-color);
  color: var(--primary-color);
}

.page-btn.active {
  background: var(--primary-color);
  border-color: var(--primary-color);
  color: white;
}

.page-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

@media (max-width: 768px) {
  .stats-row {
    grid-template-columns: repeat(2, 1fr);
  }
  
  .filter-section {
    flex-direction: column;
  }
}
</style>