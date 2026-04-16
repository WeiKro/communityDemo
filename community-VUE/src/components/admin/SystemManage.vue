<template>
  <el-card shadow="hover">
    <template #header>
      <div class="card-header">
        <div class="header-title">
          <el-icon><setting /></el-icon>
          <span>系统管理</span>
        </div>
      </div>
    </template>

    <el-tabs v-model="activeTab" class="system-tabs">
      <!-- 发送通知 -->
      <el-tab-pane label="发送通知" name="notification">
        <NotificationSend />
      </el-tab-pane>

      <!-- 模板管理 -->
      <el-tab-pane label="模板管理" name="template">
        <NotificationTemplateManage />
      </el-tab-pane>
    </el-tabs>
  </el-card>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { Setting } from '@element-plus/icons-vue'
import NotificationSend from './NotificationSend.vue'
import NotificationTemplateManage from './NotificationTemplateManage.vue'

const activeTab = ref('notification')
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

.system-tabs {
  min-height: 500px;
}
</style>
