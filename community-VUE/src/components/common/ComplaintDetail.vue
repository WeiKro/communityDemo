<template>
  <el-dialog 
    v-model="visible" 
    title="投诉详情" 
    width="700px"
    @close="handleClose"
  >
    <el-descriptions :column="2" border v-if="complaint">
      <el-descriptions-item label="投诉ID">{{ complaint.id }}</el-descriptions-item>
      <el-descriptions-item label="投诉类型">{{ complaint.type }}</el-descriptions-item>
      <el-descriptions-item label="投诉标题" :span="2">{{ complaint.title }}</el-descriptions-item>
      <el-descriptions-item label="投诉人">{{ complaint.ownerName }}</el-descriptions-item>
      <el-descriptions-item label="联系电话">{{ complaint.ownerPhone }}</el-descriptions-item>
      <el-descriptions-item label="投诉内容" :span="2">
        <div style="white-space: pre-wrap; line-height: 1.8;">{{ complaint.content }}</div>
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
        <el-tag :type="getStatusType(complaint.status)">
          {{ getStatusText(complaint.status) }}
        </el-tag>
      </el-descriptions-item>
      <el-descriptions-item label="提交时间">{{ formatDateTime(complaint.createTime) }}</el-descriptions-item>
      <el-descriptions-item label="受理意见" :span="2" v-if="complaint.handleOpinion">
        {{ complaint.handleOpinion }}
      </el-descriptions-item>
      <el-descriptions-item label="处理人" v-if="complaint.handleUserName">
        {{ complaint.handleUserName }}
      </el-descriptions-item>
      <el-descriptions-item label="处理时间" v-if="complaint.handleTime">
        {{ formatDateTime(complaint.handleTime) }}
      </el-descriptions-item>
      <el-descriptions-item label="处理结果" :span="2" v-if="complaint.handleResult">
        {{ complaint.handleResult }}
      </el-descriptions-item>
    </el-descriptions>

    <!-- 评价信息 -->
    <el-divider v-if="complaint?.status === 'completed'">业主评价</el-divider>
    <div v-if="complaint?.status === 'completed'" class="evaluation-section">
      <div v-if="evaluation" class="evaluation-display">
        <div class="evaluation-rating">
          <span style="margin-right: 10px; color: #606266; font-weight: 600;">满意度评分：</span>
          <el-rate v-model="evaluation.rating" disabled show-score text-color="#ff9900" />
        </div>
        <div class="evaluation-comment" v-if="evaluation.comment">
          <span style="color: #606266; font-weight: 600;">评价内容：</span>
          <p>{{ evaluation.comment }}</p>
        </div>
        <div class="evaluation-time">
          <span style="color: #c0c4cc; font-size: 12px;">评价时间：{{ formatDateTime(evaluation.createTime) }}</span>
        </div>
        <!-- 业主端可以修改评价 -->
        <el-button 
          v-if="showEvaluationActions" 
          type="warning" 
          size="small" 
          @click="handleEditEvaluation" 
          style="margin-top: 10px;"
        >
          修改评价
        </el-button>
      </div>
      <div v-else>
        <el-empty description="暂无评价" />
        <!-- 业主端可以添加评价 -->
        <el-button 
          v-if="showEvaluationActions" 
          type="primary" 
          @click="handleAddEvaluation" 
          style="margin-top: 10px;"
        >
          立即评价
        </el-button>
      </div>
    </div>

    <template #footer>
      <el-button @click="handleClose">关闭</el-button>
    </template>

    <!-- 评价对话框 -->
    <el-dialog 
      v-model="evaluationVisible" 
      title="评价投诉处理" 
      width="500px" 
      append-to-body
    >
      <el-form :model="evaluationForm" :rules="evaluationRules" ref="evaluationFormRef" label-width="100px">
        <el-form-item label="满意度评分" prop="rating">
          <el-rate v-model="evaluationForm.rating" show-text :texts="['非常不满意', '不满意', '一般', '满意', '非常满意']" />
        </el-form-item>
        <el-form-item label="评价内容" prop="comment">
          <el-input 
            v-model="evaluationForm.comment" 
            type="textarea" 
            :rows="5" 
            placeholder="请输入您的评价（选填）" 
            maxlength="500" 
            show-word-limit 
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="evaluationVisible = false">取消</el-button>
        <el-button type="primary" @click="submitEvaluation">提交评价</el-button>
      </template>
    </el-dialog>
  </el-dialog>
</template>

