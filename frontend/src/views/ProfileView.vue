<template>
  <div class="profile-page">
    <!-- 顶部个人卡片 -->
    <div class="profile-header">
      <div class="header-content">
        <div class="avatar-section">
          <div class="avatar-ring">
            <div class="avatar" @click="showAvatarPreview = true">
              <img v-if="avatarSrc" :src="avatarSrc" alt="头像">
              <span v-else class="avatar-text">{{ avatarText }}</span>
              <div class="avatar-mask">
                <svg viewBox="0 0 24 24" width="20" height="20" fill="none" stroke="currentColor" stroke-width="1.8">
                  <path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z"/>
                  <circle cx="12" cy="12" r="3"/>
                </svg>
                <span>查看头像</span>
              </div>
            </div>
          </div>
          <el-upload
            class="avatar-upload"
            :show-file-list="false"
            :auto-upload="true"
            :http-request="customUpload"
            accept="image/jpeg,image/png,image/webp"
          >
            <button class="upload-btn" type="button" :disabled="avatarUploading">
              <svg viewBox="0 0 24 24" width="14" height="14" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M21 15v4a2 2 0 01-2 2H5a2 2 0 01-2-2v-4"/>
                <polyline points="17 8 12 3 7 8"/>
                <line x1="12" y1="3" x2="12" y2="15"/>
              </svg>
              {{ avatarUploading ? '上传中...' : '更换头像' }}
            </button>
          </el-upload>
        </div>

        <div class="info-section">
          <div class="name-row">
            <h1 class="user-name">{{ userStore.userInfo.name || '同学' }}</h1>
            <span class="role-badge" :class="roleBadgeClass">{{ roleText }}</span>
          </div>
          <div class="meta-row">
            <span class="meta-item">
              <svg viewBox="0 0 24 24" width="14" height="14" fill="none" stroke="currentColor" stroke-width="1.8">
                <path d="M22 10v6M2 10l10-5 10 5-10 5z"/>
                <path d="M6 12v5c3 3 9 3 12 0v-5"/>
              </svg>
              {{ userStore.userInfo.studentId || '-' }}
            </span>
            <span class="meta-dot"></span>
            <span class="meta-item">{{ userStore.userInfo.className || '未分班' }}</span>
            <span class="meta-dot"></span>
            <span class="meta-item">{{ userStore.userInfo.major || '未设置' }}</span>
          </div>
        </div>
      </div>

      <!-- 统计卡片 -->
      <div class="stats-grid">
        <div class="stat-card">
          <div class="stat-icon score">
            <svg viewBox="0 0 24 24" width="20" height="20" fill="none" stroke="currentColor" stroke-width="1.8">
              <polygon points="12 2 15.09 8.26 22 9.27 17 14.14 18.18 21.02 12 17.77 5.82 21.02 7 14.14 2 9.27 8.91 8.26 12 2"/>
            </svg>
          </div>
          <div class="stat-num">{{ stats.totalScore }}</div>
          <div class="stat-text">自律积分</div>
        </div>
        <div class="stat-card">
          <div class="stat-icon streak">
            <svg viewBox="0 0 24 24" width="20" height="20" fill="none" stroke="currentColor" stroke-width="1.8">
              <path d="M13 2L3 14h9l-1 8 10-12h-9l1-8z"/>
            </svg>
          </div>
          <div class="stat-num">{{ stats.continuousDays }}</div>
          <div class="stat-text">当前连续打卡</div>
        </div>
        <div class="stat-card">
          <div class="stat-icon best">
            <svg viewBox="0 0 24 24" width="20" height="20" fill="none" stroke="currentColor" stroke-width="1.8">
              <circle cx="12" cy="8" r="7"/>
              <polyline points="8.21 13.89 7 23 12 20 17 23 15.79 13.88"/>
            </svg>
          </div>
          <div class="stat-num">{{ stats.maxContinuousDays }}</div>
          <div class="stat-text">历史最高连续</div>
        </div>
      </div>
    </div>

    <!-- 主体内容 -->
    <div class="profile-body">
      <!-- 基本信息 -->
      <div class="section-card">
        <div class="section-head">
          <div class="section-icon">
            <svg viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" stroke-width="1.8">
              <path d="M20 21v-2a4 4 0 00-4-4H8a4 4 0 00-4 4v2"/>
              <circle cx="12" cy="7" r="4"/>
            </svg>
          </div>
          <div>
            <h2>基本信息</h2>
            <p class="section-sub">完善你的个人资料，方便老师与同学认识你</p>
          </div>
        </div>

        <el-form
          ref="infoFormRef"
          :model="infoForm"
          :rules="infoRules"
          label-width="80px"
          label-position="left"
          hide-required-asterisk
          class="profile-form"
        >
          <el-form-item label="学号">
            <el-input :model-value="userStore.userInfo.studentId" disabled />
          </el-form-item>
          <el-form-item prop="name">
            <template #label>
              <span class="label-text"><span class="required-star">*</span>姓名</span>
            </template>
            <el-input v-model="infoForm.name" placeholder="请输入姓名" maxlength="20" />
          </el-form-item>
          <el-form-item prop="className">
            <template #label>
              <span class="label-text"><span class="required-star">*</span>班级</span>
            </template>
            <el-input v-model="infoForm.className" placeholder="如：计算机2101" maxlength="50" />
          </el-form-item>
          <el-form-item label="专业" prop="major">
            <el-input v-model="infoForm.major" placeholder="请输入专业" maxlength="100" />
          </el-form-item>
          <el-form-item label="手机号" prop="phone">
            <el-input v-model="infoForm.phone" placeholder="选填，便于接收提醒" maxlength="11" />
          </el-form-item>
          <el-form-item class="form-actions">
            <el-button type="primary" :loading="savingInfo" @click="handleSaveInfo">
              <svg v-if="!savingInfo" viewBox="0 0 24 24" width="15" height="15" fill="none" stroke="currentColor" stroke-width="2" style="margin-right:6px">
                <path d="M19 21H5a2 2 0 01-2-2V5a2 2 0 012-2h11l5 5v11a2 2 0 01-2 2z"/>
                <polyline points="17 21 17 13 7 13 7 21"/>
                <polyline points="7 3 7 8 15 8"/>
              </svg>
              保存修改
            </el-button>
            <el-button @click="resetInfoForm">重置</el-button>
          </el-form-item>
        </el-form>
      </div>

      <!-- 修改密码 -->
      <div class="section-card">
        <div class="section-head">
          <div class="section-icon lock">
            <svg viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" stroke-width="1.8">
              <rect x="3" y="11" width="18" height="11" rx="2" ry="2"/>
              <path d="M7 11V7a5 5 0 0110 0v4"/>
            </svg>
          </div>
          <div>
            <h2>修改密码</h2>
            <p class="section-sub">修改成功后需使用新密码重新登录</p>
          </div>
        </div>

        <el-form
          ref="pwdFormRef"
          :model="pwdForm"
          :rules="pwdRules"
          label-width="80px"
          label-position="left"
          hide-required-asterisk
          class="profile-form"
        >
          <el-form-item prop="oldPassword">
            <template #label>
              <span class="label-text"><span class="required-star">*</span>原密码</span>
            </template>
            <el-input v-model="pwdForm.oldPassword" type="password" show-password placeholder="请输入原密码" />
          </el-form-item>
          <el-form-item prop="newPassword">
            <template #label>
              <span class="label-text"><span class="required-star">*</span>新密码</span>
            </template>
            <el-input v-model="pwdForm.newPassword" type="password" show-password placeholder="至少6位" />
          </el-form-item>
          <el-form-item prop="confirmPassword">
            <template #label>
              <span class="label-text"><span class="required-star">*</span>确认密码</span>
            </template>
            <el-input v-model="pwdForm.confirmPassword" type="password" show-password placeholder="请再次输入新密码" />
          </el-form-item>
          <el-form-item class="form-actions">
            <el-button type="primary" :loading="savingPwd" @click="handleChangePassword">
              <svg v-if="!savingPwd" viewBox="0 0 24 24" width="15" height="15" fill="none" stroke="currentColor" stroke-width="2" style="margin-right:6px">
                <path d="M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10z"/>
              </svg>
              确认修改
            </el-button>
          </el-form-item>
        </el-form>
      </div>

      <!-- 账号信息 -->
      <div class="section-card">
        <div class="section-head">
          <div class="section-icon info">
            <svg viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" stroke-width="1.8">
              <circle cx="12" cy="12" r="10"/>
              <line x1="12" y1="16" x2="12" y2="12"/>
              <line x1="12" y1="8" x2="12.01" y2="8"/>
            </svg>
          </div>
          <div>
            <h2>账号信息</h2>
          </div>
        </div>
        <div class="info-list">
          <div class="info-row">
            <div class="info-left">
              <svg viewBox="0 0 24 24" width="15" height="15" fill="none" stroke="currentColor" stroke-width="1.8">
                <rect x="3" y="4" width="18" height="18" rx="2" ry="2"/>
                <line x1="16" y1="2" x2="16" y2="6"/><line x1="8" y1="2" x2="8" y2="6"/>
                <line x1="3" y1="10" x2="21" y2="10"/>
              </svg>
              <span>注册时间</span>
            </div>
            <span class="info-value">{{ formatTime(userStore.userInfo.createdAt) }}</span>
          </div>
          <div class="info-row">
            <div class="info-left">
              <svg viewBox="0 0 24 24" width="15" height="15" fill="none" stroke="currentColor" stroke-width="1.8">
                <path d="M11 4H4a2 2 0 00-2 2v14a2 2 0 002 2h14a2 2 0 002-2v-7"/>
                <path d="M18.5 2.5a2.121 2.121 0 013 3L12 15l-4 1 1-4 9.5-9.5z"/>
              </svg>
              <span>最近更新</span>
            </div>
            <span class="info-value">{{ formatTime(userStore.userInfo.updatedAt) }}</span>
          </div>
        </div>
      </div>

      <!-- 更多设置 -->
      <div class="section-card">
        <div class="section-head">
          <div class="section-icon setting">
            <svg viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" stroke-width="1.8">
              <circle cx="12" cy="12" r="3"/>
              <path d="M19.4 15a1.65 1.65 0 00.33 1.82l.06.06a2 2 0 010 2.83 2 2 0 01-2.83 0l-.06-.06a1.65 1.65 0 00-1.82-.33 1.65 1.65 0 00-1 1.51V21a2 2 0 01-4 0v-.09A1.65 1.65 0 009 19.4a1.65 1.65 0 00-1.82.33l-.06.06a2 2 0 01-2.83-2.83l.06-.06A1.65 1.65 0 004.68 15a1.65 1.65 0 00-1.51-1H3a2 2 0 010-4h.09A1.65 1.65 0 004.6 9a1.65 1.65 0 00-.33-1.82l-.06-.06a2 2 0 012.83-2.83l.06.06A1.65 1.65 0 009 4.68a1.65 1.65 0 001-1.51V3a2 2 0 014 0v.09a1.65 1.65 0 001 1.51 1.65 1.65 0 001.82-.33l.06-.06a2 2 0 012.83 2.83l-.06.06A1.65 1.65 0 0019.4 9a1.65 1.65 0 001.51 1H21a2 2 0 010 4h-.09a1.65 1.65 0 00-1.51 1z"/>
            </svg>
          </div>
          <div>
            <h2>更多设置</h2>
            <p class="section-sub">隐私与偏好设置即将上线</p>
          </div>
        </div>
        <div class="setting-actions">
          <button class="setting-btn" @click="showComingSoon">
            <svg viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="currentColor" stroke-width="1.8">
              <path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z"/>
              <circle cx="12" cy="12" r="3"/>
            </svg>
            隐私设置
          </button>
          <button class="setting-btn" @click="showComingSoon">
            <svg viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="currentColor" stroke-width="1.8">
              <path d="M12.22 2h-.44a2 2 0 00-2 2v.18a2 2 0 01-1 1.73l-.43.25a2 2 0 01-2 0l-.15-.08a2 2 0 00-2.73.73l-.22.38a2 2 0 00.73 2.73l.15.1a2 2 0 011 1.72v.51a2 2 0 01-1 1.74l-.15.09a2 2 0 00-.73 2.73l.22.38a2 2 0 002.73.73l.15-.08a2 2 0 012 0l.43.25a2 2 0 011 1.73V20a2 2 0 002 2h.44a2 2 0 002-2v-.18a2 2 0 011-1.73l.43-.25a2 2 0 012 0l.15.08a2 2 0 002.73-.73l.22-.39a2 2 0 00-.73-2.73l-.15-.08a2 2 0 01-1-1.74v-.5a2 2 0 011-1.74l.15-.09a2 2 0 00.73-2.73l-.22-.38a2 2 0 00-2.73-.73l-.15.08a2 2 0 01-2 0l-.43-.25a2 2 0 01-1-1.73V4a2 2 0 00-2-2z"/>
              <circle cx="12" cy="12" r="3"/>
            </svg>
            偏好设置
          </button>
        </div>
      </div>
    </div>

    <!-- 头像预览弹窗 -->
    <div v-if="showAvatarPreview" class="avatar-preview-mask" @click="showAvatarPreview = false">
      <div class="avatar-preview-content" @click.stop>
        <button class="preview-close" @click="showAvatarPreview = false">
          <svg viewBox="0 0 24 24" width="20" height="20" fill="none" stroke="currentColor" stroke-width="2">
            <line x1="18" y1="6" x2="6" y2="18"/>
            <line x1="6" y1="6" x2="18" y2="18"/>
          </svg>
        </button>
        <img v-if="avatarSrc" :src="avatarSrc" alt="头像预览" class="preview-image">
        <div v-else class="preview-placeholder">
          <span>{{ avatarText }}</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import type { FormInstance, FormRules, UploadRequestOptions } from 'element-plus'
