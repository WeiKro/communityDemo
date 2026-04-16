<template>
  <div class="evaluation-manage">
    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stats-row">
      <el-col :xs="24" :sm="12" :md="6">
        <el-card shadow="hover" class="stat-card">
          <el-statistic title="总评价数" :value="stats.total" suffix="条">
            <template #prefix>
              <el-icon color="#409eff"><document /></el-icon>
            </template>
          </el-statistic>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <el-card shadow="hover" class="stat-card">
          <el-statistic title="平均评分" :value="stats.avgRating" :precision="1" suffix="分">
            <template #prefix>
              <el-icon color="#f59e0b"><star-filled /></el-icon>
            </template>
          </el-statistic>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <el-card shadow="hover" class="stat-card">
          <el-statistic title="满意度" :value="stats.satisfactionRate" suffix="%" :precision="1">
            <template #prefix>
              <el-icon color="#10b981"><select /></el-icon>
            </template>
          </el-statistic>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <el-card shadow="hover" class="stat-card">
          <el-statistic title="待评价投诉" :value="stats.pendingEvaluation" suffix="个">
            <template #prefix>
              <el-icon color="#f56c6c"><warning-filled /></el-icon>
            </template>
          </el-statistic>
        </el-card>
      </el-col>
    </el-row>

    <!-- 评分分布 -->
    <el-card shadow="hover" class="rating-distribution-card">
      <template #header>
        <div class="card-header">
          <span>评分分布</span>
        </div>
      </template>
      <div class="rating-bars">
        <div v-for="star in 5" :key="star" class="rating-bar-item">
          <div class="rating-label">
            <el-rate :model-value="6 - star" disabled show-score text-color="#ff9900" style="transform: scale(0.8); transform-origin: left;" />
          </div>
          <div class="rating-progress">
            <el-progress 
              :percentage="getRatingPercentage(6 - star)" 
              :color="getRatingColor(6 - star)"
              :stroke-width="20"
            />
          </div>
          <div class="rating-count">{{ getRatingCount(6 - star) }}条</div>
        </div>
      </div>
    </el-card>

    <!-- 评价列表 -->
    <el-card shadow="hover" class="evaluation-list-card">
      <template #header>
        <div class="card-header">
          <div class="header-title">
            <el-icon><chat-line-round /></el-icon>
            <span>评价列表</span>
          </div>
          <el-select v-model="filterRating" placeholder="筛选评分" clearable style="width: 150px" @change="loadEvaluationList">
            <el-option label="全部评分" :value="0" />
            <el-option label="5星好评" :value="5" />
            <el-option label="4星" :value="4" />
            <el-option label="3星" :value="3" />
            <el-option label="2星" :value="2" />
            <el-option label="1星差评" :value="1" />
          </el-select>
        </div>
      </template>

      <div v-loading="loading" class="evaluation-list">
        <el-empty v-if="evaluationList.length === 0" description="暂无评价数据" :image-size="100" />
        
        <div v-else class="evaluation-items">
          <div v-for="item in evaluationList" :key="item.id" class="evaluation-item" @click="handleViewComplaint(item)">
            <div class="evaluation-header">
              <div class="evaluation-info">
                <el-tag size="small" type="info">投诉 #{{ item.complaintId }}</el-tag>
                <span class="evaluation-title">{{ item.complaintTitle || '投诉详情' }}</span>
              </div>
              <div class="evaluation-rating">
                <el-rate v-model="item.rating" disabled show-score text-color="#ff9900" />
              </div>
            </div>
            
            <div class="evaluation-content" v-if="item.comment">
              <el-icon><chat-dot-round /></el-icon>
              <span>{{ item.comment }}</span>
            </div>
            
            <div class="evaluation-footer">
              <div class="evaluation-meta">
                <span>
                  <el-icon><user /></el-icon>
                  {{ item.ownerName || '业主' }}
                </span>
                <span>
                  <el-icon><clock /></el-icon>
                  {{ formatDateTime(item.createTime) }}
                </span>
              </div>
              <el-button type="primary" link size="small">
                查看详情 <el-icon><arrow-right /></el-icon>
              </el-button>
            </div>
          </div>
        </div>
      </div>

      <!-- 分页 -->
      <el-pagination
        v-if="evaluationList.length > 0"
        v-model:current-page="pagination.page"
        v-model:page-size="pagination.size"
        :total="pagination.total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="loadEvaluationList"
        @current-change="loadEvaluationList"
        style="margin-top: 20px; justify-content: flex-end"
      />
    </el-card>

    <!-- 评价详情对话框 -->
    <EvaluationDetail 
      v-model="detailVisible" 
      :evaluation-id="currentEvaluationId"
    />
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { 
  Document, 
  StarFilled, 
  Select, 
  WarningFilled,
  ChatLineRound,
  ChatDotRound,
  User,
  Clock,
  ArrowRight
} from '@element-plus/icons-vue'
import request from '@/api/request'
import { formatDateTime } from '@/utils/dateFormat'
import EvaluationDetail from '@/components/common/EvaluationDetail.vue'

