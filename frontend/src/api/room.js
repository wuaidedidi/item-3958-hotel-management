import request from '../utils/request'

export function getRoomPage(params) {
  return request.get('/room/page', { params })
}

export function getAvailableRooms(roomTypeId) {
  return request.get('/room/available', { params: { roomTypeId } })
}

export function getRoomById(id) {
  return request.get(`/room/${id}`)
}

export function addRoom(data) {
  return request.post('/room', data)
}

export function updateRoom(id, data) {
  return request.put(`/room/${id}`, data)
}

export function deleteRoom(id) {
  return request.delete(`/room/${id}`)
}
