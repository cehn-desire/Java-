<template>
  <div class="attendance-page">
    <!-- 打卡卡片 -->
    <el-card shadow="never" class="punch-card">
      <div class="punch-left">
        <div class="clock">{{ nowText }}</div>
        <div class="date-text">{{ dateText }} 星期{{ weekText }}</div>
        <div class="work-time">
          工作时间 {{ todayData.workStart || '--:--' }} - {{ todayData.workEnd || '--:--' }}
        </div>
      </div>
      <div class="punch-right">
        <template v-if="todayData.record">
          <div class="punch-status">
            <el-tag :type="statusTagType(todayData.record.status)" size="large">
              {{ statusText(todayData.record.status) }}
            </el-tag>
          </div>
          <div class="punch-times">
            <div>上班打卡：{{ todayData.record.checkInTime || '未打卡' }}</div>
            <div>下班打卡：{{ todayData.record.checkOutTime || '未打卡' }}</div>
            <div v-if="todayData.record.remark" class="remark">{{ todayData.record.remark }}</div>
          </div>
        </template>
        <template v-else>
          <div class="punch-status">
            <el-tag type="info" size="large">今日未打卡</el-tag>
          </div>
        </template>
        <div class="punch-buttons">
          <el-button
            type="primary"
            size="large"
            :disabled="!canCheckIn"
            :loading="punchLoading"
            @click="handleCheckIn"
          >
            {{ todayData.record?.checkInTime ? '已上班打卡' : '上班打卡' }}
          </el-button>
          <el-button
            type="success"
            size="large"
            :disabled="!canCheckOut"
            :loading="punchLoading"
            @click="handleCheckOut"
          >
            {{ todayData.record?.checkOutTime ? '已下班打卡' : '下班打卡' }}
          </el-button>
        </div>
      </div>
    </el-card>

    <!-- 月度统计 -->
    <el-row :gutter="12" class="stat-row">
      <el-col :span="6" v-for="s in statCards" :key="s.label">
        <el-card shadow="never" class="stat-card">
          <div class="stat-num" :style="{ color: s.color }">{{ s.value }}</div>
          <div class="stat-label">{{ s.label }}</div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 考勤记录 -->
    <el-card shadow="never">
      <template #header>
        <div class="card-header">
          <span>我的考勤记录</span>
          <el-date-picker
            v-model="month"
            type="month"
            value-format="YYYY-MM"
            placeholder="选择月份"
            :clearable="false"
            @change="loadRecords"
          />
        </div>
      </template>
      <el-table :data="records" v-loading="tableLoading" stripe>
        <el-table-column prop="workDate" label="日期" width="130" />
        <el-table-column prop="checkInTime" label="上班打卡" width="180" />
        <el-table-column prop="checkOutTime" label="下班打卡" width="180" />
        <el-table-column label="状态" width="110">
          <template #default="{ row }">
            <el-tag :type="statusTagType(row.status)" size="small">
              {{ statusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" />
      </el-table>
      <el-empty v-if="!tableLoading && records.length === 0" description="本月暂无考勤记录" />
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onBeforeUnmount } from 'vue'
import { ElMessage } from 'element-plus'
import { getToday, checkIn, checkOut, getMyRecords } from '@/api/attendance'

const now = ref(new Date())
const todayData = ref({})
const records = ref([])
const month = ref(new Date().toISOString().slice(0, 7))
const punchLoading = ref(false)
const tableLoading = ref(false)

let timer = null

const nowText = computed(() => {
  const h = String(now.value.getHours()).padStart(2, '0')
  const m = String(now.value.getMinutes()).padStart(2, '0')
  const s = String(now.value.getSeconds()).padStart(2, '0')
  return `${h}:${m}:${s}`
})

const dateText = computed(() => {
  const d = now.value
  return `${d.getFullYear()}年${d.getMonth() + 1}月${d.getDate()}日`
})

const weekText = computed(() => ['日', '一', '二', '三', '四', '五', '六'][now.value.getDay()])

const canCheckIn = computed(() => !todayData.value.record?.checkInTime)
const canCheckOut = computed(
  () => todayData.value.record?.checkInTime && !todayData.value.record?.checkOutTime
)

const statCards = computed(() => {
  const count = (status) => records.value.filter(r => r.status === status).length
  return [
    { label: '正常', value: count(1), color: '#67c23a' },
    { label: '迟到', value: count(2), color: '#e6a23c' },
    { label: '早退', value: count(3), color: '#e6a23c' },
    { label: '缺卡', value: count(4), color: '#f56c6c' }
  ]
})

const statusText = (status) => ({ 1: '正常', 2: '迟到', 3: '早退', 4: '缺卡', 5: '异常' }[status] || '未知')

const statusTagType = (status) => ({ 1: 'success', 2: 'warning', 3: 'warning', 4: 'danger', 5: 'danger' }[status] || 'info')

const loadToday = async () => {
  const res = await getToday()
  todayData.value = res.data || {}
}

const loadRecords = async () => {
  tableLoading.value = true
  try {
    const res = await getMyRecords(month.value)
    records.value = res.data || []
  } finally {
    tableLoading.value = false
  }
}

const handleCheckIn = async () => {
  punchLoading.value = true
  try {
    const res = await checkIn()
    ElMessage.success(res.message || '上班打卡成功')
    await loadToday()
    await loadRecords()
  } finally {
    punchLoading.value = false
  }
}

const handleCheckOut = async () => {
  punchLoading.value = true
  try {
    const res = await checkOut()
    ElMessage.success(res.message || '下班打卡成功')
    await loadToday()
    await loadRecords()
  } finally {
    punchLoading.value = false
  }
}

onMounted(() => {
  loadToday()
  loadRecords()
  timer = setInterval(() => { now.value = new Date() }, 1000)
})

onBeforeUnmount(() => clearInterval(timer))
</script>

<style scoped>
.attendance-page {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.punch-card :deep(.el-card__body) {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 28px 32px;
}

.clock {
  font-size: 44px;
  font-weight: bold;
  color: #303133;
  letter-spacing: 2px;
}

.date-text {
  margin-top: 6px;
  color: #909399;
}

.work-time {
  margin-top: 4px;
  color: #c0c4cc;
  font-size: 13px;
}

.punch-right {
  text-align: right;
}

.punch-status {
  margin-bottom: 10px;
}

.punch-times {
  color: #606266;
  font-size: 14px;
  line-height: 1.8;
}

.remark {
  color: #e6a23c;
}

.punch-buttons {
  margin-top: 14px;
  display: flex;
  gap: 12px;
  justify-content: flex-end;
}

.stat-row {
  margin: 0;
}

.stat-card {
  text-align: center;
}

.stat-num {
  font-size: 30px;
  font-weight: bold;
}

.stat-label {
  color: #909399;
  margin-top: 4px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
