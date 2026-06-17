import request from './request'
import type { AddressItem, LoginUser, PageResult, UserInfo } from '@/types'

export const loginApi = (data: { username: string; password: string }) =>
  request.post<LoginUser>('/api/auth/login', data)

export const fetchUsers = (params: Record<string, unknown>) =>
  request.get<PageResult<UserInfo>>('/api/users', { params })

export const fetchUserById = (id: number) =>
  request.get<UserInfo>(`/api/users/${id}`)

export const createUser = (data: Record<string, unknown>) =>
  request.post<UserInfo>('/api/users', data)

export const updateUser = (id: number, data: Record<string, unknown>) =>
  request.put<UserInfo>(`/api/users/${id}`, data)

export const deleteUser = (id: number) =>
  request.delete(`/api/users/${id}`)

export const updateUserStatus = (id: number, status: number) =>
  request.put(`/api/users/${id}/status`, { status })

export const fetchAddresses = (userId: number) =>
  request.get<AddressItem[]>('/api/addresses', { params: { userId } })

export const createAddress = (data: Record<string, unknown>) =>
  request.post<AddressItem>('/api/addresses', data)

export const updateAddress = (id: number, data: Record<string, unknown>) =>
  request.put<AddressItem>(`/api/addresses/${id}`, data)

export const deleteAddress = (id: number, userId: number) =>
  request.delete(`/api/addresses/${id}`, { params: { userId } })

export const setDefaultAddress = (id: number, userId: number) =>
  request.put<AddressItem>(`/api/addresses/${id}/default`, null, { params: { userId } })
