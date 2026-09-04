<template>
  <div class="login-page">
    <!-- 左侧装饰区 -->
    <div class="login-left">
      <div class="brand">
        <div class="brand-icon">
          <svg viewBox="0 0 24 24" width="36" height="36" fill="none" stroke="currentColor" stroke-width="2">
            <circle cx="12" cy="12" r="10"/>
            <path d="M12 6v6l4 2"/>
          </svg>
        </div>
        <div class="brand-text">
          <span class="brand-name">自律打卡</span>
          <span class="brand-slogan">日为朝夜为暮，朝暮与你相伴</span>
        </div>
      </div>

      <div class="login-hero">
        <h1>欢迎来到<br>自律打卡系统</h1>
        <p>让每一次打卡，都成为成长的见证</p>
      </div>

      <!-- 装饰元素 -->
      <div class="decoration">
        <div class="deco-circle circle-1"></div>
        <div class="deco-circle circle-2"></div>
        <div class="deco-circle circle-3"></div>
        <div class="deco-wave"></div>
      </div>
    </div>

    <!-- 右侧表单区 -->
    <div class="login-right">
      <div class="login-form-wrapper">
        <h2>{{ isRegister ? '注册' : '登录' }}</h2>
        <p class="login-hint">{{ isRegister ? '填写信息完成注册' : '未注册用户可点击下方注册按钮' }}</p>

        <form class="login-form" @submit.prevent="handleSubmit">
          <div class="form-group">
            <div class="input-wrapper">
              <svg class="input-icon" viewBox="0 0 24 24" width="20" height="20" fill="none" stroke="currentColor" stroke-width="1.8">
                <rect x="3" y="4" width="18" height="18" rx="2" ry="2"/>
                <line x1="16" y1="2" x2="16" y2="6"/>
                <line x1="8" y1="2" x2="8" y2="6"/>
                <line x1="3" y1="10" x2="21" y2="10"/>
              </svg>
              <input
                v-model="form.studentId"
                type="text"
                placeholder="学号"
                class="form-input"
              >
            </div>
          </div>

          <!-- 注册时显示姓名 -->
          <div v-if="isRegister" class="form-group">
            <div class="input-wrapper">
              <svg class="input-icon" viewBox="0 0 24 24" width="20" height="20" fill="none" stroke="currentColor" stroke-width="1.8">
                <path d="M20 21v-2a4 4 0 00-4-4H8a4 4 0 00-4 4v2"/>
                <circle cx="12" cy="7" r="4"/>
              </svg>
              <input
                v-model="form.name"
                type="text"
                placeholder="姓名"
                class="form-input"
              >
            </div>
          </div>

          <div class="form-group">
            <div class="input-wrapper">
              <svg class="input-icon" viewBox="0 0 24 24" width="20" height="20" fill="none" stroke="currentColor" stroke-width="1.8">
                <rect x="3" y="11" width="18" height="11" rx="2" ry="2"/>
                <path d="M7 11V7a5 5 0 0110 0v4"/>
              </svg>
              <input
                v-model="form.password"
                :type="showPassword ? 'text' : 'password'"
                placeholder="密码（至少6位）"
                class="form-input has-suffix"
              >
              <button type="button" class="password-toggle" @click="showPassword = !showPassword" :title="showPassword ? '隐藏密码' : '显示密码'">
                <svg v-if="showPassword" viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" stroke-width="1.8">
                  <path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z"/>
                  <circle cx="12" cy="12" r="3"/>
                </svg>
                <svg v-else viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" stroke-width="1.8">
                  <path d="M17.94 17.94A10.07 10.07 0 0112 20c-7 0-11-8-11-8a18.45 18.45 0 015.06-5.94M9.9 4.24A9.12 9.12 0 0112 4c7 0 11 8 11 8a18.5 18.5 0 01-2.16 3.19m-6.72-1.07a3 3 0 11-4.24-4.24"/>
                  <line x1="1" y1="1" x2="23" y2="23"/>
                </svg>
              </button>
            </div>
          </div>

          <!-- 注册时显示确认密码 -->
          <div v-if="isRegister" class="form-group">
            <div class="input-wrapper">
              <svg class="input-icon" viewBox="0 0 24 24" width="20" height="20" fill="none" stroke="currentColor" stroke-width="1.8">
                <rect x="3" y="11" width="18" height="11" rx="2" ry="2"/>
                <path d="M7 11V7a5 5 0 0110 0v4"/>
              </svg>
              <input
                v-model="form.confirmPassword"
                :type="showConfirmPassword ? 'text' : 'password'"
                placeholder="确认密码"
                class="form-input has-suffix"
              >
              <button type="button" class="password-toggle" @click="showConfirmPassword = !showConfirmPassword" :title="showConfirmPassword ? '隐藏密码' : '显示密码'">
                <svg v-if="showConfirmPassword" viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" stroke-width="1.8">
                  <path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z"/>
                  <circle cx="12" cy="12" r="3"/>
                </svg>
                <svg v-else viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" stroke-width="1.8">
                  <path d="M17.94 17.94A10.07 10.07 0 0112 20c-7 0-11-8-11-8a18.45 18.45 0 015.06-5.94M9.9 4.24A9.12 9.12 0 0112 4c7 0 11 8 11 8a18.5 18.5 0 01-2.16 3.19m-6.72-1.07a3 3 0 11-4.24-4.24"/>
                  <line x1="1" y1="1" x2="23" y2="23"/>
                </svg>
              </button>
            </div>
          </div>

          <button type="submit" class="login-btn" :disabled="loading">
            <span v-if="!loading">{{ isRegister ? '注册' : '登录' }}</span>
            <span v-else class="loading-dots">
              <span></span><span></span><span></span>
            </span>
          </button>
        </form>

        <!-- 切换登录/注册 -->
        <div class="switch-mode">
          <span>{{ isRegister ? '已有账号？' : '没有账号？' }}</span>
          <button type="button" class="switch-btn" @click="toggleMode">
            {{ isRegister ? '去登录' : '立即注册' }}
          </button>
        </div>

        <div class="login-footer">
          <div class="divider">
            <span>其他登录方式</span>
          </div>
          <div class="social-login">
            <button class="social-btn wechat" title="微信登录" @click="handleSocialLogin">
              <svg viewBox="0 0 24 24" width="24" height="24" fill="currentColor">
                <path d="M8.691 2.188C3.891 2.188 0 5.476 0 9.53c0 2.212 1.17 4.203 3.002 5.55a.59.59 0 01.213.665l-.39 1.48c-.019.07-.048.141-.048.213 0 .163.13.295.29.295a.326.326 0 00.167-.054l1.903-1.114a.864.864 0 01.717-.098 10.16 10.16 0 002.837.403c.276 0 .543-.027.811-.05-.857-2.578.157-4.972 1.932-6.446 1.703-1.415 3.882-1.98 5.853-1.838-.576-3.583-4.196-6.348-8.596-6.348zM5.785 5.991c.642 0 1.162.529 1.162 1.18a1.17 1.17 0 01-1.162 1.178A1.17 1.17 0 014.623 7.17c0-.651.52-1.18 1.162-1.18zm5.813 0c.642 0 1.162.529 1.162 1.18a1.17 1.17 0 01-1.162 1.178 1.17 1.17 0 01-1.162-1.178c0-.651.52-1.18 1.162-1.18zm3.048 3.095c-1.903-.088-3.827.525-5.328 1.756-1.585 1.29-2.635 3.16-2.635 5.07 0 1.91 1.05 3.78 2.635 5.07 1.501 1.231 3.425 1.844 5.328 1.756.917.043 1.853.043 2.77 0 1.903.088 3.827-.525 5.328-1.756 1.585-1.29 2.635-3.16 2.635-5.07 0-1.91-1.05-3.78-2.635-5.07-1.501-1.231-3.425-1.844-5.328-1.756zm-2.505 3.18c.535 0 .969.44.969.982a.976.976 0 01-.969.983.976.976 0 01-.969-.983c0-.542.434-.982.97-.982zm4.94 0c.535 0 .969.44.969.982a.976.976 0 01-.969.983.976.976 0 01-.969-.983c0-.542.434-.982.97-.982z"/>
              </svg>
            </button>
            <button class="social-btn phone" title="手机号登录" @click="handleSocialLogin">
              <svg viewBox="0 0 24 24" width="24" height="24" fill="none" stroke="currentColor" stroke-width="1.8">
                <rect x="5" y="2" width="14" height="20" rx="2" ry="2"/>
                <line x1="12" y1="18" x2="12.01" y2="18"/>
              </svg>
            </button>
            <button class="social-btn apple" title="Apple登录" @click="handleSocialLogin">
              <svg viewBox="0 0 24 24" width="24" height="24" fill="currentColor">
                <path d="M18.71 19.5c-.83 1.24-1.71 2.45-3.05 2.47-1.34.03-1.77-.79-3.29-.79-1.53 0-2 .77-3.27.82-1.31.05-2.3-1.32-3.14-2.53C4.25 17 2.94 12.45 4.7 9.39c.87-1.52 2.43-2.48 4.12-2.51 1.28-.02 2.5.87 3.29.87.78 0 2.26-1.07 3.8-.91.65.03 2.47.26 3.64 1.98-.09.06-2.17 1.28-2.15 3.81.03 3.02 2.65 4.03 2.68 4.04-.03.07-.42 1.44-1.38 2.83M13 3.5c.73-.83 1.94-1.46 2.94-1.5.13 1.17-.34 2.35-1.04 3.19-.69.85-1.83 1.51-2.95 1.42-.15-1.15.41-2.35 1.05-3.11z"/>
              </svg>
            </button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { register as registerApi } from '@/api/auth'

