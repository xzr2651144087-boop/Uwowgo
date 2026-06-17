export interface LoginUser {
  userId: number
  username: string
  nickname?: string
  phone?: string
  role: 'ADMIN' | 'CUSTOMER'
  status: number
  token: string
}

export interface PageResult<T> {
  records: T[]
  total: number
  page: number
  size: number
}

export interface CategoryTree {
  id: number
  parentId?: number | null
  categoryName: string
  sortOrder: number
  status: number
  children: CategoryTree[]
}

export interface BrandItem {
  id: number
  brandName: string
  logoUrl?: string
  description?: string
  status: number
}

export interface MerchantItem {
  userId: number
  username?: string | null
  nickname?: string | null
  roleInShop?: string | null
}

export interface ShopSummary {
  id: number
  shopName: string
  shopLogo?: string | null
  slogan?: string | null
  description?: string | null
  status: number
  productCount: number
  followerCount: number
  followed: boolean
}

export interface ShopDetail extends ShopSummary {
  createdAt: string
  merchants: MerchantItem[]
}

export interface ShopBrief {
  id: number
  shopName: string
  shopLogo?: string | null
  slogan?: string | null
  followerCount: number
  followed: boolean
}

export interface ProductSummary {
  id: number
  productNo: string
  productName: string
  categoryName?: string
  brandName?: string
  shopId?: number | null
  shopName?: string | null
  mainImage?: string
  status: number
  minPrice: number
  maxPrice: number
  totalStock: number
  salesCount: number
}

export interface ProductSkuItem {
  id: number
  skuNo: string
  skuName: string
  price: number
  originalPrice: number
  stock: number
  specData?: string
  status: number
}

export interface ProductReviewAppend {
  content?: string | null
  images: string[]
  createdAt: string
}

export interface ProductReviewReply {
  replierId: number
  replierName: string
  content: string
  createdAt: string
}

export interface ProductReviewItem {
  id: number
  productId: number
  productName?: string | null
  productImage?: string | null
  shopId?: number | null
  shopName?: string | null
  userId: number
  username: string
  rating: number
  content?: string | null
  images: string[]
  append?: ProductReviewAppend | null
  reply?: ProductReviewReply | null
  createdAt: string
}

export interface ProductDetail {
  id: number
  productNo: string
  productName: string
  categoryId: number
  categoryName?: string
  brandId?: number
  brandName?: string
  shop?: ShopBrief | null
  mainImage?: string
  description?: string
  status: number
  salesCount: number
  favorite?: boolean
  images: Array<{ id: number; imageUrl: string; sortOrder: number; isMain: number }>
  specs: Array<{ id: number; specName: string; specValue: string; sortOrder: number }>
  skus: ProductSkuItem[]
  reviews: ProductReviewItem[]
}

export interface CartItemView {
  id: number
  productId: number
  productName: string
  mainImage?: string
  skuId: number
  skuName: string
  price: number
  quantity: number
  stock: number
  selected: number
  subtotal: number
  productStatus: number
  skuStatus: number
}

export interface CartSummary {
  items: CartItemView[]
  totalAmount: number
  selectedCount: number
}

export interface AddressItem {
  id: number
  userId: number
  receiverName: string
  receiverPhone: string
  province: string
  city: string
  district: string
  detailAddress: string
  isDefault: number
}

export interface OrderItemView {
  id: number
  productId: number
  skuId: number
  shopId?: number | null
  shopName?: string | null
  productName: string
  skuName: string
  productImage?: string
  price: number
  quantity: number
  subtotal: number
  reviewId?: number | null
  reviewAppended?: boolean
  afterSaleId?: number | null
  afterSaleStatus?: string | null
}

export interface OrderListItem {
  id: number
  orderNo: string
  username?: string
  totalAmount: number
  discountAmount: number
  freightAmount: number
  payAmount: number
  orderStatus: string
  paymentStatus: string
  createdAt: string
  itemCount: number
  items: OrderItemView[]
}

export interface ShipmentTraceView {
  id: number
  traceStatus: string
  content: string
  traceTime: string
}

export interface ShipmentView {
  id: number
  logisticsCompany: string
  trackingNo: string
  shipStatus: string
  shippedAt?: string | null
  signedAt?: string | null
  traces: ShipmentTraceView[]
}

export interface OrderDetail extends OrderListItem {
  userId: number
  remark?: string
  paidAt?: string
  shippedAt?: string
  receivedAt?: string
  completedAt?: string
  cancelledAt?: string
  address?: {
    id: number
    receiverName: string
    receiverPhone: string
    province: string
    city: string
    district: string
    detailAddress: string
  }
  shipment?: ShipmentView | null
  logs: Array<{
    id: number
    oldStatus?: string
    newStatus: string
    operatorId?: number
    operatorType: string
    remark?: string
    createdAt: string
  }>
}

export type ReviewRecord = ProductReviewItem

export interface AfterSaleRecord {
  id: number
  afterSaleNo: string
  orderId: number
  userId?: number
  orderItemId?: number | null
  serviceType: string
  reason: string
  refundAmount: number
  status: string
  createdAt: string
  handledAt?: string | null
}

export interface SupportMessage {
  id: number
  ticketId: number
  senderId: number
  senderRole: string
  content: string
  createdAt: string
}

export interface SupportTicketSummary {
  id: number
  ticketNo: string
  userId: number
  orderId?: number | null
  username?: string
  subject: string
  status: string
  lastMessageAt?: string | null
  createdAt: string
}

export interface SupportTicketDetail extends SupportTicketSummary {
  messages: SupportMessage[]
}

export interface UserInfo {
  id: number
  username: string
  nickname?: string
  phone?: string
  email?: string
  role: 'ADMIN' | 'CUSTOMER'
  status: number
  createdAt: string
}

export interface CouponItem {
  id: number
  couponName: string
  couponType: string
  discountAmount: number
  discountRate?: number | null
  minAmount: number
  startTime: string
  endTime: string
  totalCount: number
  receivedCount: number
  status: number
}

export interface DashboardData {
  userCount: number
  productCount: number
  orderCount: number
  paidAmount: number
  pendingOrderCount: number
  lowStockSkuCount: number
  trend: Array<{ label: string; orderCount: number; salesAmount: number }>
  recentOrders: Array<{
    id: number
    orderNo: string
    username: string
    payAmount: number
    orderStatus: string
    paymentStatus: string
    createdAt: string
  }>
}

export interface FavoriteItem {
  id: number
  productId: number
  productName: string
  mainImage?: string
  status: number
  minPrice: number
  createdAt: string
}

export interface BrowsingHistoryItem {
  id: number
  productId: number
  productNo: string
  productName: string
  mainImage?: string
  status: number
  minPrice: number
  viewCount: number
  updatedAt: string
}

export interface UserNotificationItem {
  id: number
  userId: number
  title: string
  content: string
  bizType?: string
  bizId?: number | null
  readStatus: number
  readAt?: string | null
  createdAt: string
}
