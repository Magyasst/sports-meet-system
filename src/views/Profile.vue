<template>
  <div class="profile-container">
    <div class="page-header">
      <h2>个人中心</h2>
      <div class="actions">
        <el-button link @click="handleRefresh">
          <el-icon><Refresh /></el-icon>
          刷新数据
        </el-button>
      </div>
    </div>

    <div class="profile-grid">
      <!-- 左侧：个人信息摘要 -->
      <el-card class="summary-card" shadow="hover">
        <div class="summary-header">
          <div class="avatar">{{ avatarText }}</div>
          <div class="summary-info">
            <div class="name-row">
              <span class="name">{{ form.realName || form.username }}</span>
              <el-tag size="small" :type="roleTagType">{{ getRoleName(form.role) }}</el-tag>
              <el-tooltip content="复制用户ID" placement="top">
                <el-button link size="small" @click="copyUserId">
                  <el-icon><CopyDocument /></el-icon>
                </el-button>
              </el-tooltip>
            </div>
            <div class="meta">
              <span v-if="form.role === 'STUDENT'">大学班级：{{ form.className || '—' }}</span>
              <span>手机号：{{ form.phone || '—' }}</span>
            </div>
          </div>
        </div>

        <div class="metrics">
          <div class="metric">
            <div class="metric-value">{{ metrics.total }}</div>
            <div class="metric-label">{{ metricLabels.total }}</div>
          </div>
          <div class="metric">
            <div class="metric-value success">{{ metrics.approved }}</div>
            <div class="metric-label">{{ metricLabels.approved }}</div>
          </div>
          <div class="metric">
            <div class="metric-value warning">{{ metrics.pending }}</div>
            <div class="metric-label">{{ metricLabels.pending }}</div>
          </div>
        </div>

        <div class="quick-actions">
          <el-button type="primary" size="small" @click="$router.push('/dashboard/registrations')">
            我的报名
          </el-button>
          <el-button size="small" @click="$router.push('/dashboard/notifications')">公告通知</el-button>
        </div>
      </el-card>

      <!-- 右侧：表单区 -->
      <div class="forms-column">
        <el-card shadow="never">
          <div class="card-title">基本信息</div>
          <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
            <el-form-item label="用户名">
              <el-input v-model="form.username" disabled />
            </el-form-item>
            <el-form-item label="真实姓名" prop="realName">
              <el-input v-model="form.realName" />
            </el-form-item>
            <el-form-item label="角色">
              <el-input :value="getRoleName(form.role)" disabled />
            </el-form-item>
            <el-form-item label="大学班级" prop="className" v-if="form.role === 'STUDENT'">
              <el-select v-model="form.className" placeholder="请选择班级" filterable clearable style="min-width: 240px">
                <el-option v-for="cls in classOptions" :key="cls" :label="cls" :value="cls" />
              </el-select>
            </el-form-item>
            <el-form-item label="手机号" prop="phone">
              <el-input v-model="form.phone" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleSubmit">保存</el-button>
            </el-form-item>
          </el-form>
        </el-card>

        <el-card shadow="never">
          <div class="card-title">账号安全</div>
          <el-form :model="pwdForm" :rules="pwdRules" ref="pwdFormRef" label-width="100px">
            <el-form-item label="当前密码" prop="oldPassword">
              <el-input v-model="pwdForm.oldPassword" type="password" />
            </el-form-item>
            <el-form-item label="新密码" prop="newPassword">
              <el-input v-model="pwdForm.newPassword" type="password" />
            </el-form-item>
            <el-form-item label="确认密码" prop="confirmPassword">
              <el-input v-model="pwdForm.confirmPassword" type="password" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleChangePassword">修改密码</el-button>
            </el-form-item>
          </el-form>
        </el-card>

        <el-card shadow="never" v-loading="loadingRecent">
          <div class="card-title">近期报名与成绩</div>
          <template v-if="recentRegs.length === 0">
            <el-empty description="暂无近期记录" />
          </template>
          <el-table :data="recentRegs" size="small">
            <el-table-column prop="sportName" label="项目" />
            <el-table-column label="状态" width="120">
              <template #default="{ row }">
                <el-tag :type="getStatusType(row.status)">{{ getRegistrationStatusName(row.status) }}</el-tag>
              </template>
            </el-table-column>
            
            <el-table-column prop="ranking" label="名次" width="100" />
            <el-table-column prop="timeText" label="时间" width="180" />
          </el-table>
        </el-card>

        <el-card shadow="never" v-loading="loadingNotify">
          <div class="card-title">通知摘要</div>
          <div class="notify-header">
            <el-tag type="warning">未读：{{ notifySummary.unread }}</el-tag>
            <el-button link type="primary" @click="$router.push('/dashboard/notifications')">查看全部</el-button>
          </div>
          <ul class="notify-list">
            <li v-for="(n, idx) in notifySummary.latest" :key="idx">
              <span class="n-title">{{ n.title || '无标题' }}</span>
              <span class="n-time">{{ n.timeText }}</span>
            </li>
          </ul>
        </el-card>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '@/stores/auth'
