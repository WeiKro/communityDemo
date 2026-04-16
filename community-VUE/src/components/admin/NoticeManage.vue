<template>
  <el-card shadow="hover">
    <template #header>
      <div class="card-header">
        <div class="header-title">
          <el-icon><bell /></el-icon>
          <span>公告管理</span>
        </div>
        <div>
          <el-button type="danger" :disabled="selectedIds.length === 0" @click="handleBatchDelete">
            批量删除 ({{ selectedIds.length }})
          </el-button>
          <el-button type="primary" @click="handleAdd">
            <el-icon><plus /></el-icon>
            <span>发布公告</span>
          </el-button>
        </div>
      </div>
    </template>

    <!-- 搜索栏 -->
    <el-form :inline="true" :model="searchForm" class="search-form">
      <el-form-item label="公告标题">
        <el-input v-model="searchForm.title" placeholder="请输入公告标题" clearable />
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
      <el-table-column prop="id" label="公告ID" width="80" />
      <el-table-column prop="title" label="公告标题" min-width="200" show-overflow-tooltip />
      <el-table-column prop="publisherName" label="发布人" width="120" />
      <el-table-column prop="isTop" label="置顶" width="80">
        <template #default="{ row }">
          <el-tag :type="row.isTop === 1 ? 'danger' : 'info'">
            {{ row.isTop === 1 ? '置顶' : '普通' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="publishTime" label="发布时间" width="180">
        <template #default="{ row }">
          <span>{{ formatDateTime(row.publishTime) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="280" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" size="small" @click="handleView(row)">查看</el-button>
          <el-button type="warning" size="small" @click="handleEdit(row)">修改</el-button>
          <el-button 
            :type="row.isTop === 1 ? 'info' : 'danger'" 
            size="small" 
            @click="handleToggleTop(row)"
          >
            {{ row.isTop === 1 ? '取消置顶' : '置顶' }}
          </el-button>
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

    <!-- 新增/修改公告对话框 -->
    <el-dialog 
      v-model="dialogVisible" 
      :title="isEdit ? '修改公告' : '发布公告'" 
      width="800px"
      :close-on-click-modal="false"
    >
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="公告标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入公告标题" maxlength="100" show-word-limit clearable />
        </el-form-item>
        <el-form-item label="是否置顶" prop="isTop">
          <el-radio-group v-model="form.isTop">
            <el-radio :value="1">
              <el-icon style="vertical-align: middle; color: #f56c6c;"><top /></el-icon>
              <span style="margin-left: 4px;">置顶</span>
            </el-radio>
            <el-radio :value="0">
              <el-icon style="vertical-align: middle; color: #909399;"><bottom /></el-icon>
              <span style="margin-left: 4px;">普通</span>
            </el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="公告内容" prop="content">
          <el-input 
            v-model="form.content" 
            type="textarea" 
            :rows="12" 
            placeholder="请输入公告内容" 
            maxlength="2000" 
            show-word-limit 
          />
        </el-form-item>
        <el-form-item label="发送通知" v-if="!isEdit">
          <el-checkbox v-model="form.sendNotification" :true-label="true" :false-label="false">
            发布后通知所有业主
          </el-checkbox>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">{{ isEdit ? '保存' : '发布' }}</el-button>
      </template>
    </el-dialog>

    <!-- 查看详情对话框 -->
    <el-dialog v-model="detailVisible" title="公告详情" width="800px">
      <div v-if="currentNotice" class="notice-detail">
        <h2 class="detail-title">{{ currentNotice.title }}</h2>
        <div class="detail-meta">
          <span>
            <el-icon><user /></el-icon>
            发布人：{{ currentNotice.publisherName }}
          </span>
          <span>
            <el-icon><clock /></el-icon>
            发布时间：{{ formatDateTime(currentNotice.publishTime) }}
          </span>
          <el-tag v-if="currentNotice.isTop === 1" type="danger" size="small">置顶</el-tag>
        </div>
        <el-divider />
        <div class="detail-content">{{ currentNotice.content }}</div>
      </div>
      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </el-card>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, nextTick } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import { Bell, Search, Refresh, Plus, User, Clock, Top, Bottom } from '@element-plus/icons-vue'
import request from '@/api/request'
import { formatDateTime } from '@/utils/dateFormat'

// 搜索表单
const searchForm = reactive({
  title: ''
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
const dialogVisible = ref(false)
const detailVisible = ref(false)
const isEdit = ref(false)
const formRef = ref<FormInstance>()
const currentNotice = ref<any>(null)

const form = reactive({
  id: null as number | null,
  title: '',
  content: '',
  isTop: 0,
  sendNotification: true // 默认勾选发送通知
})

// 表单验证规则
const rules: FormRules = {
  title: [
    { required: true, message: '请输入公告标题', trigger: 'blur' }
  ],
  content: [
    { required: true, message: '请输入公告内容', trigger: 'blur' },
    { min: 10, message: '公告内容至少10个字符', trigger: 'blur' }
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
    
    if (searchForm.title) params.title = searchForm.title
    
    const response = await request.get('/notice/list', { params })
    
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
  searchForm.title = ''
  pagination.page = 1
  getList()
}

// 批量选择变化
const handleSelectionChange = (selection: any[]) => {
  selectedIds.value = selection.map(item => item.id)
}

// 新增
const handleAdd = () => {
  isEdit.value = false
  form.id = null
  form.title = ''
  form.content = ''
  form.isTop = 0
  form.sendNotification = true // 默认勾选
  dialogVisible.value = true
  nextTick(() => {
    formRef.value?.clearValidate()
  })
}

// 修改
const handleEdit = (row: any) => {
  isEdit.value = true
  form.id = row.id
  form.title = row.title
  form.content = row.content
  form.isTop = row.isTop
  dialogVisible.value = true
  nextTick(() => {
    formRef.value?.clearValidate()
  })
}

// 查看详情
const handleView = (row: any) => {
  currentNotice.value = row
  detailVisible.value = true
}

// 提交
const handleSubmit = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    
    try {
      let response
      if (isEdit.value) {
        response = await request.put('/notice/update', form)
      } else {
        response = await request.post('/notice/add', form)
      }
      
      if (response.code === 200) {
        ElMessage.success(isEdit.value ? '修改成功' : '发布成功')
        dialogVisible.value = false
        getList()
      } else {
        ElMessage.error(response.msg || (isEdit.value ? '修改失败' : '发布失败'))
      }
    } catch (error: any) {
      ElMessage.error(error.message || (isEdit.value ? '修改失败' : '发布失败'))
    }
  })
}

// 置顶/取消置顶
const handleToggleTop = (row: any) => {
  const action = row.isTop === 1 ? '取消置顶' : '置顶'
  ElMessageBox.confirm(`确定要${action}公告"${row.title}"吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const response = await request.put(`/notice/top/${row.id}`)
      
      if (response.code === 200) {
        ElMessage.success(response.msg || `${action}成功`)
        getList()
      } else {
        ElMessage.error(response.msg || `${action}失败`)
      }
    } catch (error: any) {
      ElMessage.error(error.message || `${action}失败`)
    }
  }).catch(() => {
    // 取消操作
  })
}

// 删除
const handleDelete = (row: any) => {
  ElMessageBox.confirm(`确定要删除公告"${row.title}"吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const response = await request.delete(`/notice/delete/${row.id}`)
      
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
    ElMessage.warning('请先选择要删除的公告')
    return
  }

  ElMessageBox.confirm(`确定要删除选中的 ${selectedIds.value.length} 条公告吗？`, '批量删除', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const response = await request.delete('/notice/deleteBatch', {
        data: selectedIds.value
      })
      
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

.notice-detail {
  padding: 20px;
}

.detail-title {
  font-size: 24px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 15px 0;
  text-align: center;
  line-height: 1.4;
}

.detail-meta {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 30px;
  color: #909399;
  font-size: 14px;
  margin-bottom: 10px;
}

.detail-meta span {
  display: flex;
  align-items: center;
  gap: 5px;
}

.detail-content {
  font-size: 16px;
  line-height: 2;
  color: #606266;
  white-space: pre-wrap;
  text-indent: 2em;
}
</style>
