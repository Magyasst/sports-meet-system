<template>
  <div class="analytics-container">
    <div class="page-header">
      <h2>数据分析</h2>
      <div class="actions">
        <el-button link @click="handleRefresh">
          <el-icon><Refresh /></el-icon>
          刷新数据
        </el-button>
      </div>
    </div>

    <el-row :gutter="20">
      <el-col :span="12">
        <el-card shadow="hover" :body-style="{ padding: '10px 20px' }" v-loading="loading.gender">
          <div class="chart-title">性别参与比例</div>
          <div ref="genderChartRef" class="chart" />
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card shadow="hover" :body-style="{ padding: '10px 20px' }" v-loading="loading.type">
          <div class="chart-title">项目类型分布</div>
          <div ref="typeChartRef" class="chart" />
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, nextTick } from 'vue'
import { statisticsApi } from '@/api/statistics'
import * as echarts from 'echarts'

const loading = reactive({ gender: true, type: true })
const genderChartRef = ref(null)
const typeChartRef = ref(null)
let genderChartInstance = null
let typeChartInstance = null

const initPieChart = (refEl, instance, title, data) => {
  if (!refEl.value) return
  if (!instance) instance = echarts.init(refEl.value)
  instance.setOption({
    color: ['#4f46e5','#22c55e','#ef4444','#f59e0b','#10b981','#6366f1','#d946ef','#0ea5e9','#14b8a6','#f97316','#84cc16','#a3e635'],
    tooltip: { trigger: 'item' },
    legend: { bottom: 0, textStyle: { color: '#666' } },
    series: [
      {
        name: title,
        type: 'pie',
        radius: ['40%', '70%'],
        avoidLabelOverlap: false,
        itemStyle: { borderRadius: 8, borderColor: '#fff', borderWidth: 2 },
        label: { show: true, formatter: '{b}: {d}%' },
        data
      }
    ]
  })
  return instance
}

const loadGenderRatio = async () => {
  try {
    loading.gender = true
    const res = await statisticsApi.getGenderParticipationRatio()
    let data = []
    if (Array.isArray(res)) {
      data = res.map(i => ({ name: i.gender || i.name || '', value: i.count || i.value || 0 }))
    } else if (res && typeof res === 'object') {
      const male = Number(res.maleCount ?? 0)
      const female = Number(res.femaleCount ?? 0)
      data = [
        { name: '男子', value: male },
        { name: '女子', value: female }
      ]
    }
    await nextTick()
    genderChartInstance = initPieChart(genderChartRef, genderChartInstance, '性别参与比例', data)
  } catch (e) {
    await nextTick()
    genderChartInstance = initPieChart(genderChartRef, genderChartInstance, '性别参与比例', [])
  } finally {
    loading.gender = false
  }
}

const loadSportTypeDistribution = async () => {
  try {
    loading.type = true
    const res = await statisticsApi.getSportTypeDistribution()
    const list = Array.isArray(res) ? res : []
    const grouped = list.reduce((acc, cur) => {
      const key = cur.sportType || cur.type || '未知类型'
      const val = Number(cur.participantCount ?? cur.count ?? 0)
      acc[key] = (acc[key] || 0) + val
      return acc
    }, {})
    const data = Object.entries(grouped).map(([name, value]) => ({ name, value }))
    await nextTick()
    typeChartInstance = initPieChart(typeChartRef, typeChartInstance, '项目类型分布', data)
  } catch (e) {
    await nextTick()
    typeChartInstance = initPieChart(typeChartRef, typeChartInstance, '项目类型分布', [])
  } finally {
    loading.type = false
  }
}

onMounted(async () => {
  await Promise.all([loadGenderRatio(), loadSportTypeDistribution()])
})

const handleRefresh = async () => {
  await Promise.all([loadGenderRatio(), loadSportTypeDistribution()])
}
</script>

<style scoped>
.analytics-container {
  padding: 20px;
}
.page-header {
  margin-bottom: 20px;
}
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
