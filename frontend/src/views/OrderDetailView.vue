<template>
  <div v-if="detail" class="order-detail-page">
    <section class="section-card">
      <div class="page-heading">
        <div>
          <h1>订单详情</h1>
          <p>{{ detail.orderNo }} · {{ formatDateTime(detail.createdAt) }}</p>
        </div>
        <div class="chip-row">
          <el-tag :type="getOrderTagType(detail.orderStatus)">{{ formatOrderStatus(detail.orderStatus) }}</el-tag>
          <el-tag :type="getPaymentTagType(detail.paymentStatus)">{{ formatPaymentStatus(detail.paymentStatus) }}</el-tag>
        </div>
      </div>

      <el-alert
        v-if="detail.orderStatus === 'CANCELLED'"
        title="订单已取消"
        description="这笔订单已经结束，不再支持支付、签收或售后操作。"
        type="warning"
        :closable="false"
      />

      <div v-else class="order-progress">
        <div class="order-progress__head">
          <h3>订单流程</h3>
          <span>待支付 → 待发货 → 待收货 → 已签收 → 已完成</span>
        </div>
        <el-steps :active="flowIndex" finish-status="success">
          <el-step v-for="status in ORDER_FLOW" :key="status" :title="formatOrderStatus(status)" />
        </el-steps>
      </div>

      <div class="grid-4 order-metrics">
        <div class="metric-card order-metric">
          <p>商品金额</p>
          <strong>{{ formatCurrency(detail.totalAmount) }}</strong>
        </div>
        <div class="metric-card order-metric">
          <p>实付金额</p>
          <strong>{{ formatCurrency(detail.payAmount) }}</strong>
        </div>
        <div class="metric-card order-metric">
          <p>发货时间</p>
          <strong>{{ formatDateTime(detail.shippedAt) }}</strong>
        </div>
        <div class="metric-card order-metric">
          <p>签收时间</p>
          <strong>{{ formatDateTime(detail.receivedAt) }}</strong>
        </div>
      </div>

      <div class="chip-row order-actions">
        <el-button v-if="detail.orderStatus === 'CREATED'" type="primary" round @click="payNow">立即支付</el-button>
        <el-button v-if="detail.orderStatus === 'CREATED'" round plain @click="cancel">取消订单</el-button>
        <el-button v-if="detail.orderStatus === 'SHIPPED'" type="primary" round plain @click="confirmReceived">确认收货</el-button>
        <el-button v-if="detail.orderStatus === 'RECEIVED'" type="primary" round plain @click="completeOrder">完成订单</el-button>
        <el-button round plain @click="openSupport">联系客服</el-button>
        <el-button round @click="router.push('/orders')">返回订单列表</el-button>
      </div>
    </section>

    <section class="grid-2 order-detail-grid">
      <div class="section-card">
        <div class="page-heading">
          <div>
            <h2>收货信息</h2>
            <p v-if="detail.address">{{ detail.address.receiverName }} / {{ detail.address.receiverPhone }}</p>
          </div>
        </div>
        <p v-if="detail.address" class="order-address">
          {{ detail.address.province }}{{ detail.address.city }}{{ detail.address.district }} {{ detail.address.detailAddress }}
        </p>
        <p v-if="detail.remark" class="order-note">订单备注：{{ detail.remark }}</p>
      </div>

      <div class="section-card">
        <div class="page-heading">
          <div>
            <h2>状态记录</h2>
            <p>每一次订单状态变化都会保留在这里。</p>
          </div>
        </div>
        <el-timeline>
          <el-timeline-item
            v-for="item in detail.logs"
            :key="item.id"
            :timestamp="formatDateTime(item.createdAt)"
            placement="top"
          >
            <strong>{{ formatOrderStatus(item.newStatus) }}</strong>
            <p class="order-log__remark">{{ item.remark || '订单状态已更新' }}</p>
          </el-timeline-item>
        </el-timeline>
      </div>
    </section>

    <section v-if="detail.shipment" class="section-card">
      <div class="page-heading">
        <div>
          <h2>物流信息</h2>
          <p>{{ detail.shipment.logisticsCompany }} · {{ detail.shipment.trackingNo }}</p>
        </div>
        <el-tag type="primary">{{ formatShipmentStatus(detail.shipment.shipStatus) }}</el-tag>
      </div>
      <el-timeline>
        <el-timeline-item
          v-for="item in detail.shipment.traces"
          :key="item.id"
          :timestamp="formatDateTime(item.traceTime)"
          placement="top"
        >
          <strong>{{ formatShipmentStatus(item.traceStatus) }}</strong>
          <p class="order-log__remark">{{ item.content }}</p>
        </el-timeline-item>
      </el-timeline>
    </section>

    <section class="section-card">
      <div class="page-heading">
        <div>
          <h2>订单商品</h2>
          <p>签收后可以评价商品、追加评价，也能对单个商品发起售后。</p>
        </div>
      </div>

      <div class="order-shop-list">
        <section v-for="group in orderGroups" :key="group.key" class="order-shop-block">
          <div class="order-shop-block__head">
            <div>
              <strong>{{ group.shopName }}</strong>
              <p>{{ group.items.length }} 件商品</p>
            </div>
            <el-button v-if="group.shopId" text @click="router.push(`/shops/${group.shopId}`)">进入店铺</el-button>
          </div>

          <div class="order-item-list">
            <article v-for="item in group.items" :key="item.id" class="order-item-card">
              <img v-if="item.productImage" :src="item.productImage" :alt="item.productName" class="order-item-card__image" />
              <div class="order-item-card__body">
                <div class="order-item-card__head">
                  <div>
                    <h3>{{ item.productName }}</h3>
                    <p>{{ item.skuName }}</p>
                  </div>
                  <strong>{{ formatCurrency(item.subtotal) }}</strong>
                </div>

                <div class="order-item-card__meta">
                  <span>单价 {{ formatCurrency(item.price) }}</span>
                  <span>数量 {{ item.quantity }}</span>
                </div>

                <div class="chip-row">
                  <el-tag v-if="item.reviewId" type="success">已评价</el-tag>
                  <el-tag v-if="item.reviewAppended" type="warning">已追评</el-tag>
                  <el-tag v-if="item.afterSaleStatus" :type="getAfterSaleTagType(item.afterSaleStatus)">
                    {{ formatAfterSaleStatus(item.afterSaleStatus) }}
                  </el-tag>
                </div>

                <div class="chip-row order-item-card__actions">
                  <el-button round @click="router.push(`/products/${item.productId}`)">查看商品</el-button>
                  <el-button v-if="canReviewItem(item)" type="primary" round plain @click="openReviewDialog(item)">
                    评价商品
                  </el-button>
                  <el-button v-if="canAppendItem(item)" round plain @click="openAppendDialog(item)">
                    追加评价
                  </el-button>
                  <el-button v-if="canApplyAfterSale(item)" round plain @click="openAfterSaleDialog(item)">
                    申请售后
                  </el-button>
                </div>
              </div>
            </article>
          </div>
        </section>
      </div>
    </section>
  </div>

  <el-dialog v-model="reviewDialogVisible" title="商品评价" width="560px">
    <el-form label-position="top">
      <el-form-item label="评分">
        <el-rate v-model="reviewForm.rating" />
      </el-form-item>
      <el-form-item label="评价内容">
        <el-input
          v-model="reviewForm.content"
          type="textarea"
          :rows="4"
          maxlength="200"
          show-word-limit
          placeholder="说说商品的实际体验吧"
        />
      </el-form-item>
      <el-form-item label="晒单图片链接">
        <div class="image-field-list">
          <div v-for="(_, index) in reviewForm.images" :key="`review-${index}`" class="image-field-row">
            <el-input v-model="reviewForm.images[index]" placeholder="粘贴图片链接" />
            <el-button v-if="reviewForm.images.length > 1" text type="danger" @click="removeImageField(reviewForm.images, index)">
              删除
            </el-button>
          </div>
          <el-button text @click="addImageField(reviewForm.images)" :disabled="reviewForm.images.length >= 6">继续添加图片</el-button>
        </div>
        <div v-if="previewImages(reviewForm.images).length" class="image-preview-list">
          <img v-for="image in previewImages(reviewForm.images)" :key="image" :src="image" alt="晒单预览" />
        </div>
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="reviewDialogVisible = false">取消</el-button>
      <el-button type="primary" @click="submitReview">提交评价</el-button>
    </template>
  </el-dialog>

  <el-dialog v-model="appendDialogVisible" title="追加评价" width="560px">
    <el-form label-position="top">
      <el-form-item label="追评内容">
        <el-input
          v-model="appendForm.content"
          type="textarea"
          :rows="4"
          maxlength="200"
          show-word-limit
          placeholder="补充使用体验、物流感受或更多建议"
        />
      </el-form-item>
      <el-form-item label="追评图片链接">
        <div class="image-field-list">
          <div v-for="(_, index) in appendForm.images" :key="`append-${index}`" class="image-field-row">
            <el-input v-model="appendForm.images[index]" placeholder="粘贴图片链接" />
            <el-button v-if="appendForm.images.length > 1" text type="danger" @click="removeImageField(appendForm.images, index)">
              删除
            </el-button>
          </div>
          <el-button text @click="addImageField(appendForm.images)" :disabled="appendForm.images.length >= 6">继续添加图片</el-button>
        </div>
        <div v-if="previewImages(appendForm.images).length" class="image-preview-list">
          <img v-for="image in previewImages(appendForm.images)" :key="image" :src="image" alt="追评预览" />
        </div>
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="appendDialogVisible = false">取消</el-button>
      <el-button type="primary" @click="submitAppend">提交追评</el-button>
    </template>
  </el-dialog>

  <el-dialog v-model="afterSaleDialogVisible" title="申请售后" width="560px">
    <el-form label-position="top">
      <el-form-item label="售后类型">
        <el-select v-model="afterSaleForm.serviceType" style="width: 100%;">
          <el-option label="仅退款" value="REFUND" />
          <el-option label="退货退款" value="RETURN_REFUND" />
          <el-option label="换货" value="EXCHANGE" />
        </el-select>
      </el-form-item>
      <el-form-item label="申请原因">
        <el-input
          v-model="afterSaleForm.reason"
          type="textarea"
          :rows="4"
          maxlength="200"
          show-word-limit
          placeholder="请简要说明问题"
        />
      </el-form-item>
      <el-form-item label="退款金额">
        <el-input-number v-model="afterSaleForm.refundAmount" :min="0" :precision="2" :step="1" style="width: 100%;" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="afterSaleDialogVisible = false">取消</el-button>
      <el-button type="primary" @click="submitAfterSale">提交申请</el-button>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { createAfterSale } from '@/api/afterSale'
