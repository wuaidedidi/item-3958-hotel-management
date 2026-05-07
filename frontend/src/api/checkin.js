import request from '../utils/request'

export function checkIn(data) {
  return request.post('/checkin', data)
}

export function getCheckInPage(params) {
  return request.get('/checkin/page', { params })
}

export function getCurrentCheckIns() {
  return request.get('/checkin/current')
}

export function getCheckInById(id) {
  return request.get(`/checkin/${id}`)
}

export function renewRoom(data) {
  return request.post('/checkin/renew', data)
}

export function calculateRenewal(checkInId, extraDays) {
  return request.get('/checkin/renew/calculate', { params: { checkInId, extraDays } })
}

export function addConsumption(data) {
  return request.post('/checkin/consume', data)
}

export function checkOut(id) {
  return request.post(`/checkin/checkout/${id}`)
}

export function getCheckOutPreview(id) {
  return request.get(`/checkin/checkout/preview/${id}`)
}
