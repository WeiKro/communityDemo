<template>
  <el-card shadow="hover">
    <template #header>
      <div class="card-header">
        <span>楼栋管理</span>
        <el-button type="primary" @click="handleAdd">新增楼栋</el-button>
      </div>
    </template>

    <!-- 搜索栏 -->
    <el-form :inline="true" :model="searchForm" class="search-form">
      <el-form-item label="楼栋名称">
        <el-input v-model="searchForm.name" placeholder="请输入楼栋名称" clearable />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="getList">查询</el-button>
        <el-button @click="resetSearch">重置</el-button>
      </el-form-item>
    </el-form>

    <!-- 表格 -->
    <el-table :data="tableData" border stripe v-loading="loading">
      <el-table-column prop="id" label="楼栋ID" width="100" />
      <el-table-column prop="name" label="楼栋名称" width="200" />
      <el-table-column prop="totalFloors" label="总楼层数" width="120" />
      <el-table-column prop="totalUnits" label="总单元数" width="120" />
      <el-table-column prop="houseCount" label="房屋数量" width="120">
        <template #default="{ row }">
          <el-tag v-if="row.houseCount > 0" type="success">{{ row.houseCount }} 套</el-tag>
          <el-tag v-else type="info">未分配</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="创建时间" width="180">
        <template #default="{ row }">
          <span>{{ formatDateTime(row.createTime) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="150" fixed="right">
        <template #default="{ row }">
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

    <!-- 新增对话框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="500px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="楼栋名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入楼栋名称，如：1号楼" />
        </el-form-item>
        <el-form-item label="总楼层数" prop="totalFloors">
          <el-input-number v-model="form.totalFloors" :min="1" placeholder="请输入总楼层数" style="width: 100%" />
        </el-form-item>
        <el-form-item label="总单元数" prop="totalUnits">
          <el-input-number v-model="form.totalUnits" :min="1" placeholder="请输入总单元数" style="width: 100%" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </el-card>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import axios from 'axios'
import { formatDateTime } from '@/utils/dateFormat'

// 搜索表单
const searchForm = reactive({
  name: ''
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

// 新增对话框
const dialogVisible = ref(false)
const dialogTitle = ref('新增楼栋')
const formRef = ref<FormInstance>()
const form = reactive({
  name: '',
  totalFloors: null,
  totalUnits: null
})

// 表单验证规则
const rules: FormRules = {
  name: [
    { required: true, message: '请输入楼栋名称', trigger: 'blur' }
  ],
  totalFloors: [
    { required: true, message: '请输入总楼层数', trigger: 'blur' }
  ],
  totalUnits: [
    { required: true, message: '请输入总单元数', trigger: 'blur' }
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
    
    if (searchForm.name) {
      params.name = searchForm.name
    }

    const response = await axios.get('/api/building/list', { params })
    
    if (response.data.code === 200) {
      tableData.value = response.data.data.records
      pagination.total = response.data.data.total
    }
  } catch (error: any) {
    ElMessage.error(error.response?.data?.msg || '获取列表失败')
  } finally {
    loading.value = false
  }
}

// 重置搜索
const resetSearch = () => {
  searchForm.name = ''
  pagination.page = 1
  getList()
}

// 新增
const handleAdd = () => {
  dialogTitle.value = '新增楼栋'
  dialogVisible.value = true
  resetForm()
}

// 重置表单
const resetForm = () => {
  form.name = ''
  form.totalFloors = null
  form.totalUnits = null
  formRef.value?.clearValidate()
}

// 提交
const handleSubmit = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    
    try {
      const response = await axios.post('/api/building/add', form)
      
      if (response.data.code === 200) {
        ElMessage.success('新增成功')
        dialogVisible.value = false
        getList()
      } else {
        ElMessage.error(response.data.msg || '新增失败')
      }
    } catch (error: any) {
      ElMessage.error(error.response?.data?.msg || '新增失败')
    }
  })
}

// 删除
const handleDelete = (row: any) => {
  ElMessageBox.confirm(`确定要删除楼栋"${row.name}"吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const response = await axios.delete(`/api/building/delete/${row.id}`)
      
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

.search-form {
  margin-bottom: 20px;
}
</style>
