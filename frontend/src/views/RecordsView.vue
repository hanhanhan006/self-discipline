<template>
  <div class="records-page">
    <div class="page-header">
      <h1>打卡记录</h1>
      <button class="btn btn-secondary" @click="handleExport">
        <svg viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="currentColor" stroke-width="2">
          <path d="M21 15v4a2 2 0 01-2 2H5a2 2 0 01-2-2v-4"/>
          <polyline points="7 10 12 15 17 10"/><line x1="12" y1="15" x2="12" y2="3"/>
        </svg>
        导出记录
      </button>
    </div>

    <!-- 筛选栏 -->
    <div class="filter-section">
      <div class="date-filter">
        <el-date-picker
          v-model="startDate"
          type="date"
          placeholder="开始日期"
          value-format="YYYY-MM-DD"
          class="filter-date-picker"
          popper-class="records-date-popper"
          @change="handleDateChange"
        />
        <span class="date-separator">至</span>
        <el-date-picker
          v-model="endDate"
          type="date"
          placeholder="结束日期"
          value-format="YYYY-MM-DD"
          class="filter-date-picker"
          popper-class="records-date-popper"
          @change="handleDateChange"
        />
        <button class="filter-btn-sm" :class="{ active: activeRange === 'week' }" @click="setQuickRange('week')">近一周</button>
        <button class="filter-btn-sm" :class="{ active: activeRange === 'month' }" @click="setQuickRange('month')">近一月</button>
      </div>
      <div class="type-filter">
        <el-select v-model="typeFilter" class="filter-type-select" placeholder="全部类型" @change="loadRecords">
          <el-option label="全部类型" value="all" />
          <el-option label="学习" value="学习" />
          <el-option label="生活" value="生活" />
          <el-option label="自律" value="自律" />
          <el-option label="运动" value="运动" />
        </el-select>
      </div>
    </div>

    <!-- 统计卡片 -->
    <div class="stats-row" v-if="!loading">
      <div class="stat-item">
        <span class="stat-value green">{{ filteredStats.totalDays }}</span>
        <span class="stat-label">打卡天数</span>
      </div>
      <div class="stat-item">
        <span class="stat-value orange">{{ filteredStats.totalCount }}</span>
        <span class="stat-label">打卡次数</span>
      </div>
      <div class="stat-item">
        <span class="stat-value purple">{{ filteredStats.totalScore }}</span>
        <span class="stat-label">获得积分</span>
      </div>
      <div class="stat-item">
        <span class="stat-value blue">{{ filteredStats.avgRate }}%</span>
        <span class="stat-label">完成率</span>
      </div>
    </div>

    <!-- 记录列表 -->
    <div class="records-list" v-if="!loading && groupedRecords.length > 0">
      <div v-for="group in groupedRecords" :key="group.date" class="record-group">
        <div class="group-header">
          <span class="group-date">{{ group.date }}</span>
          <span class="group-count">{{ group.records.length }}条记录</span>
        </div>

        <div class="group-items">
          <div v-for="record in group.records" :key="record.id" class="record-item" :class="'type-' + (record.typeName || '学习')">
            <div class="record-icon" :class="record.typeName || '学习'">
              <svg v-if="(record.typeName || '') === '学习'" viewBox="0 0 24 24" width="20" height="20" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M2 3h6a4 4 0 014 4v14a3 3 0 00-3-3H2z"/>
                <path d="M22 3h-6a4 4 0 00-4 4v14a3 3 0 013-3h7z"/>
              </svg>
              <svg v-else-if="(record.typeName || '') === '运动'" viewBox="0 0 24 24" width="20" height="20" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M22 12h-4l-3 9L9 3l-3 9H2"/>
              </svg>
              <svg v-else-if="(record.typeName || '') === '生活'" viewBox="0 0 24 24" width="20" height="20" fill="none" stroke="currentColor" stroke-width="2">
                <circle cx="12" cy="12" r="10"/><polyline points="12 6 12 12 16 14"/>
              </svg>
              <svg v-else viewBox="0 0 24 24" width="20" height="20" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10z"/>
              </svg>
            </div>
            <div class="record-content">
              <div class="record-name-row">
                <span class="record-name">{{ record.taskName || '打卡' }}</span>
                <span class="record-type-tag" :class="record.typeName || '学习'">{{ record.typeName || '学习' }}</span>
              </div>
              <span class="record-time">{{ formatPunchTime(record.punchTime) }}</span>
            </div>
            <div class="record-status" :class="record.status === 1 ? 'passed' : 'pending'">
              {{ record.status === 1 ? '已通过' : record.status === 2 ? '已拒绝' : '审核中' }}
            </div>
            <div class="record-score">+{{ record.scoreEarned || 0 }}</div>
          </div>
        </div>
      </div>
    </div>

    <!-- 空状态 -->
    <div class="empty-state" v-else-if="!loading && groupedRecords.length === 0">
      <p>暂无打卡记录，去首页完成任务开始打卡吧！</p>
    </div>

    <!-- 加载中 -->
    <div class="records-list loading-state" v-if="loading">
      <div class="skeleton-record" v-for="i in 3" :key="i"><div class="sk-line"></div></div>
    </div>

    <!-- 分页 -->
    <div class="pagination" v-if="totalPages > 1">
      <button class="page-btn" :disabled="currentPage <= 1" @click="currentPage--; loadRecords()">上一页</button>
      <button
        v-for="p in displayPages"
        :key="p"
        :class="['page-btn', { active: p === currentPage }]"
        @click="currentPage = p; loadRecords()"
      >{{ p }}</button>
      <button class="page-btn" :disabled="currentPage >= totalPages" @click="currentPage++; loadRecords()">下一页</button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import * as XLSX from 'xlsx-js-style'
