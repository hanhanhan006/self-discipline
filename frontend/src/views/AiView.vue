<template>
  <div class="ai-page">
    <div class="page-header">
      <h1>AI 助手</h1>
    </div>

    <div class="ai-layout">
      <!-- 对话区 -->
      <div class="chat-section">
        <div class="chat-card">
          <div class="chat-header">
            <div class="ai-info">
              <div class="ai-avatar">
                <svg viewBox="0 0 24 24" width="24" height="24" fill="none" stroke="currentColor" stroke-width="2">
                  <circle cx="12" cy="12" r="10"/>
                  <path d="M12 8v8"/>
                  <path d="M8 12h8"/>
                </svg>
              </div>
              <div class="ai-status">
                <span class="ai-name">自律助手</span>
                <span class="status-dot"></span>
              </div>
            </div>
            <button class="clear-btn" @click="clearChat">清空对话</button>
          </div>

          <div class="chat-messages" ref="messagesContainer">
            <div v-for="message in messages" :key="message.id" :class="['message', message.role]">
              <div class="message-avatar" v-if="message.role === 'ai'">
                <svg viewBox="0 0 24 24" width="20" height="20" fill="none" stroke="currentColor" stroke-width="2">
                  <circle cx="12" cy="12" r="10"/>
                  <path d="M12 8v8"/>
                  <path d="M8 12h8"/>
                </svg>
              </div>
              <div class="message-content">
                <div class="message-bubble" v-html="message.content"></div>
                <span class="message-time">{{ message.time }}</span>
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
            <button class="send-btn" @click="sendMessage" :disabled="!inputMessage.trim()">
              <svg viewBox="0 0 24 24" width="20" height="20" fill="none" stroke="currentColor" stroke-width="2">
                <line x1="22" y1="2" x2="11" y2="13"/>
                <polygon points="22 2 15 22 11 13 2 9 22 2"/>
              </svg>
            </button>
          </div>
        </div>
      </div>

      <!-- 功能区 -->
      <div class="functions-section">
        <!-- 快捷功能 -->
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
                  <polyline points="10 9 9 9 8 9"/>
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

        <!-- 知识库 -->
        <div class="function-card">
          <h3>知识库</h3>
          <div class="upload-area">
            <svg viewBox="0 0 24 24" width="32" height="32" fill="none" stroke="var(--text-placeholder)" stroke-width="1.5">
              <path d="M21 15v4a2 2 0 01-2 2H5a2 2 0 01-2-2v-4"/>
              <polyline points="17 8 12 3 7 8"/>
              <line x1="12" y1="3" x2="12" y2="15"/>
            </svg>
            <p>拖拽或点击上传文档</p>
            <span>支持 PDF、Word 格式</span>
          </div>
          
          <div class="doc-list">
            <div v-for="doc in documents" :key="doc.id" class="doc-item">
              <div class="doc-icon">
                <svg viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="currentColor" stroke-width="2">
                  <path d="M14 2H6a2 2 0 00-2 2v16a2 2 0 002 2h12a2 2 0 002-2V8z"/>
                  <polyline points="14 2 14 8 20 8"/>
                </svg>
              </div>
              <span class="doc-name">{{ doc.name }}</span>
              <button class="delete-btn">×</button>
            </div>
          </div>
        </div>

        <!-- 最近对话 -->
        <div class="function-card">
          <h3>最近对话</h3>
          <div class="history-list">
            <div v-for="item in chatHistory" :key="item.id" class="history-item">
              <span class="history-text">{{ item.text }}</span>
              <span class="history-time">{{ item.time }}</span>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, nextTick } from 'vue'

const inputMessage = ref('')
const messagesContainer = ref<HTMLElement | null>(null)

const messages = ref([
  { 
    id: 1, 
    role: 'ai', 
    content: '你好！我是你的自律助手 ✨<br><br>我可以帮你：<br>• 生成个性化自律计划<br>• 分析打卡数据<br>• 提供学习建议<br><br>有什么可以帮你的吗？',
    time: '10:30'
  }
])

const documents = ref([
  { id: 1, name: '考研英语词汇.pdf' },
  { id: 2, name: '高数复习笔记.docx' }
])

const chatHistory = ref([
  { id: 1, text: '帮我制定考研复习计划', time: '昨天' },
  { id: 2, text: '分析我本周的打卡情况', time: '3天前' }
])

const sendMessage = () => {
  if (!inputMessage.value.trim()) return
  
  messages.value.push({
    id: messages.value.length + 1,
    role: 'user',
    content: inputMessage.value,
    time: new Date().toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
  })
  
  const userMsg = inputMessage.value
  inputMessage.value = ''
  
  // 模拟AI回复
  setTimeout(() => {
    messages.value.push({
      id: messages.value.length + 1,
      role: 'ai',
      content: `收到你的问题："${userMsg}"<br><br>我正在为你分析中，请稍候...`,
      time: new Date().toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
    })
    scrollToBottom()
  }, 1000)
  
  scrollToBottom()
}

