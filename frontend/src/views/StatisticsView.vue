<template>
  <div class="statistics-page">
    <div class="page-header">
      <h1>数据统计</h1>
      <div class="header-actions">
        <el-select v-model="timeRange" class="header-el-select" @change="loadStats">
          <el-option label="本周" value="week" />
          <el-option label="本月" value="month" />
          <el-option label="本年" value="year" />
        </el-select>
        <button class="btn btn-secondary" @click="handleExport">
          <svg viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M21 15v4a2 2 0 01-2 2H5a2 2 0 01-2-2v-4"/>
            <polyline points="7 10 12 15 17 10"/><line x1="12" y1="15" x2="12" y2="3"/>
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
            <rect x="3" y="4" width="18" height="18" rx="2" ry="2"/>
            <line x1="16" y1="2" x2="16" y2="6"/><line x1="8" y1="2" x2="8" y2="6"/>
            <line x1="3" y1="10" x2="21" y2="10"/>
          </svg>
        </div>
        <div class="stat-content">
          <span class="stat-value">{{ userStore.userInfo.continuousDays || 0 }}</span>
          <span class="stat-label">连续打卡天数</span>
        </div>
      </div>

      <div class="stat-card">
        <div class="stat-icon green">
          <svg viewBox="0 0 24 24" width="24" height="24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M9 11l3 3L22 4"/><path d="M21 12v7a2 2 0 01-2 2H5a2 2 0 01-2-2V5a2 2 0 012-2h11"/>
          </svg>
        </div>
        <div class="stat-content">
          <span class="stat-value">{{ statsData.totalCount || 0 }}</span>
          <span class="stat-label">已完成任务</span>
        </div>
      </div>

      <div class="stat-card">
        <div class="stat-icon orange">
          <svg viewBox="0 0 24 24" width="24" height="24" fill="none" stroke="currentColor" stroke-width="2">
            <circle cx="12" cy="12" r="10"/><polyline points="12 6 12 12 16 14"/>
          </svg>
        </div>
        <div class="stat-content">
          <span class="stat-value">{{ statsData.totalScore || 0 }}</span>
          <span class="stat-label">本周期积分</span>
        </div>
      </div>

      <div class="stat-card">
        <div class="stat-icon purple">
          <svg viewBox="0 0 24 24" width="24" height="24" fill="none" stroke="currentColor" stroke-width="2">
            <polygon points="12 2 15.09 8.26 22 9.27 17 14.14 18.18 21.02 12 17.77 5.82 21.02 7 14.14 2 9.27 8.91 8.26 12 2"/>
          </svg>
        </div>
        <div class="stat-content">
          <span class="stat-value">{{ statsData.totalDays || 0 }}</span>
          <span class="stat-label">活跃天数</span>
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
          <div ref="trendChartRef" class="echart-container"></div>
        </div>
      </div>

      <!-- 任务分布 -->
      <div class="chart-card">
        <div class="chart-header">
          <h3>任务类型分布</h3>
        </div>
        <div class="chart-body">
          <div ref="pieChartRef" class="echart-container"></div>
        </div>
      </div>
    </div>

    <!-- 打卡热力图 -->
    <div class="chart-card heatmap-card">
      <div class="chart-header">
        <h3>年度打卡热力图</h3>
        <span class="heatmap-summary">累计打卡 {{ heatmapTotal }} 天</span>
      </div>
      <div class="chart-body">
        <div ref="heatmapChartRef" class="echart-container heatmap-container"></div>
      </div>
    </div>

    <!-- 自律分析 -->
    <div class="analysis-section">
      <div class="section-header">
        <h2>AI 自律分析报告</h2>
        <button class="btn btn-primary btn-sm" @click="generateReport" :disabled="generating">
          <svg viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="currentColor" stroke-width="2">
            <circle cx="12" cy="12" r="10"/><path d="M12 8v8"/><path d="M8 12h8"/>
          </svg>
          {{ generating ? '生成中...' : '生成报告' }}
        </button>
      </div>

      <div class="analysis-grid" v-if="!generating && analysisReady">
        <div class="analysis-card">
          <div class="analysis-icon green">
            <svg viewBox="0 0 24 24" width="24" height="24" fill="none" stroke="currentColor" stroke-width="2">
              <circle cx="12" cy="12" r="10"/><polyline points="12 6 12 12 16 14"/>
            </svg>
          </div>
          <h4>作息规律度</h4>
          <div class="progress-bar">
            <div class="progress-fill" :style="{ width: analysis.scheduleRate + '%' }"></div>
          </div>
          <span class="analysis-value">{{ analysis.scheduleRate }}% {{ analysis.scheduleLevel }}</span>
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
            <div class="progress-fill orange" :style="{ width: analysis.studyHoursPercent + '%' }"></div>
          </div>
          <span class="analysis-value">日均 {{ analysis.avgStudyHours }} 小时</span>
        </div>

        <div class="analysis-card">
          <div class="analysis-icon purple">
            <svg viewBox="0 0 24 24" width="24" height="24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M22 12h-4l-3 9L9 3l-3 9H2"/>
            </svg>
          </div>
          <h4>运动频率</h4>
          <div class="progress-bar">
            <div class="progress-fill purple" :style="{ width: analysis.exercisePercent + '%' }"></div>
          </div>
          <span class="analysis-value">{{ analysis.exerciseFreq }}</span>
        </div>

        <div class="analysis-card" :class="{ warning: analysis.hasWeakness }">
          <div class="analysis-icon" :class="analysis.hasWeakness ? 'red' : 'green'">
            <svg v-if="analysis.hasWeakness" viewBox="0 0 24 24" width="24" height="24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M10.29 3.86L1.82 18a2 2 0 001.71 3h16.94a2 2 0 001.71-3L13.71 3.86a2 2 0 00-3.42 0z"/>
              <line x1="12" y1="9" x2="12" y2="13"/><line x1="12" y1="17" x2="12.01" y2="17"/>
            </svg>
            <svg v-else viewBox="0 0 24 24" width="24" height="24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M22 11.08V12a10 10 0 11-5.93-9.14"/>
              <polyline points="22 4 12 14.01 9 11.01"/>
            </svg>
          </div>
          <h4>短板项目</h4>
          <p class="warning-text" v-if="analysis.weaknessText">{{ analysis.weaknessText }}</p>
          <p class="success-text" v-else>暂无明显短板，继续保持！</p>
          <span class="suggestion" v-if="analysis.suggestion">{{ analysis.suggestion }}</span>
        </div>
      </div>

      <div class="analysis-placeholder" v-else-if="!generating && !analysisReady">
        <p>点击「生成报告」获取 AI 自律分析</p>
      </div>

      <div class="analysis-loading" v-else>
        <p>AI 正在分析你的打卡数据，请稍候...</p>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted, watch, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { getPunchStats, getPunchRecords } from '@/api/task'
