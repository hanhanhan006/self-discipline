import axios from 'axios'
import type { AxiosInstance, AxiosRequestConfig, AxiosResponse } from 'axios'
import { ElMessage } from 'element-plus'

// 创建axios实例
const service: AxiosInstance = axios.create({
  baseURL: '/api', // api的base_url
  timeout: 15000 // 请求超时时间
})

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

// 封装SSE流式请求
export function sse(url: string, data?: any, onMessage?: (event: MessageEvent) => void): EventSource {
  const token = localStorage.getItem('token')
  const params = new URLSearchParams()
  if (data) {
    Object.keys(data).forEach(key => {
      params.append(key, data[key])
    })
  }
  
  const eventSource = new EventSource(`${url}?${params.toString()}&token=${token}`)
  
  if (onMessage) {
    eventSource.onmessage = onMessage
  }
  
  eventSource.onerror = (error) => {
    console.error('SSE错误：', error)
    eventSource.close()
  }
  
  return eventSource
}

export default service