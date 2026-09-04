import { get, post, put, del, sse } from './request'

// ========== 对话会话管理 ==========

// 创建新会话
export function createChatSession(data?: { title?: string }) {
  return post('/ai/chat/session/create', data || {})
}

// 更新会话标题
export function updateChatSessionTitle(sessionId: string, title: string) {
  return put(`/ai/chat/session/${sessionId}/title`, { title })
}

// 获取会话列表
export function getChatSessionList() {
  return get('/ai/chat/session/list')
}

// 删除会话
export function deleteChatSession(sessionId: string) {
  return del(`/ai/chat/session/${sessionId}`)
}

// 获取会话消息
export function getChatMessages(sessionId: string) {
  return get(`/ai/chat/session/${sessionId}/messages`)
}

// 保存消息
export function saveChatMessage(sessionId: string, data: { role: string; content: string }) {
  return post(`/ai/chat/session/${sessionId}/message/save`, data)
}

// ========== AI对话 ==========

// AI对话（同步）
export function aiChatSync(data: { message: string; sessionId?: string }) {
  return post('/ai/chat/sync', data)
}

// AI对话（流式）
export function aiChatStream(
  data: { message: string; sessionId?: string; userId?: number },
  onMessage: (content: string) => void,
  onDone?: () => void,
  onError?: (err: any) => void
): AbortController {
  return sse('/ai/chat/stream', data, onMessage, onDone, onError)
}

// AI生成自律计划
export function generatePlan(data: { keywords: string }) {
  return post('/ai/plan/generate', data)
}

// AI生成自律报告
export function generateReport() {
  return post('/ai/report/generate')
}

// AI分析任务完成情况
export function analyzeTask() {
  return post('/ai/task/analyze')
}

// AI虚拟搭子鼓励
export function getEncouragement() {
  return post('/ai/encouragement')
}

// 上传文档到知识库
export function uploadDocument(file: File, userId?: number) {
  const formData = new FormData()
  formData.append('file', file)
  if (userId && userId > 0) {
    formData.append('userId', String(userId))
  }
  return post('/ai/document/upload', formData, {
    headers: {
      'Content-Type': 'multipart/form-data'
    },
    timeout: 300000
  })
}

// 获取文档列表
export function getDocumentList() {
  return get('/ai/document/list')
}

// 删除文档
export function deleteDocument(id: number) {
  return del(`/ai/document/delete/${id}`)
}

// 知识库问答
export function knowledgeBaseQuery(data: { question: string; documentId?: number }) {
  return post('/ai/knowledge/query', data)
}