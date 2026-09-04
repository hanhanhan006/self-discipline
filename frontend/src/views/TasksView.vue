<template>
  <div class="tasks-page">
    <!-- 顶部操作栏 -->
    <div class="page-header">
      <div class="header-left">
        <h1>打卡任务</h1>
        <span class="task-count">共 {{ tasks.length }} 个任务</span>
      </div>
      <button class="btn btn-primary" @click="openAddTask()">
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
            <span>连续{{ task.continuousDays || 0 }}天</span>
          </div>
        </div>

        <div class="card-footer">
          <button class="btn btn-primary btn-sm" @click="punchTask(task)">打卡</button>
          <button class="btn btn-secondary btn-sm" @click="openDetail(task)">详情</button>
          <button class="btn btn-danger btn-sm" @click="openDeleteConfirm(task)">删除</button>
        </div>
      </div>

      <!-- 添加任务卡片 -->
      <div class="task-card add-card" @click="openAddTask()">
        <svg viewBox="0 0 24 24" width="48" height="48" fill="none" stroke="var(--text-placeholder)" stroke-width="1.5">
          <line x1="12" y1="5" x2="12" y2="19"/>
          <line x1="5" y1="12" x2="19" y2="12"/>
        </svg>
        <span>添加新任务</span>
      </div>
    </div>

    <!-- 添加任务弹窗 -->
    <transition name="modal">
      <div v-if="showAddTask" class="modal-overlay">
        <div class="modal-content">
          <div class="modal-header">
            <h3>添加新任务</h3>
            <button class="close-btn" @click="resetNewTask()">×</button>
          </div>
          <div class="modal-body">
            <div class="form-group">
              <label>任务名称</label>
              <input v-model="newTask.name" class="form-input" :class="{ error: errors.name }" placeholder="例如：早读打卡" @input="clearError('name')">
              <span v-if="errors.name" class="form-error">{{ errors.name }}</span>
            </div>
            <div class="form-row">
              <div class="form-group">
                <label>任务类型</label>
                <el-select v-model="newTask.type" class="form-el-select" placeholder="请选择类型">
                  <el-option label="学习" value="学习" />
                  <el-option label="生活" value="生活" />
                  <el-option label="自律" value="自律" />
                  <el-option label="运动" value="运动" />
                </el-select>
              </div>
              <div class="form-group">
                <label>积分</label>
                <input v-model.number="newTask.score" type="number" class="form-input" :class="{ error: errors.score }" min="1" max="100" @input="clearError('score')">
                <span v-if="errors.score" class="form-error">{{ errors.score }}</span>
              </div>
            </div>
            <div class="form-row">
              <div class="form-group">
                <label>开始时间</label>
                <div class="time-picker" :class="{ error: errors.startTime }">
                  <div class="time-display" @click="toggleTimePicker('start')">
                    <span>{{ newTask.startTime || '-- : --' }}</span>
                    <svg viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="currentColor" stroke-width="2">
                      <circle cx="12" cy="12" r="10"/><polyline points="12 6 12 12 16 14"/>
                    </svg>
                  </div>
                  <transition name="dropdown">
                    <div v-if="openTimePicker === 'start'" class="time-dropdown">
                      <div class="time-col">
                        <div class="time-col-header">时</div>
                        <div class="time-options">
                          <div v-for="h in hours" :key="h" class="time-option" :class="{ selected: startHour === h }" @click="startHour = h; updateStartTime()">{{ h }}</div>
                        </div>
                      </div>
                      <div class="time-sep">:</div>
                      <div class="time-col">
                        <div class="time-col-header">分</div>
                        <div class="time-options">
                          <div v-for="m in minutes" :key="m" class="time-option" :class="{ selected: startMin === m }" @click="startMin = m; updateStartTime()">{{ m }}</div>
                        </div>
                      </div>
                    </div>
                  </transition>
                </div>
                <span v-if="errors.startTime" class="form-error">{{ errors.startTime }}</span>
              </div>
              <div class="form-group">
                <label>结束时间</label>
                <div class="time-picker" :class="{ error: errors.endTime }">
                  <div class="time-display" @click="toggleTimePicker('end')">
                    <span>{{ newTask.endTime || '-- : --' }}</span>
                    <svg viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="currentColor" stroke-width="2">
                      <circle cx="12" cy="12" r="10"/><polyline points="12 6 12 12 16 14"/>
                    </svg>
                  </div>
                  <transition name="dropdown">
                    <div v-if="openTimePicker === 'end'" class="time-dropdown">
                      <div class="time-col">
                        <div class="time-col-header">时</div>
                        <div class="time-options">
                          <div v-for="h in hours" :key="h" class="time-option" :class="{ selected: endHour === h }" @click="endHour = h; updateEndTime()">{{ h }}</div>
                        </div>
                      </div>
                      <div class="time-sep">:</div>
                      <div class="time-col">
                        <div class="time-col-header">分</div>
                        <div class="time-options">
                          <div v-for="m in minutes" :key="m" class="time-option" :class="{ selected: endMin === m }" @click="endMin = m; updateEndTime()">{{ m }}</div>
                        </div>
                      </div>
                    </div>
                  </transition>
                </div>
                <span v-if="errors.endTime" class="form-error">{{ errors.endTime }}</span>
              </div>
            </div>
          </div>
          <div class="modal-footer">
            <button class="btn btn-secondary" @click="resetNewTask()">取消</button>
            <button class="btn btn-primary" @click="addTask">确认添加</button>
          </div>
        </div>
      </div>
    </transition>

    <!-- 删除确认弹窗 -->
    <transition name="modal">
      <div v-if="showDeleteConfirm" class="modal-overlay" @click.self="showDeleteConfirm = false">
        <div class="modal-content confirm-modal">
          <div class="confirm-icon">
            <svg viewBox="0 0 24 24" width="48" height="48" fill="none" stroke="#f56c6c" stroke-width="2">
              <circle cx="12" cy="12" r="10"/>
              <line x1="12" y1="8" x2="12" y2="12"/>
              <line x1="12" y1="16" x2="12.01" y2="16"/>
            </svg>
          </div>
          <h3 class="confirm-title">确认删除</h3>
          <p class="confirm-text">确定删除任务「{{ deleteTarget?.name }}」吗？删除后无法恢复。</p>
          <div class="confirm-footer">
            <button class="btn btn-secondary" @click="showDeleteConfirm = false">取消</button>
            <button class="btn btn-danger" @click="confirmDelete">确认删除</button>
          </div>
        </div>
      </div>
    </transition>

    <!-- 详情弹窗 -->
    <transition name="modal">
      <div v-if="showDetail" class="modal-overlay" @click.self="showDetail = false">
        <div class="modal-content">
          <div class="modal-header">
            <h3>任务详情</h3>
            <button class="close-btn" @click="showDetail = false">×</button>
          </div>
          <div class="modal-body">
            <div class="detail-row">
              <span class="detail-label">任务名称</span>
              <span class="detail-value">{{ detailTask?.name }}</span>
            </div>
            <div class="detail-row">
              <span class="detail-label">任务类型</span>
              <span class="task-tag" :class="detailTask?.type">{{ detailTask?.type }}</span>
            </div>
            <div class="detail-row">
              <span class="detail-label">积分</span>
              <span class="detail-value">{{ detailTask?.score }}分</span>
            </div>
            <div class="detail-row">
              <span class="detail-label">打卡时间</span>
              <span class="detail-value">{{ detailTask?.time }}</span>
            </div>
            <div class="form-group" style="margin-top: 16px;">
              <label>备注</label>
              <textarea v-model="detailNote" class="form-input detail-textarea" placeholder="添加备注信息..." rows="4"></textarea>
            </div>
          </div>
          <div class="modal-footer">
            <button class="btn btn-secondary" @click="showDetail = false">关闭</button>
            <button class="btn btn-primary" @click="saveDetailNote">保存备注</button>
          </div>
        </div>
      </div>
    </transition>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getTaskList, createTask, deleteTask, punchTaskApi, updateTask } from '@/api/task'
