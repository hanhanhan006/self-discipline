import { get, post, sse } from './request'

// AI对话（同步）
export function aiChatSync(data: { message: string; sessionId?: string }) {
  return post('/ai/chat/sync', data)
}

// AI对话（流式）
export function aiChatStream(data: { message: string; sessionId?: string }, onMessage: (event: MessageEvent) => void) {
  return sse('/ai/chat/stream', data, onMessage)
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
export function uploadDocument(file: File) {
  const formData = new FormData()
  formData.append('file', file)
  return post('/ai/document/upload', formData, {
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

// 获取文档列表
export function getDocumentList() {
  return get('/ai/document/list')
}

// 删除文档
export function deleteDocument(id: number) {
  return get(`/ai/document/delete/${id}`)
}

// 知识库问答
export function knowledgeBaseQuery(data: { question: string; documentId?: number }) {
  return post('/ai/knowledge/query', data)
}