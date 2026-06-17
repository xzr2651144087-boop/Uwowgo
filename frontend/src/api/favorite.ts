import request from './request'
import type { FavoriteItem } from '@/types'

export const fetchFavorites = (userId: number) =>
  request.get<FavoriteItem[]>('/api/favorites', { params: { userId } })

export const addFavorite = (userId: number, productId: number) =>
  request.post('/api/favorites', { userId, productId })

export const removeFavorite = (userId: number, productId: number) =>
  request.delete('/api/favorites', { params: { userId, productId } })
