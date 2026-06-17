import request from './request'
import type { PageResult, SupportTicketDetail, SupportTicketSummary } from '@/types'

export const fetchUserSupportTickets = (userId: number) =>
  request.get<SupportTicketSummary[]>('/api/support/tickets', { params: { userId } })

export const fetchAdminSupportTickets = (params: Record<string, unknown>) =>
  request.get<PageResult<SupportTicketSummary>>('/api/support/tickets/admin', { params })

export const fetchSupportTicketDetail = (id: number) =>
  request.get<SupportTicketDetail>(`/api/support/tickets/${id}`)

export const createSupportTicket = (data: Record<string, unknown>) =>
  request.post<SupportTicketDetail>('/api/support/tickets', data)

export const sendSupportMessage = (id: number, data: Record<string, unknown>) =>
  request.post<SupportTicketDetail>(`/api/support/tickets/${id}/messages`, data)

export const updateSupportTicketStatus = (id: number, status: string) =>
  request.put<SupportTicketDetail>(`/api/support/tickets/${id}/status`, { status })
