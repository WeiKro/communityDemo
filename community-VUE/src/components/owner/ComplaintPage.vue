<template>
  <el-card shadow="hover">
    <template #header>
      <div class="card-header">
        <div class="header-title">
          <el-icon><warning /></el-icon>
          <span>我的投诉</span>
        </div>
        <el-button type="primary" @click="handleAdd">
          <el-icon><plus /></el-icon>
          <span>新增投诉</span>
        </el-button>
      </div>
    </template>

    <!-- 筛选区域 -->
    <el-form :inline="true" class="filter-form">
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
    <el-table :data="tableData" border stripe v-loading="loading">
      <el-table-column prop="id" label="投诉ID" width="80" />
      <el-table-column prop="title" label="投诉标题" width="200" show-overflow-tooltip />
      <el-table-column prop="type" label="投诉类型" width="120" />
      <el-table-column prop="content" label="投诉内容" show-overflow-tooltip />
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
      <el-table-column label="操作" width="180" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" size="small" @click="handleView(row)">查看详情</el-button>
          <el-button v-if="row.status === 'pending'" type="danger" size="small" @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页 -->
    <el-pagination
      v-model:current-page="pagination.page"
      v-model:page-size="pagination.size"
      :total="pagination.total"
      :page-sizes="[10, 20, 50]"
      layout="total, sizes, prev, pager, next, jumper"
      @size-change="getList"
      @current-change="getList"
      style="margin-top: 20px; justify-content: flex-end"
    />

    <!-- 新增对话框 -->
    <el-dialog v-model="addVisible" title="新增投诉" width="700px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="投诉标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入投诉标题" maxlength="50" show-word-limit />
        </el-form-item>
        <el-form-item label="投诉类型" prop="type">
          <el-select v-model="form.type" placeholder="请选择投诉类型" style="width: 100%">
            <el-option label="设施损坏" value="设施损坏" />
            <el-option label="环境卫生" value="环境卫生" />
            <el-option label="噪音扰民" value="噪音扰民" />
            <el-option label="服务态度" value="服务态度" />
            <el-option label="安全隐患" value="安全隐患" />
            <el-option label="其他" value="其他" />
          </el-select>
        </el-form-item>
        <el-form-item label="投诉内容" prop="content">
          <el-input 
            v-model="form.content" 
            type="textarea" 
            :rows="6" 
            placeholder="请详细描述您的投诉内容" 
            maxlength="500" 
            show-word-limit 
          />
        </el-form-item>
        <el-form-item label="上传图片">
          <el-upload
            v-model:file-list="fileList"
            list-type="picture-card"
            :auto-upload="false"
            :on-change="handleFileChange"
            :on-remove="handleFileRemove"
            :on-preview="handlePreview"
            :before-upload="beforeUpload"
            :limit="3"
            accept="image/jpeg,image/jpg,image/png,image/gif,image/webp"
          >
            <el-icon><plus /></el-icon>
          </el-upload>
          <div class="upload-tip">支持jpg、png、gif、webp格式，单张最大5MB，最多3张</div>
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="addVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">提交</el-button>
      </template>
    </el-dialog>

    <!-- 查看详情对话框 -->
    <ComplaintDetail 
      v-model="detailVisible" 
      :complaint="currentComplaint"
      :show-evaluation-actions="true"
      @refresh="getList"
    />
  </el-card>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, nextTick } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import { Warning, Search, Refresh, Plus } from '@element-plus/icons-vue'
import request, { type ApiResponse } from '@/api/request'
import { formatDateTime } from '@/utils/dateFormat'
import ComplaintDetail from '@/components/common/ComplaintDetail.vue'

