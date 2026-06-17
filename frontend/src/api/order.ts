import request from './request'
import type { OrderDetail, OrderListItem, PageResult } from '@/types'

export const createOrderFromCart = (data: Record<string, unknown>) =>
  request.post<OrderDetail>('/api/orders/create-from-cart', data)

export const fetchUserOrders = (params: Record<string, unknown>) =>
  request.get<PageResult<OrderListItem>>('/api/orders', { params })

export const fetchOrderDetail = (id: number) =>
  request.get<OrderDetail>(`/api/orders/${id}`)

export const cancelOrder = (id: number, userId: number) =>
  request.post<OrderDetail>(`/api/orders/${id}/cancel`, { userId })

export const updateOrderStatus = (id: number, orderStatus: string) =>
  request.put<OrderDetail>(`/api/orders/${id}/status`, { orderStatus })

export const shipOrder = (id: number, data: { logisticsCompany: string; trackingNo: string }) =>
  request.post<OrderDetail>(`/api/orders/${id}/ship`, data)

export const fetchAdminOrders = (params: Record<string, unknown>) =>
  request.get<PageResult<OrderListItem>>('/api/admin/orders', { params })
