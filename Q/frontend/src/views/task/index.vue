<template>
  <div class="task-page">
    <el-card shadow="never">
      <!-- 筛选栏 -->
      <div class="toolbar">
        <el-radio-group v-model="statusFilter" @change="loadTasks">
          <el-radio-button :value="null">全部</el-radio-button>
          <el-radio-button :value="0">待开始</el-radio-button>
          <el-radio-button :value="1">进行中</el-radio-button>
          <el-radio-button :value="2">已完成</el-radio-button>
          <el-radio-button :value="3">已逾期</el-radio-button>
        </el-radio-group>
        <el-button type="primary" @click="openCreate">+ 新建任务</el-button>
      </div>

      <!-- 任务表格 -->
      <el-table :data="tasks" v-loading="loading" stripe>
        <el-table-column prop="title" label="任务标题" min-width="180" show-overflow-tooltip>
          <template #default="{ row }">
            <el-link type="primary" @click="openDetail(row)">{{ row.title }}</el-link>
          </template>
        </el-table-column>
        <el-table-column label="优先级" width="90">
          <template #default="{ row }">
            <el-tag :type="priorityTagType(row.priority)" size="small">{{ priorityLabel(row.priority) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="assigneeName" label="负责人" width="100" />
        <el-table-column prop="creatorName" label="创建人" width="100" />
        <el-table-column label="进度" width="150">
          <template #default="{ row }">
            <el-progress :percentage="row.progress || 0" :stroke-width="10" />
          </template>
        </el-table-column>
        <el-table-column prop="deadline" label="截止日期" width="110" />
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="statusTagType(row.status)" size="small">{{ statusLabel(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="140" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="openDetail(row)">详情</el-button>
            <el-button v-if="isCreator(row)" type="danger" link @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-if="!loading && tasks.length === 0" description="暂无任务，点击右上角新建" />
    </el-card>

    <!-- 新建任务对话框 -->
    <el-dialog v-model="createVisible" title="新建任务" width="520px">
      <el-form :model="createForm" :rules="createRules" ref="createFormRef" label-width="80px">
        <el-form-item label="标题" prop="title">
          <el-input v-model="createForm.title" maxlength="100" placeholder="任务标题" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="createForm.description" type="textarea" :rows="3" placeholder="任务描述（可选）" />
        </el-form-item>
        <el-form-item label="负责人" prop="assigneeId">
          <el-select v-model="createForm.assigneeId" placeholder="选择负责人" style="width: 100%">
            <el-option v-for="u in users" :key="u.id" :label="`${u.realName}（${u.username}）`" :value="u.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="优先级">
          <el-radio-group v-model="createForm.priority">
            <el-radio :value="1">低</el-radio>
            <el-radio :value="2">中</el-radio>
            <el-radio :value="3">高</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="截止日期">
          <el-date-picker v-model="createForm.deadline" type="date" value-format="YYYY-MM-DD" placeholder="截止日期" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="createVisible = false">取消</el-button>
        <el-button type="primary" :loading="creating" @click="handleCreate">创建</el-button>
      </template>
    </el-dialog>

    <!-- 任务详情抽屉 -->
    <el-drawer v-model="detailVisible" :title="detail.task?.title || '任务详情'" size="520px">
      <template v-if="detail.task">
        <el-descriptions :column="1" border size="small">
          <el-descriptions-item label="描述">{{ detail.task.description || '无' }}</el-descriptions-item>
          <el-descriptions-item label="创建人">{{ detail.task.creatorName }}</el-descriptions-item>
          <el-descriptions-item label="负责人">{{ detail.task.assigneeName }}</el-descriptions-item>
          <el-descriptions-item label="优先级">
            <el-tag :type="priorityTagType(detail.task.priority)" size="small">{{ priorityLabel(detail.task.priority) }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="截止日期">{{ detail.task.deadline || '未设置' }}</el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="statusTagType(detail.task.status)" size="small">{{ statusLabel(detail.task.status) }}</el-tag>
          </el-descriptions-item>
        </el-descriptions>

        <!-- 负责人进度反馈 -->
        <div v-if="isAssignee(detail.task)" class="section">
          <div class="section-title">进度反馈</div>
          <div class="progress-row">
            <el-slider v-model="progressValue" :step="10" show-input style="flex: 1; margin-right: 12px" />
            <el-input v-model="progressContent" placeholder="进度说明（可选）" style="width: 200px" />
            <el-button type="primary" :loading="updating" @click="handleProgress">提交</el-button>
          </div>
        </div>

        <!-- 创建人快捷操作 -->
        <div v-if="isCreator(detail.task)" class="section">
          <div class="section-title">管理操作</div>
          <el-button type="warning" size="small" @click="quickSet(detail.task, 0)">置为待开始</el-button>
          <el-button type="primary" size="small" @click="quickSet(detail.task, 1)">置为进行中</el-button>
          <el-button type="success" size="small" @click="quickSet(detail.task, 2)">标记完成</el-button>
        </div>

        <!-- 进度日志 -->
        <div class="section">
          <div class="section-title">进度日志</div>
          <el-timeline v-if="detail.progressLogs?.length">
            <el-timeline-item
              v-for="log in detail.progressLogs"
              :key="log.id"
              :timestamp="log.createTime"
            >
              <b>{{ log.userName }}</b>：进度 {{ log.progress }}%
              <div v-if="log.content" class="log-content">{{ log.content }}</div>
            </el-timeline-item>
          </el-timeline>
          <el-empty v-else description="暂无进度日志" :image-size="60" />
        </div>

        <!-- 评论 -->
        <div class="section">
          <div class="section-title">评论</div>
          <div v-for="c in detail.comments" :key="c.id" class="comment-item">
            <div class="comment-head">
              <b>{{ c.userName }}</b>
              <span class="comment-time">{{ c.createTime }}</span>
            </div>
            <div class="comment-body">{{ c.content }}</div>
          </div>
          <el-empty v-if="!detail.comments?.length" description="暂无评论" :image-size="60" />
          <div class="comment-input">
            <el-input v-model="commentText" placeholder="发表评论…" maxlength="500" @keyup.enter="handleComment" />
            <el-button type="primary" :loading="commenting" @click="handleComment">发送</el-button>
          </div>
        </div>
      </template>
    </el-drawer>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getMyTasks, createTask, getTaskDetail, updateTask, deleteTask, addComment, updateProgress } from '@/api/task'
import { getUserList } from '@/api/user'
import { useUserStore } from '@/store/user'

const userStore = useUserStore()

const tasks = ref([])
const users = ref([])
const loading = ref(false)
const statusFilter = ref(null)

const createVisible = ref(false)
const creating = ref(false)
const createFormRef = ref(null)
const createForm = ref({ title: '', description: '', assigneeId: null, priority: 2, deadline: '' })
const createRules = {
  title: [{ required: true, message: '请输入任务标题', trigger: 'blur' }],
  assigneeId: [{ required: true, message: '请选择负责人', trigger: 'change' }]
}

const detailVisible = ref(false)
const detail = ref({})
const commentText = ref('')
const commenting = ref(false)
const progressValue = ref(0)
const progressContent = ref('')
const updating = ref(false)

const priorityLabel = (p) => ({ 1: '低', 2: '中', 3: '高' }[p] || '中')
const priorityTagType = (p) => ({ 1: 'info', 2: 'warning', 3: 'danger' }[p] || 'warning')
const statusLabel = (s) => ({ 0: '待开始', 1: '进行中', 2: '已完成', 3: '已逾期' }[s] || '未知')
const statusTagType = (s) => ({ 0: 'info', 1: 'primary', 2: 'success', 3: 'danger' }[s] || 'info')

const isCreator = (task) => task.creatorId === Number(userStore.userId)
const isAssignee = (task) => task.assigneeId === Number(userStore.userId)

const loadTasks = async () => {
  loading.value = true
  try {
    const res = await getMyTasks(statusFilter.value)
    tasks.value = res.data || []
  } finally {
    loading.value = false
  }
}

const loadUsers = async () => {
  const res = await getUserList()
  users.value = res.data || []
}

const openCreate = () => {
  createForm.value = { title: '', description: '', assigneeId: null, priority: 2, deadline: '' }
  createVisible.value = true
}

const handleCreate = async () => {
  await createFormRef.value.validate()
  creating.value = true
  try {
    const res = await createTask(createForm.value)
    ElMessage.success(res.message || '任务创建成功')
    createVisible.value = false
    loadTasks()
  } finally {
    creating.value = false
  }
}

const openDetail = async (row) => {
  detailVisible.value = true
  detail.value = {}
  const res = await getTaskDetail(row.id)
  detail.value = res.data || {}
  progressValue.value = detail.value.task?.progress || 0
}

const handleDelete = async (row) => {
  await ElMessageBox.confirm(`确定删除任务「${row.title}」吗？`, '提示', { type: 'warning' })
  const res = await deleteTask(row.id)
  ElMessage.success(res.message || '任务已删除')
  loadTasks()
}

const handleComment = async () => {
  const content = commentText.value.trim()
  if (!content) return
  commenting.value = true
  try {
    await addComment(detail.value.task.id, content)
    commentText.value = ''
    const res = await getTaskDetail(detail.value.task.id)
    detail.value = res.data || {}
  } finally {
    commenting.value = false
  }
}

const handleProgress = async () => {
  updating.value = true
  try {
    const res = await updateProgress(detail.value.task.id, progressValue.value, progressContent.value)
    ElMessage.success(res.message || '进度已更新')
    progressContent.value = ''
    const d = await getTaskDetail(detail.value.task.id)
    detail.value = d.data || {}
    loadTasks()
  } finally {
    updating.value = false
  }
}

const quickSet = async (task, status) => {
  const res = await updateTask(task.id, { status })
  ElMessage.success(res.message || '状态已更新')
  const d = await getTaskDetail(task.id)
  detail.value = d.data || {}
  loadTasks()
}

onMounted(() => {
  loadTasks()
  loadUsers()
})
</script>

<style scoped>
.toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 14px;
}

.section {
  margin-top: 20px;
  border-top: 1px solid #ebeef5;
  padding-top: 14px;
}

.section-title {
  font-weight: bold;
  margin-bottom: 10px;
}

.progress-row {
  display: flex;
  align-items: center;
}

.comment-item {
  padding: 8px 0;
  border-bottom: 1px dashed #ebeef5;
}

.comment-head {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.comment-time {
  color: #c0c4cc;
  font-size: 12px;
}

.comment-body {
  color: #606266;
  margin-top: 4px;
}

.comment-input {
  display: flex;
  gap: 8px;
  margin-top: 10px;
}

.log-content {
  color: #909399;
  font-size: 13px;
}
</style>
