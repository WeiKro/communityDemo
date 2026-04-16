<template>
  <div class="profile-container">
    <!-- 个人信息卡片 -->
    <el-card shadow="hover" class="profile-card">
      <template #header>
        <div class="card-header">
          <div class="header-title">
            <el-icon><user /></el-icon>
            <span>个人信息</span>
          </div>
          <el-button type="primary" @click="handleEdit">
            <el-icon><edit /></el-icon>
            <span>编辑资料</span>
          </el-button>
        </div>
      </template>

      <el-descriptions :column="2" border>
        <el-descriptions-item label="用户名">
          <el-icon><user /></el-icon>
          <span style="margin-left: 8px;">{{ user?.username || '--' }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="真实姓名">
          <el-icon><avatar /></el-icon>
          <span style="margin-left: 8px;">{{ user?.realName || '--' }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="手机号">
          <el-icon><phone /></el-icon>
          <span style="margin-left: 8px;">{{ user?.phone || '--' }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="角色">
          <el-tag :type="user?.role === 'admin' ? 'danger' : 'success'">
            {{ roleText }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="账号状态" :span="2">
          <el-tag :type="user?.status === 1 ? 'success' : 'danger'">
            {{ user?.status === 1 ? '正常' : '禁用' }}
          </el-tag>
        </el-descriptions-item>
      </el-descriptions>
    </el-card>

    <!-- 安全设置卡片 -->
    <el-card shadow="hover" class="security-card">
      <template #header>
        <div class="card-header">
          <div class="header-title">
            <el-icon><lock /></el-icon>
            <span>安全设置</span>
          </div>
        </div>
      </template>

      <div class="security-item" @click="handleChangePassword">
        <div class="security-left">
          <el-icon size="24" color="#409eff"><key /></el-icon>
          <div class="security-info">
            <div class="security-title">修改密码</div>
            <div class="security-desc">定期修改密码可以保护账号安全</div>
          </div>
        </div>
        <el-button type="primary" link>
          去修改 <el-icon><arrow-right /></el-icon>
        </el-button>
      </div>
    </el-card>

    <!-- 编辑个人信息对话框 -->
    <el-dialog v-model="editVisible" title="编辑个人信息" width="500px">
      <el-form :model="editForm" :rules="editRules" ref="editFormRef" label-width="100px">
        <el-form-item label="真实姓名" prop="realName">
          <el-input v-model="editForm.realName" placeholder="请输入真实姓名" clearable>
            <template #prefix>
              <el-icon><avatar /></el-icon>
            </template>
          </el-input>
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="editForm.phone" placeholder="请输入手机号" clearable maxlength="11">
            <template #prefix>
              <el-icon><phone /></el-icon>
            </template>
          </el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editVisible = false">取消</el-button>
        <el-button type="primary" @click="submitEdit">保存</el-button>
      </template>
    </el-dialog>

    <!-- 修改密码对话框 -->
    <el-dialog v-model="passwordVisible" title="修改密码" width="500px">
      <el-form :model="passwordForm" :rules="passwordRules" ref="passwordFormRef" label-width="100px">
        <el-form-item label="当前密码" prop="oldPassword">
          <el-input 
            v-model="passwordForm.oldPassword" 
            type="password" 
            placeholder="请输入当前密码" 
            show-password
            clearable
          >
            <template #prefix>
              <el-icon><lock /></el-icon>
            </template>
          </el-input>
        </el-form-item>
        <el-form-item label="新密码" prop="newPassword">
          <el-input 
            v-model="passwordForm.newPassword" 
            type="password" 
            placeholder="请输入新密码（至少6位）" 
            show-password
            clearable
          >
            <template #prefix>
              <el-icon><key /></el-icon>
            </template>
          </el-input>
        </el-form-item>
        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input 
            v-model="passwordForm.confirmPassword" 
            type="password" 
            placeholder="请再次输入新密码" 
            show-password
            clearable
          >
            <template #prefix>
              <el-icon><key /></el-icon>
            </template>
          </el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="passwordVisible = false">取消</el-button>
        <el-button type="primary" @click="submitPassword">确认修改</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, nextTick } from 'vue'
import { useUserStore } from '@/stores/userStore'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import { 
  User, 
  Avatar, 
  Phone, 
  Edit, 
  Lock, 
  Key, 
  ArrowRight 
} from '@element-plus/icons-vue'
import request from '@/api/request'

const userStore = useUserStore()
const user = computed(() => userStore.user)

const roleText = computed(() => {
  const role = user.value?.role
  if (role === 'admin') return '管理员'
  if (role === 'owner') return '业主'
  return '未知'
})

// 编辑个人信息
const editVisible = ref(false)
const editFormRef = ref<FormInstance>()
const editForm = reactive({
  realName: '',
  phone: ''
})

const editRules: FormRules = {
  realName: [
    { required: true, message: '请输入真实姓名', trigger: 'blur' }
  ],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }
  ]
}

// 修改密码
const passwordVisible = ref(false)
const passwordFormRef = ref<FormInstance>()
const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const passwordRules: FormRules = {
  oldPassword: [
    { required: true, message: '请输入当前密码', trigger: 'blur' }
  ],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '密码长度不少于6位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    { 
      validator: (rule, value, callback) => {
        if (value !== passwordForm.newPassword) {
          callback(new Error('两次输入的密码不一致'))
        } else {
          callback()
        }
      }, 
      trigger: 'blur' 
    }
  ]
}