// 统计数据
const stats = reactive({
  total: 0,
  avgRating: 0,
  satisfactionRate: 0,
  pendingEvaluation: 0
})

// 评分分布
const ratingDistribution = reactive<Record<number, number>>({
  1: 0,
  2: 0,
  3: 0,
  4: 0,
  5: 0
})

// 评价列表
const evaluationList = ref<any[]>([])
const loading = ref(false)
const filterRating = ref(0)

// 分页
const pagination = reactive({
  page: 1,
  size: 10,
  total: 0
})

// 详情对话框
const detailVisible = ref(false)
const currentEvaluationId = ref<number | null>(null)

// 获取评分百分比
const getRatingPercentage = (star: number): number => {
  if (stats.total === 0) return 0
  return (ratingDistribution[star] / stats.total) * 100
}

// 获取评分数量
const getRatingCount = (star: number): number => {
  return ratingDistribution[star] || 0
}

// 获取评分进度条颜色
const getRatingColor = (star: number): string => {
  const colors: Record<number, string> = {
    5: '#10b981',
    4: '#3b82f6',
    3: '#f59e0b',
    2: '#f97316',
    1: '#ef4444'
  }
  return colors[star] || '#909399'
}

// 加载统计数据
const loadStatistics = async () => {
  try {
    // 获取所有评价（用于统计）
    const response = await request.get('/complaintEvaluation/statistics')
    
    if (response.code === 200 && response.data) {
      const data = response.data
      stats.total = data.total || 0
      stats.avgRating = data.avgRating || 0
      stats.satisfactionRate = data.satisfactionRate || 0
      stats.pendingEvaluation = data.pendingEvaluation || 0
      
      // 评分分布
      if (data.ratingDistribution) {
        Object.assign(ratingDistribution, data.ratingDistribution)
      }
    }
  } catch (error: any) {
    console.error('加载统计数据失败:', error)
  }
}

// 加载评价列表
const loadEvaluationList = async () => {
  loading.value = true
  try {
    const params: any = {
      page: pagination.page,
      size: pagination.size
    }
    
    if (filterRating.value > 0) {
      params.rating = filterRating.value
    }
    
    const response = await request.get('/complaintEvaluation/list', { params })
    
    if (response.code === 200) {
      evaluationList.value = response.data.records || []
      pagination.total = response.data.total || 0
    } else {
      ElMessage.error(response.msg || '加载失败')
    }
  } catch (error: any) {
    ElMessage.error(error.message || '加载失败')
  } finally {
    loading.value = false
  }
}

// 查看评价详情
const handleViewComplaint = (evaluation: any) => {
  currentEvaluationId.value = evaluation.id
  detailVisible.value = true
}

// 初始化
onMounted(() => {
  loadStatistics()
  loadEvaluationList()
})
</script>

<style scoped>
.evaluation-manage {
  padding: 20px;
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.stats-row {
  margin-bottom: 0;
}

.stat-card {
  transition: all 0.3s;
}

.stat-card:hover {
  transform: translateY(-5px);
}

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

/* 评分分布 */
.rating-distribution-card {
  margin-bottom: 0;
}

.rating-bars {
  display: flex;
  flex-direction: column;
  gap: 15px;
  padding: 10px 0;
}

.rating-bar-item {
  display: flex;
  align-items: center;
  gap: 15px;
}

.rating-label {
  width: 120px;
  flex-shrink: 0;
}

.rating-progress {
  flex: 1;
}

.rating-count {
  width: 60px;
  text-align: right;
  color: #606266;
  font-size: 14px;
  flex-shrink: 0;
}

/* 评价列表 */
.evaluation-list-card {
  margin-bottom: 0;
}

.evaluation-list {
  min-height: 300px;
}

.evaluation-items {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.evaluation-item {
  padding: 20px;
  border: 1px solid #ebeef5;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s;
  background: white;
}

.evaluation-item:hover {
  border-color: #409eff;
  box-shadow: 0 2px 12px rgba(64, 158, 255, 0.2);
  transform: translateY(-2px);
}

.evaluation-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.evaluation-info {
  display: flex;
  align-items: center;
  gap: 12px;
  flex: 1;
}

.evaluation-title {
  font-size: 15px;
  font-weight: 500;
  color: #303133;
}

.evaluation-rating {
  flex-shrink: 0;
}

.evaluation-content {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  padding: 12px;
  background: #f5f7fa;
  border-radius: 6px;
  margin-bottom: 12px;
  color: #606266;
  line-height: 1.6;
}

.evaluation-content .el-icon {
  margin-top: 2px;
  flex-shrink: 0;
  color: #909399;
}

.evaluation-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 12px;
  border-top: 1px solid #ebeef5;
}

.evaluation-meta {
  display: flex;
  gap: 20px;
  font-size: 13px;
  color: #909399;
}

.evaluation-meta span {
  display: flex;
  align-items: center;
  gap: 4px;
}

.evaluation-meta .el-icon {
  font-size: 14px;
}
</style>

