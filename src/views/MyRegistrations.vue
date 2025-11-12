<template>
  <div class="my-registrations-container">
    <div class="page-header">
      <h2>我的报名</h2>
      <div class="actions">
        <el-button link @click="handleRefresh">
          <el-icon><Refresh /></el-icon>
          刷新数据
        </el-button>
      </div>
    </div>

    <el-card class="search-card">
      <el-form :model="searchForm" inline>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="全部" clearable style="min-width: 160px">
            <el-option label="待审核" value="PENDING" />
            <el-option label="已通过" value="APPROVED" />
            <el-option label="已拒绝" value="REJECTED" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="applyFilters">搜索</el-button>
          <el-button @click="resetFilters">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card>
      <template v-if="!loading && displayList.length === 0">
        <el-empty description="暂无报名记录" />
      </template>
      <el-table :data="displayList" v-loading="loading">
        <el-table-column prop="sportName" label="运动项目" />
        <el-table-column label="状态" width="140">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ getRegistrationStatusName(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="报名时间" width="200">
          <template #default="{ row }">{{ formatDate(row.registerTime) }}</template>
        </el-table-column>
        <el-table-column label="审核时间" width="200">
          <template #default="{ row }">{{ formatDate(row.updateTime) }}</template>
        </el-table-column>
        <el-table-column label="比赛结果">
          <template #default="{ row }">{{ row.result ?? '—' }}</template>
        </el-table-column>
        <el-table-column label="名次" width="100">
          <template #default="{ row }">{{ row.ranking ?? '—' }}</template>
        </el-table-column>
        <el-table-column label="操作" width="140">
          <template #default="{ row }">
            <el-button
              v-if="row.status === 'PENDING'"
              type="danger"
              size="small"
              @click="handleCancel(row)"
            >取消报名</el-button>
            <span v-else style="color:#909399;">—</span>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
  
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useAuthStore } from '@/stores/auth'
import { registrationApi } from '@/api/registration'
import { sportApi } from '@/api/sport'
import { getRegistrationStatusName } from '@/utils/auth'
import { Refresh } from '@element-plus/icons-vue'

const authStore = useAuthStore()
const userInfo = computed(() => authStore.userInfo)

const loading = ref(false)
const rows = ref([])
const displayList = ref([])
const searchForm = reactive({ status: '' })

const formatDate = (ts) => {
  if (!ts) return '—'
  try { return new Date(ts).toLocaleString() } catch { return '—' }
}

const getStatusType = (status) => {
  const map = { PENDING: 'warning', APPROVED: 'success', REJECTED: 'danger' }
  return map[status] || 'info'
}

const applyFilters = () => {
  const list = Array.isArray(rows.value) ? rows.value : []
  const { status } = searchForm
  displayList.value = status ? list.filter(i => i.status === status) : list
}

const resetFilters = () => { searchForm.status = ''; applyFilters() }

const loadData = async () => {
  loading.value = true
  try {
    const sid = userInfo.value?.id
    if (!sid) { rows.value = []; applyFilters(); return }
    const registrations = await registrationApi.getRegistrationsByStudentId(sid)
    const list = Array.isArray(registrations) ? registrations : []
    // 补充 sportName（后端 student 查询不含详情时）
    let sports = []
    try { sports = await sportApi.getSports() } catch {}
    const sportMap = Object.fromEntries((Array.isArray(sports) ? sports : []).map(s => [s.id, s.name]))
    rows.value = list.map(r => ({ ...r, sportName: r.sportName || sportMap[r.sportId] || `项目#${r.sportId}` }))
    applyFilters()
  } catch (e) {
    ElMessage.error('加载报名记录失败')
  } finally {
    loading.value = false
  }
}

const handleRefresh = async () => { await loadData() }

// 取消报名：学生可取消“待审核”的报名
const handleCancel = async (row) => {
  try {
    await ElMessageBox.confirm(`确定取消报名“${row.sportName}”吗？`, '提示', { type: 'warning' })
    const id = row.id ?? row.registrationId
    await registrationApi.deleteRegistration(id)
    ElMessage.success('已取消报名')
    await loadData()
  } catch (e) {
    // 用户取消或请求失败均不额外提示；失败由拦截器提示
  }
}

onMounted(() => { loadData() })
</script>

<style scoped>
.my-registrations-container { padding: 20px; }
.page-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px; }
.search-card { margin-bottom: 16px; }
</style>