import { useUserStore } from '@/stores/user'

const showAddTask = ref(false)
const showDeleteConfirm = ref(false)
const showDetail = ref(false)
const activeFilter = ref('all')
const loading = ref(false)
const deleteTarget = ref<any>(null)
const detailTask = ref<any>(null)
const detailNote = ref('')
const userStore = useUserStore()

const filters = [
  { key: 'all', label: '全部' },
  { key: '学习', label: '学习' },
  { key: '生活', label: '生活' },
  { key: '自律', label: '自律' },
  { key: '运动', label: '运动' }
]

const TYPE_NAME_MAP: Record<number, string> = { 1: '学习', 2: '生活', 3: '自律', 4: '考证', 5: '运动' }
const TYPE_ID_MAP: Record<string, number> = { '学习': 1, '生活': 2, '自律': 3, '运动': 5 }

const newTask = ref({
  name: '',
  type: '学习',
  score: 10,
  startTime: '',
  endTime: ''
})

const errors = ref<{ name?: string; score?: string; startTime?: string; endTime?: string }>({})
const openTimePicker = ref<'start' | 'end' | ''>('')
const startHour = ref('')
const startMin = ref('')
const endHour = ref('')
const endMin = ref('')
const hours = Array.from({ length: 24 }, (_, i) => String(i).padStart(2, '0'))
const minutes = Array.from({ length: 12 }, (_, i) => String(i * 5).padStart(2, '0'))

