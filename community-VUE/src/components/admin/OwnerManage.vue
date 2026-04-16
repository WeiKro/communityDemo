<template>
  <el-card shadow="hover">
    <template #header>
      <div class="card-header">
        <span>业主管理</span>
        <div>
          <el-button type="danger" :disabled="selectedIds.length === 0" @click="handleBatchDelete">
            批量删除 ({{ selectedIds.length }})
          </el-button>
          <el-button type="primary" @click="handleAdd">新增业主</el-button>
        </div>
      </div>
    </template>

    <!-- 搜索栏 -->
    <el-form :inline="true" :model="searchForm" class="search-form">
      <el-form-item label="姓名">
        <el-input v-model="searchForm.realName" placeholder="请输入姓名" clearable />
      </el-form-item>
      <el-form-item label="手机号">
        <el-input v-model="searchForm.phone" placeholder="请输入手机号" clearable />
      </el-form-item>
      <el-form-item label="身份证号">
        <el-input v-model="searchForm.idCard" placeholder="请输入身份证号" clearable />
      </el-form-item>
      <el-form-item label="状态">
        <el-select v-model="searchForm.status" placeholder="请选择状态" clearable>
          <el-option label="正常" :value="1" />
          <el-option label="禁用" :value="0" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="getList">查询</el-button>
        <el-button @click="resetSearch">重置</el-button>
      </el-form-item>
    </el-form>

    <!-- 表格 -->
    <el-table :data="tableData" border stripe v-loading="loading" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" />
      <el-table-column prop="id" label="业主ID" width="80" />
      <el-table-column prop="realName" label="姓名" width="120" />
      <el-table-column prop="gender" label="性别" width="80">
        <template #default="{ row }">
          <span>{{ row.gender || '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="phone" label="手机号" width="130" />
      <el-table-column prop="idCard" label="身份证号" width="180">
        <template #default="{ row }">
          <span>{{ row.idCard || '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="email" label="邮箱" width="180">
        <template #default="{ row }">
          <span>{{ row.email || '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="houseCount" label="房屋数量" width="100">
        <template #default="{ row }">
          <el-tag v-if="row.houseCount > 0" type="success">{{ row.houseCount }} 套</el-tag>
          <el-tag v-else type="info">0 套</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'danger'">
            {{ row.status === 1 ? '正常' : '禁用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="创建时间" width="180">
        <template #default="{ row }">
          <span>{{ formatDateTime(row.createTime) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="180" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" size="small" @click="handleEdit(row)">修改</el-button>
          <el-button type="danger" size="small" @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页 -->
    <el-pagination
      v-model:current-page="pagination.page"
      v-model:page-size="pagination.size"
      :total="pagination.total"
      :page-sizes="[10, 20, 50, 100]"
      layout="total, sizes, prev, pager, next, jumper"
      @size-change="getList"
      @current-change="getList"
      style="margin-top: 20px; justify-content: flex-end"
    />

    <!-- 新增/修改对话框 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '修改业主' : '新增业主'" width="600px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="120px">
        <!-- 新增时才显示账号绑定方式选择 -->
        <el-form-item label="账号绑定方式" v-if="!isEdit">
          <el-radio-group v-model="accountBindType">
            <el-radio value="auto">自动创建账号</el-radio>
            <el-radio value="select">选择已有账号</el-radio>
          </el-radio-group>
        </el-form-item>
        
        <!-- 选择已有用户账号 -->
        <el-form-item label="用户账号" prop="userId" v-if="!isEdit && accountBindType === 'select'">
          <el-select v-model="form.userId" placeholder="请选择用户账号" filterable style="width: 100%">
            <el-option
              v-for="item in userList"
              :key="item.id"
              :label="`${item.username} (${item.realName || '未设置姓名'}) - ${item.phone || '无手机号'}`"
              :value="item.id"
              :disabled="item.hasOwner"
            >
              <span>{{ item.username }}</span>
              <span style="color: #8492a6; margin-left: 10px">
                {{ item.realName || '未设置姓名' }} - {{ item.phone || '无手机号' }}
              </span>
              <el-tag v-if="item.hasOwner" type="warning" size="small" style="margin-left: 10px">已绑定</el-tag>
            </el-option>
          </el-select>
          <div style="color: #909399; font-size: 12px; margin-top: 5px;">
            只显示"业主"角色且未绑定业主档案的用户
          </div>
        </el-form-item>

        <el-form-item label="姓名" prop="realName">
          <el-input v-model="form.realName" placeholder="请输入姓名" />
        </el-form-item>
        <el-form-item label="性别" prop="gender">
          <el-radio-group v-model="form.gender">
            <el-radio value="男">男</el-radio>
            <el-radio value="女">女</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="form.phone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="身份证号" prop="idCard">
          <el-input v-model="form.idCard" placeholder="请输入身份证号" />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="form.email" placeholder="请输入邮箱" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio :value="1">正常</el-radio>
            <el-radio :value="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
        
        <!-- 自动创建账号时的提示 -->
        <el-alert
          v-if="!isEdit && accountBindType === 'auto'"
          title="将自动创建用户账号"
          type="info"
          :closable="false"
          style="margin-bottom: 20px"
        >
          <template #default>
            <div>用户名：手机号</div>
            <div>默认密码：手机号后6位</div>
          </template>
        </el-alert>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </el-card>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, nextTick } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import axios from 'axios'
import { formatDateTime } from '@/utils/dateFormat'

// 搜索表单
const searchForm = reactive({
  realName: '',
  phone: '',
  idCard: '',
  status: null
})

// 分页
const pagination = reactive({
  page: 1,
  size: 10,
  total: 0
})

// 表格数据
const tableData = ref([])
const loading = ref(false)

// 批量选择
const selectedIds = ref<number[]>([])

// 用户列表
const userList = ref<any[]>([])
const accountBindType = ref('auto') // auto: 自动创建账号, select: 选择已有账号

// 对话框
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref<FormInstance>()
const form = reactive<{
  id?: number | null,
  userId?: number | null,
  realName: string,
  gender: string,
  phone: string,
  idCard: string,
  email: string,
  status: number
}>({
  id: null,
  userId: null,
  realName: '',
  gender: '',
  phone: '',
  idCard: '',
  email: '',
  status: 1
})

// 表单验证规则
const rules: FormRules = {
  realName: [
    { required: true, message: '请输入姓名', trigger: 'blur' }
  ],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }
  ],
  idCard: [
    { pattern: /(^\d{15}$)|(^\d{18}$)|(^\d{17}(\d|X|x)$)/, message: '身份证号格式不正确', trigger: 'blur' }
  ],
  email: [
    { type: 'email', message: '邮箱格式不正确', trigger: 'blur' }
  ]
}

// 获取列表
const getList = async () => {
  loading.value = true
  try {
    const params: any = {
      page: pagination.page,
      size: pagination.size
    }
    
    if (searchForm.realName) params.realName = searchForm.realName
    if (searchForm.phone) params.phone = searchForm.phone
    if (searchForm.idCard) params.idCard = searchForm.idCard
    if (searchForm.status !== null) params.status = searchForm.status
    
    const response = await axios.get('/api/owner/list', { params })
    
    if (response.data.code === 200) {
      tableData.value = response.data.data.records
      pagination.total = response.data.data.total
    } else {
      ElMessage.error(response.data.msg || '查询失败')
    }
  } catch (error: any) {
    ElMessage.error(error.response?.data?.msg || '查询失败')
  } finally {
    loading.value = false
  }
}

// 重置搜索
const resetSearch = () => {
  searchForm.realName = ''
  searchForm.phone = ''
  searchForm.idCard = ''
  searchForm.status = null
  pagination.page = 1
  getList()
}

// 获取用户列表（业主角色且未绑定业主档案的用户）
const getUserList = async () => {
  try {
    const response = await axios.get('/api/user/list', {
      params: {
        page: 1,
        size: 1000,
        role: 'owner'
      }
    })
    
    if (response.data.code === 200) {
      const users = response.data.data.records
      
      // 获取已绑定的用户ID
      const ownerResponse = await axios.get('/api/owner/list', {
        params: { page: 1, size: 1000 }
      })
      
      const boundUserIds = new Set()
      if (ownerResponse.data.code === 200) {
        ownerResponse.data.data.records.forEach((owner: any) => {
          if (owner.userId) {
            boundUserIds.add(owner.userId)
          }
        })
      }
      
      // 标记已绑定的用户
      userList.value = users.map((user: any) => ({
        ...user,
        hasOwner: boundUserIds.has(user.id)
      }))
    }
  } catch (error: any) {
    console.error('获取用户列表失败:', error)
  }
}

// 批量选择变化
const handleSelectionChange = (selection: any[]) => {
  selectedIds.value = selection.map(item => item.id)
}

// 新增
const handleAdd = () => {
  isEdit.value = false
  accountBindType.value = 'auto'
  form.id = null
  form.userId = null
  form.realName = ''
  form.gender = ''
  form.phone = ''
  form.idCard = ''
  form.email = ''
  form.status = 1
  getUserList() // 获取用户列表
  dialogVisible.value = true
  nextTick(() => {
    formRef.value?.clearValidate()
  })
}

// 修改
const handleEdit = (row: any) => {
  isEdit.value = true
  form.id = row.id
  form.realName = row.realName
  form.gender = row.gender || ''
  form.phone = row.phone
  form.idCard = row.idCard || ''
  form.email = row.email || ''
  form.status = row.status
  dialogVisible.value = true
  nextTick(() => {
    formRef.value?.clearValidate()
  })
}

// 提交
const handleSubmit = async () => {
  if (!formRef.value) return
  
  // 如果是选择已有账号方式，需要验证是否选择了用户
  if (!isEdit.value && accountBindType.value === 'select' && !form.userId) {
    ElMessage.warning('请选择用户账号')
    return
  }
  
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    
    try {
      let response
      if (isEdit.value) {
        // 修改
        response = await axios.put('/api/owner/update', form)
      } else {
        // 新增 - 根据绑定方式决定传入的数据
        const submitData = { ...form }
        if (accountBindType.value === 'auto') {
          // 自动创建账号，不传 userId
          delete submitData.userId
        }
        // 如果是 select 方式，submitData 中已经包含了 userId
        response = await axios.post('/api/owner/add', submitData)
      }
      
      if (response.data.code === 200) {
        let successMsg = isEdit.value ? '修改成功' : '新增成功'
        if (!isEdit.value && accountBindType.value === 'auto') {
          successMsg = response.data.msg || successMsg
        }
        ElMessage.success(successMsg)
        dialogVisible.value = false
        getList()
      } else {
        ElMessage.error(response.data.msg || (isEdit.value ? '修改失败' : '新增失败'))
      }
    } catch (error: any) {
      ElMessage.error(error.response?.data?.msg || (isEdit.value ? '修改失败' : '新增失败'))
    }
  })
}

// 删除
const handleDelete = (row: any) => {
  ElMessageBox.confirm(`确定要删除业主"${row.realName}"吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const response = await axios.delete(`/api/owner/delete/${row.id}`)
      
      if (response.data.code === 200) {
        ElMessage.success('删除成功')
        getList()
      } else {
        ElMessage.error(response.data.msg || '删除失败')
      }
    } catch (error: any) {
      ElMessage.error(error.response?.data?.msg || '删除失败')
    }
  }).catch(() => {
    // 取消删除
  })
}

// 批量删除
const handleBatchDelete = () => {
  if (selectedIds.value.length === 0) {
    ElMessage.warning('请先选择要删除的业主')
    return
  }

  ElMessageBox.confirm(`确定要删除选中的 ${selectedIds.value.length} 位业主吗？`, '批量删除', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const response = await axios.delete('/api/owner/deleteBatch', {
        data: selectedIds.value
      })
      
      if (response.data.code === 200) {
        ElMessage.success('删除成功')
        selectedIds.value = []
        getList()
      } else {
        ElMessage.error(response.data.msg || '删除失败')
      }
    } catch (error: any) {
      ElMessage.error(error.response?.data?.msg || '删除失败')
    }
  }).catch(() => {
    // 取消删除
  })
}

// 初始化
onMounted(() => {
  getList()
})
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.search-form {
  margin-bottom: 20px;
}
</style>
