<template>
  <div class="users-container">
    <div class="page-header">
      <h2>用户管理</h2>
      <el-button type="primary" @click="handleAdd">
        <el-icon><Plus /></el-icon>
        新增用户
      </el-button>
    </div>

    <!-- 摘要与角色筛选 -->
    <el-row :gutter="16" class="metrics-row">
      <el-col :span="6">
        <el-card class="metric-card"><div class="card-title">用户总数</div><div class="stat-number">{{ metrics.total }}</div></el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="metric-card"><div class="card-title">管理员</div><div class="stat-number">{{ metrics.admin }}</div></el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="metric-card"><div class="card-title">教师</div><div class="stat-number">{{ metrics.teacher }}</div></el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="metric-card"><div class="card-title">学生</div><div class="stat-number">{{ metrics.student }}</div></el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="metric-card"><div class="card-title">裁判</div><div class="stat-number">{{ metrics.referee }}</div></el-card>
      </el-col>
    </el-row>

    <el-card class="filter-card">
      <div class="filter-bar">
        <span class="text-muted">按角色筛选：</span>
        <el-radio-group v-model="roleFilter" size="small">
          <el-radio-button label="">全部</el-radio-button>
          <el-radio-button label="ADMIN">管理员</el-radio-button>
          <el-radio-button label="TEACHER">教师</el-radio-button>
          <el-radio-button label="STUDENT">学生</el-radio-button>
          <el-radio-button label="REFEREE">裁判</el-radio-button>
        </el-radio-group>
      </div>
    </el-card>

    <!-- 用户列表 -->
    <el-card>
      <el-table :data="filteredUsers" v-loading="loading">
        <el-table-column prop="username" label="用户名" />
        <el-table-column prop="realName" label="真实姓名" />
        <el-table-column prop="role" label="角色">
          <template #default="{ row }">
            <el-tag :type="getRoleType(row.role)">
              {{ getRoleName(row.role) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="gender" label="性别">
          <template #default="{ row }">
            <el-tag type="primary">{{ row.gender || '—' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="className" label="大学班级" />
        <el-table-column prop="phone" label="手机号" />
        <el-table-column label="状态">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">
              {{ row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" />
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="handleEdit(row)">
              编辑
            </el-button>
            <el-button type="danger" size="small" @click="handleDelete(row)">
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 新增/编辑对话框 -->
    <el-dialog :title="dialogTitle" v-model="dialogVisible" width="500px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" />
        </el-form-item>
        <el-form-item label="密码" prop="password" v-if="!isEdit">
          <el-input v-model="form.password" type="password" />
        </el-form-item>
        <el-form-item label="真实姓名" prop="realName">
          <el-input v-model="form.realName" />
        </el-form-item>
        <el-form-item label="角色" prop="role">
          <el-select v-model="form.role" :disabled="isSelfAdmin">
            <el-option label="管理员" value="ADMIN" />
            <el-option label="教师" value="TEACHER" />
            <el-option label="学生" value="STUDENT" />
            <el-option label="裁判" value="REFEREE" />
          </el-select>
        </el-form-item>
        <el-form-item label="性别" prop="gender" v-if="form.role === 'STUDENT'">
          <el-select v-model="form.gender" placeholder="请选择性别">
            <el-option label="男子" value="男子" />
            <el-option label="女子" value="女子" />
          </el-select>
        </el-form-item>
        <el-form-item label="大学班级" prop="className" v-if="form.role === 'STUDENT'">
          <el-select v-model="form.className" placeholder="请选择班级" filterable>
            <el-option v-for="cls in classOptions" :key="cls" :label="cls" :value="cls" />
          </el-select>
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="form.phone" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-switch
            v-model="form.status"
            :active-value="1"
            :inactive-value="0"
            :disabled="isSelfAdmin"
          />
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { userApi } from '@/api/user'
import { getRoleName } from '@/utils/auth'
import { useAuthStore } from '@/stores/auth'

const loading = ref(false)
const usersList = ref([])
const dialogVisible = ref(false)
const formRef = ref()
const isEdit = ref(false)
const authStore = useAuthStore()
const currentUser = computed(() => authStore.userInfo || {})

const form = reactive({
  username: '',
  password: '',
  realName: '',
  role: 'STUDENT',
  gender: '',
  className: '',
  phone: '',
  status: 1
})

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
  realName: [{ required: true, message: '请输入真实姓名', trigger: 'blur' }],
  role: [{ required: true, message: '请选择角色', trigger: 'change' }],
  gender: [{ validator: (_rule, value, callback) => {
    // 学生必须选择性别
    if (form.role === 'STUDENT' && !value) {
      callback(new Error('请选择性别'))
    } else {
      callback()
    }
  }, trigger: 'change' }],
  phone: [{ required: true, message: '请输入手机号', trigger: 'blur' }]
}

const dialogTitle = computed(() => isEdit.value ? '编辑用户' : '新增用户')
const isSelfAdmin = computed(() => {
  try {
    return isEdit.value && String(form.id) === String(currentUser.value.id) && currentUser.value.role === 'ADMIN'
  } catch { return false }
})

const classOptions = computed(() => {
  const list = Array.isArray(usersList.value) ? usersList.value : []
  return Array.from(new Set(list.map(u => u.className).filter(Boolean)))
})

// 摘要与筛选
const metrics = computed(() => {
  const list = Array.isArray(usersList.value) ? usersList.value : []
  return {
    total: list.length,
    admin: list.filter(u => u.role === 'ADMIN').length,
    teacher: list.filter(u => u.role === 'TEACHER').length,
    student: list.filter(u => u.role === 'STUDENT').length,
    referee: list.filter(u => u.role === 'REFEREE').length,
    enabled: list.filter(u => u.status === 1).length
  }
})

const roleFilter = ref('')
const filteredUsers = computed(() => {
  const list = Array.isArray(usersList.value) ? usersList.value : []
  return roleFilter.value ? list.filter(u => u.role === roleFilter.value) : list
})

const getRoleType = (role) => {
  const typeMap = {
    'ADMIN': 'danger',
    'TEACHER': 'warning',
    'STUDENT': 'success',
    'REFEREE': 'primary'
  }
  return typeMap[role] || 'info'
}

// 获取用户列表
const fetchUsers = async () => {
  loading.value = true
  try {
    const response = await userApi.getUsers()
    usersList.value = response
  } catch (error) {
    ElMessage.error('获取用户列表失败')
  } finally {
    loading.value = false
  }
}

// 新增
const handleAdd = () => {
  isEdit.value = false
  Object.assign(form, {
    username: '',
    password: '',
    realName: '',
    role: 'STUDENT',
    gender: '',
    className: '',
    phone: '',
    status: 1
  })
  dialogVisible.value = true
}

// 编辑
const handleEdit = (row) => {
  isEdit.value = true
  Object.assign(form, { ...row })
  dialogVisible.value = true
}

// 删除
const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要删除用户"${row.realName}"吗？`, '提示', {
      type: 'warning'
    })
    await userApi.deleteUser(row.id)
    ElMessage.success('删除成功')
    fetchUsers()
  } catch {
    // 用户取消删除
  }
}

// 提交表单
const handleSubmit = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (valid) {
      try {
        if (isEdit.value) {
          await userApi.updateUser(form)
          ElMessage.success('更新成功')
        } else {
          await userApi.register(form)
          ElMessage.success('新增成功')
        }
        dialogVisible.value = false
        fetchUsers()
      } catch (error) {
        ElMessage.error(isEdit.value ? '更新失败' : '新增失败')
      }
    }
  })
}

// 监听角色变化，如果是学生才显示班级字段
watch(() => form.role, (newRole) => {
  if (newRole !== 'STUDENT') {
    form.className = ''
    form.gender = ''
  }
})

onMounted(() => {
  fetchUsers()
})
</script>

<style scoped>
.users-container {
  padding: 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.metrics-row { margin-bottom: 16px; }
.metric-card { box-shadow: var(--card-shadow); border-radius: var(--card-radius); }
.stat-number { font-size: 22px; font-weight: 700; color: #303133; }
.filter-card { margin-bottom: 16px; }
.filter-bar { display: flex; align-items: center; gap: 12px; }
.text-muted { color: var(--text-secondary); }
</style>
