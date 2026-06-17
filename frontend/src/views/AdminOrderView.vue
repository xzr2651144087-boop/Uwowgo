<template>
  <section class="filter-bar">
    <div class="page-heading">
      <div>
        <h1>订单管理</h1>
        <p>订单状态已细化为待支付、待发货、待收货、已签收、已完成和已取消。</p>
      </div>
    </div>
    <el-form :inline="true" :model="query">
      <el-form-item>
        <el-input v-model="query.keyword" placeholder="订单号 / 用户名" clearable />
      </el-form-item>
      <el-form-item>
        <el-select v-model="query.orderStatus" clearable placeholder="订单状态" style="width: 160px;">
          <el-option
            v-for="item in ORDER_STATUS_OPTIONS.filter((option) => option.value)"
            :key="item.value"
            :label="item.label"
            :value="item.value"
          />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-select v-model="query.paymentStatus" clearable placeholder="支付状态" style="width: 160px;">
          <el-option
            v-for="item in PAYMENT_STATUS_OPTIONS.filter((option) => option.value)"
            :key="item.value"
            :label="item.label"
            :value="item.value"
          />
        </el-select>
      </el-form-item>
      <el-form-item><el-button type="primary" @click="loadOrders">查询</el-button></el-form-item>
    </el-form>
  </section>

  <section class="table-panel">
    <el-table :data="orders" style="width: 100%;">
      <el-table-column label="订单号" prop="orderNo" min-width="180" />
      <el-table-column label="用户" prop="username" min-width="120" />
      <el-table-column label="实付" min-width="120">
        <template #default="{ row }">{{ formatCurrency(row.payAmount) }}</template>
      </el-table-column>
      <el-table-column label="订单状态" min-width="120">
        <template #default="{ row }">
          <el-tag :type="getOrderTagType(row.orderStatus)">{{ formatOrderStatus(row.orderStatus) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="支付状态" min-width="120">
        <template #default="{ row }">
          <el-tag :type="getPaymentTagType(row.paymentStatus)">{{ formatPaymentStatus(row.paymentStatus) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="下单时间" min-width="170">
        <template #default="{ row }">{{ formatDateTime(row.createdAt) }}</template>
      </el-table-column>
      <el-table-column label="操作" min-width="280">
        <template #default="{ row }">
          <div class="chip-row">
            <el-button text @click="openDetail(row.id)">详情</el-button>
            <el-button v-if="row.orderStatus === 'PAID'" text @click="openShipDialog(row.id)">发货</el-button>
            <el-button v-if="row.orderStatus === 'RECEIVED'" text @click="changeStatus(row.id, 'COMPLETED')">完成订单</el-button>
            <el-button v-if="row.orderStatus === 'CREATED'" text type="danger" @click="cancel(row.id)">取消</el-button>
          </div>
        </template>
      </el-table-column>
    </el-table>

    <div class="page-footer">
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

  <el-drawer v-model="drawerVisible" size="760px" title="订单详情">
    <div v-if="detail" class="admin-order-detail">
      <div class="admin-order-detail__meta">
        <p><strong>订单号：</strong>{{ detail.orderNo }}</p>
        <p><strong>用户：</strong>{{ detail.username }}</p>
        <p><strong>状态：</strong>{{ formatOrderStatus(detail.orderStatus) }} / {{ formatPaymentStatus(detail.paymentStatus) }}</p>
        <p><strong>实付金额：</strong>{{ formatCurrency(detail.payAmount) }}</p>
      </div>

      <el-steps :active="getOrderFlowIndex(detail.orderStatus)" finish-status="success" style="margin-bottom: 20px;">
        <el-step v-for="status in ORDER_FLOW" :key="status" :title="formatOrderStatus(status)" />
      </el-steps>

      <div v-if="detail.shipment" class="admin-order-detail__shipment">
        <p><strong>物流公司：</strong>{{ detail.shipment.logisticsCompany }}</p>
        <p><strong>运单号：</strong>{{ detail.shipment.trackingNo }}</p>
        <p><strong>物流状态：</strong>{{ formatShipmentStatus(detail.shipment.shipStatus) }}</p>
      </div>

      <el-table :data="detail.items" style="width: 100%; margin-top: 12px;">
        <el-table-column label="商品" prop="productName" min-width="160" />
        <el-table-column label="SKU" prop="skuName" min-width="160" />
        <el-table-column label="数量" prop="quantity" width="90" />
        <el-table-column label="小计" min-width="120">
          <template #default="{ row }">{{ formatCurrency(row.subtotal) }}</template>
        </el-table-column>
      </el-table>

      <el-timeline style="margin-top: 22px;">
        <el-timeline-item
          v-for="item in detail.logs"
          :key="item.id"
          :timestamp="formatDateTime(item.createdAt)"
          placement="top"
        >
          <strong>{{ formatOrderStatus(item.newStatus) }}</strong>
          <p class="admin-order-detail__remark">{{ item.remark || '订单状态已更新' }}</p>
        </el-timeline-item>
      </el-timeline>
    </div>
  </el-drawer>

  <el-dialog v-model="shipDialogVisible" title="录入物流并发货" width="480px">
    <el-form label-position="top">
      <el-form-item label="物流公司">
        <el-input v-model="shipForm.logisticsCompany" placeholder="例如：顺丰速运" />
      </el-form-item>
      <el-form-item label="运单号">
        <el-input v-model="shipForm.trackingNo" placeholder="请输入运单号" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="shipDialogVisible = false">取消</el-button>
      <el-button type="primary" @click="submitShip">确认发货</el-button>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { cancelOrder, fetchAdminOrders, fetchOrderDetail, shipOrder, updateOrderStatus } from '@/api/order'
import { useUserStore } from '@/stores/user'
import type { OrderDetail, OrderListItem } from '@/types'
import {
  ORDER_FLOW,
  ORDER_STATUS_OPTIONS,
  PAYMENT_STATUS_OPTIONS,
  formatCurrency,
  formatDateTime,
  formatOrderStatus,
  formatPaymentStatus,
  formatShipmentStatus,
  getOrderFlowIndex,
  getOrderTagType,
  getPaymentTagType,
} from '@/utils/display'

const store = useUserStore()
const orders = ref<OrderListItem[]>([])
const detail = ref<OrderDetail>()
const total = ref(0)
const drawerVisible = ref(false)
const shipDialogVisible = ref(false)
const shipOrderId = ref<number>()
const shipForm = reactive({
  logisticsCompany: '',
  trackingNo: '',
})
const query = reactive({
  keyword: '',
  orderStatus: '',
  paymentStatus: '',
  page: 1,
  size: 8,
})

async function loadOrders() {
  const page = await fetchAdminOrders(query)
  orders.value = page.records
  total.value = page.total
}

async function openDetail(id: number) {
  detail.value = await fetchOrderDetail(id)
  drawerVisible.value = true
}

function openShipDialog(id: number) {
  shipOrderId.value = id
  shipForm.logisticsCompany = ''
  shipForm.trackingNo = ''
  shipDialogVisible.value = true
}

async function submitShip() {
  if (!shipOrderId.value) return
  if (!shipForm.logisticsCompany.trim() || !shipForm.trackingNo.trim()) {
    ElMessage.warning('请先填写物流公司和运单号')
    return
  }

  await shipOrder(shipOrderId.value, {
    logisticsCompany: shipForm.logisticsCompany.trim(),
    trackingNo: shipForm.trackingNo.trim(),
  })
  ElMessage.success('订单已发货')
  shipDialogVisible.value = false
  loadOrders()
}

async function changeStatus(id: number, status: string) {
  await updateOrderStatus(id, status)
  ElMessage.success('订单状态已更新')
  loadOrders()
}

async function cancel(id: number) {
  await cancelOrder(id, store.currentUser?.userId || 1)
  ElMessage.success('订单已取消')
  loadOrders()
}

function handlePageChange(page: number) {
  query.page = page
  loadOrders()
}

onMounted(loadOrders)
</script>

<style scoped>
.page-footer {
  display: flex;
  justify-content: flex-end;
  margin-top: 18px;
}

.admin-order-detail__meta p,
.admin-order-detail__shipment p {
  margin: 0 0 8px;
}

.admin-order-detail__shipment {
  padding: 16px 18px;
  border: 1px solid var(--line);
  border-radius: 18px;
  background: var(--panel-soft);
}

.admin-order-detail__remark {
  margin: 6px 0 0;
  color: var(--muted);
}
</style>