import { getPunchRecords } from '@/api/task'

const startDate = ref('')
const endDate = ref('')
const typeFilter = ref('all')
const activeRange = ref('week') // 当前激活的快捷范围
const loading = ref(true)
const currentPage = ref(1)
const pageSize = 20
const totalRecords = ref(0)
const records = ref<any[]>([])

// 类型ID → 名称映射
function getTypeName(typeId?: number): string {
  const map: Record<number, string> = { 1: '学习', 2: '生活', 3: '自律', 5: '运动' }
  return map[typeId ?? 0] || '学习'
}

// 格式化打卡时间
function formatPunchTime(timeStr?: string): string {
  if (!timeStr) return ''
  try {
    const d = new Date(timeStr)
    const h = String(d.getHours()).padStart(2, '0')
    const m = String(d.getMinutes()).padStart(2, '0')
    return `${h}:${m}`
  } catch {
    return timeStr
  }
}

// 快捷日期范围
function setQuickRange(range: string) {
  const today = new Date()
  const end = formatDate(today)
  let start: string

  if (range === 'week') {
    // 近一周：7天前到今天
    const d = new Date(today)
    d.setDate(d.getDate() - 7)
    start = formatDate(d)
  } else {
    // 近一月：上个月同一天到今天
    const d = new Date(today)
    d.setMonth(d.getMonth() - 1)
    start = formatDate(d)
  }

  startDate.value = start
  endDate.value = end
  activeRange.value = range
  currentPage.value = 1
  loadRecords()
}

/** 格式化日期为 YYYY-MM-DD */
function formatDate(d: Date): string {
  const year = d.getFullYear()
  const month = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  return `${year}-${month}-${day}`
}

/** 手动修改日期时，清除快捷按钮激活状态 */
function handleDateChange() {
  activeRange.value = ''
  currentPage.value = 1
  loadRecords()
}

// 总页数
const totalPages = computed(() => Math.ceil(totalRecords.value / pageSize) || 1)

// 显示的页码（最多显示5个）
const displayPages = computed(() => {
  const total = totalPages.value
  const current = currentPage.value
  const pages: number[] = []
  let start = Math.max(1, current - 2)
  let end = Math.min(total, start + 4)
  if (end - start < 4) {
    start = Math.max(1, end - 4)
  }
  for (let i = start; i <= end; i++) pages.push(i)
  return pages
})

// 按日期分组
const groupedRecords = computed(() => {
  // 前端类型过滤
  let filtered = records.value
  if (typeFilter.value !== 'all') {
    filtered = filtered.filter(r => (r.typeName || getTypeName(r.taskTypeId)) === typeFilter.value)
  }

  const groups: any[] = []
  const dateMap = new Map<string, any[]>()

  filtered.forEach(record => {
    const date = record.punchDate || ''
    if (!dateMap.has(date)) dateMap.set(date, [])
    dateMap.get(date)!.push(record)
  })

  dateMap.forEach((recs, date) => {
    groups.push({ date, records: recs })
  })

  // 按日期倒序
  return groups.sort((a, b) => b.date.localeCompare(a.date))
})

