<template>
  <div class="classes-container">
    <div class="page-header">
      <h2>班级参与度</h2>
      <div class="actions">
        <el-button link @click="handleRefresh">
          <el-icon><Refresh /></el-icon>
          刷新数据
        </el-button>
      </div>
    </div>

    <!-- 摘要指标 -->
    <el-row :gutter="16" class="metrics-row">
      <el-col :span="6"><el-card class="metric-card"><div class="card-title">班级总数</div><div class="stat-number">{{ metrics.totalClasses }}</div></el-card></el-col>
      <el-col :span="6"><el-card class="metric-card"><div class="card-title">总参与人数</div><div class="stat-number">{{ metrics.totalParticipants }}</div></el-card></el-col>
      <el-col :span="6"><el-card class="metric-card"><div class="card-title">平均参与/班</div><div class="stat-number">{{ metrics.avgPerClass }}</div></el-card></el-col>
      <el-col :span="6"><el-card class="metric-card"><div class="card-title">参与最多</div><div class="stat-number">{{ metrics.topClass }}</div></el-card></el-col>
    </el-row>

    <el-card class="filter-card">
      <el-form :model="filterForm" inline>
        <el-form-item label="班级">
          <el-input v-model="filterForm.q" placeholder="按班级模糊搜索" style="min-width: 220px" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="applyFilter">搜索</el-button>
          <el-button @click="resetFilter">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-row :gutter="20">
      <el-col :span="12">
        <el-card shadow="hover" v-loading="loading.table">
          <template v-if="!loading.table && tableData.length === 0">
            <el-empty description="暂无班级数据" />
          </template>
          <el-table :data="displayTable" style="width: 100%">
            <el-table-column prop="className" label="班级" />
            <el-table-column prop="count" label="参与人数" width="120" />
          </el-table>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card shadow="hover" :body-style="{ padding: '10px 20px' }" v-loading="loading.chart">
          <div class="chart-title">班级参与柱状图</div>
          <div ref="chartRef" class="chart" />
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, nextTick, computed } from 'vue'
import { Refresh } from '@element-plus/icons-vue'
import * as echarts from 'echarts'
import { statisticsApi } from '@/api/statistics'

const loading = reactive({ table: true, chart: true })
const tableData = ref([])
const displayTable = ref([])
const chartRef = ref(null)
let chartInstance = null

const initChart = (labels, values) => {
  if (!chartRef.value) return
  if (!chartInstance) chartInstance = echarts.init(chartRef.value)
  chartInstance.setOption({
    grid: { left: 40, right: 20, top: 30, bottom: 80 },
    tooltip: { trigger: 'axis' },
    xAxis: {
      type: 'category',
      data: labels,
      axisLabel: {
        interval: 'auto',
        rotate: 30,
        hideOverlap: true,
        formatter: (value) => (value && value.length > 8) ? (value.slice(0, 8) + '…') : value
      }
    },
    yAxis: { type: 'value' },
    series: [{ type: 'bar', data: values, itemStyle: { color: '#67C23A' }, barMaxWidth: 36 }]
  })
}

  const loadData = async () => {
    try {
      loading.table = true
      loading.chart = true
      const res = await statisticsApi.getClassParticipationStats()
      const list = Array.isArray(res) ? res : (res?.items || [])
      // 使用后端提供的 approvedCount（已通过报名人数）作为参与度，以反映“成功报名”的学生
      const normalized = list.map(i => ({
        className: sanitizeLabel(i.className || i.name || ''),
        count: Number(i.approvedCount ?? i.registrationCount ?? i.count ?? i.value ?? 0)
      }))
      tableData.value = normalized
      displayTable.value = normalized
      const labels = normalized.map(i => i.className)
      const values = normalized.map(i => i.count)
      await nextTick()
      initChart(labels, values)
  } catch (e) {
    // 后端不可用时，展示空态，不再加载本地示例数据
    tableData.value = []
    displayTable.value = []
    await nextTick()
    initChart([], [])
  } finally {
    loading.table = false
    loading.chart = false
  }
}

onMounted(() => {
  loadData()
})

const sanitizeLabel = (val) => {
  if (val === null || val === undefined) return ''
  try {
    let s = String(val)
    s = s.replace(/\uFEFF/g, '')
    s = s.replace(/[\u0000-\u001F\u007F-\u009F]/g, '')
    s = s.replace(/\s+/g, ' ').trim()
    return s
  } catch { return String(val) }
}

const filterForm = reactive({ q: '' })
const applyFilter = () => {
  const q = filterForm.q.trim().toLowerCase()
  const list = Array.isArray(tableData.value) ? tableData.value : []
  displayTable.value = q ? list.filter(i => (i.className || '').toLowerCase().includes(q)) : list
}
const resetFilter = () => { filterForm.q = ''; applyFilter() }

const metrics = computed(() => {
  const list = Array.isArray(displayTable.value) ? displayTable.value : []
  const totalClasses = list.length
  const totalParticipants = list.reduce((sum, cur) => sum + (Number(cur.count) || 0), 0)
  const avgPerClass = totalClasses ? (totalParticipants / totalClasses).toFixed(1) : '—'
  const top = list.slice().sort((a,b) => (b.count||0)-(a.count||0))[0]
  const topClass = top ? `${top.className}(${top.count})` : '—'
  return { totalClasses, totalParticipants, avgPerClass, topClass }
})

const handleRefresh = async () => { await loadData(); applyFilter() }
</script>

<style scoped>
.classes-container {
  padding: 20px;
}
.page-header {
  margin-bottom: 20px;
}
.metrics-row { margin-bottom: 16px; }
.metric-card { box-shadow: var(--card-shadow); border-radius: var(--card-radius); }
.stat-number { font-size: 22px; font-weight: 700; color: #303133; }
.filter-card { margin-bottom: 16px; }
.chart-title {
  font-size: 14px;
  color: #666;
  margin-bottom: 10px;
}
.chart {
  width: 100%;
  height: 360px;
}
.el-card { box-shadow: var(--card-shadow); border-radius: var(--card-radius); }
</style>
