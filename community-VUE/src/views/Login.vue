<template>
  <div class="login-container">
    <el-card class="login-box" shadow="always">
      <div class="login-header">
        <el-icon :size="50" color="#67c23a"><user-filled /></el-icon>
        <h2 class="login-title">小区物业管理系统</h2>
        <h3 class="login-subtitle">业主登录</h3>
      </div>
      
      <el-form
        ref="loginFormRef"
        :model="loginForm"
        :rules="rules"
        @submit.prevent="handleLogin"
        label-position="top"
      >
        <el-form-item label="用户名" prop="username">
          <el-input
            v-model="loginForm.username"
            placeholder="请输入用户名"
            clearable
            autocomplete="username"
          />
        </el-form-item>
        
        <el-form-item label="密码" prop="password">
          <el-input
            v-model="loginForm.password"
            type="password"
            placeholder="请输入密码"
            show-password
            autocomplete="current-password"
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
          <div style="margin-bottom: 10px;">
            <span>还没有账号？</span>
            <router-link to="/register" class="register-link">立即注册</router-link>
          </div>
          <div>
            <router-link to="/admin/login" class="switch-link">
              <el-icon><office-building /></el-icon>
              切换到管理员登录
            </router-link>
          </div>
        </div>
      </el-form>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/stores/userStore'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import { UserFilled, OfficeBuilding } from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()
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
    { required: true, message: '请输入用户名', trigger: 'blur' }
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
    
    const captchaKey = 'login_' + Date.now()
    loginForm.captchaKey = captchaKey
    
    const response = await fetch(`http://localhost:8080/api/captcha/get?key=${captchaKey}`)
    
    if (!response.ok) {
      throw new Error('网络请求失败')
    }
    
    const result = await response.json()
    
    console.log('验证码API返回：', result)
    
    if (result.code === 200 && result.data) {
      // 确保返回的是base64图片数据
      if (result.data.startsWith('data:image')) {
        captchaImage.value = result.data
        console.log('✅ 验证码图片设置成功')
      } else {
        console.error('❌ 返回的不是图片数据：', result.data.substring(0, 100))
        ElMessage.error('验证码格式错误')
      }
    } else {
      ElMessage.error(result.msg || '获取验证码失败')
    }
  } catch (error: any) {
    console.error('❌ 获取验证码失败：', error)
    ElMessage.error('获取验证码失败：' + error.message)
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
      
      // 验证是否是业主
      if (userStore.isAdmin()) {
        ElMessage.warning('管理员请使用管理员登录入口')
        userStore.logout()
        getCaptcha()
        loginForm.captcha = ''
        return
      }
      
      ElMessage.success('登录成功')
      router.push('/home')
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
.login-container {
  min-height: 100vh;
  display: flex;
  justify-content: center;
  align-items: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 20px;
}

.login-box {
  width: 100%;
  max-width: 420px;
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
  color: #67c23a;
  font-weight: 500;
}

.form-footer {
  text-align: center;
  color: #666;
  font-size: 14px;
  margin-top: 10px;
}

.register-link {
  color: #67c23a;
  text-decoration: none;
  font-weight: 600;
  margin-left: 5px;
}

.register-link:hover {
  color: #85ce61;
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

@media (max-width: 480px) {
  .login-title {
    font-size: 20px;
  }
  
  .login-subtitle {
    font-size: 16px;
  }
}
</style>
