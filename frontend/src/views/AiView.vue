<template>
  <div class="ai-page">
    <div class="ai-layout">
      <!-- 左侧：对话列表 -->
      <div class="session-sidebar">
        <button class="new-chat-btn" @click="createNewSession">
          <svg viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" stroke-width="2">
            <line x1="12" y1="5" x2="12" y2="19"/><line x1="5" y1="12" x2="19" y2="12"/>
          </svg>
          新建对话
        </button>

        <!-- 搜索框 -->
        <div class="session-search">
          <svg viewBox="0 0 24 24" width="14" height="14" fill="none" stroke="currentColor" stroke-width="2">
            <circle cx="11" cy="11" r="8"/><line x1="21" y1="21" x2="16.65" y2="16.65"/>
          </svg>
          <input v-model="searchKeyword" type="text" placeholder="搜索对话..." class="search-input">
        </div>

        <div class="session-list">
          <div
            v-for="session in filteredSessions"
            :key="session.id"
            :class="['session-item', { active: session.id === currentSessionId }]"
            @click="switchSession(session.id)"
          >
            <svg viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="currentColor" stroke-width="2" class="session-icon">
              <path d="M21 15a2 2 0 01-2 2H7l-4 4V5a2 2 0 012-2h14a2 2 0 012 2z"/>
            </svg>
            <input
              v-if="renamingId === session.id"
              v-model="renameTitle"
              class="session-rename-input"
              @click.stop
              @keyup.enter="confirmRename(session.id)"
              @keyup.esc="cancelRename"
              @blur="confirmRename(session.id)"
            >
            <span v-else class="session-title">{{ session.title }}</span>
            <div class="session-actions">
              <button class="session-rename" @click.stop="startRename(session)" title="重命名">
                <svg viewBox="0 0 24 24" width="13" height="13" fill="none" stroke="currentColor" stroke-width="2">
                  <path d="M11 4H4a2 2 0 00-2 2v14a2 2 0 002 2h14a2 2 0 002-2v-7"/><path d="M18.5 2.5a2.121 2.121 0 013 3L12 15l-4 1 1-4 9.5-9.5z"/>
                </svg>
              </button>
              <button class="session-delete" @click.stop="removeSession(session.id)" title="删除">
                <svg viewBox="0 0 24 24" width="14" height="14" fill="none" stroke="currentColor" stroke-width="2">
                  <line x1="18" y1="6" x2="6" y2="18"/><line x1="6" y1="6" x2="18" y2="18"/>
                </svg>
              </button>
            </div>
          </div>

          <div v-if="filteredSessions.length === 0" class="session-empty">
            <span>{{ searchKeyword ? '未找到匹配的对话' : '暂无对话' }}</span>
          </div>
        </div>
      </div>

      <!-- 中间：对话区 -->
      <div class="chat-section">
        <div class="chat-card">
          <div class="chat-header">
            <div class="ai-info">
              <div class="ai-avatar">
                <svg viewBox="0 0 24 24" width="24" height="24" fill="none" stroke="currentColor" stroke-width="2">
                  <circle cx="12" cy="12" r="10"/>
                  <path d="M12 8v8"/><path d="M8 12h8"/>
                </svg>
              </div>
              <div class="ai-status">
                <span class="ai-name">自律助手</span>
                <span class="status-dot"></span>
              </div>
            </div>
            <button class="clear-btn" @click="createNewSession">新对话</button>
          </div>

          <div class="chat-messages" ref="messagesContainer">
            <div v-for="message in messages" :key="message.id" :class="['message', message.role]">
              <div class="message-avatar" v-if="message.role === 'ai'">
                <svg viewBox="0 0 24 24" width="20" height="20" fill="none" stroke="currentColor" stroke-width="2">
                  <circle cx="12" cy="12" r="10"/>
                  <path d="M12 8v8"/><path d="M8 12h8"/>
                </svg>
              </div>
              <div class="message-content">
                <div v-if="message.paused && !message.content" class="message-bubble paused-bubble">
                  <span class="paused-text">已暂停</span>
                </div>
                <div v-else-if="message.thinking && !message.content" class="message-bubble thinking-bubble">
                  <span class="thinking-text">思考中</span>
                  <span class="thinking-dots"><i></i><i></i><i></i></span>
                </div>
                <div class="message-bubble markdown-body" v-else v-html="renderMarkdown(message.content)"></div>

                <!-- AI 消息操作栏 -->
                <div v-if="message.role === 'ai' && message.content && !message.thinking && !message.isWelcome" class="message-actions">
                  <button class="msg-action-btn" @click.stop="copyMessage(message.content)" title="复制">
                    <svg viewBox="0 0 24 24" width="13" height="13" fill="none" stroke="currentColor" stroke-width="2">
                      <rect x="9" y="9" width="13" height="13" rx="2" ry="2"/><path d="M5 15H4a2 2 0 01-2-2V4a2 2 0 012-2h9a2 2 0 012 2v1"/>
                    </svg>
                    <span>复制</span>
                  </button>
                  <button class="msg-action-btn" @click.stop="regenerateMessage(message.id)" :disabled="sending" title="重新生成">
                    <svg viewBox="0 0 24 24" width="13" height="13" fill="none" stroke="currentColor" stroke-width="2">
                      <polyline points="23 4 23 10 17 10"/><path d="M20.49 15a9 9 0 11-2.12-9.36L23 10"/>
                    </svg>
                    <span>重新生成</span>
                  </button>
                </div>

              </div>
              <div class="message-avatar user" v-if="message.role === 'user'">
                <span>我</span>
              </div>
            </div>
          </div>

          <div class="chat-input">
            <textarea
              v-model="inputMessage"
              placeholder="输入你的问题..."
              @keydown.enter.exact="sendMessage"
              rows="2"
            ></textarea>
            <button
              v-if="sending"
              class="send-btn stop-btn"
              @click="stopGenerating"
              title="停止回答"
            >
              <svg viewBox="0 0 24 24" width="16" height="16" fill="currentColor">
                <rect x="6" y="6" width="12" height="12" rx="2"/>
              </svg>
            </button>
            <button v-else class="send-btn" @click="sendMessage" :disabled="!inputMessage.trim()">
              <svg viewBox="0 0 24 24" width="20" height="20" fill="none" stroke="currentColor" stroke-width="2">
                <line x1="22" y1="2" x2="11" y2="13"/>
                <polygon points="22 2 15 22 11 13 2 9 22 2"/>
              </svg>
            </button>
          </div>
        </div>
      </div>

      <!-- 右侧：功能区 -->
      <div class="functions-section">
        <div class="function-card">
          <h3>快捷功能</h3>
          <div class="function-grid">
            <button class="function-btn" @click="useFunction('plan')">
              <div class="func-icon green">
                <svg viewBox="0 0 24 24" width="24" height="24" fill="none" stroke="currentColor" stroke-width="2">
                  <path d="M14 2H6a2 2 0 00-2 2v16a2 2 0 002 2h12a2 2 0 002-2V8z"/>
                  <polyline points="14 2 14 8 20 8"/>
                  <line x1="16" y1="13" x2="8" y2="13"/>
                  <line x1="16" y1="17" x2="8" y2="17"/>
                </svg>
              </div>
              <span>生成自律计划</span>
            </button>
            <button class="function-btn" @click="useFunction('report')">
              <div class="func-icon orange">
                <svg viewBox="0 0 24 24" width="24" height="24" fill="none" stroke="currentColor" stroke-width="2">
                  <line x1="18" y1="20" x2="18" y2="10"/>
                  <line x1="12" y1="20" x2="12" y2="4"/>
                  <line x1="6" y1="20" x2="6" y2="14"/>
                </svg>
              </div>
              <span>生成自律报告</span>
            </button>
            <button class="function-btn" @click="useFunction('analyze')">
              <div class="func-icon purple">
                <svg viewBox="0 0 24 24" width="24" height="24" fill="none" stroke="currentColor" stroke-width="2">
                  <circle cx="11" cy="11" r="8"/>
                  <line x1="21" y1="21" x2="16.65" y2="16.65"/>
                </svg>
              </div>
              <span>分析完成情况</span>
            </button>
            <button class="function-btn" @click="useFunction('encourage')">
              <div class="func-icon pink">
                <svg viewBox="0 0 24 24" width="24" height="24" fill="none" stroke="currentColor" stroke-width="2">
                  <path d="M20.84 4.61a5.5 5.5 0 00-7.78 0L12 5.67l-1.06-1.06a5.5 5.5 0 00-7.78 7.78l1.06 1.06L12 21.23l7.78-7.78 1.06-1.06a5.5 5.5 0 000-7.78z"/>
                </svg>
              </div>
              <span>虚拟搭子鼓励</span>
            </button>
          </div>
        </div>

        <div class="function-card">
          <h3>知识库</h3>
          <div
            class="upload-area"
            :class="{ dragging: dragOver, uploading: uploading }"
            @click="triggerUpload"
            @dragover.prevent="dragOver = true"
            @dragleave.prevent="dragOver = false"
            @drop.prevent="onDrop"
          >
            <input
              ref="fileInput"
              type="file"
              accept=".pdf,.docx,.doc,.txt,.md"
              style="display: none"
              @change="onFileChange"
            />
            <svg v-if="!uploading" viewBox="0 0 24 24" width="32" height="32" fill="none" stroke="var(--text-placeholder)" stroke-width="1.5">
              <path d="M21 15v4a2 2 0 01-2 2H5a2 2 0 01-2-2v-4"/>
              <polyline points="17 8 12 3 7 8"/>
              <line x1="12" y1="3" x2="12" y2="15"/>
            </svg>
            <div v-else class="upload-spinner"></div>
            <p>{{ uploading ? '正在解析文档...' : (dragOver ? '松开即可上传' : '拖拽或点击上传文档') }}</p>
            <span>支持 PDF、Word、TXT 格式</span>
          </div>
          <div class="doc-list">
            <div v-for="doc in documents" :key="doc.id" class="doc-item">
              <div class="doc-icon">
                <svg viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="currentColor" stroke-width="2">
                  <path d="M14 2H6a2 2 0 00-2 2v16a2 2 0 002 2h12a2 2 0 002-2V8z"/>
                  <polyline points="14 2 14 8 20 8"/>
                </svg>
              </div>
              <span class="doc-name" :title="doc.fileName">{{ doc.fileName }}</span>
              <button class="delete-btn" @click.stop="removeDocument(doc.id)" :disabled="doc.deleting">×</button>
            </div>
            <div v-if="documents.length === 0" class="doc-empty">
              <span>暂无文档，上传后即可基于文档提问</span>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, nextTick, onMounted, onActivated, onBeforeUnmount } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { renderMarkdown } from '@/utils/markdown'
