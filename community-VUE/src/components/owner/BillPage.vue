<template>
  <el-card shadow="hover">
    <template #header>
      <div class="card-header">
        <div class="header-title">
          <el-icon><tickets /></el-icon>
          <span>我的账单</span>
        </div>
      </div>
    </template>

    <!-- 筛选区域 -->
    <el-form :inline="true" class="filter-form">
      <el-form-item label="账单状态">
        <el-select v-model="searchForm.payStatus" placeholder="请选择状态" clearable style="width: 150px">
          <el-option label="未缴费" value="0" />
          <el-option label="已缴费" value="1" />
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

    <!-- 统计信息 -->
    <el-row :gutter="20" class="stats-row">
      <el-col :span="8">
        <el-statistic title="总账单数" :value="stats.total" suffix="笔">
          <template #prefix>
            <el-icon color="#409eff"><document /></el-icon>
          </template>
        </el-statistic>
      </el-col>
      <el-col :span="8">
        <el-statistic title="待缴账单" :value="stats.unpaid" suffix="笔">
          <template #prefix>
            <el-icon color="#f56c6c"><warning-filled /></el-icon>
          </template>
        </el-statistic>
      </el-col>
      <el-col :span="8">
        <el-statistic title="待缴金额" :value="stats.unpaidAmount" prefix="¥" :precision="2">
          <template #prefix>
            <el-icon color="#e6a23c"><money /></el-icon>
          </template>
        </el-statistic>
      </el-col>
    </el-row>

    <!-- 表格 -->
    <el-table :data="tableData" border stripe v-loading="loading" style="margin-top: 20px;">
      <el-table-column prop="id" label="账单ID" width="80" />
      <el-table-column prop="feeTypeName" label="费用类型" width="120" />
      <el-table-column prop="houseAddress" label="房屋地址" width="200" show-overflow-tooltip />
      <el-table-column prop="amount" label="金额(元)" width="100">
        <template #default="{ row }">
          <span style="color: #f56c6c; font-weight: bold;">¥{{ row.amount }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="billingPeriod" label="账单周期" width="180" />
      <el-table-column prop="dueDate" label="缴费截止日期" width="120">
        <template #default="{ row }">
          <span>{{ formatDate(row.dueDate) }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="status" label="缴费状态" width="100">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'danger'">
            {{ row.status === 1 ? '已缴费' : '未缴费' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="payTime" label="缴费时间" width="180">
        <template #default="{ row }">
          <span>{{ row.payTime ? formatDateTime(row.payTime) : '-' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="180" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" size="small" @click="handleView(row)">查看详情</el-button>
          <el-button v-if="row.status === 0" type="success" size="small" @click="handlePay(row)">立即缴费</el-button>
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

    <!-- 账单详情对话框 -->
    <el-dialog v-model="detailVisible" title="账单详情" width="600px">
      <el-descriptions :column="2" border v-if="currentBill">
        <el-descriptions-item label="账单ID">{{ currentBill.id }}</el-descriptions-item>
        <el-descriptions-item label="费用类型">{{ currentBill.feeTypeName }}</el-descriptions-item>
        <el-descriptions-item label="房屋地址" :span="2">{{ currentBill.houseAddress }}</el-descriptions-item>
        <el-descriptions-item label="业主姓名" :span="2">{{ currentBill.ownerName }}</el-descriptions-item>
        <el-descriptions-item label="账单周期" :span="2">{{ currentBill.billingPeriod }}</el-descriptions-item>
        <el-descriptions-item label="金额">
          <span style="color: #f56c6c; font-weight: bold; font-size: 18px;">¥{{ currentBill.amount }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="缴费状态">
          <el-tag :type="currentBill.status === 1 ? 'success' : 'danger'">
            {{ currentBill.status === 1 ? '已缴费' : '未缴费' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="缴费截止日期">{{ formatDate(currentBill.dueDate) }}</el-descriptions-item>
        <el-descriptions-item label="缴费时间">{{ currentBill.payTime ? formatDateTime(currentBill.payTime) : '-' }}</el-descriptions-item>
        <el-descriptions-item label="备注" :span="2">{{ currentBill.remark || '-' }}</el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
        <el-button v-if="currentBill && currentBill.status === 0" type="success" @click="handlePay(currentBill)">
          立即缴费
        </el-button>
      </template>
    </el-dialog>

    <!-- 缴费对话框 -->
    <el-dialog v-model="payVisible" title="账单缴费" width="500px">
      <div v-if="currentBill" class="pay-content">
        <el-alert title="请确认以下账单信息" type="warning" :closable="false" style="margin-bottom: 20px;" />
        
        <el-descriptions :column="1" border>
          <el-descriptions-item label="费用类型">{{ currentBill.feeTypeName }}</el-descriptions-item>
          <el-descriptions-item label="账单周期">{{ currentBill.billingPeriod }}</el-descriptions-item>
          <el-descriptions-item label="应缴金额">
            <span style="color: #f56c6c; font-weight: bold; font-size: 20px;">¥{{ currentBill.amount }}</span>
          </el-descriptions-item>
        </el-descriptions>

        <el-divider>选择支付方式</el-divider>
        
        <el-radio-group v-model="payMethod" class="pay-method-group">
          <el-radio value="alipay" border>
            <el-icon><wallet /></el-icon>
            <span>支付宝</span>
          </el-radio>
          <el-radio value="wechat" border>
            <el-icon><chat-dot-round /></el-icon>
            <span>微信支付</span>
          </el-radio>
          <el-radio value="bank" border>
            <el-icon><credit-card /></el-icon>
            <span>银行卡</span>
          </el-radio>
        </el-radio-group>
      </div>
      <template #footer>
        <el-button @click="payVisible = false">取消</el-button>
        <el-button type="success" @click="confirmPay" :loading="payLoading">
          <el-icon><check /></el-icon>
          <span>确认支付</span>
        </el-button>
      </template>
    </el-dialog>
  </el-card>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { 
  Tickets, 
  Search, 
  Refresh, 
  Document, 
  WarningFilled, 
  Money, 
  Check,
  Wallet,
  ChatDotRound,
  CreditCard
} from '@element-plus/icons-vue'
import request from '@/api/request'
import { formatDateTime, formatDate } from '@/utils/dateFormat'

// 搜索表单
const searchForm = reactive({
  payStatus: '',
  feeTypeId: null
})

// 分页
const pagination = reactive({
  page: 1,
  size: 10,
  total: 0
})

// 统计数据
const stats = reactive({
  total: 0,
  unpaid: 0,
  unpaidAmount: 0
})

// 表格数据
const tableData = ref<any[]>([])
const loading = ref(false)
const feeTypeList = ref<any[]>([])

// 对话框
const detailVisible = ref(false)
const payVisible = ref(false)
const currentBill = ref<any>(null)
const payMethod = ref('alipay')
const payLoading = ref(false)

// 获取费用类型列表
const getFeeTypeList = async () => {
  try {
    const response = await request.get('/feeType/list')
    if (response.code === 200) {
      feeTypeList.value = response.data.records || []
    }
  } catch (error: any) {
    console.error('获取费用类型失败', error)
  }
}

// 获取账单列表
const getList = async () => {
  loading.value = true
  try {
    const params: any = {
      page: pagination.page,
      size: pagination.size
    }
    
    if (searchForm.payStatus !== '') params.payStatus = searchForm.payStatus
    if (searchForm.feeTypeId) params.feeTypeId = searchForm.feeTypeId
    
    const response = await request.get('/bill/myBills', { params })
    
    if (response.code === 200) {
      tableData.value = response.data.records || []
      pagination.total = response.data.total || 0
      
      // 计算统计数据
      calculateStats()
    } else {
      ElMessage.error(response.msg || '查询失败')
    }
  } catch (error: any) {
    ElMessage.error(error.message || '查询失败')
  } finally {
    loading.value = false
  }
}

// 计算统计数据
const calculateStats = () => {
  stats.total = pagination.total
  stats.unpaid = tableData.value.filter((item: any) => item.status === 0).length
  stats.unpaidAmount = tableData.value
    .filter((item: any) => item.status === 0)
    .reduce((sum: number, item: any) => sum + Number(item.amount), 0)
}

// 重置搜索
const resetSearch = () => {
  searchForm.payStatus = ''
  searchForm.feeTypeId = null
  pagination.page = 1
  getList()
}

// 查看详情
const handleView = (row: any) => {
  currentBill.value = row
  detailVisible.value = true
}

// 缴费
const handlePay = (row: any) => {
  currentBill.value = row
  detailVisible.value = false
  payVisible.value = true
  payMethod.value = 'alipay'
}

// 确认支付
const confirmPay = async () => {
  if (!payMethod.value) {
    ElMessage.warning('请选择支付方式')
    return
  }

  if (!currentBill.value) {
    ElMessage.error('请先选择账单')
    return
  }

  payLoading.value = true
  try {
    const response = await request.put(`/bill/pay/${currentBill.value.id}`, {
      payMethod: payMethod.value
    })
    
    if (response.code === 200) {
      ElMessage.success('缴费成功')
      payVisible.value = false
      getList()
    } else {
      ElMessage.error(response.msg || '缴费失败')
    }
  } catch (error: any) {
    ElMessage.error(error.message || '缴费失败')
  } finally {
    payLoading.value = false
  }
}

// 初始化
onMounted(() => {
  getFeeTypeList()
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
  margin-bottom: 0;
}

.stats-row {
  margin: 20px 0;
  padding: 20px;
  background: #f5f7fa;
  border-radius: 8px;
}

.pay-content {
  padding: 0 20px;
}

.pay-method-group {
  display: flex;
  flex-direction: column;
  gap: 15px;
  margin-top: 20px;
}

.pay-method-group .el-radio {
  margin: 0;
  padding: 15px 20px;
  width: 100%;
  display: flex;
  align-items: center;
  gap: 10px;
}

.pay-method-group .el-radio__label {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 16px;
}
</style>