import { useUserStore } from '@/stores/user'
import {
  updateUserInfo,
  changePassword,
  getUserStats,
  uploadAvatar
} from '@/api/auth'

const router = useRouter()
const userStore = useUserStore()

const infoFormRef = ref<FormInstance>()
const pwdFormRef = ref<FormInstance>()

const savingInfo = ref(false)
const savingPwd = ref(false)
const avatarUploading = ref(false)
const showAvatarPreview = ref(false)

const infoForm = reactive({
  name: '',
  className: '',
  major: '',
  phone: ''
})

const pwdForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const stats = reactive({
  totalScore: 0,
  continuousDays: 0,
  maxContinuousDays: 0
})

/** 将 ISO 时间字符串格式化为中文可读格式 */
function formatTime(isoStr?: string): string {
  if (!isoStr) return '-'
  try {
    const d = new Date(isoStr)
    if (isNaN(d.getTime())) return isoStr
    const pad = (n: number) => String(n).padStart(2, '0')
    return `${d.getFullYear()}年${pad(d.getMonth() + 1)}月${pad(d.getDate())}日 ${pad(d.getHours())}:${pad(d.getMinutes())}:${pad(d.getSeconds())}`
  } catch {
    return isoStr
  }
}

const roleText = computed(() => {
  switch (userStore.userInfo.role) {
    case 1:
      return '辅导员'
    case 2:
      return '管理员'
    default:
      return '学生'
  }
})

