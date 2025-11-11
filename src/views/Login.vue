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
        <el-tabs v-model="activeTab" class="login-tabs">
          <el-tab-pane label="登录" name="login">
            <div class="login-header">
              <h2>欢迎登录</h2>
              <p>请使用分配的账户登录系统</p>
            </div>

            <el-form :model="form" :rules="rules" ref="loginForm">
              <el-form-item prop="username">
                <el-input
                  ref="usernameInputRef"
                  v-model="form.username"
                  placeholder="用户名"
                  prefix-icon="User"
                  size="large"
                  clearable
                />
              </el-form-item>

              <el-form-item prop="password">
                <el-input
                  v-model="form.password"
                  :type="showPassword ? 'text' : 'password'"
                  placeholder="密码"
                  prefix-icon="Lock"
                  size="large"
                  @keyup.enter="handleLogin"
                  @keyup="handleCapsLock"
                  clearable
                >
                  <template #suffix>
                    <el-icon class="clickable" @click="showPassword = !showPassword">
                      <component :is="showPassword ? 'View' : 'Hide'" />
                    </el-icon>
                  </template>
                </el-input>
                <div v-if="capsLockOn" class="caps-hint">检测到大写锁定已开启</div>
              </el-form-item>

              <div class="form-extras">
                <el-checkbox v-model="rememberMe">记住用户名</el-checkbox>
                <el-link type="primary" :underline="false" @click="activeTab='register'">没有账号？去注册</el-link>
              </div>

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
              <el-space wrap>
                <el-tag size="small" type="danger" class="clickable" @click="fillTest('admin','admin123')">管理员：admin / admin123</el-tag>
                <el-tag size="small" type="warning" class="clickable" @click="fillTest('teacher1','teacher123')">教师：teacher1 / teacher123</el-tag>
                <el-tag size="small" type="success" class="clickable" @click="fillTest('student1','student123')">学生：student1 / student123</el-tag>
                <el-tag size="small" type="primary" class="clickable" @click="fillTest('referee_wangming','ref123')">裁判：referee_wangming / ref123</el-tag>
                <el-tag size="small" type="primary" class="clickable" @click="fillTest('referee_zhangjianguo','ref123')">裁判：referee_zhangjianguo / ref123</el-tag>
              </el-space>
            </div>
          </el-tab-pane>

          <el-tab-pane label="注册" name="register">
            <div class="login-header">
              <h2>创建账户</h2>
              <p>注册为学生账号，完善信息后登录系统</p>
            </div>

            <el-form :model="reg" :rules="regRules" ref="registerForm">
              <el-form-item prop="username">
                <el-input v-model="reg.username" placeholder="用户名" prefix-icon="User" size="large" clearable />
              </el-form-item>
              <el-form-item prop="realName">
                <el-input v-model="reg.realName" placeholder="真实姓名" size="large" clearable />
              </el-form-item>
              <el-form-item prop="gender">
                <el-select v-model="reg.gender" placeholder="选择性别" size="large" clearable style="width: 100%">
                  <el-option label="男子" value="男子" />
                  <el-option label="女子" value="女子" />
                </el-select>
              </el-form-item>
              <el-form-item prop="password">
                <el-input v-model="reg.password" :type="regShowPassword ? 'text':'password'" placeholder="密码" prefix-icon="Lock" size="large" clearable />
              </el-form-item>
              <el-form-item prop="confirm">
                <el-input v-model="reg.confirm" :type="regShowPassword ? 'text':'password'" placeholder="确认密码" size="large" clearable />
              </el-form-item>
              <el-form-item prop="className">
                <el-select v-model="reg.className" placeholder="选择大学班级（可选）" size="large" clearable filterable style="width: 100%">
                  <el-option v-for="cls in classOptions" :key="cls" :label="cls" :value="cls" />
                </el-select>
              </el-form-item>
              <el-form-item prop="phone">
                <el-input v-model="reg.phone" placeholder="手机号" size="large" clearable />
              </el-form-item>

              <div class="form-extras">
                <el-checkbox v-model="regShowPassword">显示密码</el-checkbox>
                <span class="form-note">默认注册为学生角色</span>
              </div>

              <el-form-item>
                <el-button type="primary" size="large" class="login-btn" :loading="loading" @click="handleRegister">注册</el-button>
              </el-form-item>
            </el-form>
          </el-tab-pane>
        </el-tabs>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '@/stores/auth'
import { userApi } from '@/api/user'
import { statisticsApi } from '@/api/statistics'

const router = useRouter()
const authStore = useAuthStore()

const loginForm = ref()
const usernameInputRef = ref()
const loading = ref(false)
const showPassword = ref(false)
const capsLockOn = ref(false)
const rememberMe = ref(localStorage.getItem('rememberMe') === '1')
const activeTab = ref('login')
const regShowPassword = ref(false)
const classOptions = ref([])

