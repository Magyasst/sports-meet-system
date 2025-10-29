<template>
  <div class="scoreboard-container">
  <div class="page-header">
    <h2>成绩榜</h2>
  </div>

  <el-card shadow="hover" v-loading="loading">
    <template v-if="!loading && rows.length === 0">
      <el-empty description="暂无成绩数据" />
    </template>
    <el-table :data="rows" style="width: 100%">
      <el-table-column prop="ranking" label="名次" width="80" />
      <el-table-column prop="studentName" label="学生姓名" width="140" />
      <el-table-column prop="className" label="班级" width="140" />
      <el-table-column prop="sportName" label="运动项目" />
      <el-table-column prop="result" label="比赛结果" />
      <el-table-column prop="score" label="得分" width="100" />
    </el-table>
  </el-card>
</div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { registrationApi } from '@/api/registration'

const loading = ref(false)
const rows = ref([])

// 将报名详情转为成绩榜行
const normalize = (item) => ({
  ranking: item.ranking ?? '',
  studentName: item.studentName ?? '',
  className: item.className ?? '',
  sportName: item.sportName ?? '',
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
  return result.map(normalize)
}

const loadScores = async () => {
  loading.value = true
  try {
    const res = await registrationApi.getRegistrationDetails()
    const list = Array.isArray(res) ? res : []
    rows.value = buildScoreboard(list)
  } catch (e) {
    ElMessage.error('获取成绩数据失败')
  } finally {
    loading.value = false
  }
}

onMounted(loadScores)
</script>

<style scoped>
.scoreboard-container {
  padding: 20px;
}
.page-header {
  margin-bottom: 20px;
}
</style>