const roleBadgeClass = computed(() => {
  if (userStore.userInfo.role === 2) return 'badge-admin'
  if (userStore.userInfo.role === 1) return 'badge-teacher'
  return 'badge-student'
})

const avatarText = computed(() => {
  const name = userStore.userInfo.name
  return name ? name.charAt(0).toUpperCase() : '我'
})

// 头像为相对路径（/file/avatar/xxx.png）时拼接 /api 前缀走 vite 代理
const avatarSrc = computed(() => {
  const url = userStore.userInfo.avatarUrl
  if (!url) return ''
  return /^https?:\/\//.test(url) ? url : `/api${url}`
})

const infoRules: FormRules = {
  name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  className: [{ required: true, message: '请输入班级', trigger: 'blur' }],
  phone: [{ pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }]
}

const validateConfirm = (_rule: any, value: string, callback: (err?: Error) => void) => {
  if (value !== pwdForm.newPassword) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const pwdRules: FormRules = {
  oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '新密码长度不能少于6位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    { validator: validateConfirm, trigger: 'blur' }
  ]
}

function syncInfoForm() {
  const info = userStore.userInfo
  infoForm.name = info.name || ''
  infoForm.className = info.className || ''
  infoForm.major = info.major || ''
  infoForm.phone = info.phone || ''
}

