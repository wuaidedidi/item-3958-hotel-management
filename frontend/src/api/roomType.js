import request from '../utils/request'

export function getRoomTypePage(params) {
  return request.get('/room-type/page', { params })
}

export function getRoomTypeList() {
  return request.get('/room-type/list')
}

export function getRoomTypeById(id) {
  return request.get(`/room-type/${id}`)
}

export function addRoomType(data) {
  return request.post('/room-type', data)
}

export function updateRoomType(id, data) {
  return request.put(`/room-type/${id}`, data)
}

export function deleteRoomType(id) {
  return request.delete(`/room-type/${id}`)
}