import {
  aiChatStream,
  createChatSession,
  updateChatSessionTitle,
  getChatSessionList,
  deleteChatSession,
  getChatMessages,
  saveChatMessage,
  uploadDocument,
  getDocumentList,
  deleteDocument
} from '@/api/ai'

const inputMessage = ref('')
const messagesContainer = ref<HTMLElement | null>(null)
const sending = ref(false)
let activeController: AbortController | null = null
// 当前流式回答的状态（用于停止生成）
let currentAiMsgId = 0
let currentStreamSessionId = ''
const userStore = useUserStore()

// 组件名供 App.vue 的 <keep-alive include> 匹配，使本页在路由切换时被缓存
defineOptions({ name: 'AiChat' })

/** 中断当前流式生成 */
function abortStream() {
  if (activeController) {
    activeController.abort()
    activeController = null
  }
  sending.value = false
  currentAiMsgId = 0
  currentStreamSessionId = ''
}

// 会话管理
const sessions = ref<any[]>([])
const currentSessionId = ref('')

// 会话搜索
const searchKeyword = ref('')
const filteredSessions = computed(() => {
  if (!searchKeyword.value.trim()) return sessions.value
  const kw = searchKeyword.value.toLowerCase()
  return sessions.value.filter(s => (s.title || '').toLowerCase().includes(kw))
})