function resetInfoForm() {
  syncInfoForm()
  infoFormRef.value?.clearValidate()
}

async function handleSaveInfo() {
  if (!infoFormRef.value) return
  try {
    await infoFormRef.value.validate()
  } catch {
    return
  }
  savingInfo.value = true
  try {
    const res = await updateUserInfo({
      name: infoForm.name,
      className: infoForm.className,
      major: infoForm.major,
      phone: infoForm.phone
    })
    userStore.updateLocalUser(res.data)
    ElMessage.success('保存成功')
  } catch {
    // 错误提示由 request.ts 统一弹出
  } finally {
    savingInfo.value = false
  }
}

async function handleChangePassword() {
  if (!pwdFormRef.value) return
  try {
    await pwdFormRef.value.validate()
  } catch {
    return
  }
  savingPwd.value = true
  try {
    await changePassword({
      oldPassword: pwdForm.oldPassword,
      newPassword: pwdForm.newPassword
    })
    ElMessage.success('密码修改成功，请使用新密码重新登录')
    // 登出并吊销旧 token，回登录页用新密码重登
    await userStore.logoutAction()
    router.push('/login')
  } catch {
    // 错误提示由 request.ts 统一弹出
  } finally {
    savingPwd.value = false
  }
}

async function customUpload(options: UploadRequestOptions) {
  const file = options.file as File
  // 客户端预校验，与后端保持一致
  if (!file) {
    ElMessage.warning('请选择图片')
    return
  }
  if (file.size > 2 * 1024 * 1024) {
    ElMessage.error('头像大小不能超过 2MB')
    options.onError(new Error('文件过大') as any)
    return
  }
  const allowTypes = ['image/jpeg', 'image/png', 'image/webp']
  if (!allowTypes.includes(file.type)) {
    ElMessage.error('仅支持 jpg/png/webp 格式图片')
    options.onError(new Error('格式不支持') as any)
    return
  }

  avatarUploading.value = true
  try {
    const res = await uploadAvatar(file)
    const url = res.data.url
    // 立即持久化新头像地址，保证刷新后仍可见
    const updateRes = await updateUserInfo({ avatarUrl: url })
    userStore.updateLocalUser(updateRes.data)
    ElMessage.success('头像更新成功')
    options.onSuccess(res)
  } catch (err) {
    options.onError(err as any)
  } finally {
    avatarUploading.value = false
  }
}

