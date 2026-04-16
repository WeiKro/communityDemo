<template>
  <el-card shadow="hover">
    <template #header>
      <div class="card-header">
        <span>房屋管理</span>
        <div>
          <el-button type="danger" :disabled="selectedIds.length === 0" @click="handleBatchDelete">
            批量删除 ({{ selectedIds.length }})
          </el-button>
          <el-button type="primary" @click="handleAdd">新增房屋</el-button>
        </div>
      </div>
    </template>

    <!-- 搜索栏 -->
    <el-form :inline="true" :model="searchForm" class="search-form">
      <el-form-item label="所属楼栋">
        <el-select v-model="searchForm.buildingId" placeholder="请选择楼栋" clearable style="width: 200px">
          <el-option
            v-for="item in buildingList"
            :key="item.id"
            :label="item.name"
            :value="item.id"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="房号">
        <el-input v-model="searchForm.roomNumber" placeholder="请输入房号" clearable />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="getList">查询</el-button>
        <el-button @click="resetSearch">重置</el-button>
      </el-form-item>
    </el-form>

    <!-- 表格 -->
    <el-table :data="tableData" border stripe v-loading="loading" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" />
      <el-table-column prop="id" label="房屋ID" width="80" />
      <el-table-column prop="buildingId" label="楼栋" width="150">
        <template #default="{ row }">
          {{ getBuildingName(row.buildingId) }}
        </template>
      </el-table-column>
      <el-table-column prop="unit" label="单元号" width="100" />
      <el-table-column prop="floor" label="楼层" width="100" />
      <el-table-column prop="roomNumber" label="房号" width="120" />
      <el-table-column prop="houseType" label="户型" width="120">
        <template #default="{ row }">
          <el-tag v-if="row.houseType" type="info">{{ row.houseType }}</el-tag>
          <span v-else style="color: #999">未设置</span>
        </template>
      </el-table-column>
      <el-table-column prop="area" label="面积(㎡)" width="120">
        <template #default="{ row }">
          <span v-if="row.area">{{ row.area.toFixed(2) }}㎡</span>
          <span v-else style="color: #999">未设置</span>
        </template>
      </el-table-column>
      <el-table-column prop="ownerName" label="业主" width="120">
        <template #default="{ row }">
          <el-tag v-if="row.ownerName" type="success">{{ row.ownerName }}</el-tag>
          <el-tag v-else type="info">空置</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'danger'">
            {{ row.status === 1 ? '正常' : '禁用' }}
          </el-tag>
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
    <el-dialog v-model="dialogVisible" :title="isEdit ? '修改房屋' : '新增房屋'" width="600px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="所属楼栋" prop="buildingId">
          <el-select v-model="form.buildingId" placeholder="请选择楼栋" style="width: 100%" @change="handleBuildingChange">
            <el-option
              v-for="item in buildingList"
              :key="item.id"
              :label="`${item.name} (${item.totalUnits}单元/${item.totalFloors}层)`"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="单元号" prop="unit">
          <el-select 
            v-if="unitOptions.length > 0" 
            v-model="form.unit" 
            placeholder="请选择单元号" 
            style="width: 100%" 
            :disabled="!form.buildingId"
          >
            <el-option
              v-for="unit in unitOptions"
              :key="unit"
              :label="unit"
              :value="unit"
            />
          </el-select>
          <el-input 
            v-else 
            v-model="form.unit" 
            placeholder="请输入单元号，如：1单元" 
            :disabled="!form.buildingId"
          />
        </el-form-item>
        <el-form-item label="楼层" prop="floor">
          <el-select 
            v-if="floorOptions.length > 0" 
            v-model="form.floor" 
            placeholder="请选择楼层" 
            style="width: 100%" 
            :disabled="!form.buildingId"
          >
            <el-option
              v-for="floor in floorOptions"
              :key="floor"
              :label="floor"
              :value="floor"
            />
          </el-select>
          <el-input 
            v-else 
            v-model="form.floor" 
            placeholder="请输入楼层，如：10层" 
            :disabled="!form.buildingId"
          />
        </el-form-item>
        <el-form-item label="房号" prop="roomNumber">
          <el-input v-model="form.roomNumber" placeholder="请输入房号，如：1001" />
        </el-form-item>
        <el-form-item label="户型" prop="houseType">
          <el-input v-model="form.houseType" placeholder="请输入户型，如：三室两厅" />
        </el-form-item>
        <el-form-item label="建筑面积" prop="area">
          <el-input-number v-model="form.area" :min="0" :precision="2" placeholder="请输入建筑面积" style="width: 100%" />
        </el-form-item>
        <el-form-item label="业主" prop="ownerId">
          <el-select v-model="form.ownerId" placeholder="请选择业主（可选）" clearable style="width: 100%">
            <el-option
              v-for="item in ownerList"
              :key="item.id"
              :label="`${item.realName} (${item.phone})`"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio :value="1">正常</el-radio>
            <el-radio :value="0">禁用</el-radio>
          </el-radio-group>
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
import { ref, reactive, onMounted, nextTick } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import axios from 'axios'

