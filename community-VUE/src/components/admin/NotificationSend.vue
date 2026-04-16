<template>
  <div class="notification-send-container">
    <!-- 快捷模板区域 -->
    <div class="template-section">
      <div class="template-header">
        <el-icon><star-filled /></el-icon>
        <span>快捷模板</span>
      </div>
      <div class="template-list">
        <el-tag
          v-for="template in templates"
          :key="template.id"
          :type="getTemplateType(template.type)"
          effect="plain"
          class="template-tag"
          @click="useTemplate(template)"
        >
          {{ template.name }}
        </el-tag>
      </div>
    </div>

    <el-divider />

    <el-tabs v-model="activeTab" class="tabs-container">
      <!-- 发送给指定业主 -->
      <el-tab-pane label="发送给指定业主" name="single">
        <el-form :model="singleForm" :rules="singleRules" ref="singleFormRef" label-width="120px">
          <el-form-item label="选择业主" prop="userId">
            <el-select
              v-model="singleForm.userId"
              filterable
              placeholder="请选择业主"
              style="width: 100%"
            >
              <el-option
                v-for="owner in ownerList"
                :key="owner.userId"
                :label="`${owner.realName} (${owner.phone})`"
                :value="owner.userId"
              />
            </el-select>
          </el-form-item>

          <el-form-item label="通知类型" prop="type">
            <el-radio-group v-model="singleForm.type">
              <el-radio label="SYSTEM">系统通知</el-radio>
              <el-radio label="NOTICE">公告通知</el-radio>
              <el-radio label="COMPLAINT">投诉通知</el-radio>
              <el-radio label="BILL">账单通知</el-radio>
            </el-radio-group>
          </el-form-item>

          <el-form-item label="通知标题" prop="title">
            <el-input
              v-model="singleForm.title"
              placeholder="请输入通知标题"
              maxlength="100"
              show-word-limit
            />
          </el-form-item>

          <el-form-item label="通知内容" prop="content">
            <el-input
              v-model="singleForm.content"
              type="textarea"
              :rows="6"
              placeholder="请输入通知内容"
              maxlength="500"
              show-word-limit
            />
          </el-form-item>

          <el-form-item>
            <el-button type="primary" @click="handleSendToUser" :loading="sendingSingle">
              <el-icon><Promotion /></el-icon>
              立即发送
            </el-button>
            <el-button @click="resetSingleForm">重置</el-button>
          </el-form-item>
        </el-form>
      </el-tab-pane>

      <!-- 群发给所有业主 -->
      <el-tab-pane label="群发给所有业主" name="all">
        <el-alert
          title="群发提示"
          type="warning"
          description="此操作将向所有业主发送通知，请谨慎操作！"
          show-icon
          :closable="false"
          style="margin-bottom: 20px"
        />

        <el-form :model="allForm" :rules="allRules" ref="allFormRef" label-width="120px">
          <el-form-item label="通知类型" prop="type">
            <el-radio-group v-model="allForm.type">
              <el-radio label="SYSTEM">系统通知</el-radio>
              <el-radio label="NOTICE">公告通知</el-radio>
              <el-radio label="COMPLAINT">投诉通知</el-radio>
              <el-radio label="BILL">账单通知</el-radio>
            </el-radio-group>
          </el-form-item>

          <el-form-item label="通知标题" prop="title">
            <el-input
              v-model="allForm.title"
              placeholder="请输入通知标题"
              maxlength="100"
              show-word-limit
            />
          </el-form-item>

          <el-form-item label="通知内容" prop="content">
            <el-input
              v-model="allForm.content"
              type="textarea"
              :rows="6"
              placeholder="请输入通知内容"
              maxlength="500"
              show-word-limit
            />
          </el-form-item>

          <el-form-item label="业主数量">
            <el-tag type="info" size="large">
              将发送给 <strong>{{ ownerList.length }}</strong> 位业主
            </el-tag>
          </el-form-item>

          <el-form-item>
            <el-button type="danger" @click="handleSendToAll" :loading="sendingAll">
              <el-icon><Promotion /></el-icon>
              群发通知
            </el-button>
            <el-button @click="resetAllForm">重置</el-button>
          </el-form-item>
        </el-form>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Promotion,
  StarFilled
} from '@element-plus/icons-vue'
import { sendToUser, sendToAll, getOwnerList } from '@/api/notification'
import { getTemplateList } from '@/api/notificationTemplate'

// 标签页
const activeTab = ref('single')

// 模板列表（从数据库加载）
const templates = ref<any[]>([])

// 业主列表
const ownerList = ref<any[]>([])

// 单发表单
const singleFormRef = ref()
const singleForm = reactive({
  userId: null,
  type: 'SYSTEM',
  title: '',
  content: ''
})

