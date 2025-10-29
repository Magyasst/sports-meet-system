<template>
  <div class="login-container">
    <div class="bg-decor" />
    <div class="login-wrapper">
      <div class="brand">
        <el-icon class="brand-icon"><Trophy /></el-icon>
        <div class="brand-text">
          <h1>校运会管理系统</h1>
          <p>Sports Meet Management</p>
        </div>
      </div>

      <el-card class="login-card" shadow="always">
        <div class="login-header">
          <h2>欢迎登录</h2>
          <p>请使用分配的账户登录系统</p>
        </div>
        
        <el-form :model="form" :rules="rules" ref="loginForm">
          <el-form-item prop="username">
            <el-input
              v-model="form.username"
              placeholder="用户名"
              prefix-icon="User"
              size="large"
            />
          </el-form-item>
          
          <el-form-item prop="password">
            <el-input
              v-model="form.password"
              type="password"
              placeholder="密码"
              prefix-icon="Lock"
              size="large"
              @keyup.enter="handleLogin"
            />
          </el-form-item>
          
          <el-form-item>
            <el-button
              type="primary"
              size="large"
              class="login-btn"
              :loading="loading"
              @click="handleLogin"
            >
              登录
            </el-button>
          </el-form-item>
        </el-form>
        
        <div class="login-tips">
          <p>测试账号：</p>
          <p>管理员 - admin / admin123</p>
          <p>教师 - teacher1 / teacher123</p>
          <p>学生 - student1 / student123</p>
        </div>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '@/stores/auth'
import { userApi } from '@/api/user'

const router = useRouter()
const authStore = useAuthStore()

const loginForm = ref()
const loading = ref(false)

const form = reactive({
  username: '',
  password: ''
})

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' }
  ]
}

const handleLogin = async () => {
  if (!loginForm.value) return
  
  await loginForm.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        const res = await userApi.login(form)
        // 兼容两种返回格式：{ token, user } 或 直接返回用户对象
        if (res && res.token && res.user) {
          authStore.setUserInfo(res.user)
          authStore.setToken(res.token)
          ElMessage.success('登录成功')
          router.push('/dashboard')
        } else if (res && res.id && res.username) {
          // 后端仍返回用户对象的兼容处理：使用临时token，后端未校验JWT也可正常请求
          authStore.setUserInfo(res)
          authStore.setToken('dev-token-' + Date.now())
          ElMessage.success('登录成功')
          router.push('/dashboard')
        } else {
          ElMessage.error('登录失败：响应格式不正确')
        }
      } catch (error) {
        const msg = error?.response?.data || '登录失败，请检查用户名和密码'
        ElMessage.error(typeof msg === 'string' ? msg : '登录失败')
      } finally {
        loading.value = false
      }
    }
  })
}
</script>

<style scoped>
.login-container {
  position: relative;
  min-height: 100vh;
  background: radial-gradient(1200px 600px at 10% 10%, rgba(64,158,255,0.35), transparent 60%),
              radial-gradient(1000px 700px at 90% 10%, rgba(118,75,162,0.35), transparent 60%),
              linear-gradient(135deg, #1f2937 0%, #0f172a 100%);
}
.bg-decor {
  position: absolute;
  inset: 0;
  background-image: linear-gradient(0deg, rgba(255,255,255,0.08) 1px, transparent 1px),
                    linear-gradient(90deg, rgba(255,255,255,0.06) 1px, transparent 1px);
  background-size: 24px 24px;
  pointer-events: none;
}
.login-wrapper {
  position: relative;
  display: grid;
  grid-template-columns: 1fr;
  gap: 24px;
  padding: 48px 24px;
  max-width: 980px;
  margin: 0 auto;
}
.brand {
  display: flex;
  align-items: center;
  gap: 14px;
  color: #e5e7eb;
}
.brand-icon { font-size: 28px; color: #93c5fd; }
.brand-text h1 { margin: 0; font-size: 24px; font-weight: 700; }
.brand-text p { margin: 2px 0 0; font-size: 12px; opacity: 0.8; }

.login-card {
  backdrop-filter: saturate(180%) blur(14px);
  background: rgba(255,255,255,0.08);
  border: 1px solid rgba(255,255,255,0.1);
  color: #e5e7eb;
  max-width: 520px;
  margin: 0 auto;
}
.login-header { text-align: center; margin-bottom: 24px; }
.login-header h2 { margin: 0 0 8px; font-weight: 600; }
.login-header p { margin: 0; font-size: 12px; opacity: 0.8; }
.login-btn { width: 100%; }
.login-tips { margin-top: 14px; font-size: 12px; opacity: 0.85; }
.login-tips p { margin: 4px 0; }
</style>
