<template>
  <div class="registrations-container">
    <div class="page-header">
      <h2>报名管理</h2>
    </div>

    <!-- 报名列表 -->
    <el-card>
      <el-table :data="registrationsList" v-loading="loading">
        <el-table-column prop="studentName" label="学生姓名" />
        <el-table-column prop="className" label="班级" />
        <el-table-column prop="sportName" label="运动项目" />
        <el-table-column label="状态">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ getRegistrationStatusName(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="result" label="比赛结果" />
        <el-table-column prop="score" label="得分" />
        <el-table-column prop="ranking" label="名次" />
        <el-table-column prop="registerTime" label="报名时间" />
        <el-table-column label="操作" width="200" v-if="userInfo.role !== 'STUDENT'">
          <template #default="{ row }">
            <el-button
              v-if="row.status === 'PENDING'"
              type="success"
              size="small"
              @click="handleApprove(row)"
            >
              通过
            </el-button>
            <el-button
              v-if="row.status === 'PENDING'"
              type="danger"
              size="small"
              @click="handleReject(row)"
            >
              拒绝
            </el-button>
            <el-button
              type="primary"
              size="small"
              @click="handleRecordResult(row)"
            >
              记录成绩
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 记录成绩对话框 -->
    <el-dialog title="记录成绩" v-model="resultDialogVisible" width="400px">
      <el-form :model="resultForm" ref="resultFormRef" label-width="80px">
        <el-form-item label="比赛结果">
          <el-input v-model="resultForm.result" />
        </el-form-item>
        <el-form-item label="得分">
          <el-input-number v-model="resultForm.score" :min="0" />
        </el-form-item>
        <el-form-item label="名次">
          <el-input-number v-model="resultForm.ranking" :min="1" />
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="resultDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmitResult">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useAuthStore } from '@/stores/auth'
import { registrationApi } from '@/api/registration'
import { getRegistrationStatusName } from '@/utils/auth'

const authStore = useAuthStore()
const userInfo = computed(() => authStore.userInfo)

const loading = ref(false)
const registrationsList = ref([])
const resultDialogVisible = ref(false)
const resultFormRef = ref()
const currentRegistration = ref(null)

const resultForm = reactive({
  result: '',
  score: 0,
  ranking: 0
})

const getStatusType = (status) => {
  const typeMap = {
    'PENDING': 'warning',
    'APPROVED': 'success',
    'REJECTED': 'danger'
  }
  return typeMap[status] || 'info'
}

// 获取报名列表
const fetchRegistrations = async () => {
  loading.value = true
  try {
    let response
    if (userInfo.value.role === 'STUDENT') {
      response = await registrationApi.getRegistrationsByStudentId(userInfo.value.id)
    } else {
      response = await registrationApi.getRegistrationDetails()
    }
    registrationsList.value = response
  } catch (error) {
    ElMessage.error('获取报名列表失败')
  } finally {
    loading.value = false
  }
}

// 审核通过
const handleApprove = async (row) => {
  try {
    await ElMessageBox.confirm('确定要通过此报名吗？', '提示', {
      type: 'warning'
    })
    
    const updateData = {
      ...row,
      status: 'APPROVED'
    }
    
    await registrationApi.updateRegistration(updateData)
    ElMessage.success('审核通过')
    fetchRegistrations()
  } catch {
    // 用户取消
  }
}

// 审核拒绝
const handleReject = async (row) => {
  try {
    await ElMessageBox.confirm('确定要拒绝此报名吗？', '提示', {
      type: 'warning'
    })
    
    const updateData = {
      ...row,
      status: 'REJECTED'
    }
    
    await registrationApi.updateRegistration(updateData)
    ElMessage.success('已拒绝')
    fetchRegistrations()
  } catch {
    // 用户取消
  }
}

// 记录成绩
const handleRecordResult = (row) => {
  currentRegistration.value = row
  Object.assign(resultForm, {
    result: row.result || '',
    score: row.score || 0,
    ranking: row.ranking || 0
  })
  resultDialogVisible.value = true
}

// 提交成绩
const handleSubmitResult = async () => {
  if (!resultFormRef.value) return
  
  await resultFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        const updateData = {
          ...currentRegistration.value,
          ...resultForm
        }
        
        await registrationApi.updateRegistration(updateData)
        ElMessage.success('成绩记录成功')
        resultDialogVisible.value = false
        fetchRegistrations()
      } catch (error) {
        ElMessage.error('成绩记录失败')
      }
    }
  })
}

onMounted(() => {
  fetchRegistrations()
})
</script>

<style scoped>
.registrations-container {
  padding: 20px;
}

.page-header {
  margin-bottom: 20px;
}
</style>