const form = reactive({
  username: '',
  password: ''
})

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: ['blur','change'] },
    {
      validator: (_, val, cb) => {
        const v = (val || '').trim()
        if (!v) return cb(new Error('用户名不能为空'))
        if (v.length < 3) return cb(new Error('用户名至少3位'))
        cb()
      },
      trigger: ['blur','change']
    }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: ['blur','change'] },
    {
      validator: (_, val, cb) => {
        const v = (val || '').trim()
        if (!v) return cb(new Error('密码不能为空'))
        if (v.length < 6) return cb(new Error('密码至少6位'))
        cb()
      },
      trigger: ['blur','change']
    }
  ]
}

onMounted(() => {
  // 自动聚焦用户名输入
  try { usernameInputRef.value?.focus?.() } catch {}
  // 回填记住的用户名
  const saved = localStorage.getItem('rememberUsername')
  if (rememberMe.value && saved) form.username = saved
  // 预加载班级下拉选项
  loadClassOptions()
})

const handleCapsLock = (e) => {
  try { capsLockOn.value = !!e.getModifierState && e.getModifierState('CapsLock') } catch { capsLockOn.value = false }
}

const fillTest = (u, p) => {
  form.username = u
  form.password = p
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
        // 错误提示由拦截器统一处理（含网络错误、字符串消息）；登录401已在拦截器内特殊处理，不会重定向
      } finally {
        loading.value = false
        // 记住用户名
        if (rememberMe.value) {
          localStorage.setItem('rememberMe', '1')
          localStorage.setItem('rememberUsername', form.username)
        } else {
          localStorage.removeItem('rememberMe')
          localStorage.removeItem('rememberUsername')
        }
      }
    }
  })
}

// 注册表单
const registerForm = ref()
const reg = reactive({ username: '', realName: '', gender: '', password: '', confirm: '', className: '', phone: '' })
const regRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: ['blur','change'] },
    { min: 3, message: '用户名至少3位', trigger: ['blur','change'] }
  ],
  realName: [
    { required: true, message: '请输入真实姓名', trigger: ['blur','change'] }
  ],
  gender: [
    { required: true, message: '请选择性别', trigger: ['blur','change'] }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: ['blur','change'] },
    { min: 6, message: '密码至少6位', trigger: ['blur','change'] }
  ],
  confirm: [
    { required: true, message: '请确认密码', trigger: ['blur','change'] },
    {
      validator: (_, val, cb) => {
        if (!val) return cb(new Error('请确认密码'))
        if (val !== reg.password) return cb(new Error('两次输入的密码不一致'))
        cb()
      },
      trigger: ['blur','change']
    }
  ]
}

const handleRegister = async () => {
  if (!registerForm.value) return
  await registerForm.value.validate(async (valid) => {
    if (!valid) return
    loading.value = true
    try {
      // 默认学生角色
      const payload = {
        username: reg.username.trim(),
        password: reg.password,
        role: 'STUDENT',
        realName: reg.realName.trim(),
        gender: reg.gender,
        className: reg.className?.trim() || undefined,
        phone: reg.phone?.trim() || undefined
      }
      await userApi.register(payload)
      ElMessage.success('注册成功，请使用新账号登录')
      // 回填用户名并切换到登录选项卡
      form.username = reg.username
      activeTab.value = 'login'
    } catch (e) {
      // 错误由拦截器统一提示
    } finally {
      loading.value = false
    }
  })
}

const loadClassOptions = async () => {
  try {
    const res = await statisticsApi.getClassParticipationStats()
    const list = Array.isArray(res) ? res : (res?.items || [])
    const names = Array.from(new Set(list.map(i => sanitizeLabel(i.className || i.name || '')).filter(Boolean)))
    classOptions.value = names
  } catch (e) {
    // 后端不可用时提供常见班级列表
    classOptions.value = ['高三(1)班','高三(2)班','高二(1)班','高二(2)班','高一(1)班','高一(2)班']
  }
}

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
  grid-template-columns: minmax(0,1fr);
  gap: 20px;
  padding: 56px 20px;
  max-width: 820px;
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
  backdrop-filter: saturate(180%) blur(18px);
  background: rgba(255,255,255,0.10);
  border: 1px solid rgba(255,255,255,0.16);
  color: #e5e7eb;
  width: 640px;
  max-width: 96vw;
  box-sizing: border-box;
  margin: 0 auto;
  box-shadow: 0 10px 24px rgba(0,0,0,0.25);
  border-radius: 14px;
}
.login-tabs :deep(.el-tabs__nav-wrap) { justify-content: center; }
.ghost { background: transparent; border-color: rgba(255,255,255,0.3); color: #e5e7eb; }
.login-header { text-align: center; margin-bottom: 24px; }
.login-header h2 { margin: 0 0 8px; font-weight: 600; }
.login-header p { margin: 0; font-size: 12px; opacity: 0.8; }
.login-btn { width: 100%; }
.login-tips { margin-top: 14px; font-size: 12px; opacity: 0.85; }
.login-tips p { margin: 4px 0; }

.form-extras {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin: -8px 0 8px;
}
.caps-hint {
  margin-top: 6px;
  font-size: 12px;
  color: #f59e0b;
}
.clickable { cursor: pointer; }
</style>