// 根据筛选后的记录实时计算统计数据（与列表完全一致）
const filteredStats = computed(() => {
  const groups = groupedRecords.value
  const totalDays = groups.length
  const totalCount = groups.reduce((sum, g) => sum + g.records.length, 0)
  const totalScore = groups.reduce((sum, g) => sum + g.records.reduce((s: number, r: any) => s + (r.scoreEarned || 0), 0), 0)

  // 完成率 = 打卡天数 / 筛选范围内总天数
  let rangeDays = 30 // 默认30天
  if (startDate.value && endDate.value) {
    const s = new Date(startDate.value)
    const e = new Date(endDate.value)
    rangeDays = Math.max(1, Math.floor((e.getTime() - s.getTime()) / 86400000) + 1)
  } else if (startDate.value) {
    const s = new Date(startDate.value)
    const now = new Date()
    rangeDays = Math.max(1, Math.floor((now.getTime() - s.getTime()) / 86400000) + 1)
  }
  const avgRate = Math.min(100, Math.round((totalDays / rangeDays) * 100))

  return { totalDays, totalCount, totalScore, avgRate }
})

// 加载记录
async function loadRecords() {
  loading.value = true
  try {
    const res = await getPunchRecords({
      startDate: startDate.value || undefined,
      endDate: endDate.value || undefined,
      page: currentPage.value,
      pageSize
    })
    if (res.code === 200 && res.data) {
      const data = res.data as any
      records.value = (data.records || []).map((r: any) => ({
        ...r,
        typeName: getTypeName(r.taskTypeId)
      }))
      totalRecords.value = data.total || 0
    }
  } catch (e) {
    console.error('加载记录失败', e)
  } finally {
    loading.value = false
  }
}

// 导出打卡记录为 Excel
async function handleExport() {
  const loadingMsg = ElMessage({
    message: '正在导出记录...',
    type: 'info',
    duration: 0,
    showClose: false
  })
  try {
    // 请求全部筛选记录（不分页）
    const res = await getPunchRecords({
      startDate: startDate.value || undefined,
      endDate: endDate.value || undefined,
      page: 1,
      pageSize: 10000
    })
    if (res.code !== 200 || !res.data) {
      ElMessage.error('导出失败：未获取到记录')
      return
    }
    let list = (res.data.records || []) as any[]
    // 应用类型过滤
    if (typeFilter.value !== 'all') {
      list = list.filter(r => (r.typeName || getTypeName(r.taskTypeId)) === typeFilter.value)
    }
    if (list.length === 0) {
      ElMessage.warning('当前筛选条件下没有可导出的记录')
      return
    }
    // 构造 Excel 数据
    const statusMap: Record<number, string> = { 0: '审核中', 1: '已通过', 2: '已拒绝' }
    const aoa: any[][] = [
      ['打卡日期', '任务名称', '任务类型', '打卡时间', '审核状态', '获得积分']
    ]
    list.forEach(r => {
      aoa.push([
        r.punchDate || '',
        r.taskName || '打卡',
        r.typeName || getTypeName(r.taskTypeId) || '',
        formatPunchTime(r.punchTime),
        statusMap[r.status] ?? '未知',
        r.scoreEarned || 0
      ])
    })
    // 创建工作簿和工作表
    const ws = XLSX.utils.aoa_to_sheet(aoa)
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
    // 表头加粗
    for (let C = range.s.c; C <= range.e.c; C++) {
      const cellRef = XLSX.utils.encode_cell({ r: 0, c: C })
      if (ws[cellRef]) {
        ws[cellRef].s = {
          ...ws[cellRef].s,
          font: { bold: true }
        }
      }
    }
    // 设置列宽
    ws['!cols'] = [
      { wch: 14 }, // 打卡日期
      { wch: 20 }, // 任务名称
      { wch: 10 }, // 任务类型
      { wch: 12 }, // 打卡时间
      { wch: 10 }, // 审核状态
      { wch: 10 }  // 获得积分
    ]
    // 表头行高
    ws['!rows'] = [{ hpt: 24 }]
    const wb = XLSX.utils.book_new()
    XLSX.utils.book_append_sheet(wb, ws, '打卡记录')
    // 导出文件
    const dateStr = new Date().toISOString().slice(0, 10)
    XLSX.writeFile(wb, `打卡记录_${dateStr}.xlsx`)
    ElMessage.success(`成功导出 ${list.length} 条记录`)
  } catch (e) {
    console.error('导出失败', e)
    ElMessage.error('导出失败，请稍后重试')
  } finally {
    loadingMsg.close()
  }
}

