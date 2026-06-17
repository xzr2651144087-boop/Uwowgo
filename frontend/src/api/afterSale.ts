import request from './request'
import type { AfterSaleRecord, PageResult } from '@/types'

export const fetchUserAfterSales = (userId: number) =>
  request.get<AfterSaleRecord[]>('/api/after-sales', { params: { userId } })

export const createAfterSale = (data: Record<string, unknown>) =>
  request.post<AfterSaleRecord>('/api/after-sales', data)

export const fetchAdminAfterSales = (params: Record<string, unknown>) =>
  request.get<PageResult<AfterSaleRecord>>('/api/after-sales/admin', { params })

export const handleAfterSale = (id: number, status: string) =>
  request.put<AfterSaleRecord>(`/api/after-sales/${id}/handle`, { status })