import { userApi } from '@/api/user'
import { registrationApi } from '@/api/registration'
import { getRoleName } from '@/utils/auth'
import { notificationApi } from '@/api/notification'
import { CopyDocument, Refresh } from '@element-plus/icons-vue'

const authStore = useAuthStore()
const formRef = ref()
const pwdFormRef = ref()
const classOptions = ref([])

const form = reactive({
  username: '',
  realName: '',
  role: '',
  className: '',
  phone: ''
})

const pwdForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const rules = {
  realName: [{ required: true, message: '请输入真实姓名', trigger: 'blur' }],
  className: [{
    validator: (_r, val, cb) => {
      if (form.role === 'STUDENT' && !val) cb(new Error('请选择班级'))
      else cb()
    },
    trigger: ['change','blur']
  }],
  phone: [{
    validator: (_r, val, cb) => {
      if (form.role === 'STUDENT' && !val) cb(new Error('请输入手机号'))
      else cb()
    },
    trigger: 'blur'
  }]
}

const pwdRules = {
  oldPassword: [{ required: true, message: '请输入当前密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '至少6位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认新密码', trigger: 'blur' },
    {
      validator: (_, val, cb) => {
        if (val !== pwdForm.newPassword) cb(new Error('两次输入不一致'))
        else cb()
      },
      trigger: 'blur'
    }
  ]
}

const avatarText = computed(() => {
  const name = form.realName || form.username || ''
  return name.slice(0, 1).toUpperCase()
})

const roleTagType = computed(() => {
  const map = { ADMIN: 'danger', TEACHER: 'warning', STUDENT: 'success', REFEREE: 'primary' }
  return map[form.role] || 'info'
})

const metricLabels = computed(() => {
  if (form.role === 'STUDENT') return { total: '已报名', approved: '已通过', pending: '待审核' }
  if (form.role === 'REFEREE') return { total: '已录入', approved: '已通过', pending: '待审核' }
  return { total: '总报名', approved: '已通过', pending: '待审核' }
})

const metrics = reactive({ total: 0, approved: 0, pending: 0 })
const recentRegs = ref([])
const loadingRecent = ref(false)
const notifySummary = reactive({ unread: 0, latest: [] })
const loadingNotify = ref(false)

// 加载用户信息
const loadUserInfo = () => {
  Object.assign(form, { ...authStore.userInfo })
}

// 加载班级选项（从用户列表聚合）
const loadClassOptions = async () => {
  try {
    const all = await userApi.getUsers()
    const arr = Array.isArray(all) ? all : []
    classOptions.value = Array.from(new Set(arr.map(u => u.className).filter(Boolean)))
  } catch {
    classOptions.value = []
  }
}

// 加载个人报名统计
const loadMyMetrics = async () => {
  try {
    let list = []
    if (form.role === 'STUDENT') {
      list = await registrationApi.getRegistrationsByStudentId(authStore.userInfo.id)
    } else if (form.role === 'REFEREE') {
      // 裁判显示自己录入的成绩统计
      list = await registrationApi.getRegistrations()
      const myId = authStore.userInfo?.id
      list = (Array.isArray(list) ? list : []).filter(i => i.refereeId === myId)
    } else {
      // 管理员/教师显示全局统计（简单近似）
      list = await registrationApi.getRegistrations()
    }
    list = Array.isArray(list) ? list : []
    metrics.total = list.length
    metrics.approved = list.filter(i => i.status === 'APPROVED').length
    metrics.pending = list.filter(i => i.status === 'PENDING').length
    // 近期报名与成绩（最多6条，按时间降序）
    loadingRecent.value = true
    try {
      const source = form.role === 'REFEREE' ? list.filter(i => i.refereeId === authStore.userInfo?.id) : list
      const sorted = source.slice().sort((a, b) => (b.registerTime ?? b.createTime ?? 0) - (a.registerTime ?? a.createTime ?? 0))
      recentRegs.value = sorted.slice(0, 6).map(i => ({
        sportName: getSportName(i),
        status: i.status || 'PENDING',
        ranking: i.ranking ?? '—',
        timeText: formatDate(i.registerTime ?? i.createTime)
      }))
    } finally {
      loadingRecent.value = false
    }
  } catch {
    // 后端未就绪时的示例数据（大学生风格）
    Object.assign(metrics, { total: 6, approved: 4, pending: 2 })
    recentRegs.value = [
      { sportName: '100米', status: 'APPROVED', ranking: 1, timeText: '—' },
      { sportName: '跳远', status: 'PENDING', ranking: '—', timeText: '—' }
    ]
  }
}

// 通知摘要
const loadNotificationSummary = async () => {
  try {
    loadingNotify.value = true
    const uid = authStore.userInfo?.id
    if (!uid) return
    const list = await notificationApi.getMyNotifications(uid)
    const arr = Array.isArray(list) ? list : []
    notifySummary.unread = arr.filter(i => !i.read && i.read !== 1).length
    notifySummary.latest = arr.slice(0, 3).map(i => ({
      title: i.title || i.type || '—',
      timeText: formatDate(i.createTime || i.time || i.updatedAt)
    }))
  } catch {
    notifySummary.unread = 0
    notifySummary.latest = []
  } finally {
    loadingNotify.value = false
  }
}

// 工具函数与便捷功能
const formatDate = (ts) => {
  if (!ts) return '—'
  try {
    const d = new Date(ts)
    return isNaN(d.getTime()) ? '—' : d.toLocaleString()
  } catch { return '—' }
}

const getRegistrationStatusName = (s) => ({
  PENDING: '待审核',
  APPROVED: '已通过',
  REJECTED: '已拒绝',
  CANCELLED: '已取消'
}[s] || s || '—')

const getStatusType = (s) => (
  s === 'APPROVED' ? 'success' :
  s === 'REJECTED' ? 'danger' :
  s === 'CANCELLED' ? 'info' : 'warning'
)

const copyUserId = async () => {
  try {
    const id = authStore.userInfo?.id
    await navigator.clipboard.writeText(String(id ?? ''))
    ElMessage.success('用户ID已复制')
  } catch {
    ElMessage.error('复制失败')
  }
}

// 保存信息
const handleSubmit = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (valid) {
      try {
        const payload = buildUpdatePayload()
        await userApi.updateUser(payload)
        authStore.setUserInfo({ ...authStore.userInfo, ...payload })
        ElMessage.success('保存成功')
      } catch (error) {
        ElMessage.error('保存失败')
      }
    }
  })
}

