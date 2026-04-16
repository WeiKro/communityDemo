<template>
  <div class="register-container">
    <el-card class="register-box" shadow="always">
      <h2 class="register-title">小区物业管理系统</h2>
      <h3 class="register-subtitle">用户注册</h3>
      
      <el-form
        ref="registerFormRef"
        :model="registerForm"
        :rules="rules"
        label-position="top"
      >
        <el-form-item label="用户名" prop="username">
          <el-input
            v-model="registerForm.username"
            placeholder="请输入用户名（4-20个字符）"
            clearable
            autocomplete="username"
          />
        </el-form-item>
        
        <el-form-item label="密码" prop="password">
          <el-input
            v-model="registerForm.password"
            type="password"
            placeholder="请输入密码（至少6位）"
            show-password
            autocomplete="new-password"
          />
        </el-form-item>
        
        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input
            v-model="registerForm.confirmPassword"
            type="password"
            placeholder="请再次输入密码"
            show-password
            autocomplete="new-password"
          />
        </el-form-item>
        
        <el-form-item label="验证码" prop="captcha">
          <div style="display: flex; gap: 10px; align-items: center;">
            <el-input
              v-model="registerForm.captcha"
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
        
        <el-form-item label="真实姓名" prop="realName">
          <el-input
            v-model="registerForm.realName"
            placeholder="请输入真实姓名（可选）"
            clearable
            autocomplete="name"
          />
        </el-form-item>
        
        <el-form-item label="手机号" prop="phone">
          <el-input
            v-model="registerForm.phone"
            placeholder="请输入手机号（可选）"
            clearable
            autocomplete="tel"
          />
        </el-form-item>
        
        <el-form-item label="用户角色" prop="role">
          <el-select v-model="registerForm.role" placeholder="请选择角色" style="width: 100%">
            <el-option label="业主" value="owner" />
            <el-option label="管理员" value="admin" />
          </el-select>
        </el-form-item>
        
        <el-form-item>
          <el-button
            type="primary"
            style="width: 100%"
            :loading="loading"
            @click="handleRegister"
          >
            注册
          </el-button>
        </el-form-item>
        
        <div class="form-footer">
          <span>已有账号？</span>
          <router-link to="/login" class="login-link">立即登录</router-link>
        </div>
      </el-form>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/userStore'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'

const router = useRouter()
const userStore = useUserStore()

const registerFormRef = ref<FormInstance>()
const registerForm = reactive({
  username: '',
  password: '',
  confirmPassword: '',
  captcha: '',
  captchaKey: '',
  realName: '',
  phone: '',
  role: 'owner'
})

const captchaImage = ref('')

// 获取图形验证码
const getCaptcha = async () => {
  try {
    // 清空旧的验证码
    captchaImage.value = ''
    
    const captchaKey = 'register_' + Date.now()
    registerForm.captchaKey = captchaKey
    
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

const validatePass = (rule: any, value: any, callback: any) => {
  if (value === '') {
    callback(new Error('请输入密码'))
  } else {
    if (registerForm.confirmPassword !== '') {
      registerFormRef.value?.validateField('confirmPassword')
    }
    callback()
  }
}

const validateConfirmPass = (rule: any, value: any, callback: any) => {
  if (value === '') {
    callback(new Error('请再次输入密码'))
  } else if (value !== registerForm.password) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const validatePhone = (rule: any, value: any, callback: any) => {
  if (value && !/^1[3-9]\d{9}$/.test(value)) {
    callback(new Error('请输入正确的手机号'))
  } else {
    callback()
  }
}

const rules: FormRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 4, max: 20, message: '用户名长度应为4-20个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码长度至少为6位', trigger: 'blur' },
    { validator: validatePass, trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    { validator: validateConfirmPass, trigger: 'blur' }
  ],
  captcha: [
    { required: true, message: '请输入验证码', trigger: 'blur' }
  ],
  phone: [
    { validator: validatePhone, trigger: 'blur' }
  ],
  role: [
    { required: true, message: '请选择用户角色', trigger: 'change' }
  ]
}

const loading = ref(false)

// 组件挂载时获取验证码
onMounted(() => {
  getCaptcha()
})

const handleRegister = async () => {
  if (!registerFormRef.value) return
  
  await registerFormRef.value.validate(async (valid) => {
    if (!valid) return
    
    loading.value = true
    
    try {
      // 构建注册参数（只提交有值的字段）
      const params: any = {
        username: registerForm.username,
        password: registerForm.password,
        captcha: registerForm.captcha,
        captchaKey: registerForm.captchaKey,
        role: registerForm.role
      }
      
      if (registerForm.realName) {
        params.realName = registerForm.realName
      }
      
      if (registerForm.phone) {
        params.phone = registerForm.phone
      }
      
      await userStore.userRegister(params)
      
      ElMessage.success('注册成功！正在跳转...')
      
      // 延迟跳转，根据角色跳转到对应页面
      setTimeout(() => {
        router.push(userStore.isAdmin() ? '/admin' : '/home')
      }, 1500)
    } catch (error: any) {
      console.error('注册失败：', error)
      ElMessage.error(error.response?.data?.msg || error.message || '注册失败，请稍后重试')
      // 刷新验证码
      getCaptcha()
      registerForm.captcha = ''
    } finally {
      loading.value = false
    }
  })
}
</script>

<style scoped>
.register-container {
  min-height: 100vh;
  display: flex;
  justify-content: center;
  align-items: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 20px;
}

.register-box {
  width: 100%;
  max-width: 480px;
  max-height: 90vh;
  overflow-y: auto;
  padding: 20px;
}

.register-title {
  text-align: center;
  color: #333;
  margin: 0 0 10px 0;
  font-size: 24px;
  font-weight: 600;
}

.register-subtitle {
  text-align: center;
  color: #666;
  margin: 0 0 30px 0;
  font-size: 18px;
  font-weight: 500;
}

.form-footer {
  text-align: center;
  color: #666;
  font-size: 14px;
  margin-top: 10px;
}

.login-link {
  color: #409eff;
  text-decoration: none;
  font-weight: 600;
  margin-left: 5px;
}

.login-link:hover {
  text-decoration: underline;
}

@media (max-width: 480px) {
  .register-title {
    font-size: 20px;
  }
  
  .register-subtitle {
    font-size: 16px;
  }
}
</style>