const singleRules = {
  userId: [{ required: true, message: '请选择业主', trigger: 'change' }],
  title: [
    { required: true, message: '请输入通知标题', trigger: 'blur' },
    { min: 2, max: 100, message: '标题长度在 2 到 100 个字符', trigger: 'blur' }
  ],
  content: [
    { required: true, message: '请输入通知内容', trigger: 'blur' },
    { min: 5, max: 500, message: '内容长度在 5 到 500 个字符', trigger: 'blur' }
  ]
}

// 群发表单
const allFormRef = ref()
const allForm = reactive({
  type: 'SYSTEM',
  title: '',
  content: ''
})

const allRules = {
  title: [
    { required: true, message: '请输入通知标题', trigger: 'blur' },
    { min: 2, max: 100, message: '标题长度在 2 到 100 个字符', trigger: 'blur' }
  ],
  content: [
    { required: true, message: '请输入通知内容', trigger: 'blur' },
    { min: 5, max: 500, message: '内容长度在 5 到 500 个字符', trigger: 'blur' }
  ]
}

// 加载状态
const sendingSingle = ref(false)
const sendingAll = ref(false)

// 加载模板列表（从数据库）
const loadTemplates = async () => {
  try {
    const response: any = await getTemplateList()
    if (response.code === 200) {
      templates.value = response.data || []
    }
  } catch (error: any) {
    console.error('加载模板失败', error)
    // 如果加载失败，使用空数组
    templates.value = []
  }
}

// 加载业主列表
const loadOwnerList = async () => {
  try {
    const response: any = await getOwnerList()
    if (response.code === 200) {
      ownerList.value = response.data || []
    } else {
      ElMessage.error(response.msg || '加载业主列表失败')
    }
  } catch (error: any) {
    ElMessage.error(error.message || '加载业主列表失败')
  }
}

// 发送给指定用户
const handleSendToUser = async () => {
  if (!singleFormRef.value) return
  
  await singleFormRef.value.validate(async (valid: boolean) => {
    if (!valid) return

    try {
      await ElMessageBox.confirm('确定要发送此通知吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'info'
      })

      sendingSingle.value = true
      const response: any = await sendToUser(singleForm)
      
      if (response.code === 200) {
        ElMessage.success('发送成功')
        resetSingleForm()
      } else {
        ElMessage.error(response.msg || '发送失败')
      }
    } catch (error: any) {
      if (error !== 'cancel') {
        ElMessage.error(error.message || '发送失败')
      }
    } finally {
      sendingSingle.value = false
    }
  })
}

// 群发给所有用户
const handleSendToAll = async () => {
  if (!allFormRef.value) return
  
  await allFormRef.value.validate(async (valid: boolean) => {
    if (!valid) return

    try {
      await ElMessageBox.confirm(
        `确定要向 ${ownerList.value.length} 位业主群发此通知吗？此操作无法撤回！`,
        '群发确认',
        {
          confirmButtonText: '确定群发',
          cancelButtonText: '取消',
          type: 'warning'
        }
      )

      sendingAll.value = true
      const response: any = await sendToAll(allForm)
      
      if (response.code === 200) {
        ElMessage.success(response.msg || '群发成功')
        resetAllForm()
      } else {
        ElMessage.error(response.msg || '群发失败')
      }
    } catch (error: any) {
      if (error !== 'cancel') {
        ElMessage.error(error.message || '群发失败')
      }
    } finally {
      sendingAll.value = false
    }
  })
}

// 重置单发表单
const resetSingleForm = () => {
  singleFormRef.value?.resetFields()
}

// 重置群发表单
const resetAllForm = () => {
  allFormRef.value?.resetFields()
}

// 使用模板
const useTemplate = (template: any) => {
  // 根据当前标签页应用模板
  if (activeTab.value === 'single') {
    singleForm.type = template.type
    singleForm.title = template.title
    singleForm.content = template.content
  } else if (activeTab.value === 'all') {
    allForm.type = template.type
    allForm.title = template.title
    allForm.content = template.content
  }
  ElMessage.success('已应用模板：' + template.name)
}

// 获取模板标签类型
const getTemplateType = (type: string) => {
  const typeMap: Record<string, any> = {
    SYSTEM: 'info',
    NOTICE: 'primary',
    COMPLAINT: 'warning',
    BILL: 'danger'
  }
  return typeMap[type] || 'info'
}

// 初始化
onMounted(() => {
  loadOwnerList()
  loadTemplates()
})
</script>

<style scoped>
.notification-send-container {
  padding: 10px 0;
}

.tabs-container {
  min-height: 500px;
}

.template-section {
  background-color: #f5f7fa;
  padding: 15px;
  border-radius: 8px;
  margin-bottom: 20px;
}

.template-header {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 12px;
}

.template-list {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.template-tag {
  cursor: pointer;
  transition: all 0.3s;
  padding: 8px 16px;
  font-size: 13px;
}

.template-tag:hover {
  transform: translateY(-2px);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.15);
}
</style>