function showComingSoon() {
  ElMessage.info('功能开发中，敬请期待')
}

onMounted(async () => {
  // 拉取最新用户信息与统计，并行以减少首屏等待
  const tasks: Promise<unknown>[] = []
  tasks.push(
    userStore.fetchUserInfo().then((info) => {
      if (info) syncInfoForm()
    })
  )
  tasks.push(
    getUserStats()
      .then((res) => {
        stats.totalScore = res.data.totalScore ?? 0
        stats.continuousDays = res.data.continuousDays ?? 0
        stats.maxContinuousDays = res.data.maxContinuousDays ?? 0
      })
      .catch(() => {
        // 统计接口失败时回退使用 store 中的值
        stats.totalScore = userStore.userInfo.totalScore || 0
        stats.continuousDays = userStore.userInfo.continuousDays || 0
        stats.maxContinuousDays = userStore.userInfo.maxContinuousDays || 0
      })
  )
  await Promise.all(tasks)
})
</script>

<style scoped>
.profile-page {
  max-width: 1100px;
  margin: 0 auto;
  padding-bottom: 40px;
}

/* ========== 顶部卡片 ========== */
.profile-header {
  background: linear-gradient(135deg, #f0faf8 0%, #e6fdf6 40%, #f5fffe 100%);
  border-radius: var(--radius-lg);
  border: 1px solid rgba(0, 201, 167, 0.1);
  padding: 36px 40px 28px;
  margin-bottom: 24px;
}

.header-content {
  display: flex;
  align-items: center;
  gap: 36px;
  margin-bottom: 28px;
}

/* 头像区域 */
.avatar-section {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12px;
  flex-shrink: 0;
}

.avatar-ring {
  padding: 4px;
  border-radius: 50%;
  background: linear-gradient(135deg, rgba(0,201,167,0.2), rgba(0,230,191,0.1));
}

.avatar {
  position: relative;
  width: 88px;
  height: 88px;
  border-radius: 50%;
  background: var(--primary-gradient);
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  overflow: hidden;
  cursor: pointer;
  box-shadow: 0 4px 16px rgba(0, 201, 167, 0.25);
  transition: transform 0.3s;
}

.avatar:hover {
  transform: scale(1.05);
}

.avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  display: block;
}