// 按任务类型给合理的默认时间段
const DEFAULT_TIME_BY_TYPE: Record<string, { start: string; end: string }> = {
  '学习': { start: '07:00', end: '07:30' },
  '生活': { start: '12:00', end: '12:30' },
  '自律': { start: '22:00', end: '22:30' },
  '运动': { start: '18:00', end: '19:00' }
}

function applyDefaultTime(type: string) {
  const def = DEFAULT_TIME_BY_TYPE[type] || DEFAULT_TIME_BY_TYPE['学习']
  newTask.value.startTime = def.start
  newTask.value.endTime = def.end
  startHour.value = def.start.slice(0, 2)
  startMin.value = def.start.slice(3, 5)
  endHour.value = def.end.slice(0, 2)
  endMin.value = def.end.slice(3, 5)
}

const toggleTimePicker = (which: 'start' | 'end') => {
  openTimePicker.value = openTimePicker.value === which ? '' : which
}

const updateStartTime = () => {
  if (startHour.value && startMin.value) {
    newTask.value.startTime = `${startHour.value}:${startMin.value}`
    clearError('startTime')
  }
}

const updateEndTime = () => {
  if (endHour.value && endMin.value) {
    newTask.value.endTime = `${endHour.value}:${endMin.value}`
    clearError('endTime')
  }
}


const resetNewTask = () => {
  newTask.value = { name: '', type: '学习', score: 10, startTime: '', endTime: '' }
  applyDefaultTime('学习')
  errors.value = {}
  openTimePicker.value = ''
  showAddTask.value = false
}

const openAddTask = () => {
  const defaultType = activeFilter.value === 'all' ? '学习' : activeFilter.value
  newTask.value = { name: '', type: defaultType, score: 10, startTime: '', endTime: '' }
  applyDefaultTime(defaultType)
  errors.value = {}
  openTimePicker.value = ''
  showAddTask.value = true
}

const clearError = (field: string) => {
  delete errors.value[field as keyof typeof errors.value]
}

const validate = () => {
  errors.value = {}
  if (!newTask.value.name.trim()) {
    errors.value.name = '请输入任务名称'
  }
  if (!newTask.value.score || newTask.value.score < 1) {
    errors.value.score = '请输入有效积分'
  }
  if (!newTask.value.startTime) {
    errors.value.startTime = '请选择开始时间'
  }
  if (!newTask.value.endTime) {
    errors.value.endTime = '请选择结束时间'
  }
  if (newTask.value.startTime && newTask.value.endTime && newTask.value.startTime >= newTask.value.endTime) {
    errors.value.endTime = '结束时间需晚于开始时间'
  }
  return Object.keys(errors.value).length === 0
}

const tasks = ref<any[]>([])

const stripSeconds = (t: string) => t ? t.substring(0, 5) : ''

