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
        <el-form-item label="大学班级" v-if="userInfo.role !== 'STUDENT'">
          <el-input v-model="searchForm.className" placeholder="按大学班级模糊搜索" style="min-width: 200px" />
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
        <el-table-column prop="className" label="大学班级" />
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
        <el-table-column label="裁判">
          <template #default="{ row }">{{ row.refereeName ?? '—' }}</template>
        </el-table-column>
        <el-table-column label="名次" width="100">
          <template #default="{ row }">{{ row.ranking ?? '—' }}</template>
        </el-table-column>
        <el-table-column label="报名时间">
          <template #default="{ row }">{{ formatDate(row.registerTime) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="180" v-if="userInfo.role !== 'STUDENT'">
          <template #default="{ row }">
            <el-space :size="8">
              <el-tooltip content="通过" placement="top" v-if="row.status === 'PENDING' && userInfo.role !== 'REFEREE'">
                <el-button type="success" text circle @click="handleApprove(row)">
                  <el-icon><CircleCheck /></el-icon>
                </el-button>
              </el-tooltip>
              <el-tooltip content="拒绝" placement="top" v-if="row.status === 'PENDING' && userInfo.role !== 'REFEREE'">
                <el-button type="danger" text circle @click="handleReject(row)">
                  <el-icon><CircleClose /></el-icon>
                </el-button>
              </el-tooltip>
              <el-tooltip content="记录成绩" placement="top">
                <el-button type="primary" text circle @click="handleRecordResult(row)">
                  <el-icon><EditPen /></el-icon>
                </el-button>
              </el-tooltip>
            </el-space>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 记录成绩对话框（依据项目类型限制输入） -->
    <el-dialog title="记录成绩" v-model="resultDialogVisible" width="520px">
      <div class="result-helper" v-if="measureType === 'distance'">
        <el-form label-width="100px">
          <el-form-item label="距离 (米)">
            <el-input-number v-model="distanceMeters" :min="0" :step="0.01" :precision="2" />
            <span class="unit">米</span>
          </el-form-item>
          <div class="hint">示例：2.40米</div>
        </el-form>
      </div>
      <div style="margin-top: 8px;">
        <el-alert type="info" show-icon :closable="false" style="margin-bottom: 8px;">
          <template #title>
            录入裁判：{{ refereeDisplayName }}
          </template>
        </el-alert>
      </div>
      <div class="result-helper" v-if="measureType !== 'distance'">
        <el-form label-width="120px">
          <el-form-item label="记录单位">
            <el-tag type="info">{{ timeMode === 'sec' ? '秒' : '分′秒′百分秒' }}</el-tag>
          </el-form-item>
          <template v-if="timeMode === 'sec'">
            <el-form-item label="秒">
              <el-input-number v-model="secValue" :min="0" :step="0.01" :precision="2" />
              <span class="unit">秒</span>
            </el-form-item>
            <div class="hint">示例：8.73秒</div>
          </template>
          <template v-else>
            <el-form-item label="分钟">
              <el-input-number v-model="minutes" :min="0" :max="59" />
            </el-form-item>
            <el-form-item label="秒">
              <el-input-number v-model="seconds" :min="0" :max="59" />
            </el-form-item>
            <el-form-item label="百分秒">
              <el-input-number v-model="centis" :min="0" :max="99" />
            </el-form-item>
            <div class="hint">示例：5’28’22</div>
          </template>
        </el-form>
      </div>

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
import { sportApi } from '@/api/sport'
import { getRegistrationStatusName } from '@/utils/auth'
import { CircleCheck, CircleClose, EditPen } from '@element-plus/icons-vue'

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
const currentRegistration = ref(null)
// 成绩录入约束相关状态
const measureType = ref('time') // 'time' | 'distance'
const timeMode = ref('sec') // 'sec' | 'ms'
const distanceMeters = ref(null)
const secValue = ref(null)
const minutes = ref(0)
const seconds = ref(0)
const centis = ref(0)
// 裁判展示姓名（来自当前登录用户）
const refereeDisplayName = computed(() => {
  const u = userInfo.value || {}
  return (u.realName || u.username || '').trim()
})

