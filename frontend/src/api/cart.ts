import request from './request'
import type { CartSummary } from '@/types'

export const fetchCart = (userId: number) =>
  request.get<CartSummary>('/api/cart', { params: { userId } })

export const addToCart = (data: Record<string, unknown>) =>
  request.post<CartSummary>('/api/cart/add', data)

export const updateCartQuantity = (id: number, data: Record<string, unknown>) =>
  request.put<CartSummary>(`/api/cart/update/${id}`, data)

export const updateCartSelected = (id: number, data: Record<string, unknown>) =>
  request.put<CartSummary>(`/api/cart/select/${id}`, data)

export const deleteCartItem = (id: number, userId: number) =>
  request.delete(`/api/cart/delete/${id}`, { params: { userId } })

export const clearCart = (userId: number) =>
  request.post('/api/cart/clear', { userId })
