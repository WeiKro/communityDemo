<template>
  <el-container class="home-container">
    <!-- 顶部导航栏 -->
    <el-header class="header">
      <div class="header-left">
        <div class="logo-wrapper">
          <el-icon :size="28" class="logo-icon"><office-building /></el-icon>
        </div>
        <div class="header-title">
          <h1 class="system-name">小区物业管理系统</h1>
          <span class="system-subtitle">业主服务平台</span>
        </div>
      </div>
      <div class="header-right">
        <NotificationBell />
        <el-divider direction="vertical" class="header-divider" />
        <el-dropdown trigger="click" @command="handleCommand">
          <div class="user-info">
            <el-avatar :size="36" class="user-avatar">
              <el-icon><user-filled /></el-icon>
            </el-avatar>
            <span class="user-name">{{ user?.username || '用户' }}</span>
            <el-icon class="user-arrow"><arrow-down /></el-icon>
          </div>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="profile">
                <el-icon><user /></el-icon>
                个人中心
              </el-dropdown-item>
              <el-dropdown-item command="home">
                <el-icon><house /></el-icon>
                返回首页
              </el-dropdown-item>
              <el-dropdown-item divided command="logout">
                <el-icon><switch-button /></el-icon>
                退出登录
              </el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>
    </el-header>

    <el-container class="main-wrapper">
      <!-- 左侧菜单栏 -->
      <el-aside width="200px">
        <el-menu
          :default-active="activeMenu"
          @select="handleMenuSelect"
          class="el-menu-vertical"
        >
          <el-menu-item index="home">
            <el-icon><house /></el-icon>
            <span>首页</span>
          </el-menu-item>
          <el-menu-item index="house">
            <el-icon><office-building /></el-icon>
            <span>我的房产</span>
          </el-menu-item>
          <el-menu-item index="bill">
            <el-icon><tickets /></el-icon>
            <span>我的账单</span>
          </el-menu-item>
          <el-menu-item index="complaint">
            <el-icon><warning /></el-icon>
            <span>我的投诉</span>
          </el-menu-item>
          <el-menu-item index="notice">
            <el-icon><bell /></el-icon>
            <span>小区公告</span>
          </el-menu-item>
          <el-menu-item index="notification">
            <el-icon><message /></el-icon>
            <span>消息中心</span>
          </el-menu-item>

        </el-menu>
      </el-aside>

      <!-- 主内容区 -->
      <el-main class="main-content">
        <HomePage v-if="activeMenu === 'home'" @menu-select="handleMenuSelect" />
        <HousePage v-if="activeMenu === 'house'" />
        <BillPage v-if="activeMenu === 'bill'" />
        <ComplaintPage v-if="activeMenu === 'complaint'" />
        <NoticePage v-if="activeMenu === 'notice'" />
        <NotificationCenter v-if="activeMenu === 'notification'" />
        <ProfilePage v-if="activeMenu === 'profile'" />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/userStore'
import { ElMessageBox } from 'element-plus'
import { ArrowDown, House, OfficeBuilding, Tickets, Warning, Bell, User, UserFilled, Message, SwitchButton } from '@element-plus/icons-vue'
import NotificationBell from '@/components/common/NotificationBell.vue'
import { wsClient } from '@/utils/websocket'
import HomePage from '@/components/owner/HomePage.vue'
import HousePage from '@/components/owner/HousePage.vue'
import BillPage from '@/components/owner/BillPage.vue'
import ComplaintPage from '@/components/owner/ComplaintPage.vue'
import NoticePage from '@/components/owner/NoticePage.vue'
import NotificationCenter from '@/components/owner/NotificationCenter.vue'
import ProfilePage from '@/components/owner/ProfilePage.vue'

const router = useRouter()
const userStore = useUserStore()
const user = computed(() => userStore.user)
const activeMenu = ref('home')

const handleMenuSelect = (index: string) => {
  activeMenu.value = index
}

const handleCommand = (command: string) => {
  if (command === 'logout') {
    handleLogout()
  } else if (command === 'profile') {
    activeMenu.value = 'profile'
  } else if (command === 'home') {
    activeMenu.value = 'home'
  }
}

const handleLogout = () => {
  ElMessageBox.confirm('确定要退出登录吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    userStore.logout()
    router.push('/login')
  }).catch(() => {
    // 取消退出
  })
}

// 监听打开消息中心的自定义事件
const handleOpenNotificationCenter = () => {
  activeMenu.value = 'notification'
}

onMounted(() => {
  window.addEventListener('open-notification-center', handleOpenNotificationCenter)
  
  // 建立 WebSocket 连接
  if (userStore.token) {
    wsClient.connect(userStore.token)
  }
})

onUnmounted(() => {
  window.removeEventListener('open-notification-center', handleOpenNotificationCenter)
  
  // 断开 WebSocket 连接
  wsClient.disconnect()
})
</script>

<style scoped>
.home-container {
  width: 100%;
  min-height: 100vh;
}

/* 顶部导航栏 - 固定定位 */
.header {
  background: #ffffff;
  border-bottom: 1px solid #e4e7ed;
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 30px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.08);
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  z-index: 1000;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.logo-wrapper {
  width: 40px;
  height: 40px;
  background: #409eff;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s ease;
}

.logo-wrapper:hover {
  background: #66b1ff;
}

.logo-icon {
  color: white;
}

.header-title {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.system-name {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
  color: #303133;
  line-height: 1.2;
}

.system-subtitle {
  font-size: 12px;
  color: #909399;
  font-weight: 400;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 16px;
}

.header-divider {
  height: 20px;
  margin: 0;
  background-color: #dcdfe6;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 10px;
  cursor: pointer;
  padding: 8px 12px;
  border-radius: 6px;
  transition: all 0.3s ease;
}

.user-info:hover {
  background: #f5f7fa;
}

.user-avatar {
  background: #409eff;
  color: white;
  font-size: 18px;
}

.user-name {
  color: #303133;
  font-size: 14px;
  font-weight: 500;
  max-width: 120px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.user-arrow {
  color: #909399;
  font-size: 14px;
  transition: transform 0.3s ease;
}

.user-info:hover .user-arrow {
  color: #606266;
}

/* 主体布局 */
.main-wrapper {
  flex: 1;
  margin-top: 60px; /* 为固定头部留出空间 */
}

.el-aside {
  background: #fff;
  box-shadow: 2px 0 8px rgba(0, 0, 0, 0.05);
  overflow-y: auto;
  position: fixed;
  top: 60px;
  left: 0;
  bottom: 0;
  z-index: 100;
}

.el-menu-vertical {
  border-right: none;
  height: 100%;
}

/* 主内容区 */
.main-content {
  background: #f5f7fa;
  margin-left: 200px; /* 为固定侧边栏留出空间 */
  min-height: calc(100vh - 60px);
}
</style>
