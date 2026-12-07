import request from './request'

/**
 * 任务 API
 */

/** 我的任务列表（status 可选：0待开始 1进行中 2已完成 3已逾期） */
export function getMyTasks(status) {
  return request.get('/task/my', { params: status !== undefined && status !== null ? { status } : {} })
}

/** 创建任务 { title, description, assigneeId, priority, startDate, deadline } */
export function createTask(data) {
  return request.post('/task/create', data)
}

/** 任务详情（含评论与进度日志） */
export function getTaskDetail(id) {
  return request.get(`/task/${id}`)
}

/** 更新任务 */
export function updateTask(id, data) {
  return request.put(`/task/${id}`, data)
}

/** 删除任务（仅创建人） */
export function deleteTask(id) {
  return request.delete(`/task/${id}`)
}

/** 发表评论 */
export function addComment(id, content) {
  return request.post(`/task/${id}/comment`, { content })
}

/** 更新进度（仅负责人） */
export function updateProgress(id, progress, content) {
  return request.post(`/task/${id}/progress`, { progress, content })
}
