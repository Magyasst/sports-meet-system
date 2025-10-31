<template>
  <div class="registrations-container">
    <div class="page-header">
      <h2>报名管理</h2>
    </div>

    <!-- 摘要指标 -->
    <el-row :gutter="16" class="metrics-row">
      <el-col :span="6">
        <el-card class="metric-card">
          <div class="card-title">总报名数</div>
          <div class="stat-number">{{ metrics.total }}</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="metric-card">
          <div class="card-title">待审核</div>
          <div class="stat-number">{{ metrics.pending }}</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="metric-card">
          <div class="card-title">已通过</div>
          <div class="stat-number">{{ metrics.approved }}</div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="metric-card">
          <div class="card-title">平均得分</div>
          <div class="stat-number">{{ metrics.averageScore }}</div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 搜索筛选 -->
<el-card class="search-card">
  <el-form :model="searchForm" inline>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="全部" clearable style="min-width: 160px">
            <el-option label="待审核" value="PENDING" />
            <el-option label="已通过" value="APPROVED" />
            <el-option label="已拒绝" value="REJECTED" />
          </el-select>
        </el-form-item>
        <el-form-item label="项目">
          <el-select v-model="searchForm.sportName" placeholder="全部" clearable filterable style="min-width: 200px">
            <el-option v-for="name in sportNameOptions" :key="name" :label="name" :value="name" />
          </el-select>
        </el-form-item>
        <el-form-item label="班级" v-if="userInfo.role !== 'STUDENT'">
          <el-input v-model="searchForm.className" placeholder="按班级模糊搜索" style="min-width: 200px" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
      </el-form-item>
    </el-form>
  </el-card>

    <!-- 报名列表 -->
    <el-card>
      <template v-if="!loading && displayList.length === 0">
        <el-empty description="暂无报名" />
      </template>
      <el-table :data="displayList" v-loading="loading">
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
        <el-table-column label="比赛结果">
          <template #default="{ row }">{{ row.result ?? '—' }}</template>
        </el-table-column>
        <el-table-column label="得分" width="100">
          <template #default="{ row }">{{ row.score ?? '—' }}</template>
        </el-table-column>
        <el-table-column label="名次" width="100">
          <template #default="{ row }">{{ row.ranking ?? '—' }}</template>
        </el-table-column>
        <el-table-column label="报名时间">
          <template #default="{ row }">{{ formatDate(row.registerTime) }}</template>
        </el-table-column>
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
const displayList = ref([])
const sportNameOptions = ref([])
const searchForm = reactive({
  status: '',
  sportName: '',
  className: ''
})
const resultDialogVisible = ref(false)
const resultFormRef = ref()
const currentRegistration = ref(null)

const resultForm = reactive({
  result: '',
  score: 0,
  ranking: 0
})

// 摘要统计
const metrics = computed(() => {
  const list = Array.isArray(registrationsList.value) ? registrationsList.value : []
  const total = list.length
  const pending = list.filter(r => r.status === 'PENDING').length
  const approved = list.filter(r => r.status === 'APPROVED').length
  const rejected = list.filter(r => r.status === 'REJECTED').length
  const scores = list.map(r => Number(r.score)).filter(n => !isNaN(n))
  const averageScore = scores.length ? (scores.reduce((a,b)=>a+b,0)/scores.length).toFixed(1) : '—'
  return { total, pending, approved, rejected, averageScore }
})

const formatDate = (ts) => {
  if (!ts) return '—'
  try {
    return new Date(ts).toLocaleString()
  } catch { return '—' }
}

const getStatusType = (status) => {
  const typeMap = {
    'PENDING': 'warning',
    'APPROVED': 'success',
    'REJECTED': 'danger'
  }
  return typeMap[status] || 'info'
}

// 应用筛选
const applyFilters = () => {
  const list = Array.isArray(registrationsList.value) ? registrationsList.value : []
  const { status, sportName, className } = searchForm
  let filtered = list
  if (status) filtered = filtered.filter(item => item.status === status)
  if (sportName) filtered = filtered.filter(item => item.sportName === sportName)
  if (className && className.trim()) {
    const q = className.trim().toLowerCase()
    filtered = filtered.filter(item => (item.className || '').toLowerCase().includes(q))
  }
  displayList.value = filtered
}

// 获取报名列表
const fetchRegistrations = async () => {
  loading.value = true
  try {
    // 统一使用详情接口，学生角色在前端过滤自己的报名
    const response = await registrationApi.getRegistrationDetails()
    const rawList = Array.isArray(response) ? response : []
    if (userInfo.value.role === 'STUDENT') {
      const sid = userInfo.value?.id
      registrationsList.value = rawList.filter(i => (i.studentId ?? i.student_id) === sid)
    } else {
      registrationsList.value = rawList
    }
    sportNameOptions.value = Array.from(new Set((registrationsList.value || []).map(i => i.sportName).filter(Boolean)))
    applyFilters()
  } catch (error) {
    ElMessage.error('获取报名列表失败')
  } finally {
    loading.value = false
  }
}

// 搜索与重置
const handleSearch = () => {
  applyFilters()
}

const handleReset = () => {
  searchForm.status = ''
  searchForm.sportName = ''
  searchForm.className = ''
  applyFilters()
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
  resultFormRef.value.validate(async (valid) => {
    if (!valid) return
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
  })
}

onMounted(() => {
  fetchRegistrations()
})
</script>

<style scoped>
.registrations-container { padding: 20px; }
.page-header { margin-bottom: 16px; }
.metrics-row { margin-bottom: 16px; }
.metric-card { box-shadow: var(--card-shadow); border-radius: var(--card-radius); }
.stat-number { font-size: 22px; font-weight: 700; color: #303133; }
.search-card { margin-bottom: 16px; }
</style>
