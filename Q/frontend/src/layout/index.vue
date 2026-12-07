<template>
  <el-container class="layout">
    <!-- 侧边栏 -->
    <el-aside width="220px" class="aside">
      <div class="logo">
        <el-icon size="22"><OfficeBuilding /></el-icon>
        <span>协作办公平台</span>
      </div>
      <el-menu
        :default-active="$route.path"
        router
        background-color="#001529"
        text-color="#a6adb4"
        active-text-color="#ffffff"
      >
        <el-menu-item v-for="item in menus" :key="item.path" :index="item.path">
          <el-icon><component :is="item.icon" /></el-icon>
          <span>{{ item.title }}</span>
        </el-menu-item>
      </el-menu>
    </el-aside>

    <el-container>
      <!-- 顶栏 -->
      <el-header class="header">
        <div class="header-title">{{ $route.meta.title }}</div>
        <el-dropdown @command="handleCommand">
          <span class="user-info">
            <el-avatar :size="30" style="background: #409eff">{{ userStore.realName?.charAt(0) || 'U' }}</el-avatar>
            <span class="user-name">{{ userStore.realName || userStore.username }}</span>
            <el-tag size="small" style="margin-left: 6px">{{ roleName }}</el-tag>
            <el-icon><ArrowDown /></el-icon>
          </span>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="logout">退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </el-header>

      <!-- 内容区 -->
      <el-main class="main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'

const router = useRouter()
const userStore = useUserStore()

// 全部菜单（按角色过滤）
const allMenus = [
  { path: '/dashboard', title: '工作台', icon: 'HomeFilled' },
  { path: '/attendance', title: '考勤管理', icon: 'Clock' },
  { path: '/attendance/leave', title: '请假申请', icon: 'Tickets' },
  { path: '/task', title: '任务协作', icon: 'List' },
  { path: '/approval', title: '审批中心', icon: 'DocumentChecked' },
  { path: '/notice', title: '公告管理', icon: 'Bell' },
  { path: '/contacts', title: '通讯录', icon: 'User' },
  { path: '/report', title: '日报周报', icon: 'EditPen' },
  { path: '/schedule', title: '日程管理', icon: 'Calendar' },
  { path: '/statistics', title: '数据统计', icon: 'DataAnalysis', roles: ['MANAGER', 'ADMIN'] },
  { path: '/system', title: '系统管理', icon: 'Setting', roles: ['ADMIN'] }
]

const menus = computed(() =>
  allMenus.filter(m => !m.roles || m.roles.includes(userStore.roleCode))
)

const roleName = computed(() => ({
  EMPLOYEE: '普通员工',
  MANAGER: '部门主管',
  ADMIN: '系统管理员'
}[userStore.roleCode] || '普通员工'))

const handleCommand = (command) => {
  if (command === 'logout') {
    userStore.logout()
    router.push('/login')
  }
}
</script>

<style scoped>
.layout {
  height: 100%;
}

.aside {
  background-color: #001529;
}

.logo {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  color: #fff;
  font-size: 16px;
  font-weight: bold;
}

.aside :deep(.el-menu) {
  border-right: none;
}

.header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  border-bottom: 1px solid #e8e8e8;
  background: #fff;
}

.header-title {
  font-size: 16px;
  font-weight: bold;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 6px;
  cursor: pointer;
  outline: none;
}

.user-name {
  font-size: 14px;
}

.main {
  background: #f5f7fa;
}
</style>
