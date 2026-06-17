import request from './request'
import type { CouponItem, DashboardData } from '@/types'

export const fetchDashboard = () =>
  request.get<DashboardData>('/api/admin/dashboard')

export const fetchCoupons = () =>
  request.get<CouponItem[]>('/api/coupons')

export const createCoupon = (data: Record<string, unknown>) =>
  request.post('/api/coupons', data)

export const updateCoupon = (id: number, data: Record<string, unknown>) =>
  request.put(`/api/coupons/${id}`, data)

export const deleteCoupon = (id: number) =>
  request.delete(`/api/coupons/${id}`)

export const receiveCoupon = (id: number, userId: number) =>
  request.post(`/api/coupons/${id}/receive`, null, { params: { userId } })

export const fetchUserCoupons = (userId: number) =>
  request.get<any[]>(`/api/coupons/user/${userId}`)

export const fetchAfterSales = (userId: number) =>
  request.get('/api/after-sales', { params: { userId } })

export const createAfterSale = (data: Record<string, unknown>) =>
  request.post('/api/after-sales', data)

export const fetchAdminAfterSales = (params: Record<string, unknown>) =>
  request.get('/api/after-sales/admin', { params })

export const handleAfterSale = (id: number, status: string) =>
  request.put(`/api/after-sales/${id}/handle`, { status })
