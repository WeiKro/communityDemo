<template>
  <div class="dashboard-container" v-loading="loading">
    <!-- 数据统计卡片 -->
    <el-row :gutter="20" class="stats-row">
      <el-col :xs="24" :sm="12" :md="6">
        <el-card shadow="hover" class="stat-card stat-card-blue">
          <div class="stat-content">
            <div class="stat-icon">
              <el-icon><User /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.ownerCount || 0 }}</div>
              <div class="stat-title">业主总数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <el-card shadow="hover" class="stat-card stat-card-green">
          <div class="stat-content">
            <div class="stat-icon">
              <el-icon><House /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.houseCount || 0 }}</div>
              <div class="stat-title">房屋总数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <el-card shadow="hover" class="stat-card stat-card-red">
          <div class="stat-content">
            <div class="stat-icon">
              <el-icon><Money /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">¥{{ (stats.monthlyPayment || 0).toFixed(2) }}</div>
              <div class="stat-title">本月缴费金额</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <el-card shadow="hover" class="stat-card stat-card-orange">
          <div class="stat-content">
            <div class="stat-icon">
              <el-icon><Warning /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.pendingComplaintCount || 0 }}</div>
              <div class="stat-title">待处理投诉</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 次要统计数据 -->
    <el-row :gutter="20" class="stats-row">
      <el-col :xs="24" :sm="12" :md="6">
        <el-card shadow="hover" class="stat-card-mini">
          <el-statistic title="楼栋总数" :value="stats.buildingCount || 0" suffix="栋">
            <template #prefix>
              <el-icon color="#909399"><OfficeBuilding /></el-icon>
            </template>
          </el-statistic>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <el-card shadow="hover" class="stat-card-mini">
          <el-statistic title="本月新增投诉" :value="stats.monthlyComplaintCount || 0" suffix="个">
            <template #prefix>
              <el-icon color="#909399"><Bell /></el-icon>
            </template>
          </el-statistic>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <el-card shadow="hover" class="stat-card-mini">
          <el-statistic title="本月已缴账单" :value="stats.paidBillCount || 0" suffix="笔">
            <template #prefix>
              <el-icon color="#909399"><Check /></el-icon>
            </template>
          </el-statistic>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <el-card shadow="hover" class="stat-card-mini">
          <el-statistic title="本月未缴账单" :value="stats.unpaidBillCount || 0" suffix="笔">
            <template #prefix>
              <el-icon color="#909399"><Close /></el-icon>
            </template>
          </el-statistic>
        </el-card>
      </el-col>
    </el-row>

    <!-- 本月数据概览 -->
    <el-row :gutter="20" class="charts-row">
      <el-col :xs="24">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <span>本月数据概览</span>
              <el-icon><DataAnalysis /></el-icon>
            </div>
          </template>
          <div class="month-overview">
            <el-descriptions :column="2" border>
              <el-descriptions-item label="新增公告">
                <el-tag type="primary">{{ stats.monthlyNoticeCount || 0 }} 条</el-tag>
              </el-descriptions-item>
              <el-descriptions-item label="新增投诉">
                <el-tag type="warning">{{ stats.monthlyComplaintCount || 0 }} 条</el-tag>
              </el-descriptions-item>
              <el-descriptions-item label="缴费金额">
                <el-tag type="success">¥{{ (stats.monthlyPayment || 0).toFixed(2) }}</el-tag>
              </el-descriptions-item>
              <el-descriptions-item label="缴费账单">
                <el-tag type="info">{{ stats.paidBillCount || 0 }} 笔</el-tag>
              </el-descriptions-item>
            </el-descriptions>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 最近活动 -->
    <el-row :gutter="20" class="activity-row">
      <el-col :xs="24">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <span>最近投诉</span>
              <el-icon><List /></el-icon>
            </div>
          </template>
          <el-timeline v-if="recentComplaints.length > 0">
            <el-timeline-item
              v-for="complaint in recentComplaints"
              :key="complaint.id"
              :timestamp="formatDate(complaint.createTime)"
              placement="top"
            >
              <el-card>
                <div class="timeline-content">
                  <div class="timeline-title">{{ complaint.title }}</div>
                  <el-tag :type="getComplaintStatusType(complaint.status)" size="small">
                    {{ complaint.status }}
                  </el-tag>
                </div>
              </el-card>
            </el-timeline-item>
          </el-timeline>
          <el-empty v-else description="暂无投诉记录" :image-size="80" />
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import {
  User,
  House,
  Money,
  Warning,
  OfficeBuilding,
  Bell,
  Check,
  Close,
  DataAnalysis,
  List
} from '@element-plus/icons-vue'
import {
  getDashboardStats,
  getRecentComplaints
} from '@/api/dashboard'
import { formatDate } from '@/utils/dateFormat'