import { cancelOrder, fetchOrderDetail, updateOrderStatus } from '@/api/order'
import { payOrder } from '@/api/payment'
import { appendReview, createReview } from '@/api/review'
import { useUserStore } from '@/stores/user'
import { emitNotificationRefresh } from '@/utils/notificationCenter'
import type { OrderDetail, OrderItemView } from '@/types'
import {
  ORDER_FLOW,
  formatAfterSaleStatus,
  formatCurrency,
  formatDateTime,
  formatOrderStatus,
  formatPaymentStatus,
  formatShipmentStatus,
  getAfterSaleTagType,
  getOrderFlowIndex,
  getOrderTagType,
  getPaymentTagType,
} from '@/utils/display'

const route = useRoute()
const router = useRouter()
const store = useUserStore()
const detail = ref<OrderDetail>()
const currentItem = ref<OrderItemView>()
const reviewDialogVisible = ref(false)
const appendDialogVisible = ref(false)
const afterSaleDialogVisible = ref(false)
const reviewForm = reactive({
  rating: 5,
  content: '',
  images: [''],
})
const appendForm = reactive({
  content: '',
  images: [''],
})
const afterSaleForm = reactive({
  serviceType: 'REFUND',
  reason: '',
  refundAmount: 0,
})

const flowIndex = computed(() => getOrderFlowIndex(detail.value?.orderStatus))