import * as echarts from 'echarts'
import * as XLSX from 'xlsx-js-style'

const userStore = useUserStore()
const timeRange = ref('week')
const loading = ref(true)
const generating = ref(false)
const analysisReady = ref(false)

// 统计数据
const statsData = ref<any>({})
const trendData = ref<any[]>([])
const distributionData = ref<any[]>([])

// ECharts 图表实例
const trendChartRef = ref<HTMLDivElement>()
const pieChartRef = ref<HTMLDivElement>()
const heatmapChartRef = ref<HTMLDivElement>()
let trendChart: echarts.ECharts | null = null
let pieChart: echarts.ECharts | null = null
let heatmapChart: echarts.ECharts | null = null

// 热力图数据：日期 -> 打卡次数
const heatmapData = ref<Map<string, number>>(new Map())
const heatmapTotal = computed(() => heatmapData.value.size)

// AI 分析结果
const analysis = ref({
  scheduleRate: 85,
  scheduleLevel: '良好',
  avgStudyHours: 4.5,
  studyHoursPercent: 72,
  exerciseFreq: '每周 3 次',
  exercisePercent: 60,
  hasWeakness: true,
  weaknessText: '',
  suggestion: ''
})

// 加载统计数据
async function loadStats() {
  loading.value = true
  try {
    const res = await getPunchStats(timeRange.value)
    if (res.code === 200 && res.data) {
      statsData.value = res.data
      trendData.value = res.data.trendData || []
      distributionData.value = res.data.typeDistribution || []
    }
  } catch (e) {
    console.error('加载统计失败', e)
  } finally {
    loading.value = false
  }
}

// ========== ECharts 图表 ==========
const CHART_COLORS = {
  completed: '#00C9A7',
  pending: '#E0E0E0',
  pie: ['#409EFF', '#00C9A7', '#FFB800', '#FF6B6B', '#9B59B6']
}

