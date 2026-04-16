import { defineStore } from 'pinia'
import { ref } from 'vue'
import { login, register, type User, type LoginParams, type RegisterParams } from '@/api/user'

export const useUserStore = defineStore('user', () => {
  // 状态
  const user = ref<User | null>(null)
  const token = ref<string | null>(null)
  const isLoggedIn = ref(false)

  // 初始化：从localStorage恢复用户信息
  function initUser() {
    const savedUser = localStorage.getItem('user')
    const savedToken = localStorage.getItem('token')
    
    if (savedUser && savedToken) {
      try {
        user.value = JSON.parse(savedUser)
        token.value = savedToken
        isLoggedIn.value = true
      } catch (e) {
        console.error('恢复用户信息失败：', e)
        clearUser()
      }
    }
  }

  // 登录
  async function userLogin(loginParams: LoginParams): Promise<void> {
    try {
      const response = await login(loginParams)
      
      if (response.code === 200 && response.data) {
        // 后端返回的data包含user和token两个字段
        user.value = response.data.user
        token.value = response.data.token
        isLoggedIn.value = true
        
        // 保存到localStorage
        localStorage.setItem('user', JSON.stringify(response.data.user))
        localStorage.setItem('token', response.data.token)
      } else {
        throw new Error(response.msg || '登录失败')
      }
    } catch (error: any) {
      console.error('登录失败：', error)
      throw error
    }
  }

  // 注册
  async function userRegister(registerParams: RegisterParams): Promise<void> {
    try {
      const response = await register(registerParams)
      
      if (response.code === 200 && response.data) {
        // 后端返回的data包含user和token两个字段
        user.value = response.data.user
        token.value = response.data.token
        isLoggedIn.value = true
        
        // 保存到localStorage
        localStorage.setItem('user', JSON.stringify(response.data.user))
        localStorage.setItem('token', response.data.token)
      } else {
        throw new Error(response.msg || '注册失败')
      }
    } catch (error: any) {
      console.error('注册失败：', error)
      throw error
    }
  }

  // 登出
  function logout() {
    clearUser()
  }

  // 清除用户信息
  function clearUser() {
    user.value = null
    token.value = null
    isLoggedIn.value = false
    localStorage.removeItem('user')
    localStorage.removeItem('token')
  }

  // 获取用户角色
  function getUserRole(): string {
    return user.value?.role || ''
  }

  // 判断是否是管理员
  function isAdmin(): boolean {
    return user.value?.role === 'admin'
  }

  // 判断是否是业主
  function isOwner(): boolean {
    return user.value?.role === 'owner'
  }

  // 更新用户信息
  function updateUser(updatedUser: User) {
    user.value = updatedUser
    localStorage.setItem('user', JSON.stringify(updatedUser))
  }

  return {
    // 状态
    user,
    token,
    isLoggedIn,
    
    // 方法
    initUser,
    userLogin,
    userRegister,
    logout,
    updateUser,
    getUserRole,
    isAdmin,
    isOwner
  }
})

