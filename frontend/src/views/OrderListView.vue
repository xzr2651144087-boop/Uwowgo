<template>
  <section class="page-heading order-page-heading">
    <div>
      <h1>我的订单</h1>
      <p>可以按订单状态筛选，也能按店铺查看商品、物流、评价和售后入口。</p>
    </div>
    <el-select v-model="query.orderStatus" clearable placeholder="筛选订单状态" style="width: 190px;" @change="loadOrders">
      <el-option
        v-for="item in ORDER_STATUS_OPTIONS.filter((option) => option.value)"
        :key="item.value"
        :label="item.label"
        :value="item.value"
      />
    </el-select>
  </section>

  <section class="content-panel">
    <div v-if="orders.length" class="order-list">
      <article v-for="item in orders" :key="item.id" class="order-card">
        <div class="order-card__head">
          <div class="order-card__meta">
            <strong>{{ item.orderNo }}</strong>
            <span>{{ formatDateTime(item.createdAt) }}</span>
            <p v-if="summarizeShops(item.items)">{{ summarizeShops(item.items) }}</p>
          </div>
          <div class="chip-row order-card__tags">
            <el-tag :type="getOrderTagType(item.orderStatus)">{{ formatOrderStatus(item.orderStatus) }}</el-tag>
            <el-tag :type="getPaymentTagType(item.paymentStatus)">{{ formatPaymentStatus(item.paymentStatus) }}</el-tag>
          </div>
        </div>

        <div class="order-card__items">
          <div v-for="sku in item.items.slice(0, 2)" :key="sku.id" class="order-card__item">
            <img v-if="sku.productImage" :src="sku.productImage" :alt="sku.productName" class="order-card__image" />
            <div class="order-card__item-info">
              <strong>{{ sku.productName }}</strong>
              <span>{{ sku.shopName || '平台商品' }} · {{ sku.skuName }} × {{ sku.quantity }}</span>
            </div>
            <strong>{{ formatCurrency(sku.subtotal) }}</strong>
          </div>
          <p v-if="item.itemCount > 2" class="order-card__more">还有 {{ item.itemCount - 2 }} 件商品，进入详情可继续查看。</p>
        </div>

        <div class="order-card__foot">
          <strong class="order-card__amount">实付 {{ formatCurrency(item.payAmount) }}</strong>
          <div class="chip-row order-card__actions">
            <el-button round @click="goDetail(item.id)">订单详情</el-button>
            <el-button v-if="item.orderStatus === 'CREATED'" type="primary" round @click="payNow(item.id)">立即支付</el-button>
            <el-button v-if="item.orderStatus === 'CREATED'" round plain @click="cancel(item.id)">取消订单</el-button>
            <el-button v-if="item.orderStatus === 'SHIPPED'" type="primary" round plain @click="confirmReceived(item.id)">
              确认收货
            </el-button>
            <el-button round plain @click="openSupport(item.id)">联系客服</el-button>
          </div>
        </div>
      </article>
    </div>
    <el-empty v-else description="还没有订单，先去看看商品吧" />

    <div class="order-pagination">
      <el-pagination
        background
        layout="prev, pager, next, total"
        :current-page="query.page"
        :page-size="query.size"
        :total="total"
        @current-change="handlePageChange"
      />
    </div>
  </section>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { cancelOrder, fetchUserOrders, updateOrderStatus } from '@/api/order'
import { payOrder } from '@/api/payment'
import { useUserStore } from '@/stores/user'
import { emitNotificationRefresh } from '@/utils/notificationCenter'
import type { OrderItemView, OrderListItem } from '@/types'
import {
  ORDER_STATUS_OPTIONS,
  formatCurrency,
  formatDateTime,
  formatOrderStatus,
  formatPaymentStatus,
  getOrderTagType,
  getPaymentTagType,
} from '@/utils/display'

const router = useRouter()
const store = useUserStore()
const orders = ref<OrderListItem[]>([])
const total = ref(0)
const query = reactive({
  userId: store.currentUser?.userId,
  orderStatus: '',
  page: 1,
  size: 6,
})

async function loadOrders() {
  if (!store.currentUser) return
  query.userId = store.currentUser.userId
  const page = await fetchUserOrders(query)
  orders.value = page.records
  total.value = page.total
}

async function payNow(orderId: number) {
  if (!store.currentUser) return
  await payOrder({ userId: store.currentUser.userId, orderId, payMethod: 'ALIPAY' })
  ElMessage.success('支付成功')
  emitNotificationRefresh()
  await loadOrders()
}

async function cancel(orderId: number) {
  if (!store.currentUser) return
  await cancelOrder(orderId, store.currentUser.userId)
  ElMessage.success('订单已取消')
  emitNotificationRefresh()
  await loadOrders()
}

async function confirmReceived(orderId: number) {
  await updateOrderStatus(orderId, 'RECEIVED')
  ElMessage.success('已确认收货')
  emitNotificationRefresh()
  await loadOrders()
}

function openSupport(orderId: number) {
  router.push({ path: '/support', query: { orderId: String(orderId), subject: '订单咨询' } })
}

function goDetail(id: number) {
  router.push(`/orders/${id}`)
}

function handlePageChange(page: number) {
  query.page = page
  loadOrders()
}

function summarizeShops(items: OrderItemView[]) {
  const names = Array.from(new Set(items.map((item) => item.shopName).filter(Boolean)))
  if (!names.length) {
    return ''
  }
  return `涉及店铺：${names.join('、')}`
}

onMounted(loadOrders)
</script>

<style scoped>
.order-page-heading {
  align-items: center;
}

.order-list {
  display: grid;
  gap: 16px;
}

.order-card {
  border: 1px solid var(--line);
  border-radius: 24px;
  background: var(--panel);
}

.order-card__head,
.order-card__foot {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  padding: 24px 28px;
}

.order-card__head {
  border-bottom: 1px solid var(--line);
}

.order-card__meta {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.order-card__meta strong {
  font-size: 1.12rem;
  line-height: 1.3;
}

.order-card__meta span,
.order-card__meta p,
.order-card__more {
  margin: 0;
  color: var(--muted);
}

.order-card__items {
  display: grid;
  gap: 14px;
  padding: 22px 28px 0;
}

.order-card__item {
  display: grid;
  grid-template-columns: auto 1fr auto;
  align-items: center;
  gap: 16px;
}

.order-card__image {
  width: 64px;
  height: 64px;
  border-radius: 16px;
  object-fit: cover;
}

.order-card__item-info strong,
.order-card__item-info span {
  display: block;
}

.order-card__item-info span {
  margin-top: 6px;
  color: var(--muted);
}

.order-card__more {
  padding-left: 80px;
}

.order-card__foot {
  flex-wrap: wrap;
}

.order-card__amount {
  font-size: 1.2rem;
}

.order-card__actions {
  justify-content: flex-end;
}

.order-pagination {
  display: flex;
  justify-content: flex-end;
  margin-top: 18px;
}

@media (max-width: 720px) {
  .order-card__head,
  .order-card__foot {
    flex-direction: column;
    align-items: flex-start;
  }

  .order-card__item {
    grid-template-columns: 1fr;
  }

  .order-card__head,
  .order-card__foot,
  .order-card__items {
    padding-inline: 20px;
  }

  .order-card__more {
    padding-left: 0;
  }
}
</style>