const router = useRouter()
const userStore = useUserStore()
const loading = ref(false)
const isRegister = ref(false)
const showPassword = ref(false)
const showConfirmPassword = ref(false)

const form = reactive({
  studentId: '',
  name: '',
  password: '',
  confirmPassword: ''
})

/** 切换登录/注册模式，清空表单 */
function toggleMode() {
  isRegister.value = !isRegister.value
  form.studentId = ''
  form.name = ''
  form.password = ''
  form.confirmPassword = ''
}

/** 表单校验，返回错误信息或空字符串 */
function validate(): string {
  if (!form.studentId.trim()) return '请输入学号'
  if (!form.password) return '请输入密码'
  if (form.password.length < 6) return '密码长度不能少于6位'
  if (isRegister.value) {
    if (!form.name.trim()) return '请输入姓名'
    if (!form.confirmPassword) return '请确认密码'
    if (form.confirmPassword !== form.password) return '两次输入的密码不一致'
  }
  return ''
}

/** 提交：根据模式走登录或注册 */
async function handleSubmit() {
  const err = validate()
  if (err) {
    ElMessage.warning(err)
    return
  }

  loading.value = true

  try {
    if (isRegister.value) {
      // 注册：先调注册接口，再自动登录
      await registerApi({
        studentId: form.studentId.trim(),
        name: form.name.trim(),
        password: form.password
      })
      ElMessage.success('注册成功，正在自动登录...')
      // 注册成功后用同一账号密码登录获取 token
      await userStore.loginAction(form.studentId.trim(), form.password)
      router.push('/')
    } else {
      // 登录
      await userStore.loginAction(form.studentId.trim(), form.password)
      ElMessage.success('登录成功，欢迎回来！')
      router.push('/')
    }
  } catch {
    // 错误提示已由 request.ts 统一弹出
  } finally {
    loading.value = false
  }
}

