<template>
  <div class="statistics-page">
    <div class="page-header">
      <h1>数据统计</h1>
      <div class="header-actions">
        <select v-model="timeRange" class="select-input">
          <option value="week">本周</option>
          <option value="month">本月</option>
          <option value="year">本年</option>
        </select>
        <button class="btn btn-secondary">
          <svg viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M21 15v4a2 2 0 01-2 2H5a2 2 0 01-2-2v-4"/>
            <polyline points="7 10 12 15 17 10"/>
            <line x1="12" y1="15" x2="12" y2="3"/>
          </svg>
          导出报告
        </button>
      </div>
    </div>

    <!-- 核心数据 -->
    <div class="core-stats">
      <div class="stat-card highlight">
        <div class="stat-icon">
          <svg viewBox="0 0 24 24" width="32" height="32" fill="none" stroke="currentColor" stroke-width="1.5">
            <path d="M22 12h-4l-3 9L9 3l-3 9H2"/>
          </svg>
        </div>
        <div class="stat-content">
          <span class="stat-value">{{ coreStats.continuous }}</span>
          <span class="stat-label">连续打卡天数</span>
        </div>
      </div>

      <div class="stat-card">
        <div class="stat-icon green">
          <svg viewBox="0 0 24 24" width="24" height="24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M9 11l3 3L22 4"/>
            <path d="M21 12v7a2 2 0 01-2 2H5a2 2 0 01-2-2V5a2 2 0 012-2h11"/>
          </svg>
        </div>
        <div class="stat-content">
          <span class="stat-value">{{ coreStats.completed }}</span>
          <span class="stat-label">已完成任务</span>
        </div>
      </div>

      <div class="stat-card">
        <div class="stat-icon orange">
          <svg viewBox="0 0 24 24" width="24" height="24" fill="none" stroke="currentColor" stroke-width="2">
            <circle cx="12" cy="12" r="10"/>
            <polyline points="12 6 12 12 16 14"/>
          </svg>
        </div>
        <div class="stat-content">
          <span class="stat-value">{{ coreStats.totalHours }}</span>
          <span class="stat-label">累计学习时长</span>
        </div>
      </div>

      <div class="stat-card">
        <div class="stat-icon purple">
          <svg viewBox="0 0 24 24" width="24" height="24" fill="none" stroke="currentColor" stroke-width="2">
            <polygon points="12 2 15.09 8.26 22 9.27 17 14.14 18.18 21.02 12 17.77 5.82 21.02 7 14.14 2 9.27 8.91 8.26 12 2"/>
          </svg>
        </div>
        <div class="stat-content">
          <span class="stat-value">{{ coreStats.score }}</span>
          <span class="stat-label">自律积分</span>
        </div>
      </div>
    </div>

    <!-- 图表区域 -->
    <div class="charts-grid">
      <!-- 打卡趋势 -->
      <div class="chart-card">
        <div class="chart-header">
          <h3>打卡趋势</h3>
          <div class="chart-legend">
            <span class="legend-item"><i class="dot green"></i>完成</span>
            <span class="legend-item"><i class="dot gray"></i>未完成</span>
          </div>
        </div>
        <div class="chart-body">
          <div class="bar-chart">
            <div v-for="(item, index) in trendData" :key="index" class="bar-group">
              <div class="bars">
                <div class="bar completed" :style="{ height: item.completed * 3 + 'px' }"></div>
                <div class="bar pending" :style="{ height: item.pending * 3 + 'px' }"></div>
              </div>
              <span class="bar-label">{{ item.day }}</span>
            </div>
          </div>
        </div>
      </div>

      <!-- 任务分布 -->
      <div class="chart-card">
        <div class="chart-header">
          <h3>任务类型分布</h3>
        </div>
        <div class="chart-body">
          <div class="donut-chart">
            <div class="donut-center">
              <span class="donut-value">{{ totalTasks }}</span>
              <span class="donut-label">总任务</span>
            </div>
          </div>
          <div class="donut-legend">
            <div v-for="item in distributionData" :key="item.name" class="legend-row">
              <span class="legend-dot" :style="{ background: item.color }"></span>
              <span class="legend-name">{{ item.name }}</span>
              <span class="legend-value">{{ item.value }}%</span>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 自律分析 -->
    <div class="analysis-section">
      <div class="section-header">
        <h2>AI 自律分析报告</h2>
        <button class="btn btn-primary btn-sm">
          <svg viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="currentColor" stroke-width="2">
            <circle cx="12" cy="12" r="10"/>
            <path d="M12 8v8"/>
            <path d="M8 12h8"/>
          </svg>
          生成报告
        </button>
      </div>

      <div class="analysis-grid">
        <div class="analysis-card">
          <div class="analysis-icon green">
            <svg viewBox="0 0 24 24" width="24" height="24" fill="none" stroke="currentColor" stroke-width="2">
              <circle cx="12" cy="12" r="10"/>
              <polyline points="12 6 12 12 16 14"/>
            </svg>
          </div>
          <h4>作息规律度</h4>
          <div class="progress-bar">
            <div class="progress-fill" style="width: 85%"></div>
          </div>
          <span class="analysis-value">85% 良好</span>
        </div>

        <div class="analysis-card">
          <div class="analysis-icon orange">
            <svg viewBox="0 0 24 24" width="24" height="24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M2 3h6a4 4 0 014 4v14a3 3 0 00-3-3H2z"/>
              <path d="M22 3h-6a4 4 0 00-4 4v14a3 3 0 013-3h7z"/>
            </svg>
          </div>
          <h4>学习时长</h4>
          <div class="progress-bar">
            <div class="progress-fill orange" style="width: 72%"></div>
          </div>
          <span class="analysis-value">日均 4.5 小时</span>
        </div>

        <div class="analysis-card">
          <div class="analysis-icon purple">
            <svg viewBox="0 0 24 24" width="24" height="24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M22 12h-4l-3 9L9 3l-3 9H2"/>
            </svg>
          </div>
          <h4>运动频率</h4>
          <div class="progress-bar">
            <div class="progress-fill purple" style="width: 60%"></div>
          </div>
          <span class="analysis-value">每周 3 次</span>
        </div>

        <div class="analysis-card warning">
          <div class="analysis-icon red">
            <svg viewBox="0 0 24 24" width="24" height="24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M10.29 3.86L1.82 18a2 2 0 001.71 3h16.94a2 2 0 001.71-3L13.71 3.86a2 2 0 00-3.42 0z"/>
              <line x1="12" y1="9" x2="12" y2="13"/>
              <line x1="12" y1="17" x2="12.01" y2="17"/>
            </svg>
          </div>
          <h4>短板项目</h4>
          <p class="warning-text">熬夜次数较多（本月5次）</p>
          <span class="suggestion">建议：23:00前上交手机</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'