// 会话重命名
const renamingId = ref('')
const renameTitle = ref('')

function startRename(session: any) {
  renamingId.value = session.id
  renameTitle.value = session.title
}

function confirmRename(sessionId: string) {
  if (renamingId.value !== sessionId) return
  const newTitle = renameTitle.value.trim()
  const session = sessions.value.find(s => s.id === sessionId)
  if (newTitle && session && newTitle !== session.title) {
    session.title = newTitle
    if (!isTempSession(sessionId)) {
      updateChatSessionTitle(sessionId, newTitle).catch(() => {})
    }
  }
  renamingId.value = ''
  renameTitle.value = ''
}

function cancelRename() {
  renamingId.value = ''
  renameTitle.value = ''
}

// 本地临时会话前缀：未发送消息的会话不会保存到后端
const TEMP_PREFIX = 'temp_'
const isTempSession = (id: string) => id.startsWith(TEMP_PREFIX)

// 标题取提问内容，过长截断加省略号
const makeTitle = (text: string) => (text.length > 20 ? text.slice(0, 20) + '...' : text)

const welcomeMessage = () => ({
  id: Date.now(),
  role: 'ai',
  isWelcome: true,
  content: '你好！我是你的自律助手 ✨\n\n我可以帮你：\n• 生成个性化自律计划\n• 分析打卡数据\n• 提供学习建议\n\n有什么可以帮你的吗？'
})

// 当前对话消息
const messages = ref<any[]>([])

// 知识库文档
const documents = ref<any[]>([])
const uploading = ref(false)
const dragOver = ref(false)
const fileInput = ref<HTMLInputElement | null>(null)
const ALLOWED_DOC_EXT = ['pdf', 'docx', 'doc', 'txt', 'md']

// 组件首次进入时挂载一次（之后被 keep-alive 缓存）：加载会话列表并开启新对话
onMounted(async () => {
  await loadSessions()
  createNewSession()
})

// 从其他模块切回时（keep-alive 激活）：组件实例、消息与流式回答全程保留，只需回到底部
onActivated(() => {
  scrollToBottom()
})

// 仅在组件被真正销毁时（如退出登录释放缓存）中断流式请求，避免连接泄漏；
// 路由切换到其他模块只触发 deactivate、不会走到这里，因此 AI 回答不会中断
onBeforeUnmount(() => {
  abortStream()
})

async function loadSessions() {
  try {
    const result = await getChatSessionList()
    if (result && result.data) {
      sessions.value = result.data
    }
  } catch (e) {
    console.error('获取会话列表失败:', e)
  }
  await loadDocuments()
}

function createNewSession() {
  abortStream()

  // 仅本地创建临时会话，发送首条消息后才持久化到后端
  const localSession = { id: TEMP_PREFIX + Date.now(), title: '新对话' }
  sessions.value.unshift(localSession)
  currentSessionId.value = localSession.id
  messages.value = [welcomeMessage()]
}

async function switchSession(sessionId: string) {
  abortStream()

  currentSessionId.value = sessionId
  messages.value = []

  // 本地临时会话没有历史消息
  if (isTempSession(sessionId)) {
    messages.value = [welcomeMessage()]
    return
  }

  try {
    const result = await getChatMessages(sessionId)
    if (result && result.data) {
      messages.value = result.data.map((msg: any) => ({
        id: msg.id,
        role: msg.role === 'assistant' ? 'ai' : msg.role,
        content: msg.content,
        time: msg.createdAt
          ? new Date(msg.createdAt).toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
          : ''
      }))
    }
  } catch (e) {
    console.error('加载消息失败:', e)
  }

  if (messages.value.length === 0) {
    messages.value = [welcomeMessage()]
  }

  scrollToBottom()
}