// 搜索表单
const searchForm = reactive({
  buildingId: null,
  roomNumber: ''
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

// 楼栋列表和业主列表
const buildingList = ref<any[]>([])
const ownerList = ref<any[]>([])

// 单元和楼层选项
const unitOptions = ref<string[]>([])
const floorOptions = ref<string[]>([])

// 对话框
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref<FormInstance>()
const form = reactive<{
  id?: number | null,
  buildingId: number | null,
  unit: string,
  floor: string,
  roomNumber: string,
  houseType: string,
  area: number | null,
  ownerId: number | null,
  status: number
}>({
  id: null,
  buildingId: null,
  unit: '',
  floor: '',
  roomNumber: '',
  houseType: '',
  area: null,
  ownerId: null,
  status: 1
})

// 表单验证规则
const rules: FormRules = {
  buildingId: [
    { required: true, message: '请选择所属楼栋', trigger: 'change' }
  ],
  unit: [
    { required: true, message: '请选择或输入单元号', trigger: ['change', 'blur'] }
  ],
  floor: [
    { required: true, message: '请选择或输入楼层', trigger: ['change', 'blur'] }
  ],
  roomNumber: [
    { required: true, message: '请输入房号', trigger: 'blur' }
  ],
  houseType: [
    { required: true, message: '请输入户型', trigger: 'blur' }
  ],
  area: [
    { required: true, message: '请输入建筑面积', trigger: 'blur' }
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
    
    if (searchForm.buildingId) {
      params.buildingId = searchForm.buildingId
    }
    
    if (searchForm.roomNumber) {
      params.roomNumber = searchForm.roomNumber
    }

    const response = await axios.get('/api/house/list', { params })
    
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
  searchForm.buildingId = null
  searchForm.roomNumber = ''
  pagination.page = 1
  getList()
}

// 获取楼栋列表
const getBuildingList = async () => {
  try {
    const response = await axios.get('/api/building/all')
    
    if (response.data.code === 200) {
      buildingList.value = response.data.data
    }
  } catch (error: any) {
    ElMessage.error(error.response?.data?.msg || '获取楼栋列表失败')
  }
}

// 获取业主列表
const getOwnerList = async () => {
  try {
    const response = await axios.get('/api/owner/all')
    
    if (response.data.code === 200) {
      ownerList.value = response.data.data
    }
  } catch (error: any) {
    ElMessage.error(error.response?.data?.msg || '获取业主列表失败')
  }
}

// 根据楼栋ID获取楼栋名称
const getBuildingName = (buildingId: number) => {
  const building = buildingList.value.find((item: any) => item.id === buildingId)
  return building ? building.name : buildingId
}

// 批量选择变化
const handleSelectionChange = (selection: any[]) => {
  selectedIds.value = selection.map(item => item.id)
}

// 根据楼栋生成单元和楼层选项
const handleBuildingChange = (buildingId: number | null) => {
  if (!buildingId) {
    unitOptions.value = []
    floorOptions.value = []
    form.unit = ''
    form.floor = ''
    return
  }
  
  const building = buildingList.value.find((item: any) => item.id === buildingId)
  if (!building) {
    unitOptions.value = []
    floorOptions.value = []
    return
  }
  
  // 生成单元号选项
  unitOptions.value = []
  if (building.totalUnits && building.totalUnits > 0) {
    for (let i = 1; i <= building.totalUnits; i++) {
      unitOptions.value.push(`${i}单元`)
    }
  }
  
  // 生成楼层选项
  floorOptions.value = []
  if (building.totalFloors && building.totalFloors > 0) {
    for (let i = 1; i <= building.totalFloors; i++) {
      floorOptions.value.push(`${i}层`)
    }
  }
  
  // 清空之前的选择
  if (!isEdit.value) {
    form.unit = ''
    form.floor = ''
  }
}

// 新增
const handleAdd = () => {
  isEdit.value = false
  form.id = null
  form.buildingId = null
  form.unit = ''
  form.floor = ''
  form.roomNumber = ''
  form.houseType = ''
  form.area = null
  form.ownerId = null
  form.status = 1
  unitOptions.value = []
  floorOptions.value = []
  dialogVisible.value = true
  nextTick(() => {
    formRef.value?.clearValidate()
  })
}

// 修改
const handleEdit = (row: any) => {
  isEdit.value = true
  form.id = row.id
  form.buildingId = row.buildingId
  form.unit = row.unit
  form.floor = row.floor
  form.roomNumber = row.roomNumber
  form.houseType = row.houseType
  form.area = row.area
  form.ownerId = row.ownerId
  form.status = row.status
  
  // 生成单元和楼层选项
  handleBuildingChange(row.buildingId)
  
  dialogVisible.value = true
  nextTick(() => {
    formRef.value?.clearValidate()
  })
}

// 提交
const handleSubmit = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    
    try {
      let response
      if (isEdit.value) {
        // 修改
        response = await axios.put('/api/house/update', form)
      } else {
        // 新增
        response = await axios.post('/api/house/add', form)
      }
      
      if (response.data.code === 200) {
        ElMessage.success(isEdit.value ? '修改成功' : '新增成功')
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
  ElMessageBox.confirm(`确定要删除房号为 ${row.roomNumber} 的房屋吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const response = await axios.delete(`/api/house/delete/${row.id}`)
      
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
    ElMessage.warning('请先选择要删除的房屋')
    return
  }

  ElMessageBox.confirm(`确定要删除选中的 ${selectedIds.value.length} 套房屋吗？`, '批量删除', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      const response = await axios.delete('/api/house/deleteBatch', {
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
  getBuildingList()
  getOwnerList()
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
