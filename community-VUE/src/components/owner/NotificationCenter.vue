<template>
  <el-card shadow="hover">
    <template #header>
      <div class="card-header">
        <div class="header-title">
          <el-icon><bell /></el-icon>
          <span>消息中心</span>
        </div>
        <div class="header-actions">
          <el-button type="primary" size="small" @click="handleMarkAllRead">全部已读</el-button>
        </div>
      </div>
    </template>

    <!-- 筛选条件 -->
    <div class="filter-bar">
      <el-radio-group v-model="filterType" @change="handleFilterChange">
        <el-radio-button label="">全部</el-radio-button>
        <el-radio-button label="COMPLAINT">投诉</el-radio-button>
        <el-radio-button label="BILL">账单</el-radio-button>
        <el-radio-button label="NOTICE">公告</el-radio-button>
        <el-radio-button label="SYSTEM">系统</el-radio-button>
      </el-radio-group>
      
      <el-radio-group v-model="filterRead" @change="handleFilterChange" style="margin-left: 20px">
        <el-radio-button :label="null">全部</el-radio-button>
        <el-radio-button :label="0">未读</el-radio-button>
        <el-radio-button :label="1">已读</el-radio-button>
      </el-radio-group>
    </div>

    <!-- 通知列表 -->
    <div class="notification-list" v-loading="loading">
      <el-empty v-if="tableData.length === 0" description="暂无通知消息" :image-size="120" />
      
      <div v-else class="notification-items">
        <div
          v-for="item in tableData"
          :key="item.id"
          class="notification-item"
          :class="{ unread: item.isRead === 0 }"
        >
          <div class="item-icon">
            <el-icon v-if="item.type === 'COMPLAINT'" :size="28" color="#E6A23C">
              <Warning />
            </el-icon>
            <el-icon v-else-if="item.type === 'BILL'" :size="28" color="#F56C6C">
              <Money />
            </el-icon>
            <el-icon v-else-if="item.type === 'NOTICE'" :size="28" color="#409EFF">
              <Bell />
            </el-icon>
            <el-icon v-else :size="28" color="#909399">
              <Message />
            </el-icon>
          </div>

          <div class="item-content" @click="handleItemClick(item)">
            <div class="item-header">
              <span class="item-title">{{ item.title }}</span>
              <el-tag v-if="item.isRead === 0" type="danger" size="small">未读</el-tag>
            </div>
            <div class="item-desc">{{ item.content }}</div>
            <div class="item-footer">
              <span class="item-time">{{ formatDateTime(item.sendTime) }}</span>
              <span class="item-type">{{ getTypeText(item.type) }}</span>
            </div>
          </div>

          <div class="item-actions">
            <el-button
              v-if="item.isRead === 0"
              type="primary"
              link
              size="small"
              @click.stop="handleMarkRead(item)"
            >
              标为已读
            </el-button>
            <el-button type="danger" link size="small" @click.stop="handleDelete(item)">
              删除
            </el-button>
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
      :page-sizes="[10, 20, 50]"
      layout="total, sizes, prev, pager, next, jumper"
      @size-change="getList"
      @current-change="getList"
      style="margin-top: 20px; justify-content: flex-end"
    />
  </el-card>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Bell, Warning, Money, Message } from '@element-plus/icons-vue'
import {
  getNotificationList,
  markAsRead,
  markAllAsRead,
  deleteNotification
} from '@/api/notification'
import { formatDateTime } from '@/utils/dateFormat'

// 筛选条件
const filterType = ref('')
const filterRead = ref<number | null>(null)

// 分页
const pagination = reactive({
  page: 1,
  size: 10,
  total: 0
})

// 表格数据
const tableData = ref<any[]>([])
const loading = ref(false)

// 获取通知列表
const getList = async () => {
  loading.value = true
  try {
    const params: any = {
      page: pagination.page,
      size: pagination.size
    }
    
    if (filterType.value) {
      params.type = filterType.value
    }
    
    if (filterRead.value !== null) {
      params.isRead = filterRead.value
    }

    const response: any = await getNotificationList(params)
    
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

// 筛选条件改变
const handleFilterChange = () => {
  pagination.page = 1
  getList()
}

// 点击通知项
const handleItemClick = async (item: any) => {
  // 如果未读，标记为已读
  if (item.isRead === 0) {
    await handleMarkRead(item)
  }
  
  // 可以在这里添加跳转逻辑
  // 根据 item.type 和 item.relatedId 跳转到相应页面
}

// 标记单个已读
const handleMarkRead = async (item: any) => {
  try {
    const response: any = await markAsRead(item.id)
    if (response.code === 200) {
      item.isRead = 1
      ElMessage.success('已标记为已读')
    } else {
      ElMessage.error(response.msg || '操作失败')
    }
  } catch (error: any) {
    ElMessage.error(error.message || '操作失败')
  }
}

// 全部已读
const handleMarkAllRead = async () => {
  try {
    const response: any = await markAllAsRead()
    if (response.code === 200) {
      ElMessage.success('已全部标记为已读')
      getList()
    } else {
      ElMessage.error(response.msg || '操作失败')
    }
  } catch (error: any) {
    ElMessage.error(error.message || '操作失败')
  }
}

// 删除通知
const handleDelete = async (item: any) => {
  try {
    await ElMessageBox.confirm('确定要删除这条通知吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    const response: any = await deleteNotification(item.id)
    if (response.code === 200) {
      ElMessage.success('删除成功')
      getList()
    } else {
      ElMessage.error(response.msg || '删除失败')
    }
  } catch (error: any) {
    if (error !== 'cancel') {
      ElMessage.error(error.message || '删除失败')
    }
  }
}

// 获取类型文本
const getTypeText = (type: string): string => {
  const typeMap: Record<string, string> = {
    COMPLAINT: '投诉通知',
    BILL: '账单通知',
    NOTICE: '公告通知',
    SYSTEM: '系统通知'
  }
  return typeMap[type] || '通知'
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

.filter-bar {
  margin-bottom: 20px;
  padding: 15px;
  background-color: #f5f7fa;
  border-radius: 8px;
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 10px;
}

.notification-list {
  min-height: 400px;
}

.notification-items {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.notification-item {
  display: flex;
  align-items: flex-start;
  gap: 15px;
  padding: 20px;
  border: 1px solid #ebeef5;
  border-radius: 8px;
  transition: all 0.3s;
  background-color: #fff;
}

.notification-item.unread {
  background-color: #ecf5ff;
  border-color: #c6e2ff;
}

.notification-item:hover {
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.item-icon {
  flex-shrink: 0;
  margin-top: 4px;
}

.item-content {
  flex: 1;
  cursor: pointer;
  overflow: hidden;
}

.item-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 8px;
}

.item-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.item-desc {
  font-size: 14px;
  color: #606266;
  line-height: 1.6;
  margin-bottom: 10px;
  word-break: break-word;
}

.item-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.item-time {
  font-size: 13px;
  color: #909399;
}

.item-type {
  font-size: 12px;
  color: #909399;
  padding: 2px 8px;
  background-color: #f0f2f5;
  border-radius: 4px;
}

.item-actions {
  display: flex;
  flex-direction: column;
  gap: 8px;
  flex-shrink: 0;
}
</style>

