<template>
  <el-container class="admin-container">
    <!-- 顶部导航栏 -->
    <el-header class="header">
      <div class="header-left">
        <div class="logo-wrapper">
          <el-icon :size="28" class="logo-icon"><office-building /></el-icon>
        </div>
        <div class="header-title">
          <h1 class="system-name">小区物业管理系统</h1>
          <span class="system-subtitle">管理后台</span>
        </div>
      </div>
      <div class="header-right">
        <el-dropdown trigger="click" @command="handleCommand">
          <div class="user-info">
            <el-avatar :size="36" class="user-avatar">
              <el-icon><user-filled /></el-icon>
            </el-avatar>
            <span class="user-name">{{ user?.username || '管理员' }}</span>
            <el-icon class="user-arrow"><arrow-down /></el-icon>
          </div>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="system">
                <el-icon><setting /></el-icon>
                系统设置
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
      <el-aside width="220px">
        <el-menu
          :default-active="activeMenu"
          @select="handleMenuSelect"
          class="el-menu-vertical"
        >
          <el-menu-item index="dashboard">
            <el-icon><DataAnalysis /></el-icon>
            <span>首页（数据统计）</span>
          </el-menu-item>
          <el-sub-menu index="user-center">
            <template #title>
              <el-icon><User /></el-icon>
              <span>人员管理</span>
            </template>
            <el-menu-item index="user">用户管理</el-menu-item>
            <el-menu-item index="owner">业主管理</el-menu-item>
          </el-sub-menu>
          <el-sub-menu index="property">
            <template #title>
              <el-icon><OfficeBuilding /></el-icon>
              <span>房产管理</span>
            </template>
            <el-menu-item index="building">楼栋管理</el-menu-item>
            <el-menu-item index="house">房屋管理</el-menu-item>
          </el-sub-menu>
          <el-sub-menu index="fee">
            <template #title>
              <el-icon><Money /></el-icon>
              <span>缴费管理</span>
            </template>
            <el-menu-item index="fee-type">费用类型</el-menu-item>
            <el-menu-item index="fee-bill">账单管理</el-menu-item>
            <el-menu-item index="fee-stats">缴费统计</el-menu-item>
          </el-sub-menu>
          <el-sub-menu index="complaint">
            <template #title>
              <el-icon><Warning /></el-icon>
              <span>投诉管理</span>
            </template>
            <el-menu-item index="complaint-list">投诉列表</el-menu-item>
            <el-menu-item index="complaint-evaluation">投诉评价</el-menu-item>
            <el-menu-item index="complaint-stats">投诉统计</el-menu-item>
          </el-sub-menu>
          <el-menu-item index="notice">
            <el-icon><Bell /></el-icon>
            <span>公告管理</span>
          </el-menu-item>
          <el-menu-item index="system">
            <el-icon><Setting /></el-icon>
            <span>系统管理</span>
          </el-menu-item>
        </el-menu>
      </el-aside>

      <!-- 主内容区 -->
      <el-main class="main-content">
        <AdminDashboard v-if="activeMenu === 'dashboard'" />
        <OwnerManage v-if="activeMenu === 'owner'" />
        <BuildingManage v-if="activeMenu === 'building'" />
        <HouseManage v-if="activeMenu === 'house'" />
        <FeeTypeManage v-if="activeMenu === 'fee-type'" />
        <FeeBillManage v-if="activeMenu === 'fee-bill'" />
        <FeeStatsManage v-if="activeMenu === 'fee-stats'" />
        <ComplaintListManage v-if="activeMenu === 'complaint-list'" />
        <ComplaintEvaluationManage v-if="activeMenu === 'complaint-evaluation'" />
        <ComplaintStatsManage v-if="activeMenu === 'complaint-stats'" />
        <NoticeManage v-if="activeMenu === 'notice'" />
        <UserManage v-if="activeMenu === 'user'" />
        <SystemManage v-if="activeMenu === 'system'" />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/userStore'
import { ElMessageBox } from 'element-plus'
import { 
  ArrowDown, 
  DataAnalysis, 
  User, 
  UserFilled,
  OfficeBuilding, 
  Money, 
  Warning, 
  Bell, 
  Setting,
  SwitchButton
} from '@element-plus/icons-vue'
import AdminDashboard from '@/components/admin/AdminDashboard.vue'
import OwnerManage from '@/components/admin/OwnerManage.vue'
import BuildingManage from '@/components/admin/BuildingManage.vue'
import HouseManage from '@/components/admin/HouseManage.vue'
import FeeTypeManage from '@/components/admin/FeeTypeManage.vue'
import FeeBillManage from '@/components/admin/FeeBillManage.vue'
import FeeStatsManage from '@/components/admin/FeeStatsManage.vue'
import ComplaintListManage from '@/components/admin/ComplaintListManage.vue'
import ComplaintEvaluationManage from '@/components/admin/ComplaintEvaluationManage.vue'
import ComplaintStatsManage from '@/components/admin/ComplaintStatsManage.vue'
import NoticeManage from '@/components/admin/NoticeManage.vue'
import UserManage from '@/components/admin/UserManage.vue'
import SystemManage from '@/components/admin/SystemManage.vue'

const router = useRouter()
const userStore = useUserStore()
const user = computed(() => userStore.user)
const activeMenu = ref('dashboard')

const handleMenuSelect = (index: string) => {
  activeMenu.value = index
}

const handleCommand = (command: string) => {
  if (command === 'logout') {
    handleLogout()
  } else if (command === 'system') {
    activeMenu.value = 'system'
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
</script>

<style scoped>
.admin-container {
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
  margin-left: 220px; /* 为固定侧边栏留出空间 */
  min-height: calc(100vh - 60px);
}
</style>
