import axios from 'axios'
import type { AxiosInstance, AxiosRequestConfig } from 'axios'
import { ElMessage } from 'element-plus'

// 创建axios实例
const service: AxiosInstance = axios.create({
  baseURL: '/api', // api的base_url
  timeout: 15000 // 请求超时时间
})

// 清除登录态并跳转登录页
function clearAuthAndRedirect() {
  localStorage.removeItem('token')
  localStorage.removeItem('userInfo')
  if (!window.location.pathname.startsWith('/login')) {
    window.location.href = '/login'
  }
}

// 请求拦截器
service.interceptors.request.use(
  (config) => {
    // 在请求发送之前添加token
    const token = localStorage.getItem('token')
    if (token) {
      config.headers['Authorization'] = `Bearer ${token}`
    }
    return config
  },
  (error) => {
    console.error('请求错误：', error)
    return Promise.reject(error)
  }
)

// 响应拦截器
service.interceptors.response.use(
  (response) => {
    const res = response.data
    // 这里可以根据后端返回的状态码进行判断
    if (res.code !== 200) {
      ElMessage.error(res.message || '请求失败')
      return Promise.reject(new Error(res.message || '请求失败'))
    }
    return res
  },
  (error) => {
    console.error('响应错误：', error)
    const status = error.response?.status
    // 401：登录态失效（token 过期/被吊销/未携带），清除本地登录态并跳转登录页
    if (status === 401) {
      clearAuthAndRedirect()
      ElMessage.error('登录已过期，请重新登录')
      return Promise.reject(error)
    }
    // 403：权限不足，不清除登录态，只提示
    if (status === 403) {
      ElMessage.error('权限不足，无法执行此操作')
      return Promise.reject(error)
    }
    ElMessage.error(error.message || '网络错误')
    return Promise.reject(error)
  }
)

// 封装get请求
export function get(url: string, params?: any, config?: AxiosRequestConfig): Promise<any> {
  return service.get(url, { params, ...config })
}

// 封装post请求
export function post(url: string, data?: any, config?: AxiosRequestConfig): Promise<any> {
  return service.post(url, data, config)
}

// 封装put请求
export function put(url: string, data?: any, config?: AxiosRequestConfig): Promise<any> {
  return service.put(url, data, config)
}

// 封装delete请求
export function del(url: string, params?: any, config?: AxiosRequestConfig): Promise<any> {
  return service.delete(url, { params, ...config })
}

// 从 SSE 行中提取 content，兼容多种格式
function extractContent(line: string): string | null {
  let payload = line

  // 去掉 SSE data: 前缀
  if (payload.startsWith('data:')) {
    payload = payload.slice(5)
    if (payload.startsWith(' ')) payload = payload.slice(1)
  }

  if (payload === '[DONE]') return null

  // 尝试解析 JSON
  try {
    const parsed = JSON.parse(payload)
    if (parsed.content !== undefined) return parsed.content
    if (typeof parsed === 'string') return parsed
  } catch {
    // 解析失败，返回原始文本（过滤掉明显非内容的行）
  }

  // 跳过空行、分隔符等
  if (!payload || payload === '---' || payload.startsWith('event:') || payload.startsWith('id:')) {
    return null
  }

  return payload
}

// 封装SSE流式请求（使用fetch支持POST）
export function sse(
  url: string,
  data?: any,
  onMessage?: (content: string) => void,
  onDone?: () => void,
  onError?: (err: any) => void
): AbortController {
  const controller = new AbortController()
  const token = localStorage.getItem('token')

  const fullUrl = `/api${url}`

  fetch(fullUrl, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      ...(token ? { 'Authorization': `Bearer ${token}` } : {})
    },
    body: data ? JSON.stringify(data) : undefined,
    signal: controller.signal
  }).then(async (response) => {
    // SSE 请求也处理 401：登录态失效时清除登录态并跳转
    if (response.status === 401) {
      clearAuthAndRedirect()
      ElMessage.error('登录已过期，请重新登录')
      throw new Error('未授权')
    }
    if (!response.ok) {
      const errText = await response.text()
      throw new Error(`HTTP ${response.status}: ${errText}`)
    }
    const reader = response.body!.getReader()
    const decoder = new TextDecoder()
    let buffer = ''

    while (true) {
      const { done, value } = await reader.read()
      if (done) break

      buffer += decoder.decode(value, { stream: true })
      const lines = buffer.split('\n')
      buffer = lines.pop() || ''

      for (const line of lines) {
        const trimmed = line.trim()
        if (!trimmed) continue

        if (trimmed === '[DONE]' || trimmed === 'data: [DONE]' || trimmed === 'data:[DONE]') {
          onDone?.()
          return
        }

        const content = extractContent(trimmed)
        if (content !== null) {
          onMessage?.(content)
        }
      }
    }
    onDone?.()
  }).catch((err) => {
    if (err.name !== 'AbortError') {
      console.error('SSE请求失败：', err)
      onError?.(err)
    }
  })

  return controller
}

export default service
