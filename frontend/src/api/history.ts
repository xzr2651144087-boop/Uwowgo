import request from './request'
import type { BrowsingHistoryItem } from '@/types'

export const fetchBrowsingHistory = (userId: number, size?: number) =>
  request.get<BrowsingHistoryItem[]>('/api/browsing-history', { params: { userId, size } })

export const recordBrowsingHistory = (userId: number, productId: number) =>
  request.post('/api/browsing-history', null, { params: { userId, productId } })

export const removeBrowsingHistory = (userId: number, productId: number) =>
  request.delete('/api/browsing-history', { params: { userId, productId } })

export const clearBrowsingHistory = (userId: number) =>
  request.delete('/api/browsing-history', { params: { userId } })