// 统计数据
const stats = ref<any>({
  ownerCount: 0,
  houseCount: 0,
  monthlyPayment: 0,
  pendingComplaintCount: 0,
  buildingCount: 0,
  monthlyComplaintCount: 0,
  monthlyNoticeCount: 0,
  paidBillCount: 0,
  unpaidBillCount: 0
})

// 最近投诉
const recentComplaints = ref<any[]>([])

// 加载状态
const loading = ref(false)

// 加载统计数据
const loadStats = async () => {
  try {
    const response: any = await getDashboardStats()
    if (response.code === 200) {
      stats.value = response.data
    }
  } catch (error: any) {
    console.error('加载统计数据失败', error)
  }
}

// 加载最近投诉
const loadRecentComplaints = async () => {
  try {
    const response: any = await getRecentComplaints()
    if (response.code === 200) {
      recentComplaints.value = response.data || []
    }
  } catch (error: any) {
    console.error('加载最近投诉失败', error)
  }
}

// 获取投诉状态类型
const getComplaintStatusType = (status: string) => {
  const typeMap: Record<string, string> = {
    待处理: 'warning',
    处理中: 'primary',
    已完成: 'success'
  }
  return typeMap[status] || 'info'
}

// 加载所有数据
const loadAllData = async () => {
  loading.value = true
  try {
    await Promise.all([
      loadStats(),
      loadRecentComplaints()
    ])
  } catch (error: any) {
    ElMessage.error('加载数据失败')
  } finally {
    loading.value = false
  }
}

// 初始化
onMounted(() => {
  loadAllData()
})
</script>

<style scoped>
.dashboard-container {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.stats-row,
.charts-row,
.activity-row {
  margin-bottom: 0;
}

/* 主要统计卡片 */
.stat-card {
  transition: all 0.3s;
  border: none;
}

.stat-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 16px rgba(0, 0, 0, 0.15);
}

.stat-content {
  display: flex;
  align-items: center;
  gap: 20px;
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28px;
}

.stat-card-blue .stat-icon {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}

.stat-card-green .stat-icon {
  background: linear-gradient(135deg, #11998e 0%, #38ef7d 100%);
  color: white;
}

.stat-card-red .stat-icon {
  background: linear-gradient(135deg, #ee0979 0%, #ff6a00 100%);
  color: white;
}

.stat-card-orange .stat-icon {
  background: linear-gradient(135deg, #fa709a 0%, #fee140 100%);
  color: white;
}

.stat-info {
  flex: 1;
}

.stat-value {
  font-size: 28px;
  font-weight: bold;
  color: #303133;
  margin-bottom: 5px;
}

.stat-title {
  font-size: 14px;
  color: #909399;
}

/* 次要统计卡片 */
.stat-card-mini {
  transition: all 0.3s;
}

.stat-card-mini:hover {
  transform: translateY(-3px);
}

/* 本月概览 */
.month-overview {
  padding: 10px 0;
}

/* 时间线内容 */
.timeline-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.timeline-title {
  flex: 1;
  font-size: 14px;
  color: #303133;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  margin-right: 10px;
}

/* 卡片头部 */
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-weight: 600;
  font-size: 16px;
}

/* 响应式 */
@media (max-width: 768px) {
  .stat-value {
    font-size: 24px;
  }
  
  .stat-icon {
    width: 50px;
    height: 50px;
    font-size: 24px;
  }
  
  .stat-number {
    font-size: 28px;
  }
  
  .complaint-stats {
    padding: 20px 0;
  }
}
</style>
