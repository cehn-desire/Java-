import request from './request'

/**
 * 请假 API
 */

/** 提交请假申请 { leaveType, startTime, endTime, reason } */
export function applyLeave(data) {
  return request.post('/leave/apply', data)
}

/** 我的请假列表 */
export function getMyLeaves() {
  return request.get('/leave/my')
}

/** 待审批列表（主管/管理员） */
export function getPendingLeaves() {
  return request.get('/leave/pending')
}

/** 审批请假单 { pass, comment } */
export function approveLeave(id, data) {
  return request.post(`/leave/approve/${id}`, data)
}

/** 撤销请假申请 */
export function cancelLeave(id) {
  return request.post(`/leave/cancel/${id}`)
}
