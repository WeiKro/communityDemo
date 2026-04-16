import axios from 'axios'
import type { AxiosInstance, AxiosRequestConfig, AxiosResponse } from 'axios'
import { ElMessage } from 'element-plus'

// 响应数据类型
export interface ApiResponse<T = any> {
  code: number
  msg: string
  data: T
}

// 创建axios实例
const service: AxiosInstance = axios.create({
  // 开发环境使用代理，生产环境使用完整URL
  baseURL: import.meta.env.DEV ? '/api' : 'http://localhost:8080/api',
  timeout: 10000, // 请求超时时间
  headers: {
    'Content-Type': 'application/json;charset=UTF-8'
  }
})

// 请求拦截器
service.interceptors.request.use(
  (config) => {
    // 从localStorage获取token
    const token = localStorage.getItem('token')
    if (token) {
      // 调试：检查token
      console.log('请求携带token:', token.substring(0, 20) + '...')
      config.headers.Authorization = `Bearer ${token}`
    } else {
      console.warn('未找到token，请先登录')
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
  (response: AxiosResponse): any => {
    const res = response.data as ApiResponse
    
    // 如果返回的状态码不是200，说明接口请求失败
    if (res.code !== 200) {
      console.error('接口错误：', res.msg || '未知错误')
      
      // 401: 未授权，跳转到登录页
      if (res.code === 401) {
        console.error('401错误详情:', res.msg)
        ElMessage.error(res.msg || '登录已过期，请重新登录')
        localStorage.removeItem('token')
        localStorage.removeItem('user')
        setTimeout(() => {
          window.location.href = '/login'
        }, 1500)
        return Promise.reject(new Error(res.msg || '接口请求失败'))
      }
      
      return Promise.reject(new Error(res.msg || '接口请求失败'))
    }
    
    return res
  },
  (error): any => {
    console.error('响应错误：', error)
    
    if (error.response) {
      switch (error.response.status) {
        case 401:
          ElMessage.error('登录已过期，请重新登录')
          localStorage.removeItem('token')
          localStorage.removeItem('user')
          setTimeout(() => {
            window.location.href = '/login'
          }, 1500)
          break
        case 404:
          console.error('请求的资源不存在')
          break
        case 500:
          console.error('服务器内部错误')
          break
        default:
          console.error(`连接错误 ${error.response.status}`)
      }
    } else {
      console.error('网络连接错误，请检查网络')
    }
    
    return Promise.reject(error)
  }
)

export default service