.avatar-text {
  font-size: 32px;
  font-weight: 700;
}

.avatar-mask {
  position: absolute;
  inset: 0;
  background: rgba(0, 0, 0, 0.5);
  color: white;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 4px;
  font-size: 11px;
  opacity: 0;
  transition: opacity 0.3s;
  border-radius: 50%;
}

.avatar:hover .avatar-mask {
  opacity: 1;
}

.upload-btn {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  border: 1px solid rgba(0, 201, 167, 0.3);
  background: rgba(255,255,255,0.8);
  color: var(--primary-dark);
  border-radius: var(--radius-full);
  padding: 5px 14px;
  font-size: 12px;
  cursor: pointer;
  transition: all 0.25s;
  backdrop-filter: blur(4px);
}

.upload-btn:hover:not(:disabled) {
  background: var(--primary-color);
  color: white;
  border-color: var(--primary-color);
  box-shadow: 0 2px 8px rgba(0, 201, 167, 0.3);
}

.upload-btn:disabled {
  cursor: not-allowed;
  opacity: 0.5;
}

/* 用户信息区域 */
.info-section {
  flex: 1;
  min-width: 0;
}

.name-row {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 10px;
}

.user-name {
  font-size: 24px;
  font-weight: 700;
  color: var(--text-primary);
  letter-spacing: 0.5px;
}

.role-badge {
  display: inline-flex;
  align-items: center;
  padding: 2px 10px;
  border-radius: var(--radius-full);
  font-size: 12px;
  font-weight: 500;
  letter-spacing: 0.3px;
}

.badge-student {
  background: rgba(0, 201, 167, 0.1);
  color: var(--primary-dark);
}

.badge-teacher {
  background: rgba(64, 158, 255, 0.1);
  color: #409eff;
}

.badge-admin {
  background: rgba(103, 194, 58, 0.1);
  color: #67c23a;
}

.meta-row {
  display: flex;
  align-items: center;
  gap: 8px;
  color: var(--text-secondary);
  font-size: 14px;
  flex-wrap: wrap;
}

.meta-item {
  display: inline-flex;
  align-items: center;
  gap: 4px;
}

.meta-item svg {
  opacity: 0.5;
}

.meta-dot {
  width: 3px;
  height: 3px;
  border-radius: 50%;
  background: var(--text-light);
  flex-shrink: 0;
}

/* 统计卡片 */
.stats-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 16px;
}

.stat-card {
  background: rgba(255, 255, 255, 0.7);
  border-radius: var(--radius-md);
  padding: 20px 16px;
  text-align: center;
  border: 1px solid rgba(0, 201, 167, 0.08);
  transition: all 0.25s;
  backdrop-filter: blur(4px);
}

.stat-card:hover {
  background: rgba(255, 255, 255, 0.9);
  transform: translateY(-2px);
  box-shadow: 0 4px 16px rgba(0, 201, 167, 0.1);
}

.stat-icon {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 40px;
  height: 40px;
  border-radius: 12px;
  margin-bottom: 10px;
}

.stat-icon.score {
  background: rgba(0, 201, 167, 0.1);
  color: var(--primary-color);
}

.stat-icon.streak {
  background: rgba(255, 152, 0, 0.1);
  color: #ff9800;
}

.stat-icon.best {
  background: rgba(233, 30, 99, 0.1);
  color: #e91e63;
}

.stat-num {
  font-size: 28px;
  font-weight: 800;
  color: var(--text-primary);
  line-height: 1.2;
  margin-bottom: 4px;
}

.stat-text {
  font-size: 12px;
  color: var(--text-placeholder);
  white-space: nowrap;
}

/* ========== 主体内容 ========== */
.profile-body {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 20px;
}

.section-card {
  background: var(--bg-card);
  border-radius: var(--radius-lg);
  padding: 28px;
  box-shadow: var(--shadow-sm);
  transition: box-shadow 0.3s;
}

.section-card:hover {
  box-shadow: var(--shadow-md);
}

.section-head {
  display: flex;
  align-items: flex-start;
  gap: 14px;
  margin-bottom: 24px;
}

.section-head h2 {
  font-size: 16px;
  font-weight: 650;
  color: var(--text-primary);
  line-height: 1.4;
}