const handleSocialLogin = () => {
  ElMessage.info('暂未开放，敬请期待')
}
</script>

<style scoped>
.login-page {
  display: flex;
  min-height: 100vh;
  background: white;
}

/* 左侧装饰区 */
.login-left {
  flex: 1;
  background: linear-gradient(135deg, #00C9A7 0%, #00E6BF 50%, #7DFFCB 100%);
  display: flex;
  flex-direction: column;
  padding: 40px;
  position: relative;
  overflow: hidden;
}

.brand {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: auto;
  position: relative;
  z-index: 1;
}

.brand-icon {
  width: 56px;
  height: 56px;
  background: white;
  border-radius: var(--radius-md);
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--primary-color);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.brand-text {
  display: flex;
  flex-direction: column;
}

.brand-name {
  font-size: var(--font-size-xl);
  font-weight: 600;
  color: white;
}

.brand-slogan {
  font-size: var(--font-size-sm);
  color: rgba(255, 255, 255, 0.8);
}

.login-hero {
  position: relative;
  z-index: 1;
  margin-bottom: auto;
}

.login-hero h1 {
  font-size: 42px;
  font-weight: 700;
  color: white;
  line-height: 1.3;
  margin-bottom: 16px;
}

.login-hero p {
  font-size: var(--font-size-md);
  color: rgba(255, 255, 255, 0.9);
}

/* 装饰元素 */
.decoration {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  height: 300px;
  pointer-events: none;
}

.deco-circle {
  position: absolute;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.1);
}

.circle-1 {
  width: 200px;
  height: 200px;
  bottom: -50px;
  left: -50px;
}

.circle-2 {
  width: 150px;
  height: 150px;
  bottom: 50px;
  left: 150px;
}

.circle-3 {
  width: 100px;
  height: 100px;
  bottom: 100px;
  left: 80px;
}

