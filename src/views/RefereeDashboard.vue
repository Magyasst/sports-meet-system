<template>
  <div class="sports-container">
    <div class="page-header">
      <h2>运动项目管理</h2>
      <el-button
        v-if="userInfo.role === 'ADMIN' || userInfo.role === 'TEACHER'"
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
        <el-form-item label="最大人数" prop="maxParticipants">
          <el-input-number v-model="form.maxParticipants" :min="1" />
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="3" />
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
import { userApi } from '@/api/user' // 引入用户API
import { Plus } from '@element-plus/icons-vue'

const authStore = useAuthStore()
const userInfo = computed(() => authStore.userInfo)

const loading = ref(false)
const sportsList = ref([])
const displaySports = ref([])
const referees = ref([]) // 指派下拉使用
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
  maxParticipants: 10,
  description: '',
  status: 1
})

const rules = {
  name: [{ required: true, message: '请输入项目名称', trigger: 'blur' }],
  type: [{ required: true, message: '请选择类型', trigger: 'change' }],
  gender: [{ required: true, message: '请选择性别', trigger: 'change' }],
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
const loadSports = async () => {
  loading.value = true
  try {
    const list = await sportApi.getSports()
    sportsList.value = Array.isArray(list) ? list : []
    // 在加载完项目后，再加载报名中的裁判信息以构建显示的裁判文本
    await loadRegistrationReferees()
    handleSearch()
  } catch (error) {
    ElMessage.error('获取项目列表失败')
  } finally {
    loading.value = false
  }
}

// 获取可指派的裁判列表（管理员/老师）
const loadReferees = async () => {
  if (userInfo.value.role === 'ADMIN' || userInfo.value.role === 'TEACHER') {
    try {
      const list = await userApi.getUsersByRole('REFEREE')
      referees.value = Array.isArray(list) ? list : []
    } catch (error) {
      ElMessage.error('获取裁判列表失败')
    }
  }
}

// 来自报名详情的数据聚合：按项目聚合裁判姓名，供展示用
const refereeMap = reactive({ byId: {}, byName: {} })
// 当前裁判被指派的项目集合（由报名中的 refereeId 以及项目级 refereeId 推断）
const assignedSportIdSet = ref({})
const loadRegistrationReferees = async () => {
  try {
    const list = await registrationApi.getRegistrationDetails()
    const arr = Array.isArray(list) ? list : []
    const byId = {}
    const byName = {}
    const currentRefId = userInfo.value?.id
    const assignedSet = new Set()
    arr.forEach((it) => {
      const sid = it.sportId ?? it.sport_id
      const sname = it.sportName ?? it.sport_name
      const rname = it.refereeName ?? it.referee_name
      const rid = it.refereeId ?? it.referee_id
      if (rname) {
        if (sid) { if (!byId[sid]) byId[sid] = new Set(); byId[sid].add(rname) }
        if (sname) { if (!byName[sname]) byName[sname] = new Set(); byName[sname].add(rname) }
      }
      if (sid && rid && currentRefId && rid === currentRefId) {
        assignedSet.add(sid)
      }
    })
    // 合并项目级指派（sport.refereeId）到当前裁判集合
    if (currentRefId) {
      sportsList.value.forEach(s => { if (s.refereeId === currentRefId) assignedSet.add(s.id) })
    }
    refereeMap.byId = Object.fromEntries(Object.entries(byId).map(([k, v]) => [k, Array.from(v)]))
    refereeMap.byName = Object.fromEntries(Object.entries(byName).map(([k, v]) => [k, Array.from(v)]))
    assignedSportIdSet.value = Object.fromEntries(Array.from(assignedSet).map((id) => [id, true]))
  } catch (e) {
    refereeMap.byId = {}
    refereeMap.byName = {}
    assignedSportIdSet.value = {}
  }
}

const getRefereeText = (sport) => {
  try {
    const id = sport.id
    const name = sport.name
    // 先看报名聚合的裁判列表
    const list = (refereeMap.byId[id] || refereeMap.byName[name] || [])
    if (Array.isArray(list) && list.length > 0) {
      const top = list.slice(0, 3)
      return top.join('、') + (list.length > 3 ? ' 等' : '')
    }
    // 其次使用项目级指派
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
  // 裁判角色仅查看自己被指派的项目（报名或项目级指派）
  if (userInfo.value.role === 'REFEREE') {
    list = list.filter(i => assignedSportIdSet.value[i.id])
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
    maxParticipants: 10,
    description: '',
    status: 1
  })
  dialogVisible.value = true
}

// 编辑
const handleEdit = (row) => {
  isEdit.value = true
  Object.assign(form, { ...row })
  dialogVisible.value = true
}

// 新增：指派裁判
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
    // 刷新聚合映射，确保“待安排”正确显示
    await loadRegistrationReferees()
    applyFilters()
  } catch (error) {
    ElMessage.error('指派裁判失败')
  }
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

    // 前置校验：是否已报名
    if (isRegistered(row.id)) {
      ElMessage.warning('您已报名该项目')
      return
    }

    // 前置校验：容量是否已满（以当前报名数为准）
    try {
      const regs = await registrationApi.getRegistrationsBySportId(row.id)
      const max = Number(row.maxParticipants) || 0
      if (max > 0 && Array.isArray(regs) && regs.length >= max) {
        ElMessage.warning('该项目报名已满')
        return
      }
    } catch (_) { /* 容量查询失败不阻塞报名，交由后端严格校验 */ }

    await ElMessageBox.confirm(`确定要报名"${row.name}"吗？`, '提示', { type: 'warning' })

    const registrationData = {
      studentId: userInfo.value.id,
      sportId: row.id,
      status: 'PENDING'
    }

    const ok = await registrationApi.registerSport(registrationData)
    if (ok) {
      ElMessage.success('报名成功，等待审核')
      // 更新本地“已报名”集合，立即禁用按钮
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
      // 保持静默：拦截器已统一提示，避免重复弹窗
    }
  } catch (error) {
    // 取消不提示；其它错误已在拦截器中提示，这里避免重复
    if (error === 'cancel') return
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
  loadSports()
  loadReferees()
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