function initCharts() {
  if (trendChartRef.value && !trendChart) trendChart = echarts.init(trendChartRef.value)
  if (pieChartRef.value && !pieChart) pieChart = echarts.init(pieChartRef.value)
  if (heatmapChartRef.value && !heatmapChart) heatmapChart = echarts.init(heatmapChartRef.value)
}

function updateTrendChart() {
  if (!trendChart) return
  const labels = trendData.value.map((d: any) => d.day || (d.date || '').slice(5) || '')
  trendChart.setOption({
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    legend: { data: ['完成', '未完成'], bottom: 0, textStyle: { fontSize: 12 } },
    grid: { left: '3%', right: '4%', bottom: '14%', top: '8%', containLabel: true },
    xAxis: { type: 'category', data: labels, axisLabel: { fontSize: 11 } },
    yAxis: { type: 'value', minInterval: 1, axisLabel: { fontSize: 11 } },
    series: [
      { name: '完成', type: 'bar', data: trendData.value.map((d: any) => d.completed || 0),
        itemStyle: { color: CHART_COLORS.completed, borderRadius: [4, 4, 0, 0] }, barMaxWidth: 24 },
      { name: '未完成', type: 'bar', data: trendData.value.map((d: any) => d.pending || 0),
        itemStyle: { color: CHART_COLORS.pending, borderRadius: [4, 4, 0, 0] }, barMaxWidth: 24 }
    ]
  })
}

function updatePieChart() {
  if (!pieChart) return
  const data = distributionData.value.map((d: any, i: number) => ({
    name: d.name, value: d.count || 0,
    itemStyle: { color: d.color || CHART_COLORS.pie[i % CHART_COLORS.pie.length] }
  }))
  pieChart.setOption({
    tooltip: { trigger: 'item', formatter: '{b}: {c}次 ({d}%)' },
    legend: { orient: 'vertical', right: '3%', top: 'center', textStyle: { fontSize: 12 } },
    series: [{
      name: '任务类型', type: 'pie', radius: ['45%', '70%'], center: ['32%', '50%'],
      label: { show: false }, emphasis: { label: { show: true, fontSize: 14, fontWeight: 'bold' } },
      data
    }]
  })
}

async function loadHeatmapData() {
  try {
    const now = new Date()
    const res = await getPunchRecords({
      startDate: `${now.getFullYear()}-01-01`,
      endDate: now.toISOString().slice(0, 10),
      page: 1, pageSize: 10000
    })
    if (res.code === 200 && res.data) {
      const map = new Map<string, number>()
      ;(res.data.records || []).forEach((r: any) => {
        if (r.punchDate) map.set(r.punchDate, (map.get(r.punchDate) || 0) + 1)
      })
      heatmapData.value = map
    }
  } catch (e) {
    console.error('加载热力图数据失败', e)
  }
}

function updateHeatmapChart() {
  if (!heatmapChart) return
  const year = new Date().getFullYear()
  const values: [string, number][] = []
  const start = new Date(year, 0, 1)
  const end = new Date(year, 11, 31)
  for (let d = new Date(start); d <= end; d.setDate(d.getDate() + 1)) {
    const ds = d.toISOString().slice(0, 10)
    values.push([ds, heatmapData.value.get(ds) || 0])
  }
  heatmapChart.setOption({
    tooltip: { formatter: (p: any) => `${p.value[0]}<br/>打卡 ${p.value[1]} 次` },
    visualMap: {
      min: 0, max: 5, calculable: false, orient: 'horizontal',
      left: 'center', bottom: 0,
      inRange: { color: ['#EBEDF0', '#C6E4D8', '#7BC8A8', '#3FB37E', '#1E7E4F'] },
      textStyle: { fontSize: 11 }
    },
    calendar: {
      top: 30, left: 30, right: 30, cellSize: ['auto', 13], range: year,
      itemStyle: { borderWidth: 2, borderColor: '#fff' },
      yearLabel: { show: true, fontSize: 14, fontWeight: 'bold' },
      dayLabel: { fontSize: 10 }, monthLabel: { fontSize: 11 }
    },
    series: [{ type: 'heatmap', coordinateSystem: 'calendar', data: values }]
  })
}

function handleResize() {
  trendChart?.resize(); pieChart?.resize(); heatmapChart?.resize()
}

