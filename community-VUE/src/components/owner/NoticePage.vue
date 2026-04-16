<template>
  <el-card shadow="hover">
    <template #header>
      <div class="card-header">
        <div class="header-title">
          <el-icon><bell /></el-icon>
          <span>小区公告</span>
        </div>
      </div>
    </template>

    <!-- 公告列表 -->
    <div class="notice-list" v-loading="loading">
      <el-empty v-if="tableData.length === 0" description="暂无公告信息" :image-size="100" />
      
      <div v-else class="notice-items">
        <div v-for="item in tableData" :key="item.id" class="notice-item" @click="handleView(item)">
          <div class="notice-header">
            <div class="notice-title">
              <el-tag v-if="item.isTop === 1" type="danger" size="small" effect="dark">置顶</el-tag>
              <el-tag v-else-if="isNew(item.publishTime)" type="warning" size="small">NEW</el-tag>
              <span>{{ item.title }}</span>
            </div>
            <div class="notice-time">{{ formatDateTime(item.publishTime) }}</div>
          </div>
          <div class="notice-content">{{ item.content }}</div>
          <div class="notice-footer">
            <span class="notice-author">发布人：{{ item.publisherName }}</span>
            <el-button type="primary" link>查看详情 <el-icon><arrow-right /></el-icon></el-button>
          </div>
        </div>
      </div>
    </div>

    <!-- 分页 -->
    <el-pagination
      v-if="tableData.length > 0"
      v-model:current-page="pagination.page"
      v-model:page-size="pagination.size"
      :total="pagination.total"
      :page-sizes="[5, 10, 20]"
      layout="total, sizes, prev, pager, next, jumper"
      @size-change="getList"
      @current-change="getList"
      style="margin-top: 20px; justify-content: flex-end"
    />

    <!-- 公告详情对话框 -->
    <el-dialog v-model="detailVisible" title="公告详情" width="800px">
      <div v-if="currentNotice" class="notice-detail">
        <h2 class="detail-title">{{ currentNotice.title }}</h2>
        <div class="detail-meta">
          <span>
            <el-icon><user /></el-icon>
            发布人：{{ currentNotice.publisherName }}
          </span>
          <span>
            <el-icon><clock /></el-icon>
            发布时间：{{ formatDateTime(currentNotice.publishTime) }}
          </span>
          <el-tag v-if="currentNotice.isTop === 1" type="danger" size="small">置顶</el-tag>
        </div>
        <el-divider />
        <div class="detail-content">{{ currentNotice.content }}</div>
      </div>
      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </el-card>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Bell, ArrowRight, User, Clock } from '@element-plus/icons-vue'
import request from '@/api/request'
import { formatDateTime } from '@/utils/dateFormat'

// 分页
const pagination = reactive({
  page: 1,
  size: 10,
  total: 0
})

// 表格数据
const tableData = ref<any[]>([])
const loading = ref(false)

// 对话框
const detailVisible = ref(false)
const currentNotice = ref<any>(null)

// 获取公告列表
const getList = async () => {
  loading.value = true
  try {
    const params = {
      page: pagination.page,
      size: pagination.size
    }
    
    const response = await request.get('/notice/list', { params })
    
    if (response.code === 200) {
      tableData.value = response.data.records || []
      pagination.total = response.data.total || 0
    } else {
      ElMessage.error(response.msg || '查询失败')
    }
  } catch (error: any) {
    ElMessage.error(error.message || '查询失败')
  } finally {
    loading.value = false
  }
}

// 判断是否为新公告（3天内）
const isNew = (publishTime: string) => {
  if (!publishTime) return false
  const now = new Date().getTime()
  const publish = new Date(publishTime).getTime()
  return (now - publish) / (1000 * 60 * 60 * 24) <= 3
}

// 查看详情
const handleView = (row: any) => {
  currentNotice.value = row
  detailVisible.value = true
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

.header-title {
  display: flex;
  align-items: center;
  gap: 8px;
}

.notice-list {
  min-height: 400px;
}

.notice-items {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.notice-item {
  padding: 20px;
  border: 1px solid #ebeef5;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s;
}

.notice-item:hover {
  border-color: #409eff;
  box-shadow: 0 2px 12px rgba(64, 158, 255, 0.2);
  transform: translateY(-2px);
}

.notice-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.notice-title {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 18px;
  font-weight: 600;
  color: #303133;
}

.notice-time {
  color: #909399;
  font-size: 14px;
}

.notice-content {
  color: #606266;
  font-size: 14px;
  line-height: 1.6;
  margin-bottom: 12px;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.notice-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 12px;
  border-top: 1px solid #ebeef5;
}

.notice-author {
  color: #909399;
  font-size: 14px;
}

.notice-detail {
  padding: 20px;
}

.detail-title {
  font-size: 24px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 15px 0;
  text-align: center;
}

.detail-meta {
  display: flex;
  justify-content: center;
  gap: 30px;
  color: #909399;
  font-size: 14px;
}

.detail-meta span {
  display: flex;
  align-items: center;
  gap: 5px;
}

.detail-content {
  font-size: 16px;
  line-height: 2;
  color: #606266;
  text-indent: 2em;
}
</style>
