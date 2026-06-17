import request from './request'
import type { BrandItem, CategoryTree, PageResult, ProductDetail, ProductSkuItem, ProductSummary } from '@/types'

export const fetchProducts = (params: Record<string, unknown>) =>
  request.get<PageResult<ProductSummary>>('/api/products', { params })

export const fetchProductDetail = (id: number) =>
  request.get<ProductDetail>(`/api/products/${id}`)

export const fetchCategories = (tree = true) =>
  request.get<CategoryTree[]>('/api/categories', { params: { tree } })

export const createCategory = (data: Record<string, unknown>) =>
  request.post('/api/categories', data)

export const updateCategory = (id: number, data: Record<string, unknown>) =>
  request.put(`/api/categories/${id}`, data)

export const deleteCategory = (id: number) =>
  request.delete(`/api/categories/${id}`)

export const fetchBrands = () =>
  request.get<BrandItem[]>('/api/brands')

export const createBrand = (data: Record<string, unknown>) =>
  request.post('/api/brands', data)

export const updateBrand = (id: number, data: Record<string, unknown>) =>
  request.put(`/api/brands/${id}`, data)

export const deleteBrand = (id: number) =>
  request.delete(`/api/brands/${id}`)

export const createProduct = (data: Record<string, unknown>) =>
  request.post('/api/products', data)

export const updateProduct = (id: number, data: Record<string, unknown>) =>
  request.put(`/api/products/${id}`, data)

export const deleteProduct = (id: number) =>
  request.delete(`/api/products/${id}`)

export const updateProductStatus = (id: number, status: number) =>
  request.put(`/api/products/${id}/status`, { status })

export const fetchSkus = (productId: number) =>
  request.get<ProductSkuItem[]>(`/api/products/${productId}/skus`)

export const createSku = (productId: number, data: Record<string, unknown>) =>
  request.post(`/api/products/${productId}/skus`, data)

export const updateSku = (skuId: number, data: Record<string, unknown>) =>
  request.put(`/api/products/skus/${skuId}`, data)

export const deleteSku = (skuId: number) =>
  request.delete(`/api/products/skus/${skuId}`)

export const updateSkuStock = (skuId: number, data: Record<string, unknown>) =>
  request.put(`/api/products/skus/${skuId}/stock`, data)

export const updateSkuPrice = (skuId: number, data: Record<string, unknown>) =>
  request.put(`/api/products/skus/${skuId}/price`, data)

export const updateSkuStatus = (skuId: number, status: number) =>
  request.put(`/api/products/skus/${skuId}/status`, { status })
