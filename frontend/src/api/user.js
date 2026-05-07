import request from '../utils/request'

export function getUserPage(params) {
  return request.get('/user/page', { params })
}

export function getUserById(id) {
  return request.get(`/user/${id}`)
}

export function updateUser(id, data) {
  return request.put(`/user/${id}`, data)
}

export function changePassword(id, data) {
  return request.put(`/user/${id}/password`, data)
}

export function deleteUser(id) {
  return request.delete(`/user/${id}`)
}
