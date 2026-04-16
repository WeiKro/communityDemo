<template>
  <div class="bill-manage">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>账单管理</span>
          <div>
            <el-button type="success" @click="handleBatchDelete" :disabled="selectedIds.length === 0">批量删除</el-button>
            <el-button type="primary" @click="handleAdd">新增账单</el-button>
          </div>
        </div>
      </template>

      <!-- 搜索区域 -->
      <el-form :inline="true" style="margin-bottom: 20px;">
        <el-form-item label="业主">
          <el-select v-model="searchForm.ownerId" placeholder="请选择业主" clearable style="width: 200px">
            <el-option
              v-for="item in ownerList"
              :key="item.id"
              :label="`${item.realName} (${item.phone})`"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="费用类型">
          <el-select v-model="searchForm.feeTypeId" placeholder="请选择费用类型" clearable style="width: 150px">
            <el-option
              v-for="item in feeTypeList"
              :key="item.id"
              :label="item.name"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="缴费状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable style="width: 120px">
            <el-option label="未缴" :value="0" />
            <el-option label="已缴" :value="1" />
          </el-select>
        </el-form-item>
        <el-form-item label="账期">
          <el-date-picker
            v-model="searchForm.billingPeriod"
            type="month"
            placeholder="选择账期"
            format="YYYY-MM"
            value-format="YYYY-MM"
            clearable
            style="width: 150px"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadBillList">查询</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>

      <!-- 表格 -->
      <el-table :data="tableData" border stripe @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="55" />
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="houseAddress" label="房屋地址" width="200" />
        <el-table-column prop="ownerName" label="业主" width="100" />
        <el-table-column prop="feeTypeName" label="费用类型" width="120" />
        <el-table-column prop="usage" label="用量" width="100">
          <template #default="{ row }">
            <span v-if="row.usage">{{ row.usage }} {{ row.unit }}</span>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="amount" label="金额（元）" width="100">
          <template #default="{ row }">
            <span style="color: #f56c6c; font-weight: bold;">{{ row.amount.toFixed(2) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="billingPeriod" label="账期" width="100" />
        <el-table-column prop="dueDate" label="应缴日期" width="120">
          <template #default="{ row }">
            <span>{{ formatDate(row.dueDate) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }">
            <el-tag v-if="row.status === 1" type="success">已缴</el-tag>
            <el-tag v-else type="warning">未缴</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="payTime" label="缴费时间" width="180">
          <template #default="{ row }">
            <span>{{ row.payTime ? formatDateTime(row.payTime) : '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="payMethod" label="缴费方式" width="100" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button v-if="row.status === 0" type="success" size="small" @click="handlePay(row)">缴费</el-button>
            <el-button type="primary" size="small" @click="handleEdit(row)" :disabled="row.status === 1">修改</el-button>
            <el-button type="danger" size="small" @click="handleDelete(row.id)" :disabled="row.status === 1">删除</el-button>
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
        @size-change="loadBillList"
        @current-change="loadBillList"
        style="margin-top: 20px; justify-content: flex-end;"
      />
    </el-card>

    <!-- 新增/修改对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '修改账单' : '新增账单'"
      width="600px"
    >
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="房屋" prop="houseId">
          <el-select v-model="form.houseId" placeholder="请选择房屋" style="width: 100%" @change="handleHouseChange">
            <el-option
              v-for="item in houseList"
              :key="item.id"
              :label="`${item.buildingName}${item.unit}${item.floor}${item.roomNumber}`"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="业主">
          <el-input :value="selectedOwnerName" disabled placeholder="根据房屋自动获取" />
        </el-form-item>
        <el-form-item label="费用类型" prop="feeTypeId">
          <el-select v-model="form.feeTypeId" placeholder="请选择费用类型" style="width: 100%" @change="handleFeeTypeChange">
            <el-option
              v-for="item in feeTypeList"
              :key="item.id"
              :label="`${item.name} (${item.unitPrice ? item.unitPrice.toFixed(2) + '元/' + getUnit(item.name) : '无单价'})`"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        
        <!-- 动态显示用量输入 -->
        <el-form-item v-if="showUsageInput" :label="usageLabel" prop="usage">
          <el-input-number v-model="form.usage" :min="0" :precision="2" :placeholder="`请输入${usageLabel}`" style="width: 100%" @change="calculateAmount" />
        </el-form-item>
        
        <!-- 显示自动计算的金额或手动输入 -->
        <el-form-item label="金额（元）" prop="amount">
          <el-input-number v-model="form.amount" :min="0" :precision="2" :disabled="autoCalculate" placeholder="系统自动计算" style="width: 100%" />
          <span v-if="autoCalculate" style="color: #909399; font-size: 12px;">（系统根据单价×用量自动计算）</span>
        </el-form-item>
        <el-form-item label="账期" prop="billingPeriod" required>
          <el-date-picker
            v-model="form.billingPeriod"
            type="month"
            placeholder="选择账期"
            format="YYYY-MM"
            value-format="YYYY-MM"
            @change="handleBillingPeriodChange"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="应缴日期">
          <el-input :value="dueDateDisplay" disabled placeholder="自动为账期月底" />
          <span style="color: #909399; font-size: 12px;">（自动设置为账期月份的最后一天）</span>
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="form.remark" type="textarea" :rows="3" placeholder="请输入备注" />
        </el-form-item>
        <el-form-item label="发送通知" v-if="!isEdit">
          <el-checkbox v-model="form.sendNotification" :true-label="true" :false-label="false">
            生成账单后通知业主
          </el-checkbox>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- 缴费对话框 -->
    <el-dialog v-model="payDialogVisible" title="缴费" width="400px">
      <el-form :model="payForm" ref="payFormRef" label-width="100px">
        <el-form-item label="缴费方式" prop="payMethod">
          <el-select v-model="payForm.payMethod" placeholder="请选择缴费方式" style="width: 100%">
            <el-option label="微信" value="微信" />
            <el-option label="支付宝" value="支付宝" />
            <el-option label="现金" value="现金" />
            <el-option label="银行转账" value="银行转账" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="payDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmPay">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import service from '@/api/request'
import { formatDateTime, formatDate } from '@/utils/dateFormat'

// 搜索表单
const searchForm = reactive({
  ownerId: null as number | null,
  feeTypeId: null as number | null,
  status: null as number | null,
  billingPeriod: ''
})

// 分页
const pagination = reactive({
  page: 1,
  size: 10,
  total: 0
})

// 表格数据
const tableData = ref([])
const selectedIds = ref<number[]>([])

// 下拉列表数据
const ownerList = ref([])
const feeTypeList = ref([])
const houseList = ref([])

// 对话框
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref()

// 表单数据
const form = reactive({
  id: null as number | null,
  houseId: null as number | null,
  ownerId: null as number | null,
  feeTypeId: null as number | null,
  amount: null as number | null,
  usage: null as number | null,
  unit: '',
  billingPeriod: '',
  dueDate: null as any,
  remark: '',
  sendNotification: true // 默认勾选发送通知
})

// 用量输入相关
const showUsageInput = ref(false)
const usageLabel = ref('用量')
const autoCalculate = ref(false)
const selectedFeeType = ref<any>(null)

// 应缴日期显示
const dueDateDisplay = ref('')

// 选中的业主名称
const selectedOwnerName = ref('')

// 表单验证规则
const rules = {
  houseId: [
    { required: true, message: '请选择房屋', trigger: 'change' }
  ],
  feeTypeId: [
    { required: true, message: '请选择费用类型', trigger: 'change' }
  ],
  billingPeriod: [
    { required: true, message: '请选择账期', trigger: 'change' }
  ]
}

// 缴费对话框
const payDialogVisible = ref(false)
const payFormRef = ref()
const payForm = reactive({
  id: null as number | null,
  payMethod: ''
})

// 加载账单列表
const loadBillList = async () => {
  try {
    const res = await service.get('/bill/list', {
      params: {
        page: pagination.page,
        size: pagination.size,
        ownerId: searchForm.ownerId || undefined,
        feeTypeId: searchForm.feeTypeId || undefined,
        status: searchForm.status !== null ? searchForm.status : undefined,
        billingPeriod: searchForm.billingPeriod || undefined
      }
    })
    
    if (res.code === 200 && res.data) {
      tableData.value = res.data.records || []
      pagination.total = res.data.total || 0
    } else {
      ElMessage.error(res.msg || '查询失败')
    }
  } catch (error: any) {
    console.error('查询账单列表失败', error)
    ElMessage.error(error.message || '查询失败')
  }
}

// 加载业主列表
const loadOwnerList = async () => {
  try {
    const res = await service.get('/owner/all')
    if (res.code === 200) {
      ownerList.value = res.data || []
    }
  } catch (error) {
    console.error('查询业主列表失败', error)
  }
}

// 加载费用类型列表
const loadFeeTypeList = async () => {
  try {
    const res = await service.get('/feeType/all')
    if (res.code === 200) {
      feeTypeList.value = res.data || []
    }
  } catch (error) {
    console.error('查询费用类型列表失败', error)
  }
}

// 加载房屋列表（只显示已分配业主的房屋）
const loadHouseList = async () => {
  try {
    const res = await service.get('/house/list', {
      params: {
        page: 1,
        size: 1000
      }
    })
    if (res.code === 200 && res.data) {
      // 只保留已分配业主的房屋
      houseList.value = (res.data.records || []).filter((house: any) => house.ownerId && house.ownerName)
    }
  } catch (error) {
    console.error('查询房屋列表失败', error)
  }
}

// 重置搜索
const resetSearch = () => {
  searchForm.ownerId = null
  searchForm.feeTypeId = null
  searchForm.status = null
  searchForm.billingPeriod = ''
  pagination.page = 1
  loadBillList()
}

// 选择变化
const handleSelectionChange = (selection: any[]) => {
  selectedIds.value = selection.map(item => item.id)
}

// 房屋变化时自动显示业主信息
const handleHouseChange = (houseId: number) => {
  const house = houseList.value.find((h: any) => h.id === houseId)
  if (house) {
    if (house.ownerName) {
      selectedOwnerName.value = house.ownerName
      // 如果房屋有面积且选择了物业费，自动填充用量
      if (house.area && selectedFeeType.value) {
        const unit = getUnit(selectedFeeType.value.name)
        if (unit === '平方米') {
          form.usage = house.area
          calculateAmount()
        }
      }
    } else {
      selectedOwnerName.value = '该房屋未分配业主'
      ElMessage.warning('该房屋未分配业主，请先在房屋管理中分配业主')
    }
  }
}

// 根据费用类型获取单位
const getUnit = (feeTypeName: string) => {
  if (feeTypeName.includes('物业') || feeTypeName.includes('公耗')) {
    return '平方米'
  } else if (feeTypeName.includes('水')) {
    return '吨'
  } else if (feeTypeName.includes('电')) {
    return '度'
  }
  return '单位'
}

// 费用类型变化时的处理
const handleFeeTypeChange = (feeTypeId: number) => {
  const feeType = feeTypeList.value.find((f: any) => f.id === feeTypeId)
  selectedFeeType.value = feeType
  
  if (feeType && feeType.unitPrice && feeType.unitPrice > 0) {
    showUsageInput.value = true
    autoCalculate.value = true
    
    const unit = getUnit(feeType.name)
    form.unit = unit
    
    // 设置用量标签
    if (unit === '平方米') {
      usageLabel.value = '面积（平方米）'
      
      // 如果是物业费或公耗，自动使用房屋面积
      const house = houseList.value.find((h: any) => h.id === form.houseId)
      if (house && house.area) {
        form.usage = house.area
        calculateAmount()
      }
    } else if (unit === '吨') {
      usageLabel.value = '用水量（吨）'
    } else if (unit === '度') {
      usageLabel.value = '用电量（度）'
    } else {
      usageLabel.value = `用量（${unit}）`
    }
    
    // 清空金额，等待用户输入用量后自动计算
    if (!form.usage) {
      form.amount = null
    } else {
      calculateAmount()
    }
  } else {
    // 没有单价，手动输入金额
    showUsageInput.value = false
    autoCalculate.value = false
    form.usage = null
    form.unit = ''
  }
}

// 计算金额
const calculateAmount = () => {
  if (selectedFeeType.value && selectedFeeType.value.unitPrice && form.usage) {
    form.amount = Number((selectedFeeType.value.unitPrice * form.usage).toFixed(2))
  }
}

// 计算应缴日期（账期月份的最后一天）
const calculateDueDate = (billingPeriod: string) => {
  if (!billingPeriod || billingPeriod.trim() === '') {
    // 如果没有账期，使用当前月最后一天
    const now = new Date()
    const year = now.getFullYear()
    const month = now.getMonth() + 1
    const lastDay = new Date(year, month, 0).getDate()
    dueDateDisplay.value = `${year}-${String(month).padStart(2, '0')}-${lastDay}`
    return
  }

  try {
    const period = billingPeriod.trim()
    let year: number
    let month: number

    if (period.includes('-')) {
      // 格式：2025-10
      const parts = period.split('-')
      year = parseInt(parts[0])
      month = parseInt(parts[1])
    } else if (period.length === 6) {
      // 格式：202510
      year = parseInt(period.substring(0, 4))
      month = parseInt(period.substring(4, 6))
    } else {
      // 格式不正确，使用当前月
      const now = new Date()
      year = now.getFullYear()
      month = now.getMonth() + 1
    }

    // 计算该月最后一天
    const lastDay = new Date(year, month, 0).getDate()
    dueDateDisplay.value = `${year}-${String(month).padStart(2, '0')}-${lastDay}`
  } catch (error) {
    // 解析失败，使用当前月最后一天
    const now = new Date()
    const year = now.getFullYear()
    const month = now.getMonth() + 1
    const lastDay = new Date(year, month, 0).getDate()
    dueDateDisplay.value = `${year}-${String(month).padStart(2, '0')}-${lastDay}`
  }
}

// 账期变化时更新应缴日期
const handleBillingPeriodChange = () => {
  calculateDueDate(form.billingPeriod)
}

// 新增
const handleAdd = () => {
  isEdit.value = false
  form.id = null
  form.houseId = null
  form.ownerId = null
  form.feeTypeId = null
  form.amount = null
  form.usage = null
  form.unit = ''
  
  // 默认选择当前月份
  const now = new Date()
  const currentMonth = `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}`
  form.billingPeriod = currentMonth
  
  form.dueDate = null
  form.remark = ''
  form.sendNotification = true // 默认勾选
  showUsageInput.value = false
  autoCalculate.value = false
  selectedFeeType.value = null
  selectedOwnerName.value = ''
  
  // 初始化应缴日期为当前月底
  calculateDueDate(currentMonth)
  
  dialogVisible.value = true
}

// 修改
const handleEdit = (row: any) => {
  // 检查是否已支付
  if (row.status === 1) {
    ElMessage.error('已支付的账单不能修改')
    return
  }
  
  isEdit.value = true
  form.id = row.id
  form.houseId = row.houseId
  form.ownerId = row.ownerId
  form.feeTypeId = row.feeTypeId
  form.amount = row.amount
  form.usage = row.usage
  form.unit = row.unit
  form.billingPeriod = row.billingPeriod
  form.dueDate = row.dueDate
  form.remark = row.remark
  
  // 显示业主名称
  selectedOwnerName.value = row.ownerName || '未知业主'
  
  // 根据账期计算并显示应缴日期
  calculateDueDate(row.billingPeriod || '')
  
  // 根据费用类型设置显示状态
  if (row.feeTypeId) {
    const feeType = feeTypeList.value.find((f: any) => f.id === row.feeTypeId)
    selectedFeeType.value = feeType
    if (feeType && feeType.unitPrice && feeType.unitPrice > 0) {
      showUsageInput.value = true
      autoCalculate.value = true
      usageLabel.value = `用量（${row.unit || '单位'}）`
    } else {
      showUsageInput.value = false
      autoCalculate.value = false
    }
  }
  
  dialogVisible.value = true
}

// 提交
const handleSubmit = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid: boolean) => {
    if (!valid) return
    
    try {
      const url = isEdit.value ? '/bill/update' : '/bill/add'
      const method = isEdit.value ? 'put' : 'post'
      
      const res = await service[method](url, {
        id: form.id,
        houseId: form.houseId,
        ownerId: form.ownerId,
        feeTypeId: form.feeTypeId,
        amount: form.amount,
        usage: form.usage,
        unit: form.unit,
        billingPeriod: form.billingPeriod,
        // dueDate 由后端根据账期自动计算
        remark: form.remark,
        sendNotification: form.sendNotification
      })
      
      if (res.code === 200) {
        ElMessage.success(res.msg || (isEdit.value ? '修改成功' : '新增成功'))
        dialogVisible.value = false
        loadBillList()
      } else {
        ElMessage.error(res.msg || '操作失败')
      }
    } catch (error: any) {
      console.error('提交失败', error)
      ElMessage.error(error.message || '操作失败')
    }
  })
}

// 缴费
const handlePay = (row: any) => {
  payForm.id = row.id
  payForm.payMethod = ''
  payDialogVisible.value = true
}

// 确认缴费
const confirmPay = async () => {
  if (!payForm.payMethod) {
    ElMessage.warning('请选择缴费方式')
    return
  }

  try {
    const res = await service.put(`/bill/pay/${payForm.id}`, {
      payMethod: payForm.payMethod
    })
    
    if (res.code === 200) {
      ElMessage.success(res.msg || '缴费成功')
      payDialogVisible.value = false
      loadBillList()
    } else {
      ElMessage.error(res.msg || '缴费失败')
    }
  } catch (error: any) {
    console.error('缴费失败', error)
    ElMessage.error(error.message || '缴费失败')
  }
}

// 删除
const handleDelete = async (id: number) => {
  // 检查是否已支付
  const bill = billList.value.find((b: any) => b.id === id)
  if (bill && bill.status === 1) {
    ElMessage.error('已支付的账单不能删除')
    return
  }
  
  try {
    await ElMessageBox.confirm('确定要删除该账单吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    const res = await service.delete(`/bill/delete/${id}`)
    
    if (res.code === 200) {
      ElMessage.success(res.msg || '删除成功')
      loadBillList()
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

// 批量删除
const handleBatchDelete = async () => {
  if (selectedIds.value.length === 0) {
    ElMessage.warning('请选择要删除的账单')
    return
  }

  // 检查是否有已支付的账单
  const selectedBills = billList.value.filter(bill => selectedIds.value.includes(bill.id))
  const hasPaidBill = selectedBills.some(bill => bill.status === 1)
  if (hasPaidBill) {
    ElMessage.error('选中的账单中包含已支付的账单，不能删除')
    return
  }

  try {
    await ElMessageBox.confirm(`确定要删除选中的 ${selectedIds.value.length} 条账单吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    const res = await service.delete('/bill/deleteBatch', {
      data: selectedIds.value
    })
    
    if (res.code === 200) {
      ElMessage.success(res.msg || '删除成功')
      loadBillList()
    } else {
      ElMessage.error(res.msg || '删除失败')
    }
  } catch (error: any) {
    if (error !== 'cancel') {
      console.error('批量删除失败', error)
      ElMessage.error(error.message || '删除失败')
    }
  }
}

onMounted(() => {
  loadBillList()
  loadOwnerList()
  loadFeeTypeList()
  loadHouseList()
})
</script>

<style scoped>
.bill-manage {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