watch([trendData, distributionData], () => {
  nextTick(() => { updateTrendChart(); updatePieChart() })
})

watch(heatmapData, () => {
  nextTick(() => updateHeatmapChart())
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  trendChart?.dispose(); pieChart?.dispose(); heatmapChart?.dispose()
})

// 生成 AI 报告（调用后端 AI 接口）
async function generateReport() {
  generating.value = true
  analysisReady.value = false

  // 基于真实统计数据做智能分析（后续可对接真实 AI 接口）
  setTimeout(() => {
    const d = statsData.value
    const totalDays = d.totalDays || 0
    const totalCount = d.totalCount || 0
    const avgRate = d.avgRate || 0
    const periodDays = trendData.value.length || 1
    const periodWeeks = Math.max(periodDays / 7, 1)

    // 1. 作息规律度 = 活跃天数占比(60%) + 完成率(40%)
    const activeRatio = Math.min(100, (totalDays / periodDays) * 100)
    analysis.value.scheduleRate = Math.round(activeRatio * 0.6 + avgRate * 0.4)
    analysis.value.scheduleLevel = analysis.value.scheduleRate >= 85 ? '优秀'
      : analysis.value.scheduleRate >= 65 ? '良好'
      : analysis.value.scheduleRate >= 40 ? '一般' : '需改进'

    // 2. 学习时长 = 学习类打卡数 / 活跃天数 × 单次平均1小时
    const studyDist = distributionData.value.find((item: any) => item.name === '学习')
    const studyCount = studyDist ? Math.round(totalCount * (studyDist.value / 100)) : 0
    const avgStudyPerDay = totalDays > 0 ? studyCount / totalDays : 0
    analysis.value.avgStudyHours = Number((avgStudyPerDay * 1.0).toFixed(1)) // 假设每次学习约1小时
    analysis.value.studyHoursPercent = Math.min(100, Math.round((analysis.value.avgStudyHours / 4) * 100))

    // 3. 运动频率 = 运动类打卡数 / 周期周数
    const sportDist = distributionData.value.find((item: any) => item.name === '运动')
    const sportCount = sportDist ? Math.round(totalCount * (sportDist.value / 100)) : 0
    const sportPerWeek = sportCount / periodWeeks
    analysis.value.exercisePercent = Math.min(100, Math.round((sportPerWeek / 5) * 100))
    if (sportPerWeek >= 4) analysis.value.exerciseFreq = '每周 4+ 次，很棒！'
    else if (sportPerWeek >= 3) analysis.value.exerciseFreq = '每周 3 次，保持得不错'
    else if (sportPerWeek >= 1) analysis.value.exerciseFreq = `每周约 ${sportPerWeek.toFixed(1)} 次，建议增加`
    else analysis.value.exerciseFreq = '暂无运动记录，建议开始运动打卡'

    // 4. 短板检测：找出占比最低且非零的类型，或完成率偏低时给出整体建议
    const nonEmptyTypes = distributionData.value.filter((item: any) => item.count > 0)
    if (avgRate < 50) {
      analysis.value.hasWeakness = true
      analysis.value.weaknessText = `本周期完成率仅 ${avgRate}%，打卡坚持度不足`
      analysis.value.suggestion = '建议：每天固定时间段打卡，先从每天完成1个任务开始培养习惯'
    } else if (nonEmptyTypes.length < 2 && totalCount > 0) {
      analysis.value.hasWeakness = true
      const onlyType = nonEmptyTypes[0]?.name || '某类'
      analysis.value.weaknessText = `打卡类型单一，仅覆盖「${onlyType}」`
      analysis.value.suggestion = `建议：均衡发展，尝试增加生活、自律或运动类任务，全面提升自律能力`
    } else {
      const minType = [...distributionData.value].sort((a: any, b: any) => a.value - b.value)[0]
      if (minType && minType.value < 15 && totalCount >= 3) {
        analysis.value.hasWeakness = true
        analysis.value.weaknessText = `「${minType.name}」类打卡占比较低（${minType.value}%）`
        analysis.value.suggestion = `建议：增加${minType.name}类任务的打卡频率，均衡发展`
      } else {
        analysis.value.hasWeakness = false
        analysis.value.weaknessText = ''
        analysis.value.suggestion = ''
      }
    }

    generating.value = false
    analysisReady.value = true
    ElMessage.success('报告生成完成！')
  }, 1200)
}