// 搜索表单
const searchForm = reactive({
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

// 对话框
const addVisible = ref(false)
const detailVisible = ref(false)
const formRef = ref<FormInstance>()
const currentComplaint = ref<any>(null)

const form = reactive({
  title: '',
  type: '',
  content: '',
  images: '' // 图片文件名，多个用逗号分隔
})

// 文件列表
const fileList = ref<any[]>([])

// 表单验证规则
const rules: FormRules = {
  title: [
    { required: true, message: '请输入投诉标题', trigger: 'blur' }
  ],
  type: [
    { required: true, message: '请选择投诉类型', trigger: 'change' }
  ],
  content: [
    { required: true, message: '请输入投诉内容', trigger: 'blur' },
    { min: 10, message: '投诉内容至少10个字符', trigger: 'blur' }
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
    
    if (searchForm.status !== '') params.status = searchForm.status
    
    const response = await request.get('/complaint/myComplaints', { params }) as ApiResponse
    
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
  searchForm.status = ''
  pagination.page = 1
  getList()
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

// ========== 图片上传功能 ==========

// 图片压缩函数
const compressImage = (file: File, maxSize: number = 500): Promise<Blob> => {
  return new Promise((resolve, reject) => {
    const reader = new FileReader()
    reader.readAsDataURL(file)
    reader.onload = (e) => {
      const img = new Image()
      img.src = e.target?.result as string
      img.onload = () => {
        const canvas = document.createElement('canvas')
        const ctx = canvas.getContext('2d')
        
        // 计算压缩比例
        let width = img.width
        let height = img.height
        const maxWidth = 1920
        const maxHeight = 1920
        
        if (width > maxWidth || height > maxHeight) {
          if (width > height) {
            height = (height * maxWidth) / width
            width = maxWidth
          } else {
            width = (width * maxHeight) / height
            height = maxHeight
          }
        }
        
        canvas.width = width
        canvas.height = height
        ctx?.drawImage(img, 0, 0, width, height)
        
        // 压缩质量
        let quality = 0.8
        if (file.size > maxSize * 1024) {
          quality = 0.6
        }
        
        canvas.toBlob(
          (blob) => {
            if (blob) {
              resolve(blob)
            } else {
              reject(new Error('图片压缩失败'))
            }
          },
          file.type,
          quality
        )
      }
      img.onerror = () => reject(new Error('图片加载失败'))
    }
    reader.onerror = () => reject(new Error('文件读取失败'))
  })
}

// 文件选择前的验证
const beforeUpload = (file: File) => {
  const isImage = /^image\/(jpeg|jpg|png|gif|webp)$/.test(file.type)
  const isLt5M = file.size / 1024 / 1024 < 5

  if (!isImage) {
    ElMessage.error('只能上传图片格式文件！')
    return false
  }
  if (!isLt5M) {
    ElMessage.error('图片大小不能超过 5MB！')
    return false
  }
  return true
}

// 文件改变时
const handleFileChange = (file: any, uploadFiles: any[]) => {
  // 验证通过后添加到列表
  if (file.raw && beforeUpload(file.raw)) {
    fileList.value = uploadFiles
  }
}

// 删除文件
const handleFileRemove = (file: any, uploadFiles: any[]) => {
  fileList.value = uploadFiles
}

// 预览图片
const handlePreview = (file: any) => {
  window.open(file.url)
}

// 上传所有图片到服务器
const uploadImages = async (): Promise<string> => {
  if (fileList.value.length === 0) {
    return ''
  }

  const uploadedFileNames: string[] = []
  
  for (const file of fileList.value) {
    try {
      // 压缩图片
      const compressedBlob = await compressImage(file.raw)
      
      // 创建FormData
      const formData = new FormData()
      formData.append('file', compressedBlob, file.name)
      
      // 上传到服务器
      const response = await request.post('/file/upload', formData, {
        headers: {
          'Content-Type': 'multipart/form-data'
        }
      }) as ApiResponse
      
      if (response.code === 200) {
        uploadedFileNames.push(response.data)
      } else {
        ElMessage.error(`图片 ${file.name} 上传失败：${response.msg}`)
        throw new Error(response.msg)
      }
    } catch (error: any) {
      ElMessage.error(`图片上传失败：${error.message}`)
      throw error
    }
  }
  
  // 返回逗号分隔的文件名字符串
  return uploadedFileNames.join(',')
}

// ===============================================

// 新增
const handleAdd = () => {
  form.title = ''
  form.type = ''
  form.content = ''
  form.images = ''
  fileList.value = []
  addVisible.value = true
  nextTick(() => {
    formRef.value?.clearValidate()
  })
}

// 查看详情
const handleView = (row: any) => {
  currentComplaint.value = row
  detailVisible.value = true
}

// 提交
const handleSubmit = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    
    try {
      // 先上传图片
      const uploadingMsg = ElMessage({
        message: '正在上传图片，请稍候...',
        duration: 0,
        type: 'info'
      })
      
      const imagesStr = await uploadImages()
      form.images = imagesStr
      
      uploadingMsg.close()
      
      // 再提交投诉数据
      const response = await request.post('/complaint/add', form) as ApiResponse
      
      if (response.code === 200) {
        ElMessage.success('提交成功')
        addVisible.value = false
        getList()
      } else {
        ElMessage.error(response.msg || '提交失败')
      }
    } catch (error: any) {
      ElMessage.error(error.message || '提交失败')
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
  font-weight: 600;
  font-size: 16px;
}

.header-title {
  display: flex;
  align-items: center;
  gap: 8px;
}

.filter-form {
  margin-bottom: 20px;
}

.upload-tip {
  color: #909399;
  font-size: 12px;
  margin-top: 8px;
  line-height: 1.5;
}

</style>
