<template>
  <el-card shadow="hover">
    <template #header>
      <div class="card-header">
        <div class="header-title">
          <el-icon><data-analysis /></el-icon>
          <span>投诉统计</span>
        </div>
        <el-button type="primary" @click="refreshStats">
          <el-icon><refresh /></el-icon>
          <span>刷新数据</span>
        </el-button>
      </div>
    </template>

    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stats-row">
      <el-col :span="6">
        <el-card class="stat-card" shadow="hover">
          <el-statistic title="总投诉数" :value="stats.totalCount" suffix="条">
            <template #prefix>
              <el-icon color="#409eff"><document /></el-icon>
            </template>
          </el-statistic>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card" shadow="hover">
          <el-statistic title="待处理" :value="stats.pendingCount" suffix="条">
            <template #prefix>
              <el-icon color="#f56c6c"><warning-filled /></el-icon>
            </template>
          </el-statistic>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card" shadow="hover">
          <el-statistic title="处理中" :value="stats.processingCount" suffix="条">
            <template #prefix>
              <el-icon color="#e6a23c"><clock /></el-icon>
            </template>
          </el-statistic>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card" shadow="hover">
          <el-statistic title="已完成" :value="stats.completedCount" suffix="条">
            <template #prefix>
              <el-icon color="#67c23a"><circle-check /></el-icon>
            </template>
          </el-statistic>
        </el-card>
      </el-col>
    </el-row>

    <!-- 处理率统计 -->
    <el-card class="progress-card" shadow="hover">
      <template #header>
        <div class="section-title">处理进度</div>
      </template>
      <el-row :gutter="20">
        <el-col :span="12">
          <div class="progress-item">
            <div class="progress-label">投诉处理率</div>
            <el-progress :percentage="processRate" :color="getProgressColor(processRate)" />
            <div class="progress-desc">已处理 {{ stats.processingCount + stats.completedCount }} / 总计 {{ stats.totalCount }} 条</div>
          </div>
        </el-col>
        <el-col :span="12">
          <div class="progress-item">
            <div class="progress-label">投诉完成率</div>
            <el-progress :percentage="completeRate" :color="getProgressColor(completeRate)" />
            <div class="progress-desc">已完成 {{ stats.completedCount }} / 总计 {{ stats.totalCount }} 条</div>
          </div>
        </el-col>
      </el-row>
    </el-card>

    <!-- 投诉类型统计 -->
    <el-card class="type-stats-card" shadow="hover">
      <template #header>
        <div class="section-title">投诉类型分布</div>
      </template>
      <el-empty v-if="stats.totalCount === 0" description="暂无投诉数据" :image-size="100" />
      <div v-else class="type-list">
        <div class="type-item">
          <div class="type-info">
            <el-icon color="#409eff"><tools /></el-icon>
            <span>设施损坏</span>
          </div>
          <div class="type-stats">
            <el-tag type="primary">{{ stats.typeStats['设施损坏'] || 0 }} 条</el-tag>
            <el-progress 
              :percentage="getTypePercentage('设施损坏')" 
              :color="'#409eff'" 
              :show-text="false"
              style="width: 150px;"
            />
          </div>
        </div>
        <div class="type-item">
          <div class="type-info">
            <el-icon color="#67c23a"><delete /></el-icon>
            <span>环境卫生</span>
          </div>
          <div class="type-stats">
            <el-tag type="success">{{ stats.typeStats['环境卫生'] || 0 }} 条</el-tag>
            <el-progress 
              :percentage="getTypePercentage('环境卫生')" 
              :color="'#67c23a'" 
              :show-text="false"
              style="width: 150px;"
            />
          </div>
        </div>
        <div class="type-item">
          <div class="type-info">
            <el-icon color="#e6a23c"><bell /></el-icon>
            <span>噪音扰民</span>
          </div>
          <div class="type-stats">
            <el-tag type="warning">{{ stats.typeStats['噪音扰民'] || 0 }} 条</el-tag>
            <el-progress 
              :percentage="getTypePercentage('噪音扰民')" 
              :color="'#e6a23c'" 
              :show-text="false"
              style="width: 150px;"
            />
          </div>
        </div>
        <div class="type-item">
          <div class="type-info">
            <el-icon color="#f56c6c"><service /></el-icon>
            <span>服务态度</span>
          </div>
          <div class="type-stats">
            <el-tag type="danger">{{ stats.typeStats['服务态度'] || 0 }} 条</el-tag>
            <el-progress 
              :percentage="getTypePercentage('服务态度')" 
              :color="'#f56c6c'" 
              :show-text="false"
              style="width: 150px;"
            />
          </div>
        </div>
        <div class="type-item">
          <div class="type-info">
            <el-icon color="#f56c6c"><warning-filled /></el-icon>
            <span>安全隐患</span>
          </div>
          <div class="type-stats">
            <el-tag type="danger">{{ stats.typeStats['安全隐患'] || 0 }} 条</el-tag>
            <el-progress 
              :percentage="getTypePercentage('安全隐患')" 
              :color="'#f56c6c'" 
              :show-text="false"
              style="width: 150px;"
            />
          </div>
        </div>
        <div class="type-item">
          <div class="type-info">
            <el-icon color="#909399"><more-filled /></el-icon>
            <span>其他</span>
          </div>
          <div class="type-stats">
            <el-tag type="info">{{ stats.typeStats['其他'] || 0 }} 条</el-tag>
            <el-progress 
              :percentage="getTypePercentage('其他')" 
              :color="'#909399'" 
              :show-text="false"
              style="width: 150px;"
            />
          </div>
        </div>
      </div>
    </el-card>
  </el-card>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { 
  DataAnalysis, 
  Refresh, 
  Document, 
  WarningFilled, 
  Clock, 
  CircleCheck,
  Tools,
  Delete,
  Bell,
  Service,
  MoreFilled
} from '@element-plus/icons-vue'
import request from '@/api/request'

