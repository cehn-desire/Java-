import request from './request'

/**
 * 考勤 API
 */

/** 今日打卡状态（含系统考勤时间配置） */
export function getToday() {
  return request.get('/attendance/today')
}

/** 上班打卡 */
export function checkIn() {
  return request.post('/attendance/check-in')
}

/** 下班打卡 */
export function checkOut() {
  return request.post('/attendance/check-out')
}

/** 个人月考勤记录 */
export function getMyRecords(month) {
  return request.get('/attendance/my', { params: { month } })
}