const timeRange = ref('week')

const coreStats = ref({
  continuous: 7,
  completed: 156,
  totalHours: 45,
  score: 1250
})

const totalTasks = 24

const trendData = ref([
  { day: '周一', completed: 5, pending: 1 },
  { day: '周二', completed: 4, pending: 2 },
  { day: '周三', completed: 6, pending: 0 },
  { day: '周四', completed: 3, pending: 3 },
  { day: '周五', completed: 5, pending: 1 },
  { day: '周六', completed: 4, pending: 2 },
  { day: '周日', completed: 2, pending: 4 }
])

const distributionData = ref([
  { name: '学习', value: 45, color: '#409EFF' },
  { name: '生活', value: 25, color: '#00C9A7' },
  { name: '自律', value: 20, color: '#9966FF' },
  { name: '运动', value: 10, color: '#FFA500' }
])
</script>

<style scoped>
.statistics-page {
  max-width: 1000px;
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

.header-actions {
  display: flex;
  gap: 12px;
}

.select-input {
  padding: 10px 16px;
  border: 1px solid var(--border-color);
  border-radius: var(--radius-md);
  font-size: var(--font-size-sm);
  background: white;
  outline: none;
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
}

.btn-secondary {
  background: white;
  color: var(--text-secondary);
  border: 1px solid var(--border-color);
}

.btn-sm {
  padding: 8px 16px;
  font-size: var(--font-size-sm);
}

/* 核心数据 */
.core-stats {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
  margin-bottom: 24px;
}

.stat-card {
  background: white;
  border-radius: var(--radius-md);
  padding: 20px;
  display: flex;
  align-items: center;
  gap: 16px;
  box-shadow: var(--shadow-sm);
  transition: all 0.2s;
}

.stat-card:hover {
  transform: translateY(-2px);
  box-shadow: var(--shadow-md);
}

.stat-card.highlight {
  background: linear-gradient(135deg, #00C9A7 0%, #00E6BF 100%);
}

.stat-card.highlight .stat-icon,
.stat-card.highlight .stat-value,
.stat-card.highlight .stat-label {
  color: white;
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

.stat-content {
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

/* 图表区域 */
.charts-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 20px;
  margin-bottom: 24px;
}

.chart-card {
  background: white;
  border-radius: var(--radius-md);
  padding: 24px;
  box-shadow: var(--shadow-sm);
}

.chart-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.chart-header h3 {
  font-size: var(--font-size-md);
  font-weight: 600;
  color: var(--text-primary);
}

.chart-legend {
  display: flex;
  gap: 16px;
}

.legend-item {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: var(--font-size-sm);
  color: var(--text-secondary);
}

.dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
}

.dot.green { background: #00C9A7; }
.dot.gray { background: #ddd; }

/* 柱状图 */
.bar-chart {
  display: flex;
  justify-content: space-between;
  align-items: flex-end;
  height: 150px;
  padding-top: 20px;
}

.bar-group {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
}

.bars {
  display: flex;
  gap: 4px;
  align-items: flex-end;
}

.bar {
  width: 16px;
  border-radius: 4px 4px 0 0;
  transition: height 0.3s;
}

.bar.completed { background: #00C9A7; }
.bar.pending { background: #e0e0e0; }

.bar-label {
  font-size: var(--font-size-xs);
  color: var(--text-placeholder);
}

/* 环形图 */
.donut-chart {
  width: 120px;
  height: 120px;
  border-radius: 50%;
  background: conic-gradient(
    #409EFF 0% 45%,
    #00C9A7 45% 70%,
    #9966FF 70% 90%,
    #FFA500 90% 100%
  );
  margin: 0 auto 20px;
  position: relative;
}

.donut-center {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  width: 80px;
  height: 80px;
  background: white;
  border-radius: 50%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
}

.donut-value {
  font-size: var(--font-size-xl);
  font-weight: 600;
  color: var(--text-primary);
}

.donut-label {
  font-size: var(--font-size-xs);
  color: var(--text-placeholder);
}

.donut-legend {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.legend-row {
  display: flex;
  align-items: center;
  gap: 8px;
}

.legend-dot {
  width: 10px;
  height: 10px;
  border-radius: 50%;
}

.legend-name {
  flex: 1;
  font-size: var(--font-size-sm);
  color: var(--text-secondary);
}

.legend-value {
  font-size: var(--font-size-sm);
  font-weight: 500;
  color: var(--text-primary);
}

/* 分析区域 */
.analysis-section {
  background: white;
  border-radius: var(--radius-md);
  padding: 24px;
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

.analysis-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
}

.analysis-card {
  background: var(--bg-color);
  border-radius: var(--radius-md);
  padding: 20px;
  text-align: center;
}

.analysis-card.warning {
  background: #FFF5F5;
}

.analysis-icon {
  width: 48px;
  height: 48px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 12px;
}

.analysis-icon.green { background: rgba(0, 201, 167, 0.1); color: #00C9A7; }
.analysis-icon.orange { background: rgba(255, 165, 0, 0.1); color: #FFA500; }
.analysis-icon.purple { background: rgba(153, 102, 255, 0.1); color: #9966FF; }
.analysis-icon.red { background: rgba(255, 107, 107, 0.1); color: #FF6B6B; }

.analysis-card h4 {
  font-size: var(--font-size-base);
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: 12px;
}

.progress-bar {
  height: 6px;
  background: var(--border-color);
  border-radius: 3px;
  overflow: hidden;
  margin-bottom: 8px;
}

.progress-fill {
  height: 100%;
  background: #00C9A7;
  border-radius: 3px;
  transition: width 0.3s;
}

.progress-fill.orange { background: #FFA500; }
.progress-fill.purple { background: #9966FF; }

.analysis-value {
  font-size: var(--font-size-sm);
  color: var(--text-secondary);
}

.warning-text {
  font-size: var(--font-size-sm);
  color: #FF6B6B;
  margin-bottom: 8px;
}

.suggestion {
  font-size: var(--font-size-xs);
  color: var(--text-placeholder);
}

@media (max-width: 768px) {
  .core-stats,
  .charts-grid,
  .analysis-grid {
    grid-template-columns: 1fr;
  }
}
</style>