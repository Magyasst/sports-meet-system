<template>
  <div class="notifications-container">
    <div class="page-header">
      <h2>公告通知</h2>
      <div class="actions">
        <el-tag type="warning" effect="plain">未读：{{ unreadCount }}</el-tag>
        <el-button link @click="markAllRead" :disabled="unreadCount===0">全部标记已读</el-button>
        <el-button v-if="isPublisher" type="primary" @click="openCreate">发布公告</el-button>
      </div>
    </div>

    <el-card class="search-card">
      <el-form :model="searchForm" inline>
        <el-form-item label="类型">
          <el-select v-model="searchForm.type" clearable placeholder="全部" style="min-width: 160px">
            <el-option label="系统" value="系统" />
            <el-option label="报名" value="报名" />
            <el-option label="成绩" value="成绩" />
            <el-option label="公告" value="公告" />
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
        <el-empty description="暂无公告" />
      </template>
      <el-table :data="displayList" v-loading="loading">
        <el-table-column prop="title" label="标题" />
        <el-table-column label="类型" width="120">
          <template #default="{ row }">
            <el-tag :type="getTypeTag(row.type)">{{ row.type }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="内容">
          <template #default="{ row }">
            <div class="content-ellipsis">{{ row.content }}</div>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="120">
          <template #default="{ row }">
            <el-tag :type="row.isRead ? 'success' : 'info'">{{ row.isRead ? '已读' : '未读' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="发布时间" width="180" />
        <el-table-column label="操作" width="220">
          <template #default="{ row }">
            <el-button size="small" type="primary" @click="markRead(row)" :disabled="row.isRead">标记已读</el-button>
            <el-button v-if="isPublisher" size="small" type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="createDialogVisible" title="发布公告" width="600px">
      <el-form :model="form" label-width="90px" ref="formRef">
        <el-form-item label="标题" prop="title" :rules="[{ required: true, message: '请输入标题', trigger: 'blur' }]">
          <el-input v-model="form.title" />
        </el-form-item>
        <el-form-item label="类型" prop="type" :rules="[{ required: true, message: '请选择类型', trigger: 'change' }]">
          <el-select v-model="form.type" style="min-width: 180px">
            <el-option label="系统" value="系统" />
            <el-option label="报名" value="报名" />
            <el-option label="成绩" value="成绩" />
            <el-option label="公告" value="公告" />
          </el-select>
        </el-form-item>
        <el-form-item label="内容" prop="content">
          <el-input v-model="form.content" type="textarea" :rows="6" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="createDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleCreate">发布</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { notificationApi } from '@/api/notification'
import { useAuthStore } from '@/stores/auth'

const authStore = useAuthStore()
const userInfo = computed(() => authStore.userInfo)
const isPublisher = computed(() => userInfo.value.role === 'ADMIN' || userInfo.value.role === 'TEACHER')

const loading = ref(false)
const list = ref([])
const displayList = ref([])

const searchForm = reactive({ type: '' })

const createDialogVisible = ref(false)
const formRef = ref()
const form = reactive({ title: '', type: '', content: '' })

const getTypeTag = (t) => {
  const map = { '系统': 'info', '报名': 'warning', '成绩': 'success', '公告': 'primary' }
  return map[t] || 'default'
}

const applyFilters = () => {
  let data = list.value.slice()
  if (searchForm.type) data = data.filter(i => i.type === searchForm.type)
  displayList.value = data
}
const resetFilters = () => { searchForm.type = ''; applyFilters() }

const loadNotifications = async () => {
  loading.value = true
  try {
    // 优先加载与当前用户相关的公告
    let res = await notificationApi.getMyNotifications(userInfo.value.id)
    if (!Array.isArray(res) || res.length === 0) {
      res = await notificationApi.getNotifications()
    }
    list.value = res
    applyFilters()
  } catch (e) {
    ElMessage.error('获取公告失败')
  } finally {
    loading.value = false
  }
}

const unreadCount = computed(() => (list.value || []).filter(i => !i.isRead || i.isRead === 0).length)

const markRead = async (row) => {
  try {
    await notificationApi.markRead(row.id)
    ElMessage.success('已标记为已读')
    row.isRead = 1
  } catch (e) {
    // 后端未就绪时忽略错误
    row.isRead = 1
  }
}

const markAllRead = async () => {
  const targets = (list.value || []).filter(i => !i.isRead || i.isRead === 0)
  if (targets.length === 0) return
  try {
    await ElMessageBox.confirm(`确认将${targets.length}条未读通知全部标记为已读？`, '提示', { type: 'warning' })
  } catch {
    return
  }
  try {
    await Promise.all(targets.map(t => notificationApi.markRead(t.id)))
    targets.forEach(t => { t.isRead = 1 })
    ElMessage.success('已全部标记为已读')
  } catch (e) {
    // 即使部分失败也尽量标记本地状态
    targets.forEach(t => { t.isRead = 1 })
    ElMessage.warning('部分通知标记失败，已同步本地状态')
  }
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(`删除公告“${row.title}”？`, '提示', { type: 'warning' })
    await notificationApi.deleteNotification(row.id)
    ElMessage.success('删除成功')
    list.value = list.value.filter(i => i.id !== row.id)
    applyFilters()
  } catch { /* 用户取消 */ }
}

const openCreate = () => {
  Object.assign(form, { title: '', type: '', content: '' })
  createDialogVisible.value = true
}

const handleCreate = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    try {
      const payload = { ...form, isRead: 0, createTime: new Date().toISOString().slice(0,19).replace('T',' ') }
      await notificationApi.createNotification(payload)
      ElMessage.success('发布成功')
      list.value.unshift({ id: Date.now(), ...payload })
      applyFilters()
      createDialogVisible.value = false
    } catch (e) {
      // 后端未就绪时也入本地列表
      list.value.unshift({ id: Date.now(), ...form, isRead: 0, createTime: new Date().toISOString().slice(0,19).replace('T',' ') })
      applyFilters()
      createDialogVisible.value = false
      ElMessage.success('发布成功(本地)')
    }
  })
}

onMounted(loadNotifications)
</script>

<style scoped>
.notifications-container { padding: 20px; }
.page-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px; }
.search-card { margin-bottom: 20px; }
.content-ellipsis { display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical; overflow: hidden; }
</style>
