<template>
  <div class="fee-stats">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>缴费统计</span>
        </div>
      </template>

      <!-- 查询条件 -->
      <el-form :inline="true" style="margin-bottom: 20px;">
        <el-form-item label="账期">
          <el-input v-model="billingPeriod" placeholder="如：2025-10" clearable style="width: 150px" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadStats">查询</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>

      <!-- 统计卡片 -->
      <el-row :gutter="20" style="margin-bottom: 20px;">
        <el-col :span="8">
          <el-card shadow="hover">
            <el-statistic title="账单总数" :value="stats.totalCount">
              <template #suffix>
                <span style="font-size: 14px;">条</span>
              </template>
            </el-statistic>
          </el-card>
        </el-col>
        <el-col :span="8">
          <el-card shadow="hover">
            <el-statistic title="已缴数量" :value="stats.paidCount">
              <template #suffix>
                <span style="font-size: 14px; color: #67c23a;">条</span>
              </template>
            </el-statistic>
          </el-card>
        </el-col>
        <el-col :span="8">
          <el-card shadow="hover">
            <el-statistic title="未缴数量" :value="stats.unpaidCount">
              <template #suffix>
                <span style="font-size: 14px; color: #f56c6c;">条</span>
              </template>
            </el-statistic>
          </el-card>
        </el-col>
      </el-row>

      <el-row :gutter="20">
        <el-col :span="8">
          <el-card shadow="hover">
            <el-statistic title="应收总额" :value="stats.totalAmount" :precision="2">
              <template #suffix>
                <span style="font-size: 14px;">元</span>
              </template>
            </el-statistic>
          </el-card>
        </el-col>
        <el-col :span="8">
          <el-card shadow="hover">
            <el-statistic title="已收金额" :value="stats.paidAmount" :precision="2">
              <template #suffix>
                <span style="font-size: 14px; color: #67c23a;">元</span>
              </template>
            </el-statistic>
          </el-card>
        </el-col>
        <el-col :span="8">
          <el-card shadow="hover">
            <el-statistic title="未收金额" :value="stats.unpaidAmount" :precision="2">
              <template #suffix>
                <span style="font-size: 14px; color: #f56c6c;">元</span>
              </template>
            </el-statistic>
          </el-card>
        </el-col>
      </el-row>

      <!-- 缴费率 -->
      <el-card shadow="hover" style="margin-top: 20px;">
        <template #header>
          <span>缴费率</span>
        </template>
        <div style="text-align: center;">
          <el-progress 
            type="dashboard" 
            :percentage="paymentRate" 
            :color="progressColor"
            :width="200"
          >
            <template #default="{ percentage }">
              <span style="font-size: 28px; font-weight: bold;">{{ percentage }}%</span>
            </template>
          </el-progress>
          <div style="margin-top: 20px; font-size: 14px; color: #909399;">
            已缴 {{ stats.paidCount }} / 总计 {{ stats.totalCount }}
          </div>
        </div>
      </el-card>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import service from '@/api/request'

// 账期
const billingPeriod = ref('')

// 统计数据
const stats = reactive({
  totalCount: 0,
  paidCount: 0,
  unpaidCount: 0,
  totalAmount: 0,
  paidAmount: 0,
  unpaidAmount: 0
})

// 缴费率
const paymentRate = computed(() => {
  if (stats.totalCount === 0) return 0
  return Math.round((stats.paidCount / stats.totalCount) * 100)
})

// 进度条颜色
const progressColor = computed(() => {
  const rate = paymentRate.value
  if (rate >= 80) return '#67c23a'
  if (rate >= 50) return '#e6a23c'
  return '#f56c6c'
})

// 加载统计数据
const loadStats = async () => {
  try {
    const res = await service.get('/bill/stats', {
      params: {
        billingPeriod: billingPeriod.value || undefined
      }
    })
    
    if (res.code === 200 && res.data) {
      Object.assign(stats, res.data)
    } else {
      ElMessage.error(res.msg || '查询失败')
    }
  } catch (error: any) {
    console.error('查询统计数据失败', error)
    ElMessage.error(error.message || '查询失败')
  }
}

// 重置搜索
const resetSearch = () => {
  billingPeriod.value = ''
  loadStats()
}

onMounted(() => {
  loadStats()
})
</script>

<style scoped>
.fee-stats {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
