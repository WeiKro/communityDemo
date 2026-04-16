<template>
  <el-card shadow="hover">
    <template #header>
      <div class="card-header">
        <div class="header-title">
          <el-icon><warning /></el-icon>
          <span>投诉列表</span>
        </div>
        <el-button type="danger" :disabled="selectedIds.length === 0" @click="handleBatchDelete">
          批量删除 ({{ selectedIds.length }})
        </el-button>
      </div>
    </template>

    <!-- 搜索栏 -->
    <el-form :inline="true" :model="searchForm" class="search-form">
      <el-form-item label="业主姓名">
        <el-input v-model="searchForm.ownerName" placeholder="请输入业主姓名" clearable />
      </el-form-item>
      <el-form-item label="投诉类型">
        <el-select v-model="searchForm.type" placeholder="请选择类型" clearable style="width: 150px">
          <el-option label="设施损坏" value="设施损坏" />
          <el-option label="环境卫生" value="环境卫生" />
          <el-option label="噪音扰民" value="噪音扰民" />
          <el-option label="服务态度" value="服务态度" />
          <el-option label="安全隐患" value="安全隐患" />
          <el-option label="其他" value="其他" />
        </el-select>
      </el-form-item>
      <el-form-item label="处理状态">
        <el-select v-model="searchForm.status" placeholder="请选择状态" clearable style="width: 150px">
          <el-option label="待处理" value="pending" />
          <el-option label="处理中" value="processing" />
          <el-option label="已完成" value="completed" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="getList">
          <el-icon><search /></el-icon>
          <span>查询</span>
        </el-button>
        <el-button @click="resetSearch">
          <el-icon><refresh /></el-icon>
          <span>重置</span>
        </el-button>
      </el-form-item>
    </el-form>

    <!-- 表格 -->
    <el-table :data="tableData" border stripe v-loading="loading" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" />
      <el-table-column prop="id" label="投诉ID" width="80" />
      <el-table-column prop="title" label="投诉标题" width="180" show-overflow-tooltip />
      <el-table-column prop="type" label="投诉类型" width="120" />
      <el-table-column prop="ownerName" label="投诉人" width="120" />
      <el-table-column prop="ownerPhone" label="联系电话" width="130" />
      <el-table-column prop="content" label="投诉内容" min-width="200" show-overflow-tooltip />
      <el-table-column label="图片" width="80" align="center">
        <template #default="{ row }">
          <el-tag v-if="row.images && row.images.trim()" type="success" size="small">
            <el-icon><picture /></el-icon>
            {{ row.images.split(',').length }}
          </el-tag>
          <el-tag v-else type="info" size="small">无</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="status" label="处理状态" width="100">
        <template #default="{ row }">
          <el-tag :type="getStatusType(row.status)">
            {{ getStatusText(row.status) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="提交时间" width="180">
        <template #default="{ row }">
          <span>{{ formatDateTime(row.createTime) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" size="small" @click="handleView(row)">查看</el-button>
          <el-button v-if="row.status === 'pending'" type="warning" size="small" @click="handleAccept(row)">受理</el-button>
          <el-button v-if="row.status === 'processing'" type="success" size="small" @click="handleProcess(row)">处理</el-button>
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

    <!-- 查看详情对话框 -->
    <ComplaintDetail 
      v-model="detailVisible" 
      :complaint="currentComplaint"
      @refresh="getList"
    />

    <!-- 受理投诉对话框 -->
    <el-dialog v-model="acceptVisible" title="受理投诉" width="600px">
      <el-form :model="acceptForm" :rules="acceptRules" ref="acceptFormRef" label-width="100px">
        <el-form-item label="受理意见" prop="handleOpinion">
          <el-input 
            v-model="acceptForm.handleOpinion" 
            type="textarea" 
            :rows="5" 
            placeholder="请输入受理意见" 
            maxlength="500" 
            show-word-limit 
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="acceptVisible = false">取消</el-button>
        <el-button type="primary" @click="submitAccept">确认受理</el-button>
      </template>
    </el-dialog>

    <!-- 处理投诉对话框 -->
    <el-dialog v-model="processVisible" title="处理投诉" width="600px">
      <el-form :model="processForm" :rules="processRules" ref="processFormRef" label-width="100px">
        <el-form-item label="处理结果" prop="handleResult">
          <el-input 
            v-model="processForm.handleResult" 
            type="textarea" 
            :rows="5" 
            placeholder="请输入处理结果" 
            maxlength="500" 
            show-word-limit 
          />
        </el-form-item>
        <el-form-item label="发送通知">
          <el-checkbox v-model="processForm.sendNotification" :true-label="true" :false-label="false">
            处理完成后通知业主
          </el-checkbox>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="processVisible = false">取消</el-button>
        <el-button type="primary" @click="submitProcess">确认处理</el-button>
      </template>
    </el-dialog>
  </el-card>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, nextTick } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import { Warning, Search, Refresh, Picture } from '@element-plus/icons-vue'
import request, { type ApiResponse } from '@/api/request'
import { formatDateTime } from '@/utils/dateFormat'
import ComplaintDetail from '@/components/common/ComplaintDetail.vue'

// 搜索表单
const searchForm = reactive({
  ownerName: '',
  type: '',
  status: ''
})

// 分页
const pagination = reactive({
  page: 1,
  size: 10,
  total: 0
})

// 表格数据
const tableData = ref<any[]>([])
const loading = ref(false)

// 批量选择
const selectedIds = ref<number[]>([])

// 对话框
const detailVisible = ref(false)
const acceptVisible = ref(false)
const processVisible = ref(false)
const currentComplaint = ref<any>(null)
const acceptFormRef = ref<FormInstance>()
const processFormRef = ref<FormInstance>()

const acceptForm = reactive({
  id: null as number | null,
  handleOpinion: ''
})

const processForm = reactive({
  id: null as number | null,
  handleResult: '',
  sendNotification: true // 默认勾选发送通知
})

// 表单验证规则
const acceptRules: FormRules = {
  handleOpinion: [
    { required: true, message: '请输入受理意见', trigger: 'blur' }
  ]
}

const processRules: FormRules = {
  handleResult: [
    { required: true, message: '请输入处理结果', trigger: 'blur' }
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
    
    if (searchForm.ownerName) params.ownerName = searchForm.ownerName
    if (searchForm.type) params.type = searchForm.type
    if (searchForm.status) params.status = searchForm.status
    
    const response = await request.get('/complaint/list', { params }) as ApiResponse
    
    if (response.code === 200) {
      tableData.value = response.data.records || []
      pagination.total = response.data.total || 0
    } else {
      ElMessage.error(response.msg || '查询失败')
    }
  } catch (error: any) {
    ElMessage.error(error.message || '查询失败')
  } finally {
    loading.value = false
  }
}

// 重置搜索
const resetSearch = () => {
  searchForm.ownerName = ''
  searchForm.type = ''
  searchForm.status = ''
  pagination.page = 1
  getList()
}

// 批量选择变化
const handleSelectionChange = (selection: any[]) => {
  selectedIds.value = selection.map(item => item.id)
}

// 获取状态文本
const getStatusText = (status: string) => {
  const statusMap: any = {
    'pending': '待处理',
    'processing': '处理中',
    'completed': '已完成'
  }
  return statusMap[status] || '未知'
}

// 获取状态类型
const getStatusType = (status: string) => {
  const typeMap: any = {
    'pending': 'danger',
    'processing': 'warning',
    'completed': 'success'
  }
  return typeMap[status] || 'info'
}

// ========== 图片功能预留，待后续完善 ==========
// const getImageList = (imagesStr: string) => { ... }
// ===============================================

// 查看详情
const handleView = (row: any) => {
  currentComplaint.value = row
  detailVisible.value = true
}

// 受理投诉
const handleAccept = (row: any) => {
  currentComplaint.value = row
  acceptForm.id = row.id
  acceptForm.handleOpinion = row.handleOpinion || ''
  acceptVisible.value = true
  nextTick(() => {
    acceptFormRef.value?.clearValidate()
  })
}

// 提交受理
const submitAccept = async () => {
  if (!acceptFormRef.value) return
  
  await acceptFormRef.value.validate(async (valid) => {
    if (!valid) return
    
    try {
      const response = await request.put(`/complaint/handle/${acceptForm.id}`, {
        handleOpinion: acceptForm.handleOpinion,
        status: 'processing'
      }) as ApiResponse
      
      if (response.code === 200) {
        ElMessage.success('受理成功')
        acceptVisible.value = false
        getList()
      } else {
        ElMessage.error(response.msg || '受理失败')
      }
    } catch (error: any) {
      ElMessage.error(error.message || '受理失败')
    }
  })
}

// 处理投诉
const handleProcess = (row: any) => {
  currentComplaint.value = row
  processForm.id = row.id
  processForm.handleResult = row.handleResult || ''
  processForm.sendNotification = true // 默认勾选
  processVisible.value = true
  nextTick(() => {
    processFormRef.value?.clearValidate()
  })
}

// 提交处理结果
const submitProcess = async () => {
  if (!processFormRef.value) return
  
  await processFormRef.value.validate(async (valid) => {
    if (!valid) return
    
    try {
      const response = await request.put(`/complaint/process/${processForm.id}`, {
        handleResult: processForm.handleResult,
        status: 'completed',
        sendNotification: processForm.sendNotification.toString()
      }) as ApiResponse
      
      if (response.code === 200) {
        ElMessage.success('处理成功')
        processVisible.value = false
        getList()
      } else {
        ElMessage.error(response.msg || '处理失败')
      }
    } catch (error: any) {
      ElMessage.error(error.message || '处理失败')
    }
  })
}

// 删除
const handleDelete = (row: any) => {
  ElMessageBox.confirm(`确定要删除投诉"${row.title}"吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const response = await request.delete(`/complaint/delete/${row.id}`) as ApiResponse
      
      if (response.code === 200) {
        ElMessage.success('删除成功')
        getList()
      } else {
        ElMessage.error(response.msg || '删除失败')
      }
    } catch (error: any) {
      ElMessage.error(error.message || '删除失败')
    }
  }).catch(() => {
    // 取消删除
  })
}

// 批量删除
const handleBatchDelete = () => {
  if (selectedIds.value.length === 0) {
    ElMessage.warning('请先选择要删除的投诉')
    return
  }

  ElMessageBox.confirm(`确定要删除选中的 ${selectedIds.value.length} 条投诉吗？`, '批量删除', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const response = await request.delete('/complaint/deleteBatch', {
        data: selectedIds.value
      }) as ApiResponse
      
      if (response.code === 200) {
        ElMessage.success('删除成功')
        selectedIds.value = []
        getList()
      } else {
        ElMessage.error(response.msg || '删除失败')
      }
    } catch (error: any) {
      ElMessage.error(error.message || '删除失败')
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

.header-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 16px;
  font-weight: bold;
}

.search-form {
  margin-bottom: 20px;
}

</style>