async function removeSession(sessionId: string) {
  const session = sessions.value.find(s => s.id === sessionId)
  if (!session) return
  try {
    await ElMessageBox.confirm(
      `确定要删除对话「${session.title}」吗？删除后不可恢复。`,
      '删除确认',
      {
        confirmButtonText: '确定删除',
        cancelButtonText: '取消',
        type: 'warning',
        confirmButtonClass: 'el-button--danger'
      }
    )
  } catch {
    return
  }
  try {
    // 临时会话未保存到后端，无需调用删除接口
    if (!isTempSession(sessionId)) {
      await deleteChatSession(sessionId)
    }
    sessions.value = sessions.value.filter(s => s.id !== sessionId)
    if (currentSessionId.value === sessionId) {
      if (sessions.value.length > 0) {
        await switchSession(sessions.value[0].id)
      } else {
        createNewSession()
      }
    }
  } catch (e) {
    console.error('删除会话失败:', e)
  }
}

// 将临时会话持久化到后端，返回真实会话ID
async function persistSession(tempId: string, title: string): Promise<string | null> {
  try {
    const result = await createChatSession({ title })
    if (result && result.data) {
      const real = result.data
      const idx = sessions.value.findIndex(s => s.id === tempId)
      if (idx !== -1) {
        sessions.value.splice(idx, 1, real)
      } else {
        sessions.value.unshift(real)
      }
      currentSessionId.value = real.id
      return real.id
    }
  } catch (e) {
    console.error('保存会话失败:', e)
  }
  return null
}

const sendMessage = async () => {
  if (!inputMessage.value.trim() || sending.value) return
  const userContent = inputMessage.value

  // 没有当前会话时先本地创建
  if (!currentSessionId.value) {
    createNewSession()
  }

  messages.value.push({
    id: Date.now(),
    role: 'user',
    content: userContent
  })
  inputMessage.value = ''
  sending.value = true
  scrollToBottom()

  // 标题取本次提问内容
  const title = makeTitle(userContent)
  let sessionId = currentSessionId.value

  if (isTempSession(sessionId)) {
    // 首条消息：将临时会话持久化到后端，标题即为该提问
    const persisted = await persistSession(sessionId, title)
    if (!persisted) {
      sending.value = false
      return
    }
    sessionId = persisted
    // 等待持久化期间用户可能已点停止
    if (!sending.value) return
  } else {
    // 已有会话：标题更新为最后一次提问
    const session = sessions.value.find(s => s.id === sessionId)
    if (session) session.title = title
    updateChatSessionTitle(sessionId, title).catch(() => {})
  }

  // 保存用户消息到后端
  saveChatMessage(sessionId, { role: 'user', content: userContent }).catch(() => {})

  // 当前会话置顶
  const idx = sessions.value.findIndex(s => s.id === sessionId)
  if (idx > 0) {
    const [session] = sessions.value.splice(idx, 1)
    sessions.value.unshift(session)
  }

  // 添加AI占位（显示思考中动画）
  const aiMsgId = Date.now() + 1
  messages.value.push({
    id: aiMsgId,
    role: 'ai',
    content: '',
    thinking: true
  })
  currentAiMsgId = aiMsgId
  currentStreamSessionId = sessionId
  scrollToBottom()

  let fullContent = ''

  activeController = aiChatStream(
    { message: userContent, sessionId, userId: userStore.userInfo.id },
    (chunk) => {
      const idx = messages.value.findIndex(m => m.id === aiMsgId)
      if (idx !== -1) {
        fullContent += chunk
        // 实时渲染：显示纯文本用于累积，渲染时转 HTML
        messages.value[idx].content = fullContent
        messages.value[idx].thinking = false
        scrollToBottom()
      }
    },
    () => {
      activeController = null
      sending.value = false
      currentAiMsgId = 0
      currentStreamSessionId = ''
      // 保存AI回复到后端（存原始 Markdown 文本，展示时转换）
      if (fullContent) {
        saveChatMessage(sessionId, { role: 'assistant', content: fullContent }).catch(() => {})
      }
      scrollToBottom()
    },
    (err) => {
      console.error('AI流式请求失败：', err)
      const idx = messages.value.findIndex(m => m.id === aiMsgId)
      if (idx !== -1) {
        messages.value[idx].content = '抱歉，AI服务暂时不可用，请稍后再试。'
        messages.value[idx].thinking = false
      }
      activeController = null
      sending.value = false
    }
  )
}

// 停止AI生成
const stopGenerating = () => {
  if (activeController) {
    activeController.abort()
    activeController = null
  }
  sending.value = false

  const idx = messages.value.findIndex(m => m.id === currentAiMsgId)
  if (idx !== -1) {
    const msg = messages.value[idx]
    msg.thinking = false
    msg.paused = !!msg.content
    if (msg.content) {
      saveChatMessage(currentStreamSessionId, { role: 'assistant', content: msg.content }).catch(() => {})
    }
  }
  currentAiMsgId = 0
  currentStreamSessionId = ''
}

// 复制消息内容
async function copyMessage(content: string) {
  try {
    await navigator.clipboard.writeText(content)
    ElMessage.success('已复制到剪贴板')
  } catch {
    const textarea = document.createElement('textarea')
    textarea.value = content
    document.body.appendChild(textarea)
    textarea.select()
    document.execCommand('copy')
    document.body.removeChild(textarea)
    ElMessage.success('已复制到剪贴板')
  }
}

