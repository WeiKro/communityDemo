import request from './request'

// 用户相关接口类型定义
export interface LoginParams {
  username: string
  password: string
}

export interface RegisterParams {
  username: string
  password: string
  realName?: string
  phone?: string
  role?: string
}

export interface User {
  id: number
  username: string
  role: string
  realName?: string
  phone?: string
  status: number
  createTime: string
  updateTime: string
}

export interface ApiResponse<T = any> {
  code: number
  msg: string
  data?: T
}

/**
 * 用户登录
 */
export function login(data: LoginParams): Promise<ApiResponse<User>> {
  return request({
    url: '/user/login',
    method: 'post',
    data
  })
}

/**
 * 用户注册
 */
export function register(data: RegisterParams): Promise<ApiResponse<User>> {
  return request({
    url: '/user/register',
    method: 'post',
    data
  })
}

/**
 * 获取用户信息
 */
export function getUserInfo(id: number): Promise<ApiResponse<User>> {
  return request({
    url: `/user/${id}`,
    method: 'get'
  })
}