function handleExport() {
  try {
    const rangeLabel = timeRange.value === 'week' ? '本周' : timeRange.value === 'month' ? '本月' : '本年'
    const aoa: any[][] = []
    // 1. 概览
    aoa.push(['=== 自律统计报告 ==='])
    aoa.push(['统计周期', rangeLabel])
    aoa.push(['导出时间', new Date().toLocaleString('zh-CN')])
    aoa.push([])
    // 2. 核心数据
    aoa.push(['--- 核心数据 ---'])
    aoa.push(['指标', '数值'])
    aoa.push(['连续打卡天数', userStore.userInfo.continuousDays || 0])
    aoa.push(['已完成任务', statsData.value.totalCount || 0])
    aoa.push(['本周期积分', statsData.value.totalScore || 0])
    aoa.push(['活跃天数', statsData.value.totalDays || 0])
    aoa.push(['平均完成率', (statsData.value.avgRate || 0).toFixed(1) + '%'])
    aoa.push([])
    // 3. 打卡趋势
    aoa.push(['--- 打卡趋势 ---'])
    aoa.push(['日期', '星期', '完成数', '未完成数'])
    trendData.value.forEach((item: any) => {
      aoa.push([item.date || '', item.day || '', item.completed || 0, item.pending || 0])
    })
    aoa.push([])
    // 4. 任务类型分布
    aoa.push(['--- 任务类型分布 ---'])
    aoa.push(['类型', '数量', '占比'])
    distributionData.value.forEach((item: any) => {
      aoa.push([item.name || '', item.count || 0, (item.value || 0).toFixed(1) + '%'])
    })
    // 创建工作簿和工作表
    const ws = XLSX.utils.aoa_to_sheet(aoa)
    // 找出分区标题行（以 === 或 --- 开头），需要合并单元格
    const mergeRows: number[] = []
    aoa.forEach((row, idx) => {
      const firstCell = row[0]
      if (typeof firstCell === 'string' && (firstCell.startsWith('===') || firstCell.startsWith('---'))) {
        mergeRows.push(idx)
      }
    })
    // 设置合并单元格（A-D列合并）
    ws['!merges'] = mergeRows.map(r => ({
      s: { r, c: 0 },
      e: { r, c: 3 }
    }))
    // 给所有单元格添加边框和居中样式
    const range = XLSX.utils.decode_range(ws['!ref'] || 'A1')
    const borderStyle = {
      top: { style: 'thin', color: { rgb: '000000' } },
      bottom: { style: 'thin', color: { rgb: '000000' } },
      left: { style: 'thin', color: { rgb: '000000' } },
      right: { style: 'thin', color: { rgb: '000000' } }
    }
    for (let R = range.s.r; R <= range.e.r; R++) {
      for (let C = range.s.c; C <= range.e.c; C++) {
        const cellRef = XLSX.utils.encode_cell({ r: R, c: C })
        if (!ws[cellRef]) ws[cellRef] = { t: 's', v: '' }
        ws[cellRef].s = {
          alignment: { horizontal: 'center', vertical: 'center' },
          border: borderStyle
        }
      }
    }
    // 分区标题行加粗
    mergeRows.forEach(r => {
      const cellRef = XLSX.utils.encode_cell({ r, c: 0 })
      if (ws[cellRef]) {
        ws[cellRef].s = {
          ...ws[cellRef].s,
          font: { bold: true, sz: 12 }
        }
      }
    })
    // 设置列宽
    ws['!cols'] = [
      { wch: 18 }, // 第一列（指标/日期/类型）
      { wch: 16 }, // 第二列（数值/星期/数量）
      { wch: 12 }, // 第三列（完成数/占比）
      { wch: 12 }  // 第四列（未完成数）
    ]
    const wb = XLSX.utils.book_new()
    XLSX.utils.book_append_sheet(wb, ws, '统计报告')
    // 导出文件
    const dateStr = new Date().toISOString().slice(0, 10)
    XLSX.writeFile(wb, `自律统计报告_${rangeLabel}_${dateStr}.xlsx`)
    ElMessage.success('统计报告已导出')
  } catch (e) {
    console.error('导出失败', e)
    ElMessage.error('导出失败，请稍后重试')
  }
}

onMounted(async () => {
  await Promise.all([loadStats(), loadHeatmapData()])
  await nextTick()
  initCharts()
  updateTrendChart()
  updatePieChart()
  updateHeatmapChart()
  window.addEventListener('resize', handleResize)
})
</script>