const orderGroups = computed(() => {
  const groups = new Map<string, { key: string; shopId?: number | null; shopName: string; items: OrderItemView[] }>()
  for (const item of detail.value?.items || []) {
    const key = String(item.shopId || `platform-${item.shopName || 'default'}`)
    if (!groups.has(key)) {
      groups.set(key, {
        key,
        shopId: item.shopId,
        shopName: item.shopName || '平台商品',
        items: [],
      })
    }
    groups.get(key)?.items.push(item)
  }
  return Array.from(groups.values())
})

async function loadDetail() {
  detail.value = await fetchOrderDetail(Number(route.params.id))
}

async function payNow() {
  if (!store.currentUser || !detail.value) return
  await payOrder({ userId: store.currentUser.userId, orderId: detail.value.id, payMethod: 'ALIPAY' })
  ElMessage.success('支付完成')
  emitNotificationRefresh()
  await loadDetail()
}

async function cancel() {
  if (!store.currentUser || !detail.value) return
  await cancelOrder(detail.value.id, store.currentUser.userId)
  ElMessage.success('订单已取消')
  emitNotificationRefresh()
  await loadDetail()
}

async function confirmReceived() {
  if (!detail.value) return
  await updateOrderStatus(detail.value.id, 'RECEIVED')
  ElMessage.success('已确认收货')
  emitNotificationRefresh()
  await loadDetail()
}