.section-icon {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 36px;
  height: 36px;
  border-radius: 10px;
  background: rgba(0, 201, 167, 0.1);
  color: var(--primary-color);
  flex-shrink: 0;
}

.section-icon.lock {
  background: rgba(255, 152, 0, 0.1);
  color: #ff9800;
}

.section-icon.info {
  background: rgba(64, 158, 255, 0.1);
  color: #409eff;
}

.section-icon.setting {
  background: rgba(103, 194, 58, 0.1);
  color: #67c23a;
}

.section-sub {
  font-size: 13px;
  color: var(--text-placeholder);
  margin-top: 2px;
}

/* ========== 表单 ========== */
.profile-form {
  max-width: 100%;
}

.form-actions {
  margin-top: 8px;
  margin-bottom: 0;
}

.required-star {
  color: #f56c6c;
  position: absolute;
  right: 100%;
  top: 50%;
  transform: translateY(-50%);
  margin-right: 2px;
}

.label-text {
  position: relative;
  display: inline-block;
}

/* 确保所有表单项 label 样式一致，必填项无额外内边距 */
.profile-form :deep(.el-form-item__label) {
  position: relative;
  padding-left: 0 !important;
  padding-right: 12px !important;
  text-align: right;
}
.profile-form :deep(.el-form-item.is-required .el-form-item__label) {
  padding-left: 0 !important;
}

/* ========== 账号信息列表 ========== */
.info-list {
  display: flex;
  flex-direction: column;
}

.info-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 14px 0;
  border-bottom: 1px dashed var(--border-light);
}

.info-row:last-child {
  border-bottom: none;
  padding-bottom: 0;
}

.info-left {
  display: flex;
  align-items: center;
  gap: 8px;
  color: var(--text-secondary);
  font-size: 13px;
}

.info-left svg {
  opacity: 0.5;
}

.info-value {
  color: var(--text-primary);
  font-size: 13px;
  font-family: 'SF Mono', 'Consolas', 'Monaco', monospace;
  letter-spacing: 0.3px;
}

/* ========== 设置按钮 ========== */
.setting-actions {
  display: flex;
  gap: 12px;
}

.setting-btn {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 9px 18px;
  border: 1px solid var(--border-color);
  border-radius: var(--radius-sm);
  background: white;
  color: var(--text-secondary);
  font-size: 13px;
  cursor: pointer;
  transition: all 0.25s;
}

.setting-btn:hover {
  color: var(--primary-color);
  border-color: var(--primary-color);
  background: rgba(0, 201, 167, 0.04);
  box-shadow: 0 2px 8px rgba(0, 201, 167, 0.12);
}

/* ========== 响应式 ========== */
@media (max-width: 860px) {
  .profile-header {
    padding: 28px 20px 22px;
  }

  .header-content {
    flex-direction: column;
    align-items: center;
    text-align: center;
    gap: 20px;
  }

  .meta-row {
    justify-content: center;
  }

  .stats-grid {
    grid-template-columns: repeat(3, 1fr);
    gap: 10px;
  }

  .stat-card {
    padding: 14px 8px;
  }

  .stat-num {
    font-size: 22px;
  }

  .profile-body {
    grid-template-columns: 1fr;
  }

  .user-name {
    font-size: 20px;
  }
}

/* 头像预览弹窗 */
.avatar-preview-mask {
  position: fixed;
  inset: 0;
  background: rgba(0, 0, 0, 0.75);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 9999;
  animation: fadeIn 0.2s ease;
}

@keyframes fadeIn {
  from { opacity: 0; }
  to { opacity: 1; }
}

.avatar-preview-content {
  position: relative;
  max-width: 80vw;
  max-height: 80vh;
}

.preview-image {
  max-width: 80vw;
  max-height: 80vh;
  border-radius: 12px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.3);
  object-fit: contain;
}

.preview-placeholder {
  width: 300px;
  height: 300px;
  border-radius: 50%;
  background: var(--primary-gradient);
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-size: 96px;
  font-weight: 700;
}

.preview-close {
  position: absolute;
  top: -16px;
  right: -16px;
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background: white;
  border: none;
  color: var(--text-primary);
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.2);
  transition: transform 0.2s;
}

.preview-close:hover {
  transform: scale(1.1);
}
</style>
