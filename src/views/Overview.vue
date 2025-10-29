<template>
  <div class="overview-container">
    <div class="page-header">
      <h2>总览</h2>
    </div>

    <!-- 关键指标 -->
    <el-row :gutter="20" class="metrics-row">
      <el-col :span="6" v-for="card in metricCards" :key="card.key">
        <el-card shadow="hover" class="metric-card" :body-style="{ padding: '20px' }" v-loading="loading.stats">
          <div class="metric-header">
            <el-icon class="metric-icon"><component :is="card.icon" /></el-icon>
            <span class="metric-title">{{ card.title }}</span>
          </div>
          <div class="metric-value">{{ formatNumber(stats[card.key]) }}</div>
          <div class="metric-sub" v-if="card.sub && stats[card.sub] !== undefined">
            {{ card.subLabel }}：{{ formatNumber(stats[card.sub]) }}
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 图表区 -->
    <el-row :gutter="20" class="charts-row">
      <el-col :span="12">
        <el-card shadow="hover" :body-style="{ padding: '10px 20px' }" v-loading="loading.trend">
          <div class="chart-title">报名统计（按项目）</div>
          <div ref="trendChartRef" class="chart" />
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card shadow="hover" :body-style="{ padding: '10px 20px' }" v-loading="loading.sport">
          <div class="chart-title">项目参与度</div>
          <div ref="sportChartRef" class="chart" />
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, nextTick } from 'vue'
import { statisticsApi } from '@/api/statistics'
import * as echarts from 'echarts'

const loading = reactive({ stats: true, trend: true, sport: true })
const stats = reactive({})

const metricCards = [
  { key: 'totalUsers', title: '用户总数', icon: 'User' },
  { key: 'totalSports', title: '项目总数', icon: 'Trophy' },
  { key: 'totalRegistrations', title: '报名总数', icon: 'Document' },
  { key: 'todayRegistrations', title: '今日报名', icon: 'Calendar' }
]

const trendChartRef = ref(null)
const sportChartRef = ref(null)
let trendChartInstance = null
let sportChartInstance = null

const formatNumber = (val) => {
  if (val === undefined || val === null) return '—'
  return Number(val).toLocaleString()
}

const initTrendChart = (labels, values) => {
  if (!trendChartRef.value) return
  if (!trendChartInstance) {
    trendChartInstance = echarts.init(trendChartRef.value)
  }
  trendChartInstance.setOption({
    grid: { left: 40, right: 20, top: 40, bottom: 40 },
    tooltip: { trigger: 'axis' },
    xAxis: { type: 'category', data: labels },
    yAxis: { type: 'value' },
    series: [
      {
        name: '报名数',
        data: values,
        type: 'line',
        smooth: true,
        areaStyle: { opacity: 0.2 },
        lineStyle: { width: 3 }
      }
    ]
  })
}

const initSportChart = (labels, values) => {
  if (!sportChartRef.value) return
  if (!sportChartInstance) {
    sportChartInstance = echarts.init(sportChartRef.value)
  }
  sportChartInstance.setOption({
    grid: { left: 40, right: 20, top: 40, bottom: 80 },
    tooltip: { trigger: 'axis' },
    xAxis: {
      type: 'category',
      data: labels,
      axisLabel: {
        interval: 'auto',
        rotate: 30,
        hideOverlap: true,
        formatter: (value) => (value && value.length > 6) ? (value.slice(0, 6) + '…') : value
      }
    },
    yAxis: { type: 'value' },
    series: [
      {
        name: '参与人数',
        data: values,
        type: 'bar',
        itemStyle: { color: '#409eff' },
        barMaxWidth: 36
      }
    ]
  })
}

const loadStats = async () => {
  try {
    loading.stats = true
    const res = await statisticsApi.getDashboardStats()
    if (res && typeof res === 'object') {
      Object.assign(stats, {
        totalUsers: res.totalUsers,
        totalSports: res.totalSports,
        totalRegistrations: res.totalRegistrations,
        todayRegistrations: res.todayRegistrations
      })
    }
  } catch (e) {
    // 忽略错误，保持空占位“—”
  } finally {
    loading.stats = false
  }
}

const loadRegistrationsTrend = async () => {
  try {
    loading.trend = true
    const res = await statisticsApi.getRegistrationStats()
    const list = Array.isArray(res) ? res : []
    const labels = list.map(i => i.sportName || i.name || '')
    const values = list.map(i => i.registrationCount ?? i.count ?? 0)
    await nextTick()
    initTrendChart(labels, values)
  } catch (e) {
    await nextTick()
    initTrendChart([], [])
  } finally {
    loading.trend = false
  }
}

const loadSportParticipation = async () => {
  try {
    loading.sport = true
    const res = await statisticsApi.getSportParticipationStats()
    const list = Array.isArray(res) ? res : (res?.items || [])
    let labels = list.map(i => i.sportName || i.name || '')
    let values = list.map(i => i.participantCount ?? i.totalRegistrations ?? i.count ?? i.value ?? 0)
    await nextTick()
    initSportChart(labels, values)
  } catch (e) {
    await nextTick()
    initSportChart([], [])
  } finally {
    loading.sport = false
  }
}

onMounted(async () => {
  await loadStats()
  await Promise.all([loadRegistrationsTrend(), loadSportParticipation()])
})
</script>

<style scoped>
.overview-container {
  padding: 20px;
}
.page-header {
  margin-bottom: 20px;
}
.metrics-row {
  margin-bottom: 20px;
}
.metric-card {
  border-radius: 8px;
}
.metric-header {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #666;
}
.metric-icon {
  font-size: 20px;
}
.metric-title {
  font-size: 14px;
}
.metric-value {
  margin-top: 6px;
  font-size: 28px;
  font-weight: 600;
}
.metric-sub {
  margin-top: 4px;
  color: #999;
}
.charts-row {
  margin-top: 10px;
}
.chart-title {
  font-size: 14px;
  color: #666;
  margin-bottom: 10px;
}
.chart {
  width: 100%;
  height: 320px;
}
</style>
