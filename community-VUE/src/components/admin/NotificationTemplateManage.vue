<template>
  <div class="template-manage-container">
    <div class="action-bar">
      <el-button type="primary" @click="handleAdd">
        <el-icon><plus /></el-icon>
        新增模板
      </el-button>
    </div>

    <!-- 模板列表 -->
    <el-table :data="tableData" border stripe v-loading="loading">
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="name" label="模板名称" width="150" />
      <el-table-column prop="type" label="类型" width="120">
        <template #default="{ row }">
          <el-tag :type="getTypeTagType(row.type)" size="small">
            {{ getTypeText(row.type) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="title" label="通知标题" min-width="180" show-overflow-tooltip />
      <el-table-column prop="content" label="通知内容" min-width="250" show-overflow-tooltip />
      <el-table-column prop="isActive" label="状态" width="80">
        <template #default="{ row }">
          <el-tag :type="row.isActive === 1 ? 'success' : 'info'" size="small">
            {{ row.isActive === 1 ? '启用' : '禁用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="sortOrder" label="排序" width="80" />
      <el-table-column label="操作" width="200" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" link size="small" @click="handleEdit(row)">编辑</el-button>
          <el-button 
            :type="row.isActive === 1 ? 'warning' : 'success'" 
            link 
            size="small" 
            @click="handleToggleActive(row)"
          >
            {{ row.isActive === 1 ? '禁用' : '启用' }}
          </el-button>
          <el-button type="danger" link size="small" @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 新增/编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑模板' : '新增模板'"
      width="700px"
    >
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="模板名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入模板名称（如：停水通知）" maxlength="50" show-word-limit />
        </el-form-item>

        <el-form-item label="通知类型" prop="type">
          <el-radio-group v-model="form.type">
            <el-radio label="SYSTEM">系统通知</el-radio>
            <el-radio label="NOTICE">公告通知</el-radio>
            <el-radio label="COMPLAINT">投诉通知</el-radio>
            <el-radio label="BILL">账单通知</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item label="通知标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入通知标题" maxlength="100" show-word-limit />
        </el-form-item>

        <el-form-item label="通知内容" prop="content">
          <el-input
            v-model="form.content"
            type="textarea"
            :rows="8"
            placeholder="请输入通知内容"
            maxlength="500"
            show-word-limit
          />
        </el-form-item>

        <el-form-item label="排序" prop="sortOrder">
          <el-input-number v-model="form.sortOrder" :min="0" :max="9999" controls-position="right" />
          <span style="margin-left: 10px; color: #909399; font-size: 12px;">数字越小越靠前</span>
        </el-form-item>

        <el-form-item label="启用状态" prop="isActive">
          <el-switch
            v-model="form.isActive"
            :active-value="1"
            :inactive-value="0"
            active-text="启用"
            inactive-text="禁用"
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, nextTick } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import {
  getAdminTemplateList,
  addTemplate,
  updateTemplate,
  deleteTemplate,
  toggleTemplateActive
} from '@/api/notificationTemplate'

// 表格数据
const tableData = ref<any[]>([])
const loading = ref(false)

// 对话框
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref<FormInstance>()

// 表单数据
const form = reactive({
  id: null as number | null,
  name: '',
  type: 'SYSTEM',
  title: '',
  content: '',
  isActive: 1,
  sortOrder: 0
})

// 表单验证规则
const rules: FormRules = {
  name: [
    { required: true, message: '请输入模板名称', trigger: 'blur' },
    { min: 2, max: 50, message: '名称长度在 2 到 50 个字符', trigger: 'blur' }
  ],
  type: [{ required: true, message: '请选择通知类型', trigger: 'change' }],
  title: [
    { required: true, message: '请输入通知标题', trigger: 'blur' },
    { min: 2, max: 100, message: '标题长度在 2 到 100 个字符', trigger: 'blur' }
  ],
  content: [
    { required: true, message: '请输入通知内容', trigger: 'blur' },
    { min: 5, max: 500, message: '内容长度在 5 到 500 个字符', trigger: 'blur' }
  ]
}

// 获取模板列表
const getList = async () => {
  loading.value = true
  try {
    const response: any = await getAdminTemplateList()
    if (response.code === 200) {
      tableData.value = response.data || []
    } else {
      ElMessage.error(response.msg || '查询失败')
    }
  } catch (error: any) {
    ElMessage.error(error.message || '查询失败')
  } finally {
    loading.value = false
  }
}

// 新增
const handleAdd = () => {
  isEdit.value = false
  form.id = null
  form.name = ''
  form.type = 'SYSTEM'
  form.title = ''
  form.content = ''
  form.isActive = 1
  form.sortOrder = 0
  dialogVisible.value = true
  nextTick(() => {
    formRef.value?.clearValidate()
  })
}

// 编辑
const handleEdit = (row: any) => {
  isEdit.value = true
  form.id = row.id
  form.name = row.name
  form.type = row.type
  form.title = row.title
  form.content = row.content
  form.isActive = row.isActive
  form.sortOrder = row.sortOrder
  dialogVisible.value = true
  nextTick(() => {
    formRef.value?.clearValidate()
  })
}

// 提交
const handleSubmit = async () => {
  if (!formRef.value) return

  await formRef.value.validate(async (valid: boolean) => {
    if (!valid) return

    try {
      const response: any = isEdit.value
        ? await updateTemplate(form)
        : await addTemplate(form)

      if (response.code === 200) {
        ElMessage.success(isEdit.value ? '修改成功' : '新增成功')
        dialogVisible.value = false
        getList()
      } else {
        ElMessage.error(response.msg || '操作失败')
      }
    } catch (error: any) {
      ElMessage.error(error.message || '操作失败')
    }
  })
}

// 启用/禁用
const handleToggleActive = async (row: any) => {
  try {
    const response: any = await toggleTemplateActive(row.id)
    if (response.code === 200) {
      ElMessage.success(response.msg || '操作成功')
      getList()
    } else {
      ElMessage.error(response.msg || '操作失败')
    }
  } catch (error: any) {
    ElMessage.error(error.message || '操作失败')
  }
}

// 删除
const handleDelete = async (row: any) => {
  try {
    await ElMessageBox.confirm(`确定要删除模板"${row.name}"吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    const response: any = await deleteTemplate(row.id)
    if (response.code === 200) {
      ElMessage.success('删除成功')
      getList()
    } else {
      ElMessage.error(response.msg || '删除失败')
    }
  } catch (error: any) {
    if (error !== 'cancel') {
      ElMessage.error(error.message || '删除失败')
    }
  }
}

// 获取类型文本
const getTypeText = (type: string): string => {
  const typeMap: Record<string, string> = {
    COMPLAINT: '投诉通知',
    BILL: '账单通知',
    NOTICE: '公告通知',
    SYSTEM: '系统通知'
  }
  return typeMap[type] || '未知'
}

// 获取类型标签颜色
const getTypeTagType = (type: string) => {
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
  getList()
})
</script>

<style scoped>
.template-manage-container {
  padding: 10px 0;
}

.action-bar {
  margin-bottom: 20px;
}
</style>