.deco-wave {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  height: 150px;
  background: white;
  clip-path: ellipse(80% 100% at 100% 100%);
}

/* 右侧登录区 */
.login-right {
  width: 480px;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px;
}

.login-form-wrapper {
  width: 100%;
  max-width: 360px;
}

.login-form-wrapper h2 {
  font-size: var(--font-size-2xl);
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: 8px;
}

.login-hint {
  font-size: var(--font-size-sm);
  color: var(--text-placeholder);
  margin-bottom: 32px;
}

/* 表单样式 */
.form-group {
  margin-bottom: 20px;
}

.input-wrapper {
  position: relative;
  display: flex;
  align-items: center;
}

.input-icon {
  position: absolute;
  left: 16px;
  color: var(--text-placeholder);
}

.form-input {
  width: 100%;
  padding: 16px 16px 16px 48px;
  border: 1px solid var(--border-color);
  border-radius: var(--radius-md);
  font-size: var(--font-size-base);
  color: var(--text-primary);
  background: var(--bg-color);
  transition: all 0.3s;
  outline: none;
}

.form-input:focus {
  border-color: var(--primary-color);
  background: white;
  box-shadow: 0 0 0 3px rgba(0, 201, 167, 0.1);
}

.form-input::placeholder {
  color: var(--text-placeholder);
}

/* 密码框有后缀按钮时，右侧留出空间 */
.form-input.has-suffix {
  padding-right: 48px;
}

/* 密码显示/隐藏切换按钮 */
.password-toggle {
  position: absolute;
  right: 14px;
  top: 50%;
  transform: translateY(-50%);
  background: none;
  border: none;
  padding: 4px;
  cursor: pointer;
  color: var(--text-placeholder);
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 4px;
  transition: color 0.2s;
}
.password-toggle:hover {
  color: var(--primary-color);
}
.password-toggle:focus {
  outline: none;
}

/* 登录/注册按钮 */
.login-btn {
  width: 100%;
  padding: 16px;
  border: none;
  border-radius: var(--radius-md);
  background: var(--primary-gradient);
  color: white;
  font-size: var(--font-size-md);
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s;
  margin-top: 8px;
}

.login-btn:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 8px 20px rgba(0, 201, 167, 0.35);
}

.login-btn:disabled {
  opacity: 0.7;
  cursor: not-allowed;
}

/* 加载动画 */
.loading-dots {
  display: flex;
  gap: 4px;
  justify-content: center;
}

.loading-dots span {
  width: 8px;
  height: 8px;
  background: white;
  border-radius: 50%;
  animation: bounce 0.6s infinite alternate;
}

.loading-dots span:nth-child(2) { animation-delay: 0.2s; }
.loading-dots span:nth-child(3) { animation-delay: 0.4s; }

@keyframes bounce {
  to { transform: translateY(-8px); opacity: 0.5; }
}

/* 切换登录/注册 */
.switch-mode {
  text-align: center;
  margin-top: 20px;
  font-size: var(--font-size-sm);
  color: var(--text-secondary);
}

.switch-btn {
  color: var(--primary-color);
  font-weight: 600;
  cursor: pointer;
  background: none;
  border: none;
  outline: none;
  padding: 0 4px;
  font-size: inherit;
  transition: opacity 0.2s;
}

.switch-btn:hover {
  opacity: 0.8;
}

/* 底部 */
.login-footer {
  margin-top: 36px;
}

.divider {
  display: flex;
  align-items: center;
  margin-bottom: 24px;
}

.divider::before,
.divider::after {
  content: '';
  flex: 1;
  height: 1px;
  background: var(--border-color);
}

.divider span {
  padding: 0 16px;
  font-size: var(--font-size-sm);
  color: var(--text-placeholder);
}

.social-login {
  display: flex;
  justify-content: center;
  gap: 24px;
}

.social-btn {
  width: 56px;
  height: 56px;
  border-radius: 50%;
  border: 1px solid var(--border-color);
  background: white;
  color: var(--text-secondary);
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.3s;
}

.social-btn:hover {
  border-color: var(--primary-color);
  color: var(--primary-color);
  transform: translateY(-2px);
  box-shadow: var(--shadow-md);
}

.social-btn.wechat:hover { color: #07C160; border-color: #07C160; }
.social-btn.phone:hover { color: #FFA500; border-color: #FFA500; }
.social-btn.apple:hover { color: #333; border-color: #333; }

/* 响应式 */
@media (max-width: 900px) {
  .login-left {
    display: none;
  }

  .login-right {
    width: 100%;
  }
}
</style>