<style scoped>
.statistics-page { max-width: 1000px; margin: 0 auto; }

.page-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 24px; }
.page-header h1 { font-size: var(--font-size-2xl); font-weight: 600; color: var(--text-primary); }
.header-actions { display: flex; gap: 12px; align-items: center; }
/* Element Plus 下拉框跟头部统一 */
.header-el-select {
  width: 110px;
}
.header-el-select :deep(.el-select__wrapper) {
  min-height: 40px;
  border-radius: var(--radius-md);
  box-shadow: 0 0 0 1px var(--border-color) inset;
  transition: all 0.2s;
}
.header-el-select :deep(.el-select__wrapper:hover) {
  box-shadow: 0 0 0 1px rgba(0, 201, 167, 0.5) inset;
}
.header-el-select :deep(.el-select__wrapper.is-focused) {
  box-shadow: 0 0 0 1px var(--primary-color) inset, 0 0 0 3px rgba(0, 201, 167, 0.1);
}
.header-el-select :deep(.el-select__placeholder),
.header-el-select :deep(.el-select__selected-item) {
  font-size: var(--font-size-sm);
  font-weight: 500;
  color: var(--text-primary);
}

.btn {
  display: inline-flex; align-items: center; gap: 8px;
  padding: 10px 20px; border-radius: var(--radius-full);
  font-size: var(--font-size-base); font-weight: 500; cursor: pointer; transition: all 0.2s; border: none;
}
.btn-primary { background: var(--primary-gradient); color: white; }
.btn-primary:hover:not(:disabled) { transform: translateY(-1px); }
.btn-primary:disabled { opacity: 0.6; cursor: not-allowed; }
.btn-secondary { background: white; color: var(--text-secondary); border: 1px solid var(--border-color); }
.btn-sm { padding: 8px 16px; font-size: var(--font-size-sm); }