async function completeOrder() {
  if (!detail.value) return
  await updateOrderStatus(detail.value.id, 'COMPLETED')
  ElMessage.success('订单已完成')
  emitNotificationRefresh()
  await loadDetail()
}

function openSupport() {
  if (!detail.value) return
  router.push({ path: '/support', query: { orderId: String(detail.value.id), subject: '订单咨询' } })
}

function canReviewItem(item: OrderItemView) {
  return ['RECEIVED', 'COMPLETED'].includes(detail.value?.orderStatus || '') && !item.reviewId
}

function canAppendItem(item: OrderItemView) {
  return ['RECEIVED', 'COMPLETED'].includes(detail.value?.orderStatus || '') && Boolean(item.reviewId) && !item.reviewAppended
}

function canApplyAfterSale(item: OrderItemView) {
  if (!['RECEIVED', 'COMPLETED'].includes(detail.value?.orderStatus || '')) {
    return false
  }
  return !item.afterSaleStatus || item.afterSaleStatus === 'REJECTED'
}

function openReviewDialog(item: OrderItemView) {
  currentItem.value = item
  reviewForm.rating = 5
  reviewForm.content = ''
  resetImageFields(reviewForm.images)
  reviewDialogVisible.value = true
}

async function submitReview() {
  if (!store.currentUser || !currentItem.value) return
  await createReview({
    userId: store.currentUser.userId,
    productId: currentItem.value.productId,
    orderItemId: currentItem.value.id,
    rating: reviewForm.rating,
    content: reviewForm.content,
    imageUrls: normalizeImageUrls(reviewForm.images),
  })
  ElMessage.success('评价已提交')
  reviewDialogVisible.value = false
  await loadDetail()
}

function openAppendDialog(item: OrderItemView) {
  currentItem.value = item
  appendForm.content = ''
  resetImageFields(appendForm.images)
  appendDialogVisible.value = true
}

async function submitAppend() {
  if (!store.currentUser || !currentItem.value?.reviewId) return
  await appendReview(currentItem.value.reviewId, {
    userId: store.currentUser.userId,
    content: appendForm.content,
    imageUrls: normalizeImageUrls(appendForm.images),
  })
  ElMessage.success('追评已提交')
  appendDialogVisible.value = false
  await loadDetail()
}

