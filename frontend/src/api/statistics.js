import request from '../utils/request'

export function getDashboard() {
  return request.get('/statistics/dashboard')
}

export function queryStatistics(params) {
  return request.get('/statistics/query', { params })
}