// 编辑资料
const handleEdit = () => {
  editForm.realName = user.value?.realName || ''
  editForm.phone = user.value?.phone || ''
  editVisible.value = true
  nextTick(() => {
    editFormRef.value?.clearValidate()
  })
}

// 提交编辑
const submitEdit = async () => {
  if (!editFormRef.value) return
  
  await editFormRef.value.validate(async (valid) => {
    if (!valid) return
    
    try {
      const response = await request.put('/user/updateProfile', editForm)
      
      if (response.code === 200) {
        ElMessage.success('修改成功')
        editVisible.value = false
        // 更新用户信息
        userStore.updateUser({
          ...user.value,
          ...editForm
        })
      } else {
        ElMessage.error(response.msg || '修改失败')
      }
    } catch (error: any) {
      ElMessage.error(error.message || '修改失败')
    }
  })
}

// 修改密码
const handleChangePassword = () => {
  passwordForm.oldPassword = ''
  passwordForm.newPassword = ''
  passwordForm.confirmPassword = ''
  passwordVisible.value = true
  nextTick(() => {
    passwordFormRef.value?.clearValidate()
  })
}

// 提交修改密码
const submitPassword = async () => {
  if (!passwordFormRef.value) return
  
  await passwordFormRef.value.validate(async (valid) => {
    if (!valid) return
    
    try {
      const response = await request.put('/user/changePassword', {
        oldPassword: passwordForm.oldPassword,
        newPassword: passwordForm.newPassword
      })
      
      if (response.code === 200) {
        ElMessage.success('密码修改成功，请重新登录')
        passwordVisible.value = false
        // 退出登录
        setTimeout(() => {
          userStore.logout()
          window.location.href = '/login'
        }, 1500)
      } else {
        ElMessage.error(response.msg || '修改失败')
      }
    } catch (error: any) {
      ElMessage.error(error.message || '修改失败')
    }
  })
}
</script>

<style scoped>
.profile-container {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-weight: 600;
  font-size: 16px;
}

.header-title {
  display: flex;
  align-items: center;
  gap: 8px;
}

.security-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px;
  border: 1px solid #ebeef5;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s;
}

.security-item:hover {
  border-color: #409eff;
  background: #f5f7fa;
}

.security-left {
  display: flex;
  align-items: center;
  gap: 15px;
}

.security-info {
  display: flex;
  flex-direction: column;
  gap: 5px;
}

.security-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.security-desc {
  font-size: 14px;
  color: #909399;
}
</style>