// 统计数据
const stats = reactive({
  totalCount: 0,
  pendingCount: 0,
  processingCount: 0,
  completedCount: 0,
  typeStats: {
    '设施损坏': 0,
    '环境卫生': 0,
    '噪音扰民': 0,
    '服务态度': 0,
    '安全隐患': 0,
    '其他': 0
  } as Record<string, number>
})

// 计算处理率
const processRate = computed(() => {
  if (stats.totalCount === 0) return 0
  return Math.round(((stats.processingCount + stats.completedCount) / stats.totalCount) * 100)
})

// 计算完成率
const completeRate = computed(() => {
  if (stats.totalCount === 0) return 0
  return Math.round((stats.completedCount / stats.totalCount) * 100)
})

// 获取进度条颜色
const getProgressColor = (percentage: number) => {
  if (percentage < 30) return '#f56c6c'
  if (percentage < 70) return '#e6a23c'
  return '#67c23a'
}

// 计算类型百分比
const getTypePercentage = (type: string) => {
  if (stats.totalCount === 0) return 0
  const count = stats.typeStats[type] || 0
  return Math.round((count / stats.totalCount) * 100)
}

// 获取统计数据
const getStats = async () => {
  try {
    const response = await request.get('/complaint/stats')
    
    if (response.code === 200) {
      stats.totalCount = response.data.totalCount || 0
      stats.pendingCount = response.data.pendingCount || 0
      stats.processingCount = response.data.processingCount || 0
      stats.completedCount = response.data.completedCount || 0
      
      // 类型统计
      if (response.data.typeStats) {
        stats.typeStats = response.data.typeStats
      }
    } else {
      ElMessage.error(response.msg || '获取统计数据失败')
    }
  } catch (error: any) {
    ElMessage.error(error.message || '获取统计数据失败')
  }
}

// 刷新统计
const refreshStats = () => {
  getStats()
  ElMessage.success('数据已刷新')
}

// 初始化
onMounted(() => {
  getStats()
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

.stats-row {
  margin-bottom: 20px;
}

.stat-card {
  text-align: center;
  padding: 10px;
}

.progress-card {
  margin-bottom: 20px;
}

.section-title {
  font-size: 16px;
  font-weight: bold;
}

.progress-item {
  padding: 20px;
}

.progress-label {
  font-size: 16px;
  font-weight: 600;
  margin-bottom: 15px;
  color: #303133;
}

.progress-desc {
  margin-top: 10px;
  font-size: 14px;
  color: #909399;
  text-align: center;
}

.type-stats-card {
  margin-bottom: 20px;
}

.type-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.type-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px;
  border: 1px solid #ebeef5;
  border-radius: 8px;
  transition: all 0.3s;
}

.type-item:hover {
  border-color: #409eff;
  background: #f5f7fa;
}

.type-info {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 16px;
  font-weight: 600;
}

.type-stats {
  display: flex;
  align-items: center;
  gap: 15px;
}
</style>
