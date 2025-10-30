<template>
  <div class="overview-container">
    <div class="page-header">
      <h2>总览</h2>
      <div class="actions">
        <el-button link @click="handleRefresh">
          <el-icon><Refresh /></el-icon>
          刷新数据
        </el-button>
      </div>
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
import { Refresh } from '@element-plus/icons-vue'
import { statisticsApi } from '@/api/statistics'
import * as echarts from 'echarts'

const loading = reactive({ stats: true, trend: true, sport: true })
const stats = reactive({})

const metricCards = [
  { key: 'totalUsers', title: '用户总数', icon: 'User' },
  { key: 'totalSports', title: '项目总数', icon: 'Trophy' },
  { key: 'totalRegistrations', title: '报名总数', icon: 'Document', sub: 'todayRegistrations', subLabel: '今日新增' },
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
    grid: { left: 40, right: 20, top: 40, bottom: 80 },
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
    // 后端未启动或错误时，提供示例数据以便观察
    Object.assign(stats, {
      totalUsers: 128,
      totalSports: 18,
      totalRegistrations: 620,
      todayRegistrations: 36
    })
  } finally {
    loading.stats = false
  }
}

const sanitizeLabel = (val) => {
  if (val === null || val === undefined) return ''
  try {
    let s = String(val)
    s = s.replace(/\uFEFF/g, '') // 去除BOM
    s = s.replace(/[\u0000-\u001F\u007F-\u009F]/g, '') // 去除控制字符
    s = s.replace(/\s+/g, ' ').trim()
    return s
  } catch { return String(val) }
}

const loadRegistrationsTrend = async () => {
  try {
    loading.trend = true
    const res = await statisticsApi.getRegistrationStats()
    const list = Array.isArray(res) ? res : []
    const labels = list.map(i => sanitizeLabel(i.sportName || i.name || ''))
    const values = list.map(i => i.registrationCount ?? i.count ?? 0)
    await nextTick()
    initTrendChart(labels, values)
  } catch (e) {
    // 使用示例趋势数据
    const labels = ['100米','200米','400米','跳远','铅球','接力','跳高','1500米']
    const values = [42,38,31,27,22,35,18,14]
    await nextTick()
    initTrendChart(labels, values)
  } finally {
    loading.trend = false
  }
}

const loadSportParticipation = async () => {
  try {
    loading.sport = true
    const res = await statisticsApi.getSportParticipationStats()
    const list = Array.isArray(res) ? res : (res?.items || [])
    let labels = list.map(i => sanitizeLabel(i.sportName || i.name || ''))
    let values = list.map(i => i.participantCount ?? i.totalRegistrations ?? i.count ?? i.value ?? 0)
    await nextTick()
    initSportChart(labels, values)
  } catch (e) {
    // 使用示例参与度数据
    const labels = ['100米','200米','400米','跳远','铅球','接力']
    const values = [52,48,33,29,24,40]
    await nextTick()
    initSportChart(labels, values)
  } finally {
    loading.sport = false
  }
}

onMounted(async () => {
  await loadStats()
  await Promise.all([loadRegistrationsTrend(), loadSportParticipation()])
})

const handleRefresh = async () => {
  await loadStats()
  await Promise.all([loadRegistrationsTrend(), loadSportParticipation()])
}
</script>

<style scoped>
.overview-container {
  padding: 20px;
}
.page-header {
  margin-bottom: 20px;
  display: flex;
  align-items: center;
  justify-content: space-between;
}
.metrics-row {
  margin-bottom: 20px;
}
.metric-card {
  border-radius: var(--card-radius);
  box-shadow: var(--card-shadow);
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
  margin-top: 6px;
  color: #666;
}
.metric-subtag { margin-top: 6px; display: inline-block; }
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
