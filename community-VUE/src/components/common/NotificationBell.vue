<template>
  <el-popover
    :visible="popoverVisible"
    placement="bottom"
    :width="400"
    trigger="click"
    @show="handlePopoverShow"
    @hide="handlePopoverHide"
  >
    <template #reference>
      <div class="notification-bell-wrapper">
        <el-badge :value="unreadCount" :hidden="unreadCount === 0" :max="99" class="notification-badge">
          <div class="bell-button" @click="togglePopover">
            <el-icon :size="20"><bell /></el-icon>
          </div>
        </el-badge>
      </div>
    </template>

    <!-- 通知列表 -->
    <div class="notification-popover">
      <div class="notification-header">
        <span class="header-title">消息通知</span>
        <el-button v-if="notifications.length > 0" type="primary" link size="small" @click.stop="markAllRead">
          全部已读
        </el-button>
      </div>

      <el-divider style="margin: 10px 0" />

      <!-- 通知列表 -->
      <div class="notification-list">
        <el-empty v-if="notifications.length === 0" description="暂无通知" :image-size="80" />
        
        <div v-else class="notification-items">
          <div
            v-for="item in notifications"
            :key="item.id"
            class="notification-item"
            :class="{ unread: item.isRead === 0 }"
            @click="handleNotificationClick(item)"
          >
            <div class="item-icon">
              <el-icon v-if="item.type === 'COMPLAINT'" color="#E6A23C"><Warning /></el-icon>
              <el-icon v-else-if="item.type === 'BILL'" color="#F56C6C"><Money /></el-icon>
              <el-icon v-else-if="item.type === 'NOTICE'" color="#409EFF"><Bell /></el-icon>
              <el-icon v-else color="#909399"><Message /></el-icon>
            </div>
            <div class="item-content">
              <div class="item-title">{{ item.title }}</div>
              <div class="item-desc">{{ item.content }}</div>
              <div class="item-time">{{ formatTime(item.sendTime) }}</div>
            </div>
            <div v-if="item.isRead === 0" class="unread-dot"></div>
          </div>
        </div>
      </div>

      <el-divider style="margin: 10px 0" />

      <div class="notification-footer">
        <el-button type="primary" link @click="goToNotificationCenter">
          查看全部消息
        </el-button>
      </div>
    </div>
  </el-popover>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElNotification } from 'element-plus'
import { Bell, Warning, Money, Message } from '@element-plus/icons-vue'
import { getNotificationList, getUnreadCount, markAsRead, markAllAsRead as apiMarkAllAsRead } from '@/api/notification'
import { wsClient, type NotificationMessage } from '@/utils/websocket'
import { useUserStore } from '@/stores/userStore'

const router = useRouter()
const userStore = useUserStore()

// 状态
const popoverVisible = ref(false)
const notifications = ref<any[]>([])
const unreadCount = ref(0)

// 切换气泡显示
const togglePopover = () => {
  popoverVisible.value = !popoverVisible.value
}

// 气泡显示时
const handlePopoverShow = () => {
  loadNotifications()
}

// 气泡隐藏时
const handlePopoverHide = () => {
  // 可以在这里做一些清理工作
}

// 加载通知列表（最近5条）
const loadNotifications = async () => {
  try {
    const response = await getNotificationList({ page: 1, size: 5 })
    if (response.code === 200) {
      notifications.value = response.data.records || []
    }
  } catch (error: any) {
    console.error('加载通知列表失败', error)
  }
}

// 加载未读数量
const loadUnreadCount = async () => {
  try {
    const response = await getUnreadCount()
    if (response.code === 200) {
      unreadCount.value = response.data || 0
    }
  } catch (error: any) {
    console.error('加载未读数量失败', error)
  }
}

// 标记所有已读
const markAllRead = async () => {
  try {
    const response = await apiMarkAllAsRead()
    if (response.code === 200) {
      ElMessage.success('已标记全部已读')
      // 更新当前显示的通知列表
      notifications.value.forEach(item => {
        item.isRead = 1
      })
      // 重置未读数量
      unreadCount.value = 0
      // 重新加载通知列表
      await loadNotifications()
    } else {
      ElMessage.error(response.msg || '操作失败')
    }
  } catch (error: any) {
    console.error('标记全部已读失败：', error)
    ElMessage.error(error.message || '操作失败')
  }
}

// 点击通知
const handleNotificationClick = async (item: any) => {
  // 标记为已读
  if (item.isRead === 0) {
    try {
      await markAsRead(item.id)
      item.isRead = 1
      unreadCount.value = Math.max(0, unreadCount.value - 1)
    } catch (error) {
      console.error('标记已读失败', error)
    }
  }

  // 关闭弹窗
  popoverVisible.value = false

  // 根据类型跳转到相应页面
  if (item.type === 'COMPLAINT' && item.relatedId) {
    // 跳转到投诉详情
    if (userStore.userInfo?.role === 'admin') {
      router.push('/admin')
    } else {
      router.push('/owner/complaint')
    }
  } else if (item.type === 'BILL' && item.relatedId) {
    // 跳转到账单页面
    router.push('/owner/bill')
  } else if (item.type === 'NOTICE') {
    // 跳转到公告页面
    if (userStore.userInfo?.role === 'admin') {
      router.push('/admin')
    } else {
      router.push('/owner/notice')
    }
  }
}