const scrollToBottom = () => {
  nextTick(() => {
    if (messagesContainer.value) {
      messagesContainer.value.scrollTop = messagesContainer.value.scrollHeight
    }
  })
}

const clearChat = () => {
  messages.value = [{
    id: 1,
    role: 'ai',
    content: '对话已清空，有什么可以帮你的吗？',
    time: new Date().toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
  }]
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
</script>

<style scoped>
.ai-page {
  max-width: 1200px;
  margin: 0 auto;
}

.page-header {
  margin-bottom: 24px;
}

.page-header h1 {
  font-size: var(--font-size-2xl);
  font-weight: 600;
  color: var(--text-primary);
}

.ai-layout {
  display: grid;
  grid-template-columns: 1fr 320px;
  gap: 24px;
}

/* 对话区 */
.chat-card {
  background: white;
  border-radius: var(--radius-md);
  box-shadow: var(--shadow-sm);
  display: flex;
  flex-direction: column;
  height: 600px;
}

.chat-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 20px;
  border-bottom: 1px solid var(--border-light);
}

.ai-info {
  display: flex;
  align-items: center;
  gap: 12px;
}

.ai-avatar {
  width: 40px;
  height: 40px;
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
  color: var(--text-primary);
}

.status-dot {
  width: 8px;
  height: 8px;
  background: #00C9A7;
  border-radius: 50%;
}

.clear-btn {
  padding: 6px 12px;
  border: none;
  background: var(--bg-color);
  color: var(--text-secondary);
  border-radius: var(--radius-full);
  font-size: var(--font-size-sm);
  cursor: pointer;
}

.clear-btn:hover {
  background: var(--border-light);
}

.chat-messages {
  flex: 1;
  overflow-y: auto;
  padding: 20px;
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.message {
  display: flex;
  gap: 12px;
}

.message.user {
  flex-direction: row-reverse;
}

.message-avatar {
  width: 36px;
  height: 36px;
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
  font-size: var(--font-size-sm);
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
  padding: 12px 16px;
  border-radius: var(--radius-md);
  font-size: var(--font-size-base);
  line-height: 1.6;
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

.message-time {
  font-size: var(--font-size-xs);
  color: var(--text-placeholder);
  margin-top: 4px;
}

.chat-input {
  display: flex;
  gap: 12px;
  padding: 16px 20px;
  border-top: 1px solid var(--border-light);
}

.chat-input textarea {
  flex: 1;
  padding: 12px 16px;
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
  width: 48px;
  height: 48px;
  border-radius: 50%;
  border: none;
  background: var(--primary-gradient);
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.2s;
}

.send-btn:hover:not(:disabled) {
  transform: scale(1.05);
  box-shadow: 0 4px 12px rgba(0, 201, 167, 0.3);
}

.send-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

/* 功能区 */
.functions-section {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.function-card {
  background: white;
  border-radius: var(--radius-md);
  padding: 20px;
  box-shadow: var(--shadow-sm);
}

.function-card h3 {
  font-size: var(--font-size-md);
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: 16px;
}

.function-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
}

.function-btn {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  padding: 16px 12px;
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
  width: 48px;
  height: 48px;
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
  font-size: var(--font-size-sm);
  color: var(--text-secondary);
}

/* 上传区 */
.upload-area {
  border: 2px dashed var(--border-color);
  border-radius: var(--radius-md);
  padding: 24px;
  text-align: center;
  cursor: pointer;
  transition: all 0.2s;
  margin-bottom: 16px;
}

.upload-area:hover {
  border-color: var(--primary-color);
  background: rgba(0, 201, 167, 0.02);
}

.upload-area p {
  font-size: var(--font-size-sm);
  color: var(--text-secondary);
  margin: 8px 0 4px;
}

.upload-area span {
  font-size: var(--font-size-xs);
  color: var(--text-placeholder);
}

/* 文档列表 */
.doc-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.doc-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 12px;
  background: var(--bg-color);
  border-radius: var(--radius-sm);
}

.doc-icon {
  color: var(--primary-color);
}

.doc-name {
  flex: 1;
  font-size: var(--font-size-sm);
  color: var(--text-primary);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.delete-btn {
  width: 20px;
  height: 20px;
  border: none;
  background: transparent;
  color: var(--text-placeholder);
  font-size: 16px;
  cursor: pointer;
}

.delete-btn:hover {
  color: #FF6B6B;
}

/* 历史记录 */
.history-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.history-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px 12px;
  background: var(--bg-color);
  border-radius: var(--radius-sm);
  cursor: pointer;
  transition: background 0.2s;
}

.history-item:hover {
  background: var(--border-light);
}

.history-text {
  font-size: var(--font-size-sm);
  color: var(--text-primary);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  max-width: 180px;
}

.history-time {
  font-size: var(--font-size-xs);
  color: var(--text-placeholder);
}

@media (max-width: 900px) {
  .ai-layout {
    grid-template-columns: 1fr;
  }
  
  .chat-card {
    height: 400px;
  }
}
</style>