/* 核心统计 */
.core-stats { display: grid; grid-template-columns: repeat(4, 1fr); gap: 16px; margin-bottom: 24px; }
.stat-card {
  background: white; border-radius: var(--radius-md); padding: 20px;
  display: flex; align-items: center; gap: 16px;
  box-shadow: var(--shadow-sm); transition: all 0.2s;
}
.stat-card:hover { transform: translateY(-2px); box-shadow: var(--shadow-md); }
.stat-card.highlight { background: linear-gradient(135deg, #00C9A7 0%, #00E6BF 100%); flex-direction: column; justify-content: center; text-align: center; gap: 10px; }
.stat-card.highlight .stat-icon, .stat-card.highlight .stat-value, .stat-card.highlight .stat-label { color: white; }
.stat-card.highlight .stat-content { align-items: center; }

.stat-icon { width: 48px; height: 48px; border-radius: var(--radius-md); display: flex; align-items: center; justify-content: center; flex-shrink: 0; }
.stat-icon.green { background: rgba(0, 201, 167, 0.1); color: #00C9A7; }
.stat-icon.orange { background: rgba(255, 165, 0, 0.1); color: #FFA500; }
.stat-icon.purple { background: rgba(153, 102, 255, 0.1); color: #9966FF; }
.stat-content { display: flex; flex-direction: column; }
.stat-value { font-size: var(--font-size-xl); font-weight: 600; color: var(--text-primary); }
.stat-label { font-size: var(--font-size-sm); color: var(--text-placeholder); }

/* 图表 */
.charts-grid { display: grid; grid-template-columns: 1fr 1fr; gap: 20px; margin-bottom: 24px; }
.chart-card { background: white; border-radius: var(--radius-md); padding: 24px; box-shadow: var(--shadow-sm); }
.chart-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px; }
.chart-header h3 { font-size: var(--font-size-md); font-weight: 600; color: var(--text-primary); }
.chart-legend { display: flex; gap: 16px; }
.legend-item { display: flex; align-items: center; gap: 6px; font-size: var(--font-size-sm); color: var(--text-secondary); }
.dot { width: 8px; height: 8px; border-radius: 50%; display: inline-block; }
.dot.green { background: #00C9A7; } .dot.gray { background: #e0e0e0; }

/* 柱状图 */
.bar-chart { display: flex; justify-content: space-between; align-items: flex-end; height: 160px; padding-top: 20px; }
.bar-group { display: flex; flex-direction: column; align-items: center; gap: 8px; flex: 1; }
.bars { display: flex; gap: 4px; align-items: flex-end; }
.bar { width: 18px; border-radius: 4px 4px 0 0; transition: height 0.3s; min-height: 4px; }
.bar.completed { background: #00C9A7; }
.bar.pending { background: #e0e0e0; }
.bar-label { font-size: var(--font-size-xs); color: var(--text-placeholder); }

/* 环形图 */
.chart-donut-body { display: flex; align-items: center; gap: 24px; }
.donut-chart {
  width: 120px; height: 120px; border-radius: 50%;
  position: relative; flex-shrink: 0;
}
.donut-center {
  position: absolute; top: 50%; left: 50%; transform: translate(-50%, -50%);
  width: 76px; height: 76px; background: white; border-radius: 50%;
  display: flex; flex-direction: column; align-items: center; justify-content: center;
}
.donut-value { font-size: var(--font-size-xl); font-weight: 600; color: var(--text-primary); }
.donut-label { font-size: var(--font-size-xs); color: var(--text-placeholder); }
.donut-legend { display: flex; flex-direction: column; gap: 8px; flex: 1; }
.legend-row { display: flex; align-items: center; gap: 8px; }
.legend-dot { width: 10px; height: 10px; border-radius: 50%; flex-shrink: 0; }
.legend-name { flex: 1; font-size: var(--font-size-sm); color: var(--text-secondary); }
.legend-value { font-size: var(--font-size-sm); font-weight: 500; color: var(--text-primary); }
.chart-empty { text-align: center; color: var(--text-placeholder); padding: 40px 0; font-size: 14px; }

/* ECharts 容器 */
.echart-container { width: 100%; height: 220px; }
.heatmap-card { margin-bottom: 24px; }
.heatmap-container { height: 210px; }
.heatmap-summary { font-size: var(--font-size-sm); color: var(--text-secondary); }

/* 分析 */
.analysis-section { background: white; border-radius: var(--radius-md); padding: 24px; box-shadow: var(--shadow-sm); }
.section-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px; }
.section-header h2 { font-size: var(--font-size-lg); font-weight: 600; color: var(--text-primary); }

.analysis-grid { display: grid; grid-template-columns: repeat(4, 1fr); gap: 16px; }
.analysis-card {
  background: var(--bg-color); border-radius: var(--radius-md);
  padding: 20px; text-align: center;
}
.analysis-card.warning { background: #FFF5F5; }
.analysis-icon {
  width: 48px; height: 48px; border-radius: 50%;
  display: flex; align-items: center; justify-content: center;
  margin: 0 auto 12px;
}
.analysis-icon.green { background: rgba(0, 201, 167, 0.1); color: #00C9A7; }
.analysis-icon.orange { background: rgba(255, 165, 0, 0.1); color: #FFA500; }
.analysis-icon.purple { background: rgba(153, 102, 255, 0.1); color: #9966FF; }
.analysis-icon.red { background: rgba(255, 107, 107, 0.1); color: #FF6B6B; }
.analysis-card h4 { font-size: var(--font-size-base); font-weight: 600; color: var(--text-primary); margin-bottom: 12px; }
.progress-bar { height: 6px; background: var(--border-color); border-radius: 3px; overflow: hidden; margin-bottom: 8px; }
.progress-fill { height: 100%; background: #00C9A7; border-radius: 3px; transition: width 0.3s; }
.progress-fill.orange { background: #FFA500; }
.progress-fill.purple { background: #9966FF; }
.analysis-value { font-size: var(--font-size-sm); color: var(--text-secondary); }
.warning-text { font-size: var(--font-size-sm); color: #FF6B6B; margin-bottom: 8px; }
.success-text { font-size: var(--font-size-sm); color: #00C9A7; margin-bottom: 8px; font-weight: 500; }
.suggestion { font-size: var(--font-size-xs); color: var(--text-placeholder); }

.analysis-placeholder, .analysis-loading {
  text-align: center; padding: 48px; color: var(--text-placeholder); font-size: 14px;
}

@media (max-width: 768px) {
  .core-stats, .charts-grid, .analysis-grid { grid-template-columns: 1fr; }
  .page-header { flex-direction: column; align-items: flex-start; gap: 12px; }
  .chart-donut-body { flex-direction: column; }
}
</style>