const loadTasks = async () => {
  loading.value = true
  try {
    const res = await getTaskList()
    if (res.code === 200 && res.data) {
      tasks.value = res.data.map((t: any) => ({
        id: t.id,
        name: t.taskName,
        type: TYPE_NAME_MAP[t.taskTypeId] || '学习',
        time: t.startTime && t.endTime
          ? `${stripSeconds(t.startTime)}-${stripSeconds(t.endTime)}`
          : stripSeconds(t.startTime) || '',
        score: t.weight || 10,
        continuousDays: t.continuousDays || 0,
        description: t.description || ''
      }))
    }
  } catch (e) {
    console.error('加载任务失败', e)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadTasks()
  document.addEventListener('mousedown', handleOutsideClick)
})

onUnmounted(() => {
  document.removeEventListener('mousedown', handleOutsideClick)
})

const handleOutsideClick = (e: MouseEvent) => {
  if (!openTimePicker.value) return
  const target = e.target as HTMLElement
  if (!target.closest('.time-picker')) {
    openTimePicker.value = ''
  }
}

const filteredTasks = computed(() => {
  if (activeFilter.value === 'all') return tasks.value
  return tasks.value.filter(t => t.type === activeFilter.value)
})

const punchTask = async (task: any) => {
  try {
    const res = await punchTaskApi({ taskId: task.id })
    if (res.code === 200) {
      const data = res.data as any
      const record = data.record || {}
      ElMessage.success(`打卡成功！+${record.scoreEarned || task.score}分${data.bonusInfo ? '，' + data.bonusInfo : ''}`)
      // 刷新用户积分和任务列表（连续天数会实时更新）
      await userStore.fetchUserInfo()
      await loadTasks()
    }
  } catch (e: any) {
    // request.ts 已统一处理错误弹窗
    console.error('打卡失败', e)
  }
}

const addTask = async () => {
  if (!validate()) return
  try {
    const payload: any = {
      taskName: newTask.value.name,
      taskTypeId: TYPE_ID_MAP[newTask.value.type] || 1,
      weight: newTask.value.score,
      startTime: newTask.value.startTime || null,
      endTime: newTask.value.endTime || null,
      status: 1
    }
    const res = await createTask(payload)
    if (res.code === 200) {
      showAddTask.value = false
      newTask.value = { name: '', type: '学习', score: 10, startTime: '', endTime: '' }
      startHour.value = ''; startMin.value = ''; endHour.value = ''; endMin.value = ''
      openTimePicker.value = ''
      await loadTasks()
    }
  } catch (e) {
    console.error('创建任务失败', e)
  }
}

const openDeleteConfirm = (task: any) => {
  deleteTarget.value = task
  showDeleteConfirm.value = true
}

const confirmDelete = async () => {
  if (!deleteTarget.value) return
  try {
    const res = await deleteTask(deleteTarget.value.id)
    if (res.code === 200) {
      showDeleteConfirm.value = false
      deleteTarget.value = null
      await loadTasks()
    }
  } catch (e) {
    console.error('删除任务失败', e)
  }
}

const openDetail = (task: any) => {
  detailTask.value = task
  detailNote.value = task.description || ''
  showDetail.value = true
}

