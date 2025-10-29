<template>
  <div class="dashboard-container">
    <el-container>
      <!-- 侧边栏 -->
      <el-aside width="250px">
        <div class="sidebar-header">
          <h3>校运会管理系统</h3>
        </div>
        <el-menu
          :default-active="$route.path"
          router
          class="sidebar-menu"
          background-color="#304156"
          text-color="#bfcbd9"
          active-text-color="#409EFF"
        >
          <el-menu-item index="/dashboard/overview">
            <el-icon><DataBoard /></el-icon>
            <span>总览</span>
          </el-menu-item>
          <el-menu-item index="/dashboard/notifications">
            <el-icon><Bell /></el-icon>
            <span>公告通知</span>
          </el-menu-item>
          <el-menu-item index="/dashboard/sports">
            <el-icon><Trophy /></el-icon>
            <span>运动项目管理</span>
          </el-menu-item>
          
          <el-menu-item index="/dashboard/registrations">
            <el-icon><Document /></el-icon>
            <span>报名管理</span>
          </el-menu-item>
          
          <el-menu-item index="/dashboard/analytics">
            <el-icon><TrendCharts /></el-icon>
            <span>数据分析</span>
          </el-menu-item>
          
          <el-menu-item index="/dashboard/classes">
            <el-icon><Histogram /></el-icon>
            <span>班级参与度</span>
          </el-menu-item>
          
          <el-menu-item index="/dashboard/scoreboard">
            <el-icon><Medal /></el-icon>
            <span>成绩榜</span>
          </el-menu-item>
          
          <el-menu-item v-if="userInfo.role === 'ADMIN'" index="/dashboard/users">
            <el-icon><User /></el-icon>
            <span>用户管理</span>
          </el-menu-item>
          
          <el-menu-item index="/dashboard/profile">
            <el-icon><Setting /></el-icon>
            <span>个人中心</span>
          </el-menu-item>
        </el-menu>
      </el-aside>

      <!-- 主内容区 -->
      <el-container>
        <!-- 顶部导航 -->
        <el-header>
          <div class="header-content">
            <div class="header-left">
              <el-breadcrumb separator="/">
                <el-breadcrumb-item :to="{ path: '/dashboard' }">首页</el-breadcrumb-item>
                <el-breadcrumb-item>{{ currentRouteName }}</el-breadcrumb-item>
              </el-breadcrumb>
            </div>
            <div class="header-right">
              <span class="user-info">欢迎，{{ userInfo.realName }} ({{ getRoleName(userInfo.role) }})</span>
              <el-button type="primary" link @click="handleLogout">
                <el-icon><SwitchButton /></el-icon>
                退出登录
              </el-button>
            </div>
          </div>
        </el-header>

        <!-- 内容区域 -->
        <el-main>
          <router-view />
        </el-main>
      </el-container>
    </el-container>
  </div>
</template>

<script setup>
import { computed, onErrorCaptured } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessageBox, ElMessage } from 'element-plus'
import { useAuthStore } from '@/stores/auth'
import { getRoleName } from '@/utils/auth'

const router = useRouter()
const route = useRoute()
const authStore = useAuthStore()

const userInfo = computed(() => authStore.userInfo)

  const currentRouteName = computed(() => {
    const routeMap = {
      'Overview': '总览',
      'Notifications': '公告通知',
      'Sports': '运动项目管理',
      'Registrations': '报名管理',
      'Analytics': '数据分析',
      'Classes': '班级参与度',
      'Scoreboard': '成绩榜',
      'Users': '用户管理',
      'Profile': '个人中心'
    }
    return routeMap[route.name] || '首页'
  })

const handleLogout = async () => {
  try {
    await ElMessageBox.confirm('确定要退出登录吗？', '提示', {
      type: 'warning'
    })
    authStore.logout()
    router.push('/login')
  } catch {
    // 用户取消退出
  }
}

// 捕获子路由页面错误，避免整页白屏
onErrorCaptured((err) => {
  try { ElMessage.error('页面发生错误，已自动恢复') } catch {}
  console.error('Captured error in Dashboard:', err)
  // 阻止错误继续向上冒泡
  return false
})
</script>

<style scoped>
.dashboard-container {
  height: 100vh;
}

.el-container {
  height: 100%;
}

.el-aside {
  background-color: #304156;
}

.sidebar-header {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-bottom: 1px solid #2b3848;
}

.sidebar-header h3 {
  color: #fff;
  margin: 0;
}

.sidebar-menu {
  border: none;
}

.el-header {
  background-color: #fff;
  border-bottom: 1px solid #e6e6e6;
  padding: 0 20px;
}

.header-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
  height: 100%;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 15px;
}

.user-info {
  color: #666;
}

.el-main {
  background-color: #f5f5f5;
  padding: 20px;
}
</style>
