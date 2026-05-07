import request from '../utils/request'

export function getConsumptionPage(params) {
  return request.get('/consumption/page', { params })
}