// 重新生成 AI 回答
function regenerateMessage(aiMsgId: number) {
  if (sending.value) return
  const aiIdx = messages.value.findIndex(m => m.id === aiMsgId)
  if (aiIdx === -1) return
  // 找到该 AI 消息前一条用户消息
  let userMsg: any = null
  for (let i = aiIdx - 1; i >= 0; i--) {
    if (messages.value[i].role === 'user') {
      userMsg = messages.value[i]
      break
    }
  }
  if (!userMsg) {
    ElMessage.warning('未找到对应的用户提问')
    return
  }
  // 删除该 AI 消息后重新发送
  messages.value.splice(aiIdx, 1)
  inputMessage.value = userMsg.content
  sendMessage()
}

const scrollToBottom = () => {
  nextTick(() => {
    if (messagesContainer.value) {
      messagesContainer.value.scrollTop = messagesContainer.value.scrollHeight
    }
  })
}

const useFunction = (type: string) => {
  const prompts: Record<string, string> = {
    plan: '请帮我生成一份自律打卡计划',
    report: '请生成我最近的自律分析报告',
    analyze: '请分析我最近的任务完成情况',
    encourage: '请给我一些鼓励和建议'
  }
  inputMessage.value = prompts[type] || ''
}

// ===== 知识库 =====
async function loadDocuments() {
  try {
    const result = await getDocumentList()
    if (result && result.data) {
      documents.value = result.data
    }
  } catch (e) {
    console.error('获取文档列表失败:', e)
  }
}

function triggerUpload() {
  if (uploading.value) return
  fileInput.value?.click()
}

function onFileChange(e: Event) {
  const input = e.target as HTMLInputElement
  if (input.files && input.files.length > 0) {
    uploadFile(input.files[0])
  }
  input.value = ''
}

function onDrop(e: DragEvent) {
  dragOver.value = false
  if (uploading.value) return
  const files = e.dataTransfer?.files
  if (files && files.length > 0) {
    uploadFile(files[0])
  }
}

async function uploadFile(file: File) {
  if (uploading.value) return
  const ext = file.name.split('.').pop()?.toLowerCase() || ''
  if (!ALLOWED_DOC_EXT.includes(ext)) {
    ElMessage.warning('仅支持 PDF、Word、TXT、MD 格式')
    return
  }
  uploading.value = true
  try {
    await uploadDocument(file, userStore.userInfo.id)
    ElMessage.success('文档上传成功')
    await loadDocuments()
  } catch (e) {
    console.error('上传文档失败:', e)
  } finally {
    uploading.value = false
  }
}

async function removeDocument(id: number) {
  const doc = documents.value.find(d => d.id === id)
  if (!doc || doc.deleting) return
  try {
    await ElMessageBox.confirm(
      `确定要删除文档「${doc.fileName}」吗？删除后不可恢复。`,
      '删除确认',
      {
        confirmButtonText: '确定删除',
        cancelButtonText: '取消',
        type: 'warning',
        confirmButtonClass: 'el-button--danger'
      }
    )
  } catch {
    return
  }
  doc.deleting = true
  try {
    await deleteDocument(id)
    documents.value = documents.value.filter(d => d.id !== id)
    ElMessage.success('文档已删除')
  } catch (e) {
    console.error('删除文档失败:', e)
    doc.deleting = false
  }
}
</script>

<style scoped>
.ai-page {
  max-width: 1400px;
  margin: 0 auto;
}

.ai-layout {
  display: grid;
  grid-template-columns: 240px 1fr 320px;
  gap: 20px;
  height: calc(100vh - 80px);
}

/* ===== 左侧会话列表 ===== */
.session-sidebar {
  background: white;
  border-radius: var(--radius-md);
  box-shadow: var(--shadow-sm);
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.new-chat-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  margin: 12px;
  padding: 10px 16px;
  border: 1px solid var(--border-color);
  border-radius: var(--radius-md);
  background: white;
  color: var(--text-primary);
  font-size: var(--font-size-sm);
  cursor: pointer;
  transition: all 0.2s;
}

.new-chat-btn:hover {
  border-color: var(--primary-color);
  color: var(--primary-color);
  background: rgba(0, 201, 167, 0.04);
}

.session-search {
  display: flex;
  align-items: center;
  gap: 6px;
  margin: 0 12px 8px;
  padding: 6px 10px;
  border: 1px solid var(--border-color);
  border-radius: var(--radius-sm);
  background: var(--bg-color);
  color: var(--text-placeholder);
}
.session-search .search-input {
  flex: 1;
  border: none;
  outline: none;
  background: transparent;
  font-size: var(--font-size-sm);
  color: var(--text-primary);
}
.session-search .search-input::placeholder {
  color: var(--text-placeholder);
}

.session-list {
  flex: 1;
  overflow-y: auto;
  padding: 0 8px 8px;
}

.session-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 12px;
  border-radius: var(--radius-sm);
  cursor: pointer;
  transition: background 0.15s;
  position: relative;
}

.session-item:hover {
  background: var(--bg-color);
}

.session-item.active {
  background: rgba(0, 201, 167, 0.08);
  color: var(--primary-color);
}

.session-icon {
  flex-shrink: 0;
  color: var(--text-placeholder);
}

.session-item.active .session-icon {
  color: var(--primary-color);
}