onMounted(() => {
  // 默认显示最近一个月
  setQuickRange('month')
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
.page-header h1 { font-size: var(--font-size-2xl); font-weight: 600; color: var(--text-primary); }

.btn {
  display: inline-flex; align-items: center; gap: 8px;
  padding: 10px 20px; border-radius: var(--radius-full);
  font-size: var(--font-size-base); font-weight: 500; cursor: pointer; transition: all 0.2s; border: none;
}
.btn-secondary { background: white; color: var(--text-secondary); border: 1px solid var(--border-color); }
.btn-secondary:hover { background: var(--bg-color); }

/* 筛选 */
.filter-section { display: flex; gap: 16px; margin-bottom: 24px; flex-wrap: wrap; align-items: center; }
.date-filter { display: flex; align-items: center; gap: 8px; flex-wrap: wrap; }
/* Element Plus 日期选择器统一尺寸（从父元素 :deep 穿透，因组件根元素无 scoped 属性） */
.date-filter :deep(.filter-date-picker) {
  width: 135px;
}
.date-filter :deep(.el-input__wrapper) {
  height: 38px;
  border-radius: var(--radius-md);
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.04);
  transition: all 0.2s ease;
  padding: 0 12px;
}
.date-filter :deep(.el-input__wrapper:hover) {
  box-shadow: 0 0 0 1px rgba(0, 201, 167, 0.4) inset, 0 2px 8px rgba(0, 201, 167, 0.08);
}
.date-filter :deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 1px var(--primary-color) inset, 0 0 0 3px rgba(0, 201, 167, 0.12);
}
.date-filter :deep(.el-input__inner) {
  font-size: var(--font-size-sm);
  font-weight: 500;
  color: var(--text-primary);
}
/* Element Plus 下拉框统一尺寸 */
.type-filter :deep(.filter-type-select) {
  width: 115px;
}
.type-filter :deep(.el-select__wrapper) {
  height: 38px;
  border-radius: var(--radius-md);
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.04);
  transition: all 0.2s ease;
}
.type-filter :deep(.el-select__wrapper:hover) {
  box-shadow: 0 0 0 1px rgba(0, 201, 167, 0.4) inset, 0 2px 8px rgba(0, 201, 167, 0.08);
}
.type-filter :deep(.el-select__wrapper.is-focused) {
  box-shadow: 0 0 0 1px var(--primary-color) inset, 0 0 0 3px rgba(0, 201, 167, 0.12);
}
.type-filter :deep(.el-select__placeholder),
.type-filter :deep(.el-select__selected-item) {
  font-size: var(--font-size-sm);
  font-weight: 500;
  color: var(--text-primary);
}
.date-separator { color: var(--text-placeholder); font-size: var(--font-size-sm); }
.filter-btn-sm {
  padding: 6px 14px; border-radius: var(--radius-full); border: 1px solid var(--border-color);
  background: white; color: var(--text-secondary); font-size: 13px; cursor: pointer; transition: all 0.2s;
}
.filter-btn-sm.active { background: var(--primary-color); color: white; border-color: var(--primary-color); }
.filter-btn-sm:hover:not(.active) { background: var(--bg-color); }

