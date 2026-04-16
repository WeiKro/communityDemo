<template>
  <el-card shadow="hover">
    <template #header>
      <div class="card-header">
        <div class="header-title">
          <el-icon><office-building /></el-icon>
          <span>我的房产</span>
        </div>
      </div>
    </template>

    <!-- 房产列表 -->
    <el-table :data="tableData" border stripe v-loading="loading">
      <el-table-column prop="buildingName" label="楼栋名称" width="150" />
      <el-table-column prop="unit" label="单元" width="100" />
      <el-table-column prop="floor" label="楼层" width="100" />
      <el-table-column prop="roomNumber" label="房号" width="120" />
      <el-table-column prop="area" label="面积(㎡)" width="120">
        <template #default="{ row }">
          <span>{{ row.area }} ㎡</span>
        </template>
      </el-table-column>
      <el-table-column prop="houseType" label="房屋类型" width="120" />
      <el-table-column prop="status" label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="getStatusType(row.status)">
            {{ getStatusText(row.status) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="120" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" size="small" @click="handleView(row)">查看详情</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页 -->
    <el-pagination
      v-model:current-page="pagination.page"
      v-model:page-size="pagination.size"
      :total="pagination.total"
      :page-sizes="[10, 20, 50]"
      layout="total, sizes, prev, pager, next, jumper"
      @size-change="getList"
      @current-change="getList"
      style="margin-top: 20px; justify-content: flex-end"
    />

    <!-- 房产详情对话框 -->
    <el-dialog v-model="detailVisible" title="房产详情" width="700px">
      <el-descriptions :column="2" border v-if="currentHouse">
        <el-descriptions-item label="楼栋名称">{{ currentHouse.buildingName }}</el-descriptions-item>
        <el-descriptions-item label="单元">{{ currentHouse.unit }}</el-descriptions-item>
        <el-descriptions-item label="楼层">{{ currentHouse.floor }}</el-descriptions-item>
        <el-descriptions-item label="房号">{{ currentHouse.roomNumber }}</el-descriptions-item>
        <el-descriptions-item label="面积">{{ currentHouse.area }} ㎡</el-descriptions-item>
        <el-descriptions-item label="房屋类型">{{ currentHouse.houseType }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusType(currentHouse.status)">
            {{ getStatusText(currentHouse.status) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="业主姓名">{{ currentHouse.ownerName }}</el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </el-card>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { OfficeBuilding } from '@element-plus/icons-vue'
import request from '@/api/request'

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
const currentHouse = ref<any>(null)

// 获取房产列表
const getList = async () => {
  loading.value = true
  try {
    const params = {
      page: pagination.page,
      size: pagination.size
    }
    
    const response = await request.get('/house/myHouses', { params })
    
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

// 获取状态文本
const getStatusText = (status: number) => {
  const statusMap: any = {
    0: '禁用',
    1: '正常'
  }
  return statusMap[status] || '未知'
}

// 获取状态类型
const getStatusType = (status: number) => {
  const typeMap: any = {
    0: 'danger',
    1: 'success'
  }
  return typeMap[status] || 'info'
}

// 查看详情
const handleView = (row: any) => {
  currentHouse.value = row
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
</style>
