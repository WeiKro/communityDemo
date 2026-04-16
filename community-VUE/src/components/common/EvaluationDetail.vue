<template>
  <el-dialog 
    v-model="visible" 
    title="评价详情" 
    width="700px"
    @close="handleClose"
  >
    <div v-if="evaluationData">
      <!-- 评价信息 -->
      <el-divider content-position="left">
        <span style="font-weight: 600; color: #409eff;">业主评价</span>
      </el-divider>
      
      <el-descriptions :column="2" border>
        <el-descriptions-item label="评价ID">{{ evaluationData.id }}</el-descriptions-item>
        <el-descriptions-item label="评价时间">{{ formatDateTime(evaluationData.createTime) }}</el-descriptions-item>
        <el-descriptions-item label="满意度评分" :span="2">
          <el-rate v-model="evaluationData.rating" disabled show-score text-color="#ff9900" />
        </el-descriptions-item>
        <el-descriptions-item label="评价内容" :span="2" v-if="evaluationData.comment">
          <div style="white-space: pre-wrap; line-height: 1.8; padding: 12px; background: #f5f7fa; border-radius: 4px;">
            {{ evaluationData.comment }}
          </div>
        </el-descriptions-item>
        <el-descriptions-item label="评价内容" :span="2" v-else>
          <el-tag type="info" size="small">业主未填写评价内容</el-tag>
        </el-descriptions-item>
      </el-descriptions>

      <!-- 关联投诉信息 -->
      <el-divider content-position="left">
        <span style="font-weight: 600; color: #67c23a;">关联投诉信息</span>
      </el-divider>
      
      <el-descriptions :column="2" border v-if="complaintData">
        <el-descriptions-item label="投诉ID">{{ complaintData.id }}</el-descriptions-item>
        <el-descriptions-item label="投诉类型">{{ complaintData.type }}</el-descriptions-item>
        <el-descriptions-item label="投诉标题" :span="2">{{ complaintData.title }}</el-descriptions-item>
        <el-descriptions-item label="投诉人">{{ complaintData.ownerName }}</el-descriptions-item>
        <el-descriptions-item label="联系电话">{{ complaintData.ownerPhone }}</el-descriptions-item>
        <el-descriptions-item label="投诉内容" :span="2">
          <div style="white-space: pre-wrap; line-height: 1.8;">{{ complaintData.content }}</div>
        </el-descriptions-item>
        <el-descriptions-item label="投诉图片" :span="2">
          <div v-if="imageList.length > 0" class="image-gallery">
            <el-image
              v-for="(img, index) in imageList"
              :key="index"
              :src="img"
              :preview-src-list="imageList"
              :initial-index="index"
              fit="cover"
              class="complaint-image"
              lazy
            >
              <template #error>
                <div class="image-error">
                  <el-icon><Picture /></el-icon>
                  <span>加载失败</span>
                </div>
              </template>
            </el-image>
          </div>
          <el-empty v-else :image-size="80" description="暂无图片" />
        </el-descriptions-item>
        <el-descriptions-item label="处理状态">
          <el-tag :type="getStatusType(complaintData.status)">
            {{ getStatusText(complaintData.status) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="提交时间">{{ formatDateTime(complaintData.createTime) }}</el-descriptions-item>
        <el-descriptions-item label="受理意见" :span="2" v-if="complaintData.handleOpinion">
          <div style="white-space: pre-wrap; line-height: 1.8;">{{ complaintData.handleOpinion }}</div>
        </el-descriptions-item>
        <el-descriptions-item label="处理人" v-if="complaintData.handleUserName">
          {{ complaintData.handleUserName }}
        </el-descriptions-item>
        <el-descriptions-item label="处理时间" v-if="complaintData.handleTime">
          {{ formatDateTime(complaintData.handleTime) }}
        </el-descriptions-item>
        <el-descriptions-item label="处理结果" :span="2" v-if="complaintData.handleResult">
          <div style="white-space: pre-wrap; line-height: 1.8;">{{ complaintData.handleResult }}</div>
        </el-descriptions-item>
      </el-descriptions>
      
      <el-skeleton v-else :rows="5" animated />
    </div>

    <template #footer>
      <el-button @click="handleClose">关闭</el-button>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import { ref, watch, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { Picture } from '@element-plus/icons-vue'
import request, { type ApiResponse } from '@/api/request'
import { formatDateTime } from '@/utils/dateFormat'

// Props
interface Props {
  modelValue: boolean
  evaluationId?: number | null
}

const props = withDefaults(defineProps<Props>(), {
  modelValue: false,
  evaluationId: null
})

// Emits
const emit = defineEmits<{
  (e: 'update:modelValue', value: boolean): void
}>()

// 双向绑定
const visible = ref(props.modelValue)
watch(() => props.modelValue, (val) => {
  visible.value = val
  if (val && props.evaluationId) {
    loadEvaluationDetail()
  }
})
watch(visible, (val) => {
  emit('update:modelValue', val)
})

// 评价数据
const evaluationData = ref<any>(null)
// 投诉数据
const complaintData = ref<any>(null)

// 图片列表计算属性
const imageList = computed(() => {
  if (!complaintData.value?.images || complaintData.value.images.trim() === '') {
    return []
  }
  const fileNames = complaintData.value.images.split(',').map((name: string) => name.trim())
  return fileNames.map((name: string) => `http://localhost:8080/api/uploads/complaints/${name}`)
})

// 加载评价详情
const loadEvaluationDetail = async () => {
  if (!props.evaluationId) return
  
  try {
    // 1. 加载评价信息
    const evalResponse = await request.get(`/complaintEvaluation/getById/${props.evaluationId}`) as ApiResponse
    if (evalResponse.code === 200) {
      evaluationData.value = evalResponse.data
      
      // 2. 加载关联的投诉信息
      if (evaluationData.value?.complaintId) {
        const complaintResponse = await request.get(`/complaint/${evaluationData.value.complaintId}`) as ApiResponse
        if (complaintResponse.code === 200) {
          complaintData.value = complaintResponse.data
        }
      }
    } else {
      ElMessage.error(evalResponse.msg || '加载评价详情失败')
    }
  } catch (error: any) {
    console.error('加载评价详情失败:', error)
    ElMessage.error(error.message || '加载评价详情失败')
  }
}

// 获取状态文本
const getStatusText = (status: string) => {
  const statusMap: any = {
    'pending': '待处理',
    'processing': '处理中',
    'completed': '已完成'
  }
  return statusMap[status] || '未知'
}

// 获取状态类型
const getStatusType = (status: string) => {
  const typeMap: any = {
    'pending': 'danger',
    'processing': 'warning',
    'completed': 'success'
  }
  return typeMap[status] || 'info'
}

// 关闭对话框
const handleClose = () => {
  visible.value = false
  evaluationData.value = null
  complaintData.value = null
}
</script>

<style scoped>
/* 图片展示区域 */
.image-gallery {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  margin-top: 8px;
}

.complaint-image {
  width: 120px;
  height: 120px;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s;
  border: 1px solid #dcdfe6;
}

.complaint-image:hover {
  transform: scale(1.05);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.image-error {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  width: 100%;
  height: 100%;
  background: #f5f7fa;
  color: #909399;
  font-size: 12px;
}

.image-error .el-icon {
  font-size: 24px;
  margin-bottom: 4px;
}

/* 分隔线样式优化 */
:deep(.el-divider__text) {
  font-size: 14px;
}
</style>

