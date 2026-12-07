<template>
  <div class="leave-page">
    <el-card shadow="never">
      <template #header><span>请假申请</span></template>
      <el-tabs v-model="activeTab">
        <!-- 申请 -->
        <el-tab-pane label="提交申请" name="apply">
          <el-form :model="form" :rules="rules" ref="formRef" label-width="90px" style="max-width: 520px">
            <el-form-item label="请假类型" prop="leaveType">
              <el-select v-model="form.leaveType" placeholder="请选择">
                <el-option v-for="t in leaveTypes" :key="t.value" :label="t.label" :value="t.value" />
              </el-select>
            </el-form-item>
            <el-form-item label="开始时间" prop="startTime">
              <el-date-picker
                v-model="form.startTime"
                type="datetime"
                value-format="YYYY-MM-DD HH:mm:ss"
                placeholder="选择开始时间"
              />
            </el-form-item>
            <el-form-item label="结束时间" prop="endTime">
              <el-date-picker
                v-model="form.endTime"
                type="datetime"
                value-format="YYYY-MM-DD HH:mm:ss"
                placeholder="选择结束时间"
              />
            </el-form-item>
            <el-form-item label="请假时长">
              <span class="duration">{{ durationText }}</span>
            </el-form-item>
            <el-form-item label="请假原因" prop="reason">
              <el-input v-model="form.reason" type="textarea" :rows="3" maxlength="200" show-word-limit placeholder="请填写请假原因" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="submitting" @click="handleApply">提交申请</el-button>
              <el-button @click="resetForm">重置</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>

        <!-- 我的请假 -->
        <el-tab-pane label="我的请假" name="mine">
          <el-table :data="myLeaves" v-loading="mineLoading" stripe>
            <el-table-column label="类型" width="90">
              <template #default="{ row }">{{ typeLabel(row.leaveType) }}</template>
            </el-table-column>
            <el-table-column prop="startTime" label="开始时间" width="170" />
            <el-table-column prop="endTime" label="结束时间" width="170" />
            <el-table-column prop="duration" label="时长(小时)" width="100" />
            <el-table-column prop="reason" label="原因" show-overflow-tooltip />
            <el-table-column label="状态" width="90">
              <template #default="{ row }">
                <el-tag :type="statusTagType(row.status)" size="small">{{ statusLabel(row.status) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="approveComment" label="审批意见" width="120" show-overflow-tooltip />
            <el-table-column label="操作" width="90">
              <template #default="{ row }">
                <el-button v-if="row.status === 0" type="danger" link @click="handleCancel(row)">撤销</el-button>
              </template>
            </el-table-column>
          </el-table>
          <el-empty v-if="!mineLoading && myLeaves.length === 0" description="暂无请假记录" />
        </el-tab-pane>

        <!-- 审批（主管/管理员） -->
        <el-tab-pane v-if="isManager" label="请假审批" name="approve">
          <el-table :data="pendingLeaves" v-loading="pendingLoading" stripe>
            <el-table-column prop="applicantName" label="申请人" width="100" />
            <el-table-column label="类型" width="90">
              <template #default="{ row }">{{ typeLabel(row.leaveType) }}</template>
            </el-table-column>
            <el-table-column prop="startTime" label="开始时间" width="170" />
            <el-table-column prop="endTime" label="结束时间" width="170" />
            <el-table-column prop="duration" label="时长(小时)" width="100" />
            <el-table-column prop="reason" label="原因" show-overflow-tooltip />
            <el-table-column label="操作" width="170" fixed="right">
              <template #default="{ row }">
                <el-button type="success" size="small" @click="handleApprove(row, true)">通过</el-button>
                <el-button type="danger" size="small" @click="handleApprove(row, false)">驳回</el-button>
              </template>
            </el-table-column>
          </el-table>
          <el-empty v-if="!pendingLoading && pendingLeaves.length === 0" description="暂无待审批的请假单" />
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { applyLeave, getMyLeaves, getPendingLeaves, approveLeave, cancelLeave } from '@/api/leave'
import { useUserStore } from '@/store/user'

const userStore = useUserStore()
const activeTab = ref('apply')
const formRef = ref(null)
const submitting = ref(false)
const mineLoading = ref(false)
const pendingLoading = ref(false)
const myLeaves = ref([])
const pendingLeaves = ref([])

const isManager = computed(() => ['MANAGER', 'ADMIN'].includes(userStore.roleCode))

const leaveTypes = [
  { value: 1, label: '事假' },
  { value: 2, label: '病假' },
  { value: 3, label: '年假' },
  { value: 4, label: '调休' },
  { value: 5, label: '其他' }
]

const form = ref({
  leaveType: 1,
  startTime: '',
  endTime: '',
  reason: ''
})

const rules = {
  leaveType: [{ required: true, message: '请选择请假类型', trigger: 'change' }],
  startTime: [{ required: true, message: '请选择开始时间', trigger: 'change' }],
  endTime: [{ required: true, message: '请选择结束时间', trigger: 'change' }],
  reason: [{ required: true, message: '请填写请假原因', trigger: 'blur' }]
}

const durationText = computed(() => {
  if (form.value.startTime && form.value.endTime) {
    const hours = (new Date(form.value.endTime) - new Date(form.value.startTime)) / 3600000
    return hours > 0 ? `${hours.toFixed(1)} 小时` : '时间无效'
  }
  return '--'
})

const typeLabel = (t) => leaveTypes.find(x => x.value === t)?.label || '其他'
const statusLabel = (s) => ({ 0: '待审批', 1: '已通过', 2: '已驳回', 3: '已撤销' }[s] || '未知')
const statusTagType = (s) => ({ 0: 'warning', 1: 'success', 2: 'danger', 3: 'info' }[s] || 'info')

const loadMine = async () => {
  mineLoading.value = true
  try {
    const res = await getMyLeaves()
    myLeaves.value = res.data || []
  } finally {
    mineLoading.value = false
  }
}

const loadPending = async () => {
  pendingLoading.value = true
  try {
    const res = await getPendingLeaves()
    pendingLeaves.value = res.data || []
  } finally {
    pendingLoading.value = false
  }
}

const handleApply = async () => {
  await formRef.value.validate()
  submitting.value = true
  try {
    const res = await applyLeave(form.value)
    ElMessage.success(res.message || '请假申请已提交')
    resetForm()
    activeTab.value = 'mine'
    loadMine()
  } finally {
    submitting.value = false
  }
}

const resetForm = () => {
  formRef.value?.resetFields()
}

const handleCancel = async (row) => {
  await ElMessageBox.confirm('确定撤销该请假申请吗？', '提示', { type: 'warning' })
  const res = await cancelLeave(row.id)
  ElMessage.success(res.message || '已撤销')
  loadMine()
}

const handleApprove = async (row, pass) => {
  const action = pass ? '通过' : '驳回'
  const { value: comment } = await ElMessageBox.prompt(
    `请输入${action}意见`,
    `${action}审批`,
    { inputPlaceholder: '审批意见（可为空）', confirmButtonText: '确定', cancelButtonText: '取消' }
  )
  const res = await approveLeave(row.id, { pass, comment: comment || '' })
  ElMessage.success(res.message || '审批完成')
  loadPending()
}

onMounted(() => {
  loadMine()
  if (isManager.value) loadPending()
})
</script>

<style scoped>
.duration {
  color: #409eff;
  font-weight: bold;
}
</style>