.session-title {
  flex: 1;
  font-size: var(--font-size-sm);
  color: var(--text-primary);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.session-item.active .session-title {
  color: var(--primary-color);
  font-weight: 500;
}

.session-actions {
  display: flex;
  align-items: center;
  gap: 2px;
  margin-left: auto;
  flex-shrink: 0;
}
.session-rename {
  opacity: 0;
  width: 22px;
  height: 22px;
  border: none;
  background: transparent;
  color: var(--text-placeholder);
  cursor: pointer;
  border-radius: 4px;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.15s;
}
.session-rename:hover {
  background: rgba(0, 201, 167, 0.1);
  color: var(--primary-color);
}
.session-rename-input {
  flex: 1;
  min-width: 0;
  padding: 4px 6px;
  border: 1px solid var(--primary-color);
  border-radius: 4px;
  font-size: var(--font-size-sm);
  outline: none;
  background: white;
}

.session-delete {
  opacity: 0;
  width: 22px;
  height: 22px;
  border: none;
  background: transparent;
  color: var(--text-placeholder);
  cursor: pointer;
  border-radius: 4px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  transition: all 0.15s;
}

.session-item:hover .session-delete {
  opacity: 1;
}

.session-delete:hover {
  color: #FF6B6B;
  background: rgba(255, 107, 107, 0.1);
}

.session-empty {
  text-align: center;
  padding: 40px 0;
  color: var(--text-placeholder);
  font-size: var(--font-size-sm);
}

/* ===== 中间对话区 ===== */
.chat-section {
  height: 100%;
  min-height: 0;
}

.chat-card {
  background: white;
  border-radius: var(--radius-md);
  box-shadow: var(--shadow-sm);
  display: flex;
  flex-direction: column;
  height: 100%;
  min-height: 0;
  overflow: hidden;
}

.chat-header {
  flex-shrink: 0;
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 14px 20px;
  border-bottom: 1px solid var(--border-light);
}

.ai-info {
  display: flex;
  align-items: center;
  gap: 10px;
}

.ai-avatar {
  width: 36px;
  height: 36px;
  background: var(--primary-gradient);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
}

.ai-status {
  display: flex;
  align-items: center;
  gap: 8px;
}

.ai-name {
  font-weight: 600;
  font-size: var(--font-size-base);
  color: var(--text-primary);
}

.status-dot {
  width: 8px;
  height: 8px;
  background: #00C9A7;
  border-radius: 50%;
}

.clear-btn {
  padding: 5px 12px;
  border: 1px solid var(--border-color);
  background: white;
  color: var(--text-secondary);
  border-radius: var(--radius-full);
  font-size: var(--font-size-xs);
  cursor: pointer;
  transition: all 0.2s;
}

.clear-btn:hover {
  border-color: var(--primary-color);
  color: var(--primary-color);
}

.chat-messages {
  flex: 1;
  min-height: 0;
  overflow-y: auto;
  overflow-x: hidden;
  padding: 20px;
  display: flex;
  flex-direction: column;
  gap: 16px;
  scroll-behavior: smooth;
}

.message {
  display: flex;
  gap: 10px;
}

.message.user {
  flex-direction: row-reverse;
}

.message-avatar {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.message-avatar:not(.user) {
  background: var(--primary-gradient);
  color: white;
}

.message-avatar.user {
  background: #409EFF;
  color: white;
  font-size: 12px;
}

.message-content {
  max-width: 70%;
  display: flex;
  flex-direction: column;
}

.message.user .message-content {
  align-items: flex-end;
}

.message-bubble {
  padding: 10px 14px;
  border-radius: var(--radius-md);
  font-size: var(--font-size-sm);
  line-height: 1.7;
  word-break: break-word;
}

.message-actions {
  display: flex;
  gap: 8px;
  margin-top: 6px;
  padding-left: 4px;
}
.msg-action-btn {
  display: flex;
  align-items: center;
  gap: 4px;
  padding: 3px 8px;
  border: 1px solid var(--border-color);
  border-radius: var(--radius-sm);
  background: white;
  color: var(--text-placeholder);
  font-size: 11px;
  cursor: pointer;
  transition: all 0.15s;
}
.msg-action-btn:hover:not(:disabled) {
  border-color: var(--primary-color);
  color: var(--primary-color);
  background: rgba(0, 201, 167, 0.04);
}
.msg-action-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.message.ai .message-bubble {
  background: var(--bg-color);
  color: var(--text-primary);
  border-top-left-radius: 4px;
}

.message.user .message-bubble {
  background: var(--primary-color);
  color: white;
  border-top-right-radius: 4px;
}

/* 思考中动画 */
.thinking-bubble {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  color: var(--text-secondary);
}

/* 已暂停 */
.paused-bubble {
  display: inline-flex;
  align-items: center;
  color: var(--text-secondary);
  opacity: 0.7;
}

.paused-text {
  font-size: var(--font-size-sm);
}

.thinking-text {
  font-size: var(--font-size-sm);
}

.thinking-dots {
  display: inline-flex;
  align-items: center;
  gap: 4px;
}

.thinking-dots i {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: var(--primary-color);
  display: inline-block;
  animation: dotBounce 1.2s ease-in-out infinite;
}

.thinking-dots i:nth-child(2) {
  animation-delay: 0.2s;
}

.thinking-dots i:nth-child(3) {
  animation-delay: 0.4s;
}

@keyframes dotBounce {
  0%, 60%, 100% {
    transform: translateY(0);
    opacity: 0.35;
  }
  30% {
    transform: translateY(-4px);
    opacity: 1;
  }
}

.chat-input {
  flex-shrink: 0;
  display: flex;
  gap: 10px;
  padding: 14px 20px;
  border-top: 1px solid var(--border-light);
}

.chat-input textarea {
  flex: 1;
  padding: 10px 14px;
  border: 1px solid var(--border-color);
  border-radius: var(--radius-md);
  font-size: var(--font-size-base);
  resize: none;
  outline: none;
  font-family: inherit;
}

.chat-input textarea:focus {
  border-color: var(--primary-color);
}

.send-btn {
  width: 44px;
  height: 44px;
  border-radius: 50%;
  border: none;
  background: var(--primary-gradient);
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.2s;
  flex-shrink: 0;
}

.send-btn:hover:not(:disabled) {
  transform: scale(1.05);
  box-shadow: 0 4px 12px rgba(0, 201, 167, 0.3);
}

.send-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.send-btn.stop-btn {
  background: #FF6B6B;
  animation: pulse 1.5s ease-in-out infinite;
}

.send-btn.stop-btn:hover {
  transform: scale(1.05);
  box-shadow: 0 4px 12px rgba(255, 107, 107, 0.35);
}

@keyframes pulse {
  0%, 100% {
    box-shadow: 0 0 0 0 rgba(255, 107, 107, 0.4);
  }
  50% {
    box-shadow: 0 0 0 6px rgba(255, 107, 107, 0);
  }
}

/* ===== 右侧功能区 ===== */
.functions-section {
  display: flex;
  flex-direction: column;
  gap: 16px;
  min-height: 0;
  overflow-y: auto;
}

.function-card {
  background: white;
  border-radius: var(--radius-md);
  padding: 16px;
  box-shadow: var(--shadow-sm);
}

.function-card h3 {
  font-size: var(--font-size-sm);
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: 12px;
}

.function-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 10px;
}

.function-btn {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6px;
  padding: 14px 10px;
  border: 1px solid var(--border-color);
  border-radius: var(--radius-md);
  background: white;
  cursor: pointer;
  transition: all 0.2s;
}

.function-btn:hover {
  border-color: var(--primary-color);
  background: rgba(0, 201, 167, 0.02);
}

.func-icon {
  width: 40px;
  height: 40px;
  border-radius: var(--radius-md);
  display: flex;
  align-items: center;
  justify-content: center;
}

.func-icon.green { background: rgba(0, 201, 167, 0.1); color: #00C9A7; }
.func-icon.orange { background: rgba(255, 165, 0, 0.1); color: #FFA500; }
.func-icon.purple { background: rgba(153, 102, 255, 0.1); color: #9966FF; }
.func-icon.pink { background: rgba(255, 107, 107, 0.1); color: #FF6B6B; }

.function-btn span {
  font-size: var(--font-size-xs);
  color: var(--text-secondary);
}

.upload-area {
  border: 2px dashed var(--border-color);
  border-radius: var(--radius-md);
  padding: 20px;
  text-align: center;
  cursor: pointer;
  transition: all 0.2s;
  margin-bottom: 12px;
}

.upload-area:hover {
  border-color: var(--primary-color);
  background: rgba(0, 201, 167, 0.02);
}

.upload-area.dragging {
  border-color: var(--primary-color);
  background: rgba(0, 201, 167, 0.06);
}

.upload-area.uploading {
  cursor: wait;
  opacity: 0.8;
}

.upload-spinner {
  width: 26px;
  height: 26px;
  border: 3px solid rgba(0, 201, 167, 0.2);
  border-top-color: var(--primary-color);
  border-radius: 50%;
  margin: 3px 0;
  animation: spin 0.8s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.doc-empty {
  text-align: center;
  padding: 8px 0 2px;
  font-size: 11px;
  color: var(--text-placeholder);
}

.delete-btn:disabled {
  opacity: 0.4;
  cursor: not-allowed;
}

.upload-area p {
  font-size: var(--font-size-sm);
  color: var(--text-secondary);
  margin: 6px 0 2px;
}

.upload-area span {
  font-size: 11px;
  color: var(--text-placeholder);
}

.doc-list {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.doc-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 10px;
  background: var(--bg-color);
  border-radius: var(--radius-sm);
}

.doc-icon { color: var(--primary-color); }

.doc-name {
  flex: 1;
  font-size: var(--font-size-xs);
  color: var(--text-primary);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.delete-btn {
  width: 18px;
  height: 18px;
  border: none;
  background: transparent;
  color: var(--text-placeholder);
  font-size: 14px;
  cursor: pointer;
}

.delete-btn:hover { color: #FF6B6B; }

/* ===== Markdown 渲染样式 ===== */
:deep(.markdown-body) {
  font-size: 14px;
  line-height: 1.8;
  color: var(--text-regular, #4a5568);
  word-break: break-word;
  overflow-wrap: anywhere;
}
:deep(.markdown-body) > :first-child { margin-top: 0; }
:deep(.markdown-body) > :last-child { margin-bottom: 0; }

:deep(.markdown-body) h1,
:deep(.markdown-body) h2,
:deep(.markdown-body) h3,
:deep(.markdown-body) h4,
:deep(.markdown-body) h5,
:deep(.markdown-body) h6 {
  margin: 18px 0 10px;
  font-weight: 600;
  color: var(--text-primary);
  line-height: 1.45;
}
:deep(.markdown-body) .md-h1 { font-size: 19px; }
:deep(.markdown-body) .md-h2 {
  font-size: 16.5px;
  padding-left: 9px;
  border-left: 3px solid var(--primary-color);
}
:deep(.markdown-body) .md-h3 { font-size: 15px; }
:deep(.markdown-body) .md-h3::before {
  content: '';
  display: inline-block;
  width: 6px;
  height: 6px;
  margin-right: 7px;
  border-radius: 50%;
  background: var(--primary-color);
  vertical-align: middle;
}
:deep(.markdown-body) .md-h4 { font-size: 14px; }
:deep(.markdown-body) .md-h5,
:deep(.markdown-body) .md-h6 { font-size: 13.5px; }

:deep(.markdown-body) p {
  margin: 8px 0;
  line-height: 1.8;
}

:deep(.markdown-body) strong {
  font-weight: 600;
  color: var(--text-primary);
}

:deep(.markdown-body) em {
  font-style: italic;
  color: var(--text-secondary);
}

:deep(.markdown-body) del {
  color: var(--text-placeholder);
}

:deep(.markdown-body) .md-ul,
:deep(.markdown-body) .md-ol {
  margin: 8px 0;
  padding-left: 4px;
  list-style: none;
}
:deep(.markdown-body) .md-ol { counter-reset: md-ol; }

:deep(.markdown-body) .md-ul li,
:deep(.markdown-body) .md-ol li {
  position: relative;
  margin: 6px 0;
  padding-left: 18px;
  line-height: 1.75;
}
:deep(.markdown-body) .md-ul li::before {
  content: '';
  position: absolute;
  left: 3px;
  top: 10px;
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: var(--primary-color);
}
:deep(.markdown-body) .md-ol li {
  counter-increment: md-ol;
  padding-left: 24px;
}
:deep(.markdown-body) .md-ol li::before {
  content: counter(md-ol);
  position: absolute;
  left: 0;
  top: 2px;
  min-width: 17px;
  height: 17px;
  line-height: 17px;
  text-align: center;
  font-size: 11px;
  font-weight: 600;
  color: #fff;
  background: var(--primary-color);
  border-radius: 50%;
}

:deep(.markdown-body) .md-code-block {
  background: #f6f8fa;
  border: 1px solid var(--border-light);
  border-radius: var(--radius-sm);
  padding: 12px 16px;
  margin: 10px 0;
  overflow-x: auto;
  font-family: 'SF Mono', 'Consolas', 'Monaco', monospace;
  font-size: 13px;
  line-height: 1.6;
  color: var(--text-primary);
}

:deep(.markdown-body) .md-inline-code {
  background: rgba(0, 201, 167, 0.08);
  color: var(--primary-color);
  padding: 2px 6px;
  border-radius: 4px;
  font-family: 'SF Mono', 'Consolas', 'Monaco', monospace;
  font-size: 13px;
}

:deep(.markdown-body) .md-blockquote {
  border-left: 3px solid var(--primary-color);
  padding: 8px 16px;
  margin: 10px 0;
  background: rgba(0, 201, 167, 0.04);
  border-radius: 0 var(--radius-sm) var(--radius-sm) 0;
  color: var(--text-secondary);
  font-style: italic;
}

:deep(.markdown-body) .md-link {
  color: var(--primary-color);
  text-decoration: none;
  border-bottom: 1px solid transparent;
  transition: border-color 0.2s;
}
:deep(.markdown-body) .md-link:hover {
  border-bottom-color: var(--primary-color);
}

:deep(.markdown-body) .md-hr {
  border: none;
  border-top: 1px solid var(--border-light);
  margin: 16px 0;
}

:deep(.markdown-body) .md-table {
  width: 100%;
  border-collapse: collapse;
  margin: 12px 0;
  font-size: 13px;
  border: 1px solid var(--border-color);
  border-radius: var(--radius-sm);
  overflow: hidden;
}

:deep(.markdown-body) .md-table th {
  background: rgba(0, 201, 167, 0.06);
  font-weight: 600;
  text-align: left;
  padding: 8px 12px;
  border: 1px solid var(--border-color);
  white-space: nowrap;
}

:deep(.markdown-body) .md-table td {
  padding: 7px 12px;
  border: 1px solid var(--border-color);
}

:deep(.markdown-body) .md-table tr:nth-child(even) {
  background: var(--bg-color);
}

/* 方块符号 → 可视化进度条 */
:deep(.markdown-body) .md-bar {
  display: inline-block;
  width: 100px;
  height: 8px;
  background: #e9ecef;
  border-radius: 4px;
  overflow: hidden;
  vertical-align: middle;
  margin: 0 4px;
}

:deep(.markdown-body) .md-bar-fill {
  display: block;
  height: 100%;
  background: linear-gradient(90deg, var(--primary-color), #36d1dc);
  border-radius: 4px;
}

@media (max-width: 1100px) {
  .ai-layout {
    grid-template-columns: 200px 1fr;
  }
  .functions-section {
    display: none;
  }
}

@media (max-width: 700px) {
  .ai-layout {
    grid-template-columns: 1fr;
  }
  .session-sidebar {
    display: none;
  }
}
</style>
