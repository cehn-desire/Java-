<template>
  <div>
    <el-card shadow="never" style="margin-bottom: 16px">
      <template #header>
        <span>欢迎，{{ userStore.realName || userStore.username }}</span>
      </template>
      <p style="color: #666; line-height: 1.8">
        欢迎使用轻量化企业协作办公平台。当前系统骨架已就绪，包含：<br/>
        1. 前端：Vue3 + Vite + Element Plus + Vue Router + Pinia + Axios<br/>
        2. 后端：Spring Boot 3 + MyBatis-Plus + MySQL + Redis + WebSocket + JWT<br/>
        3. 数据库：23 张业务表（见 database/init.sql）<br/>
        后续按开发计划逐模块实现业务功能。
      </p>
    </el-card>

    <el-row :gutter="16">
      <el-col :span="6" v-for="item in stats" :key="item.title">
        <el-card shadow="hover">
          <div class="stat">
            <el-icon :size="32" :color="item.color"><component :is="item.icon" /></el-icon>
            <div>
              <div class="stat-title">{{ item.title }}</div>
              <div class="stat-value">{{ item.value }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { useUserStore } from '@/store/user'

const userStore = useUserStore()

const stats = [
  { title: '今日待办', value: '--', icon: 'List', color: '#409eff' },
  { title: '待我审批', value: '--', icon: 'DocumentChecked', color: '#e6a23c' },
  { title: '未读消息', value: '--', icon: 'Bell', color: '#f56c6c' },
  { title: '本周日程', value: '--', icon: 'Calendar', color: '#67c23a' }
]
</script>

<style scoped>
.stat {
  display: flex;
  align-items: center;
  gap: 12px;
}

.stat-title {
  font-size: 13px;
  color: #999;
}

.stat-value {
  font-size: 20px;
  font-weight: bold;
}
</style>