<script setup lang="ts">
import { ref, reactive, watch, nextTick, computed } from 'vue'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import { Picture } from '@element-plus/icons-vue'
import request, { type ApiResponse } from '@/api/request'
import { formatDateTime } from '@/utils/dateFormat'

// Props
interface Props {
  modelValue: boolean
  complaint?: any
  showEvaluationActions?: boolean // 是否显示评价操作按钮(业主端需要)
}

const props = withDefaults(defineProps<Props>(), {
  modelValue: false,
  complaint: null,
  showEvaluationActions: false
})

// Emits
const emit = defineEmits<{
  (e: 'update:modelValue', value: boolean): void
  (e: 'refresh'): void
}>()

// 双向绑定
const visible = ref(props.modelValue)
watch(() => props.modelValue, (val) => {
  visible.value = val
})
watch(visible, (val) => {
  emit('update:modelValue', val)
})

// 评价信息
const evaluation = ref<any>(null)

// 图片列表计算属性
const imageList = computed(() => {
  if (!props.complaint?.images || props.complaint.images.trim() === '') {
    return []
  }
  const fileNames = props.complaint.images.split(',').map((name: string) => name.trim())
  // 注意：这里的 baseURL 需要根据你的后端配置调整
  // 如果后端配置了 context-path: /api，则需要包含 /api
  return fileNames.map((name: string) => `http://localhost:8080/api/uploads/complaints/${name}`)
})

// 评价对话框
const evaluationVisible = ref(false)
const evaluationFormRef = ref<FormInstance>()
const evaluationForm = reactive({
  complaintId: null as number | null,
  rating: 5,
  comment: ''
})

// 评价验证规则
const evaluationRules: FormRules = {
  rating: [
    { required: true, message: '请选择评分', trigger: 'change' }
  ]
}

// 监听投诉数据变化，加载评价信息
watch(() => props.complaint, async (newVal) => {
  if (newVal && newVal.status === 'completed') {
    await loadEvaluation(newVal.id)
  } else {
    evaluation.value = null
  }
}, { immediate: true })

// 加载评价信息
const loadEvaluation = async (complaintId: number) => {
  try {
    const response = await request.get(`/complaintEvaluation/getByComplaintId/${complaintId}`) as ApiResponse
    if (response.code === 200) {
      evaluation.value = response.data
    } else {
      evaluation.value = null
    }
  } catch (error: any) {
    console.error('加载评价失败:', error)
    evaluation.value = null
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

// 添加评价
const handleAddEvaluation = () => {
  evaluationForm.complaintId = props.complaint.id
  evaluationForm.rating = 5
  evaluationForm.comment = ''
  evaluationVisible.value = true
  nextTick(() => {
    evaluationFormRef.value?.clearValidate()
  })
}

// 修改评价
const handleEditEvaluation = () => {
  evaluationForm.complaintId = props.complaint.id
  evaluationForm.rating = evaluation.value?.rating || 5
  evaluationForm.comment = evaluation.value?.comment || ''
  evaluationVisible.value = true
  nextTick(() => {
    evaluationFormRef.value?.clearValidate()
  })
}

// 提交评价
const submitEvaluation = async () => {
  if (!evaluationFormRef.value) return
  
  await evaluationFormRef.value.validate(async (valid) => {
    if (!valid) return
    
    try {
      const response = await request.post('/complaintEvaluation/submit', evaluationForm) as ApiResponse
      
      if (response.code === 200) {
        ElMessage.success('评价提交成功')
        evaluationVisible.value = false
        // 重新加载评价信息
        await loadEvaluation(props.complaint.id)
        // 通知父组件刷新
        emit('refresh')
      } else {
        ElMessage.error(response.msg || '评价提交失败')
      }
    } catch (error: any) {
      ElMessage.error(error.message || '评价提交失败')
    }
  })
}

// 关闭对话框
const handleClose = () => {
  visible.value = false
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

/* 评价区域样式 */
.evaluation-section {
  margin-top: 20px;
  padding: 20px;
  background: #f5f7fa;
  border-radius: 8px;
}

.evaluation-display {
  display: flex;
  flex-direction: column;
}

.evaluation-rating {
  display: flex;
  align-items: center;
  margin-bottom: 15px;
}

.evaluation-comment {
  margin-bottom: 15px;
}

.evaluation-comment p {
  margin: 8px 0 0 0;
  padding: 12px;
  background: white;
  border-radius: 4px;
  line-height: 1.8;
  color: #606266;
}

.evaluation-time {
  text-align: right;
}
</style>

