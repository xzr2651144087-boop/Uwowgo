export const ORDER_STATUS_LABELS: Record<string, string> = {
  CREATED: '待支付',
  PAID: '待发货',
  SHIPPED: '待收货',
  RECEIVED: '已签收',
  COMPLETED: '已完成',
  CANCELLED: '已取消',
}

export const PAYMENT_STATUS_LABELS: Record<string, string> = {
  UNPAID: '未支付',
  PAID: '已支付',
  REFUNDED: '已退款',
}

export const AFTER_SALE_TYPE_LABELS: Record<string, string> = {
  REFUND: '仅退款',
  RETURN_REFUND: '退货退款',
  EXCHANGE: '换货',
}

export const AFTER_SALE_STATUS_LABELS: Record<string, string> = {
  APPLYING: '申请中',
  APPROVED: '已同意',
  REJECTED: '已拒绝',
  COMPLETED: '已完成',
}

export const SUPPORT_STATUS_LABELS: Record<string, string> = {
  OPEN: '待处理',
  PROCESSING: '处理中',
  CLOSED: '已关闭',
}

export const SHIPMENT_STATUS_LABELS: Record<string, string> = {
  PENDING_PICKUP: '待揽收',
  IN_TRANSIT: '运输中',
  SIGNED: '已签收',
}

export const ORDER_STATUS_OPTIONS = [
  { label: '全部订单状态', value: '' },
  { label: '待支付', value: 'CREATED' },
  { label: '待发货', value: 'PAID' },
  { label: '待收货', value: 'SHIPPED' },
  { label: '已签收', value: 'RECEIVED' },
  { label: '已完成', value: 'COMPLETED' },
  { label: '已取消', value: 'CANCELLED' },
]

export const PAYMENT_STATUS_OPTIONS = [
  { label: '全部支付状态', value: '' },
  { label: '未支付', value: 'UNPAID' },
  { label: '已支付', value: 'PAID' },
  { label: '已退款', value: 'REFUNDED' },
]

export const AFTER_SALE_STATUS_OPTIONS = [
  { label: '全部售后状态', value: '' },
  { label: '申请中', value: 'APPLYING' },
  { label: '已同意', value: 'APPROVED' },
  { label: '已拒绝', value: 'REJECTED' },
  { label: '已完成', value: 'COMPLETED' },
]

export const SUPPORT_STATUS_OPTIONS = [
  { label: '全部工单状态', value: '' },
  { label: '待处理', value: 'OPEN' },
  { label: '处理中', value: 'PROCESSING' },
  { label: '已关闭', value: 'CLOSED' },
]

export const ORDER_FLOW = ['CREATED', 'PAID', 'SHIPPED', 'RECEIVED', 'COMPLETED'] as const

const currencyFormatter = new Intl.NumberFormat('zh-CN', {
  style: 'currency',
  currency: 'CNY',
  minimumFractionDigits: 0,
  maximumFractionDigits: 2,
})

export function formatCurrency(value?: number | string | null) {
  const amount = Number(value ?? 0)
  return Number.isFinite(amount) ? currencyFormatter.format(amount) : '¥0'
}

export function formatDateTime(value?: string | null) {
  if (!value) return '--'
  return value.replace('T', ' ').slice(0, 19)
}

export function formatOrderStatus(status?: string | null) {
  return ORDER_STATUS_LABELS[status || ''] || status || '--'
}

export function formatPaymentStatus(status?: string | null) {
  return PAYMENT_STATUS_LABELS[status || ''] || status || '--'
}

export function formatAfterSaleType(type?: string | null) {
  return AFTER_SALE_TYPE_LABELS[type || ''] || type || '--'
}

export function formatAfterSaleStatus(status?: string | null) {
  return AFTER_SALE_STATUS_LABELS[status || ''] || status || '--'
}

export function formatSupportStatus(status?: string | null) {
  return SUPPORT_STATUS_LABELS[status || ''] || status || '--'
}

export function formatShipmentStatus(status?: string | null) {
  return SHIPMENT_STATUS_LABELS[status || ''] || status || '--'
}

export function getOrderFlowIndex(status?: string | null) {
  if (!status || status === 'CANCELLED') {
    return -1
  }
  return ORDER_FLOW.indexOf(status as (typeof ORDER_FLOW)[number])
}

export function getOrderTagType(status?: string | null) {
  switch (status) {
    case 'CREATED':
      return 'warning'
    case 'PAID':
      return 'info'
    case 'SHIPPED':
      return 'primary'
    case 'RECEIVED':
    case 'COMPLETED':
      return 'success'
    case 'CANCELLED':
      return 'danger'
    default:
      return 'info'
  }
}

export function getPaymentTagType(status?: string | null) {
  switch (status) {
    case 'PAID':
      return 'success'
    case 'REFUNDED':
      return 'info'
    default:
      return 'warning'
  }
}

export function getAfterSaleTagType(status?: string | null) {
  switch (status) {
    case 'APPROVED':
    case 'COMPLETED':
      return 'success'
    case 'REJECTED':
      return 'danger'
    default:
      return 'warning'
  }
}

export function getSupportTagType(status?: string | null) {
  switch (status) {
    case 'PROCESSING':
      return 'warning'
    case 'CLOSED':
      return 'info'
    default:
      return 'success'
  }
}
