import request from './request'
import type { ShopDetail, ShopSummary } from '@/types'

export const fetchShops = (params?: Record<string, unknown>) =>
  request.get<ShopSummary[]>('/api/shops', { params })

export const fetchFollowedShops = (userId: number) =>
  request.get<ShopSummary[]>('/api/shops/follows', { params: { userId } })

export const fetchShopDetail = (id: number) =>
  request.get<ShopDetail>(`/api/shops/${id}`)

export const followShop = (id: number, userId: number) =>
  request.post(`/api/shops/${id}/follow`, null, { params: { userId } })

export const unfollowShop = (id: number, userId: number) =>
  request.delete(`/api/shops/${id}/follow`, { params: { userId } })