const saveDetailNote = async () => {
  if (!detailTask.value) return
  try {
    const res = await updateTask(detailTask.value.id, { description: detailNote.value })
    if (res.code === 200) {
      detailTask.value.description = detailNote.value
      ElMessage.success('备注保存成功')
      showDetail.value = false
    }
  } catch (e) {
    console.error('保存备注失败', e)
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

.btn-danger {
  background: #fff;
  color: #f56c6c;
  border: 1px solid #f56c6c;
}

.btn-danger:hover {
  background: #fef0f0;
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
  box-sizing: border-box;
}

.form-input:focus, .form-select:focus {
  border-color: var(--primary-color);
  box-shadow: 0 0 0 3px rgba(0, 201, 167, 0.1);
}

.form-input.error, .form-select.error {
  border-color: #f56c6c;
}

.form-error {
  display: block;
  font-size: 12px;
  color: #f56c6c;
  margin-top: 4px;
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

/* 删除确认弹窗 */
.confirm-modal {
  max-width: 380px;
  text-align: center;
  padding: 32px 24px 24px;
}

.confirm-icon {
  margin-bottom: 16px;
}

.confirm-title {
  font-size: var(--font-size-lg);
  font-weight: 600;
  margin-bottom: 8px;
}

.confirm-text {
  font-size: var(--font-size-sm);
  color: var(--text-secondary);
  margin-bottom: 24px;
}

.confirm-footer {
  display: flex;
  justify-content: center;
  gap: 12px;
}

/* 详情弹窗 */
.detail-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 10px 0;
  border-bottom: 1px solid var(--border-light);
}

.detail-label {
  font-size: var(--font-size-sm);
  color: var(--text-secondary);
}

.detail-value {
  font-size: var(--font-size-sm);
  color: var(--text-primary);
  font-weight: 500;
}

.detail-textarea {
  resize: vertical;
  min-height: 80px;
}

/* 自定义时间选择器 */
.time-picker {
  position: relative;
  width: 100%;
}

.time-picker.error .time-display {
  border-color: #f56c6c;
}

.time-display {
  display: flex;
  align-items: center;
  justify-content: space-between;
  width: 100%;
  padding: 12px 16px;
  border: 1px solid var(--border-color);
  border-radius: var(--radius-md);
  font-size: var(--font-size-base);
  color: var(--text-primary);
  background: white;
  cursor: pointer;
  transition: all 0.2s;
  box-sizing: border-box;
}

.time-display:hover {
  border-color: var(--primary-color);
}

.time-display svg {
  color: var(--text-placeholder);
  flex-shrink: 0;
}

.time-dropdown {
  position: absolute;
  top: calc(100% + 4px);
  left: 0;
  z-index: 100;
  display: flex;
  background: white;
  border-radius: var(--radius-md);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.15);
  border: 1px solid var(--border-light);
  overflow: hidden;
}

.time-col {
  display: flex;
  flex-direction: column;
}

.time-col-header {
  padding: 8px 0;
  text-align: center;
  font-size: 12px;
  font-weight: 600;
  color: var(--text-secondary);
  background: var(--bg-color);
  border-bottom: 1px solid var(--border-light);
}

.time-options {
  height: 160px;
  overflow-y: auto;
  width: 60px;
}

.time-options::-webkit-scrollbar {
  width: 4px;
}

.time-options::-webkit-scrollbar-thumb {
  background: var(--border-color);
  border-radius: 2px;
}

.time-option {
  padding: 8px 0;
  text-align: center;
  font-size: 14px;
  color: var(--text-primary);
  cursor: pointer;
  transition: all 0.15s;
}

.time-option:hover {
  background: rgba(0, 201, 167, 0.06);
}

.time-option.selected {
  background: var(--primary-color);
  color: white;
  font-weight: 600;
}

.time-sep {
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
  font-weight: 700;
  color: var(--text-primary);
  padding: 0 2px;
  user-select: none;
}

/* 下拉动画 */
.dropdown-enter-active, .dropdown-leave-active {
  transition: opacity 0.15s ease, transform 0.15s ease;
}
.dropdown-enter-from, .dropdown-leave-to {
  opacity: 0;
  transform: translateY(-4px);
}

/* 过渡动画 */
.modal-enter-active, .modal-leave-active {
  transition: opacity 0.2s ease;
}
.modal-enter-from, .modal-leave-to {
  opacity: 0;
}

/* Element Plus 下拉框跟表单统一 */
.form-el-select {
  width: 100%;
}
.form-el-select :deep(.el-select__wrapper) {
  min-height: 44px;
  border-radius: var(--radius-md);
  box-shadow: 0 0 0 1px var(--border-color) inset;
  transition: all 0.2s;
}
.form-el-select :deep(.el-select__wrapper:hover) {
  box-shadow: 0 0 0 1px rgba(0, 201, 167, 0.5) inset;
}
.form-el-select :deep(.el-select__wrapper.is-focused) {
  box-shadow: 0 0 0 1px var(--primary-color) inset, 0 0 0 3px rgba(0, 201, 167, 0.1);
}
.form-el-select :deep(.el-select__placeholder),
.form-el-select :deep(.el-select__selected-item) {
  font-size: var(--font-size-base);
  color: var(--text-primary);
}
</style>