/* 统计 */
.stats-row { display: grid; grid-template-columns: repeat(4, 1fr); gap: 16px; margin-bottom: 24px; }
.stat-item {
  background: white; border-radius: var(--radius-md); padding: 20px;
  text-align: center; box-shadow: var(--shadow-sm);
}
.stat-value { display: block; font-size: var(--font-size-2xl); font-weight: 600; }
.stat-value.green { color: #00C9A7; }
.stat-value.orange { color: #FFA500; }
.stat-value.purple { color: #9966FF; }
.stat-value.blue { color: #409EFF; }
.stat-label { font-size: var(--font-size-sm); color: var(--text-placeholder); margin-top: 4px; }

/* 列表 */
.records-list { display: flex; flex-direction: column; gap: 24px; margin-bottom: 32px; }
.group-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 12px; }
.group-date { font-size: var(--font-size-md); font-weight: 600; color: var(--text-primary); }
.group-count { font-size: var(--font-size-sm); color: var(--text-placeholder); }
.group-items { background: white; border-radius: var(--radius-md); box-shadow: var(--shadow-sm); overflow: hidden; }

.record-item {
  display: flex; align-items: center; padding: 16px 20px;
  border-bottom: 1px solid var(--border-light); transition: all 0.2s;
  border-left: 4px solid transparent; position: relative;
}
.record-item:last-child { border-bottom: none; }
.record-item:hover { background: var(--bg-color); }
/* 类型左边彩色竖线 */
.record-item.type-学习 { border-left-color: #409EFF; }
.record-item.type-运动 { border-left-color: #00C9A7; }
.record-item.type-生活 { border-left-color: #FFA500; }
.record-item.type-自律 { border-left-color: #9966FF; }

.record-icon {
  width: 40px; height: 40px; border-radius: var(--radius-md);
  display: flex; align-items: center; justify-content: center; margin-right: 16px; flex-shrink: 0;
}
.record-icon.学习 { background: rgba(64, 158, 255, 0.12); color: #409EFF; }
.record-icon.运动 { background: rgba(0, 201, 167, 0.12); color: #00C9A7; }
.record-icon.生活 { background: rgba(255, 165, 0, 0.12); color: #FFA500; }
.record-icon.自律 { background: rgba(153, 102, 255, 0.12); color: #9966FF; }

.record-content { flex: 1; display: flex; flex-direction: column; }
.record-name-row { display: flex; align-items: center; gap: 8px; }
.record-name {
  font-size: var(--font-size-base); font-weight: 500; color: var(--text-primary);
  width: 96px; flex-shrink: 0; overflow: hidden; text-overflow: ellipsis; white-space: nowrap;
}
/* 类型标签 */
.record-type-tag {
  font-size: 11px; font-weight: 600; padding: 2px 0; border-radius: var(--radius-full);
  flex-shrink: 0; letter-spacing: 0.3px; width: 44px; text-align: center;
}
.record-type-tag.学习 { background: rgba(64, 158, 255, 0.12); color: #409EFF; }
.record-type-tag.运动 { background: rgba(0, 201, 167, 0.12); color: #00C9A7; }
.record-type-tag.生活 { background: rgba(255, 165, 0, 0.12); color: #FFA500; }
.record-type-tag.自律 { background: rgba(153, 102, 255, 0.12); color: #9966FF; }
.record-time { font-size: var(--font-size-sm); color: var(--text-placeholder); margin-top: 2px; }

.record-status {
  padding: 4px 12px; border-radius: var(--radius-full);
  font-size: var(--font-size-xs); font-weight: 500; margin-right: 16px; flex-shrink: 0;
}
.record-status.passed { background: rgba(0, 201, 167, 0.1); color: #00C9A7; }
.record-status.pending { background: rgba(255, 165, 0, 0.1); color: #FFA500; }

.record-score { font-size: var(--font-size-base); font-weight: 600; color: var(--primary-color); flex-shrink: 0; }

/* 分页 */
.pagination { display: flex; justify-content: center; gap: 8px; }
.page-btn {
  padding: 8px 16px; border: 1px solid var(--border-color); border-radius: var(--radius-md);
  background: white; color: var(--text-secondary); font-size: var(--font-size-sm); cursor: pointer; transition: all 0.2s;
}
.page-btn:hover:not(:disabled) { border-color: var(--primary-color); color: var(--primary-color); }
.page-btn.active { background: var(--primary-color); border-color: var(--primary-color); color: white; }
.page-btn:disabled { opacity: 0.5; cursor: not-allowed; }

/* 空状态 */
.empty-state { text-align: center; padding: 48px 0; color: var(--text-placeholder); }
.empty-state p { font-size: var(--font-size-base); }

/* 骨架屏 */
.loading-state .skeleton-record {
  height: 64px; border-radius: var(--radius-md);
  background: linear-gradient(90deg, #f0f0f0 25%, #e0e0e0 50%, #f0f0f0 75%);
  background-size: 200% 100%; animation: shimmer 1.5s infinite;
}
.sk-line { height: 16px; border-radius: 4px; width: 60%; margin: 24px auto; }
@keyframes shimmer { 0% { background-position: 200% 0; } 100% { background-position: -200% 0; } }

@media (max-width: 768px) {
  .stats-row { grid-template-columns: repeat(2, 1fr); }
  .filter-section { flex-direction: column; align-items: stretch; }
}
</style>
