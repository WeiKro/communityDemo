<template>
  <div class="page-container">
    <!-- 最新公告 -->
    <el-card class="notice-card" shadow="hover">
      <template #header>
        <div class="card-header">
          <div class="header-title">
            <el-icon><bell /></el-icon>
            <span>最新公告</span>
          </div>
          <el-button type="primary" link @click="$emit('menu-select', 'notice')">查看更多</el-button>
        </div>
      </template>
      <div v-loading="noticeLoading">
        <el-empty v-if="latestNotices.length === 0" description="暂无公告" :image-size="80" />
        <div v-else class="notice-list">
          <div v-for="item in latestNotices" :key="item.id" class="notice-item-simple">
            <div class="notice-header-simple">
              <el-tag v-if="item.isTop === 1" type="danger" size="small" effect="dark">置顶</el-tag>
              <span class="notice-title-simple">{{ item.title }}</span>
            </div>
            <div class="notice-time-simple">{{ formatDateTime(item.publishTime) }}</div>
          </div>
        </div>
      </div>
    </el-card>

    <!-- 待办事项 -->
    <el-card class="todo-card" shadow="hover" v-loading="statsLoading">
      <template #header>
        <div class="card-header">
          <div class="header-title">
            <el-icon><list /></el-icon>
            <span>待办事项</span>
          </div>
        </div>
      </template>
      <el-row :gutter="20">
        <el-col :xs="24" :sm="12">
          <div class="todo-item" @click="$emit('menu-select', 'bill')" style="cursor: pointer;">
            <h3>待缴账单</h3>
            <el-statistic :value="stats.unpaidBillCount || 0" title="待缴账单数" suffix="笔">
              <template #prefix>
                <el-icon color="#f56c6c"><DocumentRemove /></el-icon>
              </template>
            </el-statistic>
          </div>
        </el-col>
        <el-col :xs="24" :sm="12">
          <div class="todo-item" @click="$emit('menu-select', 'complaint')" style="cursor: pointer;">
            <h3>待评价投诉</h3>
            <el-statistic :value="stats.unevaluatedComplaintCount || 0" title="待评价投诉数" suffix="个">
              <template #prefix>
                <el-icon color="#e6a23c"><ChatDotRound /></el-icon>
              </template>
            </el-statistic>
          </div>
        </el-col>
      </el-row>
    </el-card>

    <!-- 快捷入口 -->
    <el-card class="quick-card" shadow="hover">
      <template #header>
        <div class="card-header">
          <div class="header-title">
            <el-icon><grid /></el-icon>
            <span>快捷入口</span>
          </div>
        </div>
      </template>
      <el-row :gutter="20">
        <el-col :xs="8" :sm="8">
          <div class="quick-item" @click="$emit('menu-select', 'bill')">
            <el-icon :size="40" color="#67c23a"><Money /></el-icon>
            <div class="quick-text">缴费</div>
          </div>
        </el-col>
        <el-col :xs="8" :sm="8">
          <div class="quick-item" @click="$emit('menu-select', 'complaint')">
            <el-icon :size="40" color="#e6a23c"><Warning /></el-icon>
            <div class="quick-text">投诉</div>
          </div>
        </el-col>
        <el-col :xs="8" :sm="8">
          <div class="quick-item" @click="$emit('menu-select', 'notice')">
            <el-icon :size="40" color="#409eff"><Bell /></el-icon>
            <div class="quick-text">公告</div>
          </div>
        </el-col>
      </el-row>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { Money, Warning, Bell, List, Grid, DocumentRemove, ChatDotRound } from '@element-plus/icons-vue'
import request from '@/api/request'
import { formatDateTime } from '@/utils/dateFormat'
import { getOwnerDashboardStats } from '@/api/dashboard'
import { ElMessage } from 'element-plus'

// 最新公告
const latestNotices = ref<any[]>([])
const noticeLoading = ref(false)

// 统计数据
const stats = ref({
  unpaidBillCount: 0,
  unevaluatedComplaintCount: 0
})
const statsLoading = ref(false)

// 获取最新公告（前3条）
const getLatestNotices = async () => {
  noticeLoading.value = true
  try {
    const response = await request.get('/notice/list', {
      params: { page: 1, size: 3 }
    })
    
    if (response.code === 200) {
      latestNotices.value = response.data.records || []
    }
  } catch (error) {
    console.error('获取最新公告失败:', error)
  } finally {
    noticeLoading.value = false
  }
}

// 获取统计数据
const loadStats = async () => {
  statsLoading.value = true
  try {
    const response: any = await getOwnerDashboardStats()
    if (response.code === 200) {
      stats.value = response.data || { unpaidBillCount: 0, unevaluatedComplaintCount: 0 }
    } else {
      console.error('获取统计数据失败:', response.msg)
    }
  } catch (error: any) {
    console.error('获取统计数据失败:', error)
  } finally {
    statsLoading.value = false
  }
}

// 初始化
onMounted(() => {
  getLatestNotices()
  loadStats()
})
</script>

<style scoped>
.page-container {
  display: flex;
  flex-direction: column;
  gap: 20px;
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

.notice-card,
.todo-card,
.quick-card {
  margin-bottom: 0;
}

.todo-item {
  text-align: center;
  padding: 20px;
  transition: all 0.3s;
  border-radius: 8px;
}

.todo-item:hover {
  background: #f5f7fa;
  transform: translateY(-2px);
}

.todo-item h3 {
  margin: 0 0 15px 0;
  font-size: 16px;
  color: #606266;
}

.quick-item {
  text-align: center;
  padding: 20px;
  cursor: pointer;
  transition: all 0.3s;
  border-radius: 8px;
}

.quick-item:hover {
  background: #f5f7fa;
  transform: translateY(-5px);
}

.quick-text {
  margin-top: 10px;
  font-size: 14px;
  color: #606266;
}

.notice-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.notice-item-simple {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px;
  border-bottom: 1px solid #ebeef5;
  cursor: pointer;
  transition: all 0.3s;
}

.notice-item-simple:hover {
  background: #f5f7fa;
}

.notice-item-simple:last-child {
  border-bottom: none;
}

.notice-header-simple {
  display: flex;
  align-items: center;
  gap: 10px;
  flex: 1;
}

.notice-title-simple {
  font-size: 14px;
  color: #303133;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.notice-time-simple {
  font-size: 12px;
  color: #909399;
  white-space: nowrap;
  margin-left: 10px;
}
</style>
