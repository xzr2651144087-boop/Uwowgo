import request from './request'
import type { PageResult, ReviewRecord } from '@/types'

export const fetchUserReviews = (userId: number) =>
  request.get<ReviewRecord[]>('/api/reviews/user', { params: { userId } })

export const createReview = (data: Record<string, unknown>) =>
  request.post<ReviewRecord>('/api/reviews', data)

export const appendReview = (reviewId: number, data: Record<string, unknown>) =>
  request.post<ReviewRecord>(`/api/reviews/${reviewId}/append`, data)

export const fetchAdminReviews = (params: Record<string, unknown>) =>
  request.get<PageResult<ReviewRecord>>('/api/admin/reviews', { params })

export const replyReview = (reviewId: number, data: Record<string, unknown>) =>
  request.post<ReviewRecord>(`/api/admin/reviews/${reviewId}/reply`, data)
