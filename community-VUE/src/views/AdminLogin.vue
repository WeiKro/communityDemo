<template>
  <div class="admin-login-container">
    <el-card class="login-box" shadow="always">
      <div class="login-header">
        <el-icon :size="50" color="#409eff"><office-building /></el-icon>
        <h2 class="login-title">小区物业管理系统</h2>
        <h3 class="login-subtitle">管理员登录</h3>
      </div>
      
      <el-form
        ref="loginFormRef"
        :model="loginForm"
        :rules="rules"
        @submit.prevent="handleLogin"
        label-position="top"
      >
        <el-form-item label="管理员账号" prop="username">
          <el-input
            v-model="loginForm.username"
            placeholder="请输入管理员账号"
            clearable
            autocomplete="username"
            prefix-icon="User"
          />
        </el-form-item>
        
        <el-form-item label="密码" prop="password">
          <el-input
            v-model="loginForm.password"
            type="password"
            placeholder="请输入密码"
            show-password
            autocomplete="current-password"
            prefix-icon="Lock"
          />
        </el-form-item>
        
        <el-form-item label="验证码" prop="captcha">
          <div style="display: flex; gap: 10px; align-items: center;">
            <el-input
              v-model="loginForm.captcha"
              placeholder="请输入验证码"
              clearable
              style="flex: 1;"
              maxlength="4"
            />
            <div 
              @click="getCaptcha" 
              style="width: 120px; height: 40px; cursor: pointer; border: 1px solid #dcdfe6; border-radius: 4px; background: #f5f5f5; display: flex; align-items: center; justify-content: center; overflow: hidden;"
              title="点击刷新验证码"
            >
              <img
                v-if="captchaImage"
                :src="captchaImage"
                alt="验证码"
                style="width: 100%; height: 100%; display: block; object-fit: contain;"
              />
              <span v-else style="color: #999; font-size: 12px;">加载中...</span>
            </div>
          </div>
        </el-form-item>
        
        <el-form-item>
          <el-button
            type="primary"
            style="width: 100%"
            :loading="loading"
            @click="handleLogin"
          >
            登录
          </el-button>
        </el-form-item>
        
        <div class="form-footer">
          <router-link to="/login" class="switch-link">
            <el-icon><user /></el-icon>
            切换到业主登录
          </router-link>
        </div>
      </el-form>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/userStore'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import { OfficeBuilding, User } from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()

const loginFormRef = ref<FormInstance>()
const loginForm = reactive({
  username: '',
  password: '',
  captcha: '',
  captchaKey: ''
})

const rules: FormRules = {
  username: [
    { required: true, message: '请输入管理员账号', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' }
  ],
  captcha: [
    { required: true, message: '请输入验证码', trigger: 'blur' }
  ]
}

const loading = ref(false)
const captchaImage = ref('')

// 获取图形验证码
const getCaptcha = async () => {
  try {
    // 清空旧的验证码
    captchaImage.value = ''
    
    const captchaKey = 'admin_login_' + Date.now()
    loginForm.captchaKey = captchaKey
    
    const response = await fetch(`http://localhost:8080/api/captcha/get?key=${captchaKey}`)
    
    if (!response.ok) {
      throw new Error('网络请求失败')
    }
    
    const result = await response.json()
    
    if (result.code === 200 && result.data) {
      if (result.data.startsWith('data:image')) {
        captchaImage.value = result.data
      } else {
        ElMessage.error('验证码格式错误')
      }
    } else {
      ElMessage.error(result.msg || '获取验证码失败')
    }
  } catch (error: any) {
    console.error('获取验证码失败：', error)
    ElMessage.error('获取验证码失败')
  }
}

// 组件挂载时获取验证码
onMounted(() => {
  getCaptcha()
})

const handleLogin = async () => {
  if (!loginFormRef.value) return
  
  await loginFormRef.value.validate(async (valid) => {
    if (!valid) return
    
    loading.value = true
    
    try {
      await userStore.userLogin({
        username: loginForm.username,
        password: loginForm.password,
        captcha: loginForm.captcha,
        captchaKey: loginForm.captchaKey
      })
      
      // 验证是否是管理员
      if (!userStore.isAdmin()) {
        ElMessage.error('请使用管理员账号登录')
        userStore.logout()
        getCaptcha()
        loginForm.captcha = ''
        return
      }
      
      ElMessage.success('登录成功')
      router.push('/admin')
      
    } catch (error: any) {
      console.error('登录失败：', error)
      ElMessage.error(error.response?.data?.msg || error.message || '登录失败')
      // 刷新验证码
      getCaptcha()
      loginForm.captcha = ''
    } finally {
      loading.value = false
    }
  })
}
</script>

<style scoped>
.admin-login-container {
  width: 100%;
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.login-box {
  width: 420px;
  padding: 20px;
}

.login-header {
  text-align: center;
  margin-bottom: 30px;
}

.login-title {
  margin: 15px 0 5px 0;
  font-size: 24px;
  color: #303133;
  font-weight: 600;
}

.login-subtitle {
  margin: 0;
  font-size: 16px;
  color: #409eff;
  font-weight: 500;
}

.form-footer {
  text-align: center;
  margin-top: 15px;
}

.switch-link {
  color: #409eff;
  text-decoration: none;
  font-size: 14px;
  display: inline-flex;
  align-items: center;
  gap: 5px;
}

.switch-link:hover {
  color: #66b1ff;
}
</style>

