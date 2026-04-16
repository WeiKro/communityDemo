<template>
  <div class="fee-type-manage">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>费用类型管理</span>
          <el-button type="primary" @click="handleAdd">新增费用类型</el-button>
        </div>
      </template>

      <!-- 搜索区域 -->
      <el-form :inline="true" style="margin-bottom: 20px;">
        <el-form-item label="费用名称">
          <el-input v-model="searchForm.name" placeholder="请输入费用名称" clearable style="width: 200px" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadFeeTypeList">查询</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>

      <!-- 表格 -->
      <el-table :data="tableData" border stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="费用名称" width="150" />
        <el-table-column prop="unitPrice" label="单价（元）" width="120">
          <template #default="{ row }">
            <span v-if="row.unitPrice">{{ row.unitPrice.toFixed(2) }}</span>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="说明" />
        <el-table-column prop="createTime" label="创建时间" width="180">
          <template #default="{ row }">
            <span>{{ formatDateTime(row.createTime) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="handleEdit(row)">修改</el-button>
            <el-button type="danger" size="small" @click="handleDelete(row.id)">删除</el-button>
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
        @size-change="loadFeeTypeList"
        @current-change="loadFeeTypeList"
        style="margin-top: 20px; justify-content: flex-end;"
      />
    </el-card>

    <!-- 新增/修改对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '修改费用类型' : '新增费用类型'"
      width="600px"
    >
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="费用名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入费用名称" />
        </el-form-item>
        <el-form-item label="单价（元）" prop="unitPrice">
          <el-input-number v-model="form.unitPrice" :min="0" :precision="2" placeholder="请输入单价" style="width: 100%" />
        </el-form-item>
        <el-form-item label="说明" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="4" placeholder="请输入说明" />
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
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import service from '@/api/request'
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

// 对话框
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref()

// 表单数据
const form = reactive({
  id: null as number | null,
  name: '',
  unitPrice: null as number | null,
  description: ''
})

// 表单验证规则
const rules = {
  name: [
    { required: true, message: '请输入费用名称', trigger: 'blur' }
  ]
}

// 加载费用类型列表
const loadFeeTypeList = async () => {
  try {
    const res = await service.get('/feeType/list', {
      params: {
        page: pagination.page,
        size: pagination.size,
        name: searchForm.name || undefined
      }
    })
    
    console.log('费用类型查询结果:', res)
    
    if (res.code === 200 && res.data) {
      tableData.value = res.data.records || []
      pagination.total = res.data.total || 0
    } else {
      ElMessage.error(res.msg || '查询失败')
    }
  } catch (error: any) {
    console.error('查询费用类型列表失败', error)
    ElMessage.error(error.message || '查询失败')
  }
}

// 重置搜索
const resetSearch = () => {
  searchForm.name = ''
  pagination.page = 1
  loadFeeTypeList()
}

// 新增
const handleAdd = () => {
  isEdit.value = false
  form.id = null
  form.name = ''
  form.unitPrice = null
  form.description = ''
  dialogVisible.value = true
}

// 修改
const handleEdit = (row: any) => {
  isEdit.value = true
  form.id = row.id
  form.name = row.name
  form.unitPrice = row.unitPrice
  form.description = row.description
  dialogVisible.value = true
}

// 提交
const handleSubmit = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid: boolean) => {
    if (!valid) return
    
    try {
      const url = isEdit.value ? '/feeType/update' : '/feeType/add'
      const method = isEdit.value ? 'put' : 'post'
      
      const res = await service[method](url, {
        id: form.id,
        name: form.name,
        unitPrice: form.unitPrice,
        description: form.description
      })
      
      if (res.code === 200) {
        ElMessage.success(res.msg || (isEdit.value ? '修改成功' : '新增成功'))
        dialogVisible.value = false
        loadFeeTypeList()
      } else {
        ElMessage.error(res.msg || '操作失败')
      }
    } catch (error: any) {
      console.error('提交失败', error)
      ElMessage.error(error.message || '操作失败')
    }
  })
}

// 删除
const handleDelete = async (id: number) => {
  try {
    await ElMessageBox.confirm('确定要删除该费用类型吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    const res = await service.delete(`/feeType/delete/${id}`)
    
    if (res.code === 200) {
      ElMessage.success(res.msg || '删除成功')
      loadFeeTypeList()
    } else {
      ElMessage.error(res.msg || '删除失败')
    }
  } catch (error: any) {
    if (error !== 'cancel') {
      console.error('删除失败', error)
      ElMessage.error(error.message || '删除失败')
    }
  }
}

onMounted(() => {
  loadFeeTypeList()
})
</script>

<style scoped>
.fee-type-manage {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
