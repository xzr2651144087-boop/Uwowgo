import request from './request'
import type { PageResult, UserNotificationItem } from '@/types'

export const fetchNotifications = (params: { userId: number; page?: number; size?: number }) =>
  request.get<PageResult<UserNotificationItem>>('/api/notifications', { params })

export const fetchUnreadNotificationCount = (userId: number) =>
  request.get<number>('/api/notifications/unread-count', { params: { userId } })

export const markNotificationRead = (id: number, userId: number) =>
  request.post(`/api/notifications/${id}/read`, null, { params: { userId } })

export const markAllNotificationsRead = (userId: number) =>
  request.post('/api/notifications/read-all', null, { params: { userId } })
