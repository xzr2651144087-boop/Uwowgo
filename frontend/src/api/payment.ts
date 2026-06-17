import request from './request'

export const payOrder = (data: Record<string, unknown>) =>
  request.post('/api/payments/pay', data)