// 摘要统计
const metrics = computed(() => {
  const list = Array.isArray(registrationsList.value) ? registrationsList.value : []
  const total = list.length
  const pending = list.filter(r => r.status === 'PENDING').length
  const approved = list.filter(r => r.status === 'APPROVED').length
  const rejected = list.filter(r => r.status === 'REJECTED').length
  return { total, pending, approved, rejected }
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

// 应用筛选（并将未审核置顶显示）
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
  const sortPriority = { PENDING: 0, APPROVED: 1, REJECTED: 2 }
  filtered.sort((a, b) => {
    const pa = sortPriority[a.status] ?? 99
    const pb = sortPriority[b.status] ?? 99
    if (pa !== pb) return pa - pb
    const ta = a.registerTime ? new Date(a.registerTime).getTime() : 0
    const tb = b.registerTime ? new Date(b.registerTime).getTime() : 0
    return tb - ta // 同优先级下按报名时间倒序
  })
  displayList.value = filtered
}

// 获取报名列表
const fetchRegistrations = async () => {
  loading.value = true
  try {
    // 优先使用详情接口，若失败则回退到基础列表
    let rawList = []
    try {
      const response = await registrationApi.getRegistrationDetails()
      rawList = Array.isArray(response) ? response : []
    } catch (e) {
      try {
        const response2 = await registrationApi.getRegistrations()
        rawList = Array.isArray(response2) ? response2 : []
      } catch (e2) {
        rawList = []
      }
    }
    const role = userInfo.value?.role
    const uid = userInfo.value?.id
    if (role === 'STUDENT') {
      registrationsList.value = rawList.filter(i => (i.studentId ?? i.student_id) === uid)
    } else if (role === 'REFEREE') {
      // 裁判仅能查看与其指派相关的报名（refereeId 匹配）
      registrationsList.value = rawList.filter(i => (i.refereeId ?? i.referee_id) === uid)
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
const handleRecordResult = async (row) => {
  // 额外的权限保障：裁判仅能录入自己负责的报名
  const uid = userInfo.value?.id
  const role = userInfo.value?.role
  const rid = row.refereeId ?? row.referee_id
  if (role === 'REFEREE') {
    if (!rid || rid !== uid) {
      ElMessage.error('该报名非您负责，无法录入成绩')
      return
    }
  }
  currentRegistration.value = row
  // 重置输入
  distanceMeters.value = null
  secValue.value = null
  minutes.value = 0
  seconds.value = 0
  centis.value = 0
  timeMode.value = 'sec'
  // 不再手动输入裁判姓名，直接显示当前登录用户
  // 根据项目类型限制输入
  try {
    const sid = row.sportId ?? row.sport_id
    if (sid) {
      const sport = await sportApi.getSportById(sid)
      const t = sport?.type
      const u = (sport?.unit || '').trim()
      // 优先根据单位确定录入模式
      if (u === '米') {
        measureType.value = 'distance'
      } else if (u === '秒') {
        measureType.value = 'time'
        timeMode.value = 'sec'
      } else if (u === '分秒百分秒' || u === '分′秒′百分秒') {
        measureType.value = 'time'
        timeMode.value = 'ms'
      } else {
        // 回退：根据类型猜测
        measureType.value = (t === '田赛') ? 'distance' : 'time'
      }
    } else {
      // 无法获取则按名称简单推断
      measureType.value = /跳|投|掷|铅球|标枪|铁饼/.test(row.sportName) ? 'distance' : 'time'
    }
  } catch {
    measureType.value = 'time'
  }
  // 尝试解析已存在结果以便编辑
  const r = (row.result || '').trim()
  if (r.endsWith('米')) {
    measureType.value = 'distance'
    const num = parseFloat(r.replace('米',''))
    if (!isNaN(num)) distanceMeters.value = Number(num.toFixed(2))
  } else if (r.endsWith('秒')) {
    measureType.value = 'time'
    timeMode.value = 'sec'
    const num = parseFloat(r.replace('秒','').replace('’','.' ))
    if (!isNaN(num)) secValue.value = Number(num.toFixed(2))
  } else if (/[’:'/]/.test(r)) {
    measureType.value = 'time'
    timeMode.value = 'ms'
    const parts = r.replace(/[’:]/g, ':').split(':').map(s => s.trim())
    minutes.value = Number(parts[0] || 0)
    seconds.value = Number(parts[1] || 0)
    centis.value = Number(parts[2] || 0)
  }
  resultDialogVisible.value = true
}

// 提交成绩
const handleSubmitResult = async () => {
  try {
    let resultStr = ''
    if (measureType.value === 'distance') {
      if (distanceMeters.value === null || Number(distanceMeters.value) <= 0) {
        ElMessage.warning('请填写有效的距离（米）')
        return
      }
      resultStr = `${Number(distanceMeters.value).toFixed(2)}米`
    } else {
      if (timeMode.value === 'sec') {
        if (secValue.value === null || Number(secValue.value) <= 0) {
          ElMessage.warning('请填写有效的秒数')
          return
        }
        resultStr = `${Number(secValue.value).toFixed(2)}秒`
      } else {
        const m = Number(minutes.value) || 0
        const s = Number(seconds.value) || 0
        const c = Number(centis.value) || 0
        if (m === 0 && s === 0 && c === 0) {
          ElMessage.warning('请填写有效的时间')
          return
        }
        const mm = String(m)
        const ss = s < 10 ? `0${s}` : String(s)
        const cc = c < 10 ? `0${c}` : String(c)
        // 使用中文引号表示分隔：5’28’22
        resultStr = `${mm}’${ss}’${cc}`
      }
    }

    const updateData = {
      id: currentRegistration.value.id ?? currentRegistration.value.registrationId,
      result: resultStr,
      status: 'APPROVED',
      refereeId: userInfo.value?.id,
      refereeName: refereeDisplayName.value
    }
    await registrationApi.updateRegistration(updateData)
    ElMessage.success('成绩记录成功')
    resultDialogVisible.value = false
    fetchRegistrations()
  } catch (error) {
    ElMessage.error('成绩记录失败')
  }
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
.result-helper { padding: 4px 8px; }
.result-helper .unit { margin-left: 8px; color: #606266; }
.result-helper .hint { margin-left: 8px; color: #909399; font-size: 12px; }
</style>
