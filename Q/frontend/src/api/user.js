import request from './request'

/**
 * 用户 API
 */

/** 用户列表（用于任务指派、通讯录等） */
export function getUserList() {
  return request.get('/user/list')
}
