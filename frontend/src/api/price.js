import request from '../utils/request'

export function adjustPrice(data, operator) {
  return request.post(`/price/adjust?operator=${encodeURIComponent(operator)}`, data)
}

export function getPriceHistory(params) {
  return request.get('/price/history', { params })
}
