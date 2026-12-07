import request from './request'

/**
 * 登录接口
 * @param {Object} data { username, password }
 */
export function login(data) {
  return request.post('/auth/login', data)
}