// 跳转到消息中心
const goToNotificationCenter = () => {
  popoverVisible.value = false
  
  // 根据用户角色跳转
  if (userStore.userInfo?.role === 'admin') {
    // 管理员端暂时还没有消息中心页面
    ElMessage.info('管理员端消息中心开发中...')
  } else {
    // 业主端跳转到消息中心
    // 通过触发父组件的菜单选择事件
    const homeComponent = document.querySelector('.home-container')
    if (homeComponent) {
      // 触发消息中心菜单项
      window.dispatchEvent(new CustomEvent('open-notification-center'))
    }
  }
}

// 格式化时间
const formatTime = (timestamp: string | number) => {
  const date = new Date(timestamp)
  const now = new Date()
  const diff = now.getTime() - date.getTime()

  // 1分钟内
  if (diff < 60000) {
    return '刚刚'
  }
  // 1小时内
  if (diff < 3600000) {
    return Math.floor(diff / 60000) + '分钟前'
  }
  // 今天
  if (date.toDateString() === now.toDateString()) {
    return date.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
  }
  // 昨天
  const yesterday = new Date(now)
  yesterday.setDate(yesterday.getDate() - 1)
  if (date.toDateString() === yesterday.toDateString()) {
    return '昨天 ' + date.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
  }
  // 其他
  return date.toLocaleDateString('zh-CN') + ' ' + date.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
}

// WebSocket消息处理
const handleWebSocketMessage = (message: NotificationMessage) => {
  console.log('收到新通知：', message)
  
  // 显示通知提示
  ElNotification({
    title: message.title,
    message: message.content,
    type: getNotificationType(message.type),
    duration: 5000,
    onClick: () => {
      // 可以在这里处理点击通知的逻辑
    }
  })

  // 刷新未读数量
  loadUnreadCount()
}

// 获取通知类型对应的Element UI类型
const getNotificationType = (type: string): 'success' | 'warning' | 'info' | 'error' => {
  switch (type) {
    case 'COMPLAINT':
      return 'warning'
    case 'BILL':
      return 'error'
    case 'NOTICE':
      return 'info'
    case 'SYSTEM':
      return 'success'
    default:
      return 'info'
  }
}

// 组件挂载
onMounted(() => {
  // 加载未读数量
  loadUnreadCount()

  // 监听 WebSocket 消息（连接由父组件管理）
  wsClient.onMessage(handleWebSocketMessage)
})

// 组件卸载
onUnmounted(() => {
  // 移除消息监听
  wsClient.offMessage(handleWebSocketMessage)
})
</script>

<style scoped>
/* 通知铃铛按钮 */
.notification-bell-wrapper {
  position: relative;
}

.bell-button {
  width: 40px;
  height: 40px;
  border-radius: 6px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: transparent;
  cursor: pointer;
  transition: all 0.3s ease;
  color: #606266;
}

.bell-button:hover {
  background: #f5f7fa;
  color: #409eff;
}

.bell-button:active {
  transform: scale(0.95);
}

.notification-badge :deep(.el-badge__content) {
  background-color: #f56c6c;
  border: 2px solid #ffffff;
}

/* 弹窗样式 */
.notification-popover {
  max-height: 500px;
}

.notification-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 5px;
}

.header-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.notification-list {
  max-height: 350px;
  overflow-y: auto;
}

.notification-items {
  display: flex;
  flex-direction: column;
  gap: 5px;
}

.notification-item {
  display: flex;
  align-items: flex-start;
  gap: 10px;
  padding: 12px;
  border-radius: 6px;
  cursor: pointer;
  transition: all 0.3s;
  position: relative;
}

.notification-item:hover {
  background-color: #f5f7fa;
}

.notification-item.unread {
  background-color: #ecf5ff;
}

.item-icon {
  font-size: 24px;
  flex-shrink: 0;
  margin-top: 2px;
}

.item-content {
  flex: 1;
  overflow: hidden;
}

.item-title {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 4px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.item-desc {
  font-size: 13px;
  color: #606266;
  margin-bottom: 4px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.item-time {
  font-size: 12px;
  color: #909399;
}

.unread-dot {
  width: 8px;
  height: 8px;
  background-color: #f56c6c;
  border-radius: 50%;
  position: absolute;
  top: 15px;
  right: 12px;
}

.notification-footer {
  text-align: center;
  padding: 5px 0;
}
</style>

