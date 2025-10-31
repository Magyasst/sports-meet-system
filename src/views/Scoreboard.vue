<template>
  <div class="scoreboard-container">
  <div class="page-header">
    <h2>成绩榜</h2>
    <div class="actions">
      <el-button link @click="handleRefresh">
        <el-icon><Refresh /></el-icon>
        刷新数据
      </el-button>
      <el-button link @click="exportCSV" :disabled="rows.length===0">
        <el-icon><Download /></el-icon>
        导出CSV
      </el-button>
    </div>
  </div>

  <!-- 摘要指标 -->
  <el-row :gutter="16" class="metrics-row">
    <el-col :span="6"><el-card class="metric-card"><div class="card-title">榜单条目</div><div class="stat-number">{{ metrics.items }}</div></el-card></el-col>
    <el-col :span="6"><el-card class="metric-card"><div class="card-title">项目数量</div><div class="stat-number">{{ metrics.sports }}</div></el-card></el-col>
    <el-col :span="6"><el-card class="metric-card"><div class="card-title">平均得分</div><div class="stat-number">{{ metrics.avgScore }}</div></el-card></el-col>
    <el-col :span="6"><el-card class="metric-card"><div class="card-title">最高分</div><div class="stat-number">{{ metrics.topScore }}</div></el-card></el-col>
  </el-row>

  <el-card shadow="hover" v-loading="loading">
    <div style="margin-bottom: 12px; display: flex; gap: 12px; align-items: center;">
      <el-form :inline="true">
        <el-form-item label="运动项目">
          <el-select v-model="searchForm.sportName" placeholder="全部项目" clearable style="width: 220px" @change="applyFilter">
            <el-option v-for="name in sportNameOptions" :key="name" :label="name" :value="name" />
          </el-select>
        </el-form-item>
      </el-form>
    </div>
    <template v-if="!loading && rows.length === 0">
      <el-empty description="暂无成绩数据" />
    </template>
    <el-table :data="pagedRows" style="width: 100%">
      <el-table-column prop="ranking" label="名次" width="100">
        <template #default="{ row }">
          <el-tag :class="rankTagClass(row.ranking)" effect="dark">{{ row.ranking }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="studentName" label="学生姓名" width="140" />
      <el-table-column prop="className" label="班级" width="140" />
      <el-table-column prop="sportName" label="运动项目" />
      <el-table-column prop="result" label="比赛结果" />
      <el-table-column prop="score" label="得分" width="100" />
    </el-table>
    <el-pagination
      v-if="rows.length > 0"
      class="pagination"
      v-model:current-page="page.current"
      v-model:page-size="page.size"
      :page-sizes="[10, 20, 50]"
      layout="total, sizes, prev, pager, next, jumper"
      :total="rows.length"
    />
  </el-card>
</div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { Refresh, Download } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { registrationApi } from '@/api/registration'

const loading = ref(false)
const rows = ref([])
const allRows = ref([])
const page = reactive({ current: 1, size: 10 })
const pagedRows = computed(() => {
  const start = (page.current - 1) * page.size
  return rows.value.slice(start, start + page.size)
})
const sportNameOptions = ref([])
const searchForm = reactive({ sportName: '' })

// 将报名详情转为成绩榜行
const normalize = (item) => ({
  ranking: item.ranking ?? '',
  studentName: sanitize(item.studentName ?? ''),
  className: sanitize(item.className ?? ''),
  sportName: sanitize(item.sportName ?? ''),
  result: item.result ?? '—',
  score: item.score ?? ''
})

const buildScoreboard = (list) => {
  // 仅取已通过的记录
  const approved = list.filter(i => i.status === 'APPROVED')
  // 按项目分组，若缺少ranking则按score降序补排名
  const bySport = approved.reduce((acc, cur) => {
    const key = cur.sportName || ''
    if (!acc[key]) acc[key] = []
    acc[key].push(cur)
    return acc
  }, {})
  const result = []
  Object.keys(bySport).forEach(sport => {
    const arr = bySport[sport].slice().sort((a, b) => (b.score ?? 0) - (a.score ?? 0))
    arr.forEach((item, idx) => {
      if (!item.ranking || item.ranking <= 0) item.ranking = idx + 1
      result.push(item)
    })
  })
  // 排序：优先按运动项目分组内的名次，再整体按项目名称稳定排序
  const normalized = result.map(normalize)
  return normalized.sort((a, b) => {
    if (a.sportName === b.sportName) return (a.ranking ?? 9999) - (b.ranking ?? 9999)
    return a.sportName.localeCompare(b.sportName)
  })
}

const loadScores = async () => {
  loading.value = true
  try {
    const res = await registrationApi.getRegistrationDetails()
    const list = Array.isArray(res) ? res : []
    const processed = buildScoreboard(list)
    allRows.value = processed
    sportNameOptions.value = Array.from(new Set(processed.map(i => i.sportName).filter(Boolean)))
    applyFilter()
  } catch (e) {
    // 后端不可用时，展示空态，不再加载本地示例数据
    allRows.value = []
    sportNameOptions.value = []
    applyFilter()
    ElMessage.warning('后端不可用，暂无成绩数据')
  } finally {
    loading.value = false
  }
}

const applyFilter = () => {
  const name = (searchForm.sportName || '').trim()
  if (!name) {
    rows.value = allRows.value.slice()
  } else {
    rows.value = allRows.value.filter(i => i.sportName === name)
  }
  page.current = 1
}

onMounted(loadScores)

const handleRefresh = async () => { await loadScores() }

const sanitize = (val) => {
  try {
    let s = String(val)
    s = s.replace(/\uFEFF/g, '')
    s = s.replace(/[\u0000-\u001F\u007F-\u009F]/g, '')
    s = s.replace(/\s+/g, ' ').trim()
    return s
  } catch { return String(val ?? '') }
}

const metrics = computed(() => {
  const list = Array.isArray(rows.value) ? rows.value : []
  const items = list.length
  const sports = Array.from(new Set(list.map(i => i.sportName).filter(Boolean))).length
  const scores = list.map(i => Number(i.score) || 0)
  const avgScore = scores.length ? (scores.reduce((a,b) => a+b, 0) / scores.length).toFixed(2) : '—'
  const topScore = scores.length ? Math.max(...scores) : '—'
  return { items, sports, avgScore, topScore }
})

const rankTagClass = (rank) => {
  const n = Number(rank)
  if (n === 1) return 'rank-1'
  if (n === 2) return 'rank-2'
  if (n === 3) return 'rank-3'
  return ''
}

const exportCSV = () => {
  const headers = ['名次','学生姓名','班级','运动项目','比赛结果','得分']
  const lines = rows.value.map(r => [r.ranking, r.studentName, r.className, r.sportName, r.result, r.score]
    .map(v => String(v ?? '').replace(/"/g, '""'))
    .map(v => /[",\n]/.test(v) ? `"${v}"` : v)
    .join(','))
  const content = [headers.join(','), ...lines].join('\n')
  const blob = new Blob([content], { type: 'text/csv;charset=utf-8;' })
  const url = URL.createObjectURL(blob)
  const a = document.createElement('a')
  a.href = url
  a.download = `成绩榜-${Date.now()}.csv`
  document.body.appendChild(a)
  a.click()
  document.body.removeChild(a)
  URL.revokeObjectURL(url)
}
</script>

<style scoped>
.scoreboard-container {
  padding: 20px;
}
.page-header {
  margin-bottom: 20px;
}
.metrics-row { margin-bottom: 16px; }
.metric-card { box-shadow: var(--card-shadow); border-radius: var(--card-radius); }
.stat-number { font-size: 22px; font-weight: 700; color: #303133; }
.el-card { box-shadow: var(--card-shadow); border-radius: var(--card-radius); }
.rank-1 { background-color: #D4AF37; border-color: #D4AF37; color: #fff; }
.rank-2 { background-color: #C0C0C0; border-color: #C0C0C0; color: #333; }
.rank-3 { background-color: #CD7F32; border-color: #CD7F32; color: #fff; }
.pagination { margin-top: 16px; display: flex; justify-content: flex-end; }
</style>
