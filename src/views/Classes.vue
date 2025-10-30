<template>
  <div class="classes-container">
    <div class="page-header">
      <h2>班级参与度</h2>
    </div>

    <el-row :gutter="20">
      <el-col :span="12">
        <el-card shadow="hover" v-loading="loading.table">
          <template v-if="!loading.table && tableData.length === 0">
            <el-empty description="暂无班级数据" />
          </template>
          <el-table :data="tableData" style="width: 100%">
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
import { ref, reactive, onMounted, nextTick } from 'vue'
import * as echarts from 'echarts'
import { statisticsApi } from '@/api/statistics'

const loading = reactive({ table: true, chart: true })
const tableData = ref([])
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
        className: i.className || i.name || '',
        count: Number(i.approvedCount ?? i.registrationCount ?? i.count ?? i.value ?? 0)
      }))
      tableData.value = normalized
      const labels = normalized.map(i => i.className)
      const values = normalized.map(i => i.count)
      await nextTick()
      initChart(labels, values)
  } catch (e) {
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
</script>

<style scoped>
.classes-container {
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
</style>
