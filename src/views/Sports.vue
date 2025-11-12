<template>
  <div class="sports-container">
    <div class="page-header">
      <h2>运动项目管理</h2>
      <el-button
        v-if="userInfo.role === 'ADMIN' || userInfo.role === 'TEACHER' || userInfo.role === 'REFEREE'"
        type="primary"
        @click="handleAdd"
      >
        <el-icon><Plus /></el-icon>
        新增项目
      </el-button>
    </div>

    <!-- 摘要指标（当前列表） -->
    <el-row :gutter="16" class="metrics-row">
      <el-col :span="6"><el-card class="metric-card"><div class="card-title">项目总数</div><div class="stat-number">{{ metrics.total }}</div></el-card></el-col>
      <el-col :span="6"><el-card class="metric-card"><div class="card-title">启用项目</div><div class="stat-number">{{ metrics.enabled }}</div></el-card></el-col>
      <el-col :span="6"><el-card class="metric-card"><div class="card-title">男子项目</div><div class="stat-number">{{ metrics.mens }}</div></el-card></el-col>
      <el-col :span="6"><el-card class="metric-card"><div class="card-title">女子项目</div><div class="stat-number">{{ metrics.womens }}</div></el-card></el-col>
    </el-row>

    <!-- 搜索条件 -->
    <el-card class="search-card">
      <el-form :model="searchForm" inline>
        <el-form-item label="项目类型">
          <el-select v-model="searchForm.type" placeholder="请选择类型" clearable filterable style="min-width: 160px">
            <el-option label="田赛" value="田赛" />
            <el-option label="径赛" value="径赛" />
          </el-select>
        </el-form-item>
        <el-form-item label="性别">
          <el-select v-model="searchForm.gender" placeholder="请选择性别" clearable filterable style="min-width: 160px">
            <el-option label="男子" value="男子" />
            <el-option label="女子" value="女子" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 项目列表 -->
    <el-card>
      <el-table :data="displaySports" v-loading="loading">
        <el-table-column prop="name" label="项目名称" />
        <el-table-column label="类型">
          <template #default="{ row }">
            <el-tag :type="row.type === '田赛' ? 'warning' : 'success'">{{ row.type }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="性别">
          <template #default="{ row }">
            <el-tag type="primary">{{ row.gender }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="maxParticipants" label="最大报名人数" />
        <el-table-column prop="description" label="描述" />
        <el-table-column label="裁判员" width="260">
          <template #default="{ row }">
            <el-select
              v-if="userInfo.role === 'ADMIN' || userInfo.role === 'TEACHER'"
              :model-value="row.refereeId"
              placeholder="指派裁判"
              clearable
              filterable
              @change="(refereeId) => handleAssignReferee(row, refereeId)"
            >
              <el-option
                v-for="referee in referees"
                :key="referee.id"
                :label="referee.realName"
                :value="referee.id"
              />
            </el-select>
            <span v-else>{{ row.refereeText }}</span>
          </template>
        </el-table-column>
        <el-table-column label="状态">
          <template #default="{ row }">
            <template v-if="userInfo.role === 'ADMIN' || userInfo.role === 'TEACHER'">
              <el-switch
                :model-value="row.status"
                :active-value="1"
                :inactive-value="0"
                @change="(val) => setSportStatus(row, val)"
              />
            </template>
            <template v-else>
              <el-tag :type="row.status === 1 ? 'success' : 'danger'">{{ getStatusName(row.status) }}</el-tag>
            </template>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200">
          <template #default="{ row }">
            <el-button
              v-if="userInfo.role === 'STUDENT'"
              type="primary"
              size="small"
              :disabled="isRegistered(row.id)"
              @click="handleRegister(row)"
            >
              {{ isRegistered(row.id) ? '已报名' : '报名' }}
            </el-button>
            <el-button
              v-if="userInfo.role === 'ADMIN' || userInfo.role === 'TEACHER'"
              type="primary"
              size="small"
              @click="handleEdit(row)"
            >
              编辑
            </el-button>
            <el-button
              v-if="userInfo.role === 'ADMIN'"
              type="danger"
              size="small"
              @click="handleDelete(row)"
            >
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
  </el-card>

    <!-- 新增/编辑对话框 -->
    <el-dialog
      :title="dialogTitle"
      v-model="dialogVisible"
      width="500px"
    >
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="项目名称" prop="name">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="类型" prop="type">
          <el-select v-model="form.type" style="min-width: 180px">
            <el-option label="田赛" value="田赛" />
            <el-option label="径赛" value="径赛" />
          </el-select>
        </el-form-item>
        <el-form-item label="性别" prop="gender">
          <el-select v-model="form.gender" style="min-width: 180px">
            <el-option label="男子" value="男子" />
            <el-option label="女子" value="女子" />
          </el-select>
        </el-form-item>
        <el-form-item label="计量单位" prop="unit">
          <el-select v-model="form.unit" style="min-width: 180px" placeholder="请选择单位">
            <el-option label="米" value="米" />
            <el-option label="秒" value="秒" />
            <el-option label="分′秒′百分秒" value="分秒百分秒" />
          </el-select>
        </el-form-item>
        <el-form-item label="最大人数" prop="maxParticipants">
          <el-input-number v-model="form.maxParticipants" :min="1" />
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="3" />
        </el-form-item>
        <el-form-item label="裁判员">
          <el-select v-model="form.refereeId" style="min-width: 180px" placeholder="指派裁判" clearable filterable @change="onFormRefereeChange">
            <el-option
              v-for="referee in referees"
              :key="referee.id"
              :label="referee.realName"
              :value="referee.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-switch v-model="form.status" :active-value="1" :inactive-value="0" />
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useAuthStore } from '@/stores/auth'
import { getStatusName } from '@/utils/auth'
import { sportApi } from '@/api/sport'
import { registrationApi } from '@/api/registration'
import { notificationApi } from '@/api/notification'
import { userApi } from '@/api/user'
import { Plus } from '@element-plus/icons-vue'

const authStore = useAuthStore()
const userInfo = computed(() => authStore.userInfo)

const loading = ref(false)
const sportsList = ref([])
const displaySports = ref([])
const referees = ref([])
const mySportIdSet = ref({})
const dialogVisible = ref(false)
const formRef = ref()
const isEdit = ref(false)


const searchForm = reactive({
  type: '',
  gender: ''
})

const form = reactive({
  name: '',
  type: '',
  gender: '',
  unit: '',
  maxParticipants: 10,
  description: '',
  refereeId: null,
  refereeName: '',
  status: 1
})

const rules = {
  name: [{ required: true, message: '请输入项目名称', trigger: 'blur' }],
  type: [{ required: true, message: '请选择类型', trigger: 'change' }],
  gender: [{ required: true, message: '请选择性别', trigger: 'change' }],
  unit: [{ required: true, message: '请选择计量单位', trigger: 'change' }],
  maxParticipants: [{ required: true, message: '请输入最大人数', trigger: 'blur' }],
  status: [{ required: true, message: '请选择状态', trigger: 'change' }]
}

const dialogTitle = computed(() => isEdit.value ? '编辑项目' : '新增项目')

// 摘要指标（基于当前过滤结果）
const metrics = computed(() => {
  const list = Array.isArray(displaySports.value) ? displaySports.value : []
  return {
    total: list.length,
    enabled: list.filter(s => s.status === 1).length,
    mens: list.filter(s => s.gender === '男子').length,
    womens: list.filter(s => s.gender === '女子').length,
  }
})

// 获取项目列表
const fetchSports = async () => {
  loading.value = true
  try {
    const response = await sportApi.getSports()
    sportsList.value = Array.isArray(response) ? response : []
    applyFilters()
  } catch (error) {
    ElMessage.error('获取项目列表失败')
  } finally {
    loading.value = false
  }
}

// 裁判映射（基于报名详情中的历史录入信息）
const refereeMap = reactive({ byId: {}, byName: {} })
// 当前裁判被指派的项目集合（由报名的 refereeId 推断）
const assignedSportIdSet = ref({})
const loadRegistrationReferees = async () => {
  // 不再从报名详情聚合裁判姓名，仅用于兼容旧数据时刷新显示
  try {
    applyFilters()
  } catch (e) {
    applyFilters()
  }
}

// 管理员/老师：加载可指派的裁判列表
const loadRefereeUsers = async () => {
  if (['ADMIN','TEACHER','REFEREE'].includes(userInfo.value.role)) {
    try {
      const list = await userApi.getUsersByRole('REFEREE')
      referees.value = Array.isArray(list) ? list : []
    } catch (e) {
      referees.value = []
    }
  }
}

const getRefereeText = (sport) => {
  try {
    const rid = sport.refereeId
    if (rid) {
      const r = referees.value.find(r => r.id === rid)
      if (r) return r.realName || ''
    }
    return sport.refereeName || ''
  } catch { return '' }
}

// 搜索
const handleSearch = () => {
  applyFilters()
}

// 重置
const handleReset = () => {
  Object.assign(searchForm, {
    type: '',
    gender: ''
  })
  applyFilters()
}

// 本地过滤
const applyFilters = () => {
  let list = sportsList.value.slice()
  if (searchForm.type) list = list.filter(i => i.type === searchForm.type)
  if (searchForm.gender) list = list.filter(i => i.gender === searchForm.gender)
  // 裁判仅查看自己被指派的项目
  if (userInfo.value.role === 'REFEREE') {
    const uid = userInfo.value?.id
    list = list.filter(i => i.refereeId === uid)
  }
  displaySports.value = list.map(s => ({ ...s, refereeText: getRefereeText(s) }))
}

// 新增
const handleAdd = () => {
  isEdit.value = false
  Object.assign(form, {
    name: '',
    type: '',
    gender: '',
    unit: '',
    maxParticipants: 10,
    description: '',
    refereeId: null,
    refereeName: '',
    status: 1
  })
  // 如果是裁判创建项目，默认将自己设为裁判
  if (userInfo.value.role === 'REFEREE') {
    form.refereeId = userInfo.value.id
    form.refereeName = (userInfo.value.realName || userInfo.value.username || '').trim()
  }
  dialogVisible.value = true
}

// 编辑
const handleEdit = (row) => {
  isEdit.value = true
  Object.assign(form, { ...row })
  // 兼容旧数据：若无 unit，根据类型预设
  if (!form.unit) {
    form.unit = row.type === '田赛' ? '米' : '秒'
  }
  dialogVisible.value = true
}

// 删除
const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要删除项目"${row.name}"吗？`, '提示', {
      type: 'warning'
    })
    await sportApi.deleteSport(row.id)
    ElMessage.success('删除成功')
    fetchSports()
  } catch {
    // 用户取消删除
  }
}

// 报名
const handleRegister = async (row) => {
  try {
    // 前置校验：项目启用与性别匹配
    if (row.status !== 1) {
      ElMessage.warning('该项目未启用，暂不可报名')
      return
    }
    const ug = (userInfo.value?.gender || '').trim()
    const sg = (row.gender || '').trim()
    if (ug && sg && ug !== sg) {
      ElMessage.error(`该项目仅限${sg}报名`)
      return
    }

    // 重复报名校验（前端）
    if (isRegistered(row.id)) {
      ElMessage.warning('您已报过该项目，不能重复报名')
      return
    }

    // 容量校验（前端）：当前报名人数是否已满
    try {
      const regs = await registrationApi.getRegistrationsBySportId(row.id)
      const current = Array.isArray(regs) ? regs.length : 0
      const max = Number(row.maxParticipants || 0)
      if (max > 0 && current >= max) {
        ElMessage.warning('报名已满，无法继续报名')
        return
      }
    } catch {/* 静默失败，后端仍有校验 */}

    await ElMessageBox.confirm(`确定要报名"${row.name}"吗？`, '提示', { type: 'warning' })

    const registrationData = {
      studentId: userInfo.value.id,
      sportId: row.id,
      status: 'PENDING'
    }

    const ok = await registrationApi.registerSport(registrationData)
    if (ok) {
      ElMessage.success('报名成功，等待审核')
      mySportIdSet.value[row.id] = true
      // 发送报名成功通知（个性化）
      try {
        await notificationApi.createNotification({
          title: '报名成功',
          type: '报名',
          content: `您已报名 ${row.name}，当前状态：待审核`,
          isRead: 0,
          userId: userInfo.value.id
        })
      } catch {/* 静默失败 */}
    } else {
      ElMessage.error('报名失败：后端未通过校验')
    }
  } catch (error) {
    if (error !== 'cancel') {
      // 统一错误由拦截器提示，这里不重复弹窗
    }
  }
}

// 提交表单
const handleSubmit = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (valid) {
      try {
        if (isEdit.value) {
          await sportApi.updateSport(form)
          ElMessage.success('更新成功')
        } else {
          await sportApi.addSport(form)
          ElMessage.success('新增成功')
        }
        dialogVisible.value = false
        fetchSports()
      } catch (error) {
        ElMessage.error(isEdit.value ? '更新失败' : '新增失败')
      }
    }
  })
}

onMounted(() => {
  fetchSports()
  loadRegistrationReferees()
  loadRefereeUsers()
  loadMyRegistrations()
})

// 通过开关直接设置状态
const setSportStatus = async (row, val) => {
  try {
    await sportApi.updateSport({ id: row.id, status: val })
    ElMessage.success(val === 1 ? '已启用' : '已禁用')
    fetchSports()
  } catch (e) {
    ElMessage.error('状态更新失败')
  }
}

// 选择裁判后，同步表单中的裁判姓名
const onFormRefereeChange = (rid) => {
  const r = referees.value.find(x => x.id === rid)
  form.refereeName = r ? (r.realName || '') : ''
}

// 根据类型联动默认单位
import { watch } from 'vue'
watch(() => form.type, (t) => {
  if (!t) return
  // 若未手动选择单位，则按类型预设
  if (!form.unit) {
    form.unit = t === '田赛' ? '米' : '秒'
  }
})

// 学生：加载我的报名，避免重复报名
const loadMyRegistrations = async () => {
  if (userInfo.value?.role !== 'STUDENT') return
  try {
    const list = await registrationApi.getRegistrationsByStudentId(userInfo.value.id)
    const set = {}
    ;(Array.isArray(list) ? list : []).forEach((it) => {
      const sid = it.sportId ?? it.sport_id
      if (sid) set[sid] = true
    })
    mySportIdSet.value = set
  } catch (e) {
    mySportIdSet.value = {}
  }
}

const isRegistered = (sportId) => !!mySportIdSet.value[sportId]

// 指派裁判（管理员/老师）
const handleAssignReferee = async (row, refereeId) => {
  try {
    const referee = referees.value.find(r => r.id === refereeId)
    const refereeName = referee ? referee.realName : null
    await sportApi.updateSport({ id: row.id, refereeId, refereeName })
    ElMessage.success('指派裁判成功')
    // 更新UI
    const sport = displaySports.value.find(s => s.id === row.id)
    if (sport) {
      sport.refereeId = refereeId
      sport.refereeText = refereeName || ''
    }
    // 刷新映射，确保显示一致
    await loadRegistrationReferees()
    applyFilters()
  } catch (error) {
    ElMessage.error('指派裁判失败')
  }
}
</script>

<style scoped>
.sports-container {
  padding: 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.search-card {
  margin-bottom: 20px;
}
.metrics-row { margin-bottom: 16px; }
.metric-card { box-shadow: var(--card-shadow); border-radius: var(--card-radius); }
.stat-number { font-size: 22px; font-weight: 700; color: #303133; }
</style>