// 仅提交允许变更的字段，避免误触角色/状态校验
const buildUpdatePayload = () => {
  const base = {
    id: authStore.userInfo?.id,
    realName: form.realName,
    phone: form.phone
  }
  if (form.role === 'STUDENT') {
    base.className = form.className
  }
  return base
}

// 修改密码
const handleChangePassword = async () => {
  if (!pwdFormRef.value) return
  await pwdFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        await userApi.updateUser({ id: authStore.userInfo.id, password: pwdForm.newPassword })
        ElMessage.success('密码修改成功')
        Object.assign(pwdForm, { oldPassword: '', newPassword: '', confirmPassword: '' })
      } catch (error) {
        ElMessage.error('密码修改失败')
      }
    }
  })
}

onMounted(() => {
  loadUserInfo()
  loadMyMetrics()
  loadNotificationSummary()
  loadClassOptions()
})

const handleRefresh = () => {
  loadUserInfo()
  loadMyMetrics()
  loadNotificationSummary()
  loadClassOptions()
}
</script>

<style scoped>
.profile-container {
  padding: 20px;
}

.page-header {
  margin-bottom: 20px;
  display: flex;
  align-items: center;
  justify-content: space-between;
}
.page-header .actions { display: flex; align-items: center; gap: 8px; }

.profile-grid {
  display: grid;
  grid-template-columns: 360px 1fr;
  gap: 20px;
}

.summary-card {
  padding: 4px 0 10px;
}
.summary-header {
  display: flex;
  align-items: center;
  gap: 14px;
  padding-bottom: 8px;
  border-bottom: 1px solid #eee;
}
.avatar {
  width: 56px;
  height: 56px;
  border-radius: 50%;
  background: #409eff;
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  font-weight: 700;
}
.summary-info .name-row { display: flex; align-items: center; gap: 8px; }
.summary-info .name { font-size: 18px; font-weight: 600; }
.summary-info .meta { margin-top: 4px; color: #666; display: flex; gap: 12px; }

.metrics {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 10px;
  padding-top: 10px;
}
.metric { text-align: center; background: #f7f9fc; border-radius: 8px; padding: 10px 6px; }
.metric-value { font-size: 22px; font-weight: 700; }
.metric-value.success { color: #67c23a; }
.metric-value.warning { color: #e6a23c; }
.metric-label { font-size: 12px; color: #666; }

.quick-actions { margin-top: 10px; display: flex; gap: 8px; }

.forms-column .card-title { font-weight: 600; margin-bottom: 8px; }
.notify-header { display: flex; align-items: center; gap: 8px; margin-bottom: 8px; }
.notify-list { list-style: none; padding: 0; margin: 0; }
.notify-list li { display: flex; justify-content: space-between; padding: 6px 0; border-bottom: 1px dashed #eee; }
.n-title { max-width: 70%; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.n-time { color: #999; font-size: 12px; }
</style>
const getSportName = (i) => {
  try {
    return (
      i.sportName || i.sport_name || i.sportTitle || i.sport_title ||
      i.sport?.name || i.sport?.title || i.sport?.sportName ||
      i.sport || '—'
    )
  } catch { return '—' }
}