function openAfterSaleDialog(item: OrderItemView) {
  currentItem.value = item
  afterSaleForm.serviceType = 'REFUND'
  afterSaleForm.reason = ''
  afterSaleForm.refundAmount = Number(item.subtotal || 0)
  afterSaleDialogVisible.value = true
}

async function submitAfterSale() {
  if (!store.currentUser || !currentItem.value || !detail.value) return
  await createAfterSale({
    userId: store.currentUser.userId,
    orderId: detail.value.id,
    orderItemId: currentItem.value.id,
    serviceType: afterSaleForm.serviceType,
    reason: afterSaleForm.reason,
    refundAmount: afterSaleForm.refundAmount,
  })
  ElMessage.success('售后申请已提交')
  afterSaleDialogVisible.value = false
  await loadDetail()
}

function addImageField(target: string[]) {
  if (target.length >= 6) return
  target.push('')
}

function removeImageField(target: string[], index: number) {
  target.splice(index, 1)
  if (!target.length) {
    target.push('')
  }
}

function resetImageFields(target: string[]) {
  target.splice(0, target.length, '')
}

function normalizeImageUrls(target: string[]) {
  return target.map((item) => item.trim()).filter(Boolean)
}

function previewImages(target: string[]) {
  return normalizeImageUrls(target)
}

watch(
  () => route.params.id,
  () => {
    loadDetail()
  },
)

onMounted(loadDetail)
</script>

<style scoped>
.order-detail-page {
  display: flex;
  flex-direction: column;
  gap: 22px;
}

.order-progress {
  padding: 18px 20px;
  margin-top: 8px;
  border: 1px solid var(--line);
  border-radius: 22px;
  background: var(--panel-soft);
}

.order-progress__head {
  display: flex;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 16px;
}

.order-progress__head h3,
.order-item-card__head h3 {
  margin: 0;
}

.order-progress__head span,
.order-address,
.order-note,
.order-log__remark,
.order-item-card__head p,
.order-item-card__meta span,
.order-shop-block__head p {
  color: var(--muted);
}

.order-metrics {
  margin-top: 22px;
}

.order-metric {
  padding: 20px;
}

.order-actions {
  margin-top: 20px;
}

.order-detail-grid {
  align-items: start;
}

.order-address,
.order-note {
  margin: 0;
  line-height: 1.7;
}

.order-shop-list {
  display: grid;
  gap: 20px;
}

.order-shop-block {
  padding: 18px;
  border: 1px solid var(--line);
  border-radius: 22px;
  background: var(--panel-soft);
}

.order-shop-block__head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 16px;
}

.order-shop-block__head p {
  margin: 6px 0 0;
}

.order-item-list {
  display: grid;
  gap: 14px;
}

.order-item-card {
  display: grid;
  grid-template-columns: auto 1fr;
  gap: 16px;
  padding: 16px;
  border: 1px solid var(--line);
  border-radius: 20px;
  background: #fff;
}

.order-item-card__image {
  width: 96px;
  height: 96px;
  border-radius: 18px;
  object-fit: cover;
}

.order-item-card__body {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.order-item-card__head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
}

.order-item-card__head p {
  margin: 8px 0 0;
}

.order-item-card__meta {
  display: flex;
  flex-wrap: wrap;
  gap: 18px;
}

.order-item-card__actions {
  margin-top: auto;
}

.image-field-list {
  width: 100%;
}

.image-field-row {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 10px;
}

.image-preview-list {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin-top: 12px;
}

.image-preview-list img {
  width: 72px;
  height: 72px;
  border-radius: 14px;
  object-fit: cover;
}

@media (max-width: 900px) {
  .order-item-card {
    grid-template-columns: 1fr;
  }

  .order-item-card__image {
    width: 100%;
    height: auto;
    aspect-ratio: 1 / 1;
  }
}

@media (max-width: 720px) {
  .order-progress__head,
  .order-shop-block__head,
  .order-item-card__head {
    flex-direction: column;
    align-items: flex-start;
  }
}
</style>
