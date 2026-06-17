<template>
  <div class="support-page">
    <section class="grid-2 support-hero">
      <div class="section-card">
        <div class="page-heading">
          <div>
            <h1>客服与售后</h1>
            <p>可提交客服工单，也能集中查看自己的售后进度。</p>
          </div>
        </div>
        <el-form label-position="top" class="support-form">
          <el-form-item label="关联订单">
            <el-input v-model="ticketForm.orderIdText" placeholder="可选，填写订单 ID 方便客服更快定位" />
          </el-form-item>
          <el-form-item label="工单主题">
            <el-input v-model="ticketForm.subject" maxlength="40" show-word-limit placeholder="例如：订单咨询、商品问题、物流异常" />
          </el-form-item>
          <el-form-item label="咨询内容">
            <el-input
              v-model="ticketForm.content"
              type="textarea"
              :rows="5"
              maxlength="300"
              show-word-limit
              placeholder="请输入你想咨询的问题"
            />
          </el-form-item>
          <el-button type="primary" size="large" @click="submitTicket">提交工单</el-button>
        </el-form>
      </div>

      <div class="section-card">
        <div class="page-heading">
          <div>
            <h2>常用入口</h2>
            <p>订单发货后可继续追踪物流，签收后支持评价和售后。</p>
          </div>
        </div>
        <div class="support-guide">
          <div class="support-guide__item">
            <strong>订单咨询</strong>
            <span>支付、发货、物流异常等问题都可以直接建工单。</span>
          </div>
          <div class="support-guide__item">
            <strong>商品咨询</strong>
            <span>商品详情页支持一键联系客服，咨询规格、库存和适配问题。</span>
          </div>
          <div class="support-guide__item">
            <strong>售后申请</strong>
            <span>请到订单详情页针对具体商品发起退款、退货退款或换货。</span>
          </div>
        </div>
      </div>
    </section>

    <section class="section-card">
      <div class="page-heading">
        <div>
          <h2>我的工单</h2>
          <p>点开后可继续回复客服，工单关闭后也能重新打开。</p>
        </div>
      </div>
      <el-table :data="tickets" style="width: 100%;">
        <el-table-column label="工单号" prop="ticketNo" min-width="170" />
        <el-table-column label="主题" prop="subject" min-width="180" />
        <el-table-column label="关联订单" min-width="110">
          <template #default="{ row }">{{ row.orderId || '--' }}</template>
        </el-table-column>
        <el-table-column label="状态" min-width="120">
          <template #default="{ row }">
            <el-tag :type="getSupportTagType(row.status)">{{ formatSupportStatus(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="最近更新" min-width="170">
          <template #default="{ row }">{{ formatDateTime(row.lastMessageAt || row.createdAt) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="140">
          <template #default="{ row }">
            <el-button text @click="openTicket(row.id)">查看对话</el-button>
          </template>
        </el-table-column>
      </el-table>
    </section>

    <section class="section-card">
      <div class="page-heading">
        <div>
          <h2>售后记录</h2>
          <p>这里会集中显示你的售后申请处理状态。</p>
        </div>
      </div>
      <el-table :data="afterSales" style="width: 100%;">
        <el-table-column label="售后单号" prop="afterSaleNo" min-width="170" />
        <el-table-column label="关联订单" prop="orderId" width="110" />
        <el-table-column label="类型" min-width="120">
          <template #default="{ row }">{{ formatAfterSaleType(row.serviceType) }}</template>
        </el-table-column>
        <el-table-column label="退款金额" min-width="120">
          <template #default="{ row }">{{ formatCurrency(row.refundAmount) }}</template>
        </el-table-column>
        <el-table-column label="状态" min-width="120">
          <template #default="{ row }">
            <el-tag :type="getAfterSaleTagType(row.status)">{{ formatAfterSaleStatus(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="申请时间" min-width="170">
          <template #default="{ row }">{{ formatDateTime(row.createdAt) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="140">
          <template #default="{ row }">
            <el-button text @click="router.push(`/orders/${row.orderId}`)">查看订单</el-button>
          </template>
        </el-table-column>
      </el-table>
    </section>
  </div>

  <el-drawer v-model="drawerVisible" size="680px" title="工单对话">
    <div v-if="activeTicket" class="support-drawer">
      <div class="support-drawer__meta">
        <p><strong>工单号：</strong>{{ activeTicket.ticketNo }}</p>
        <p><strong>主题：</strong>{{ activeTicket.subject }}</p>
        <p><strong>状态：</strong>{{ formatSupportStatus(activeTicket.status) }}</p>
      </div>

      <div class="support-message-list">
        <article
          v-for="message in activeTicket.messages"
          :key="message.id"
          class="support-message"
          :class="{ 'support-message--self': message.senderRole === 'CUSTOMER' }"
        >
          <strong>{{ message.senderRole === 'CUSTOMER' ? '我' : '客服' }}</strong>
          <p>{{ message.content }}</p>
          <span>{{ formatDateTime(message.createdAt) }}</span>
        </article>
      </div>

      <div class="support-reply">
        <el-input
          v-model="replyText"
          type="textarea"
          :rows="4"
          maxlength="300"
          show-word-limit
          placeholder="继续补充问题，或回复客服消息"
        />
        <div class="chip-row support-reply__actions">
          <el-button v-if="activeTicket.status !== 'CLOSED'" round plain @click="updateStatus('CLOSED')">
            关闭工单
          </el-button>
          <el-button v-else round plain @click="updateStatus('PROCESSING')">
            重新打开
          </el-button>
          <el-button type="primary" @click="sendReply">发送消息</el-button>
        </div>
      </div>
    </div>
  </el-drawer>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { fetchUserAfterSales } from '@/api/afterSale'
import {
  createSupportTicket,
  fetchSupportTicketDetail,
  fetchUserSupportTickets,
  sendSupportMessage,
  updateSupportTicketStatus,
} from '@/api/support'
import { useUserStore } from '@/stores/user'
import { emitNotificationRefresh } from '@/utils/notificationCenter'
import type { AfterSaleRecord, SupportTicketDetail, SupportTicketSummary } from '@/types'
import {
  formatAfterSaleStatus,
  formatAfterSaleType,
  formatCurrency,
  formatDateTime,
  formatSupportStatus,
  getAfterSaleTagType,
  getSupportTagType,
} from '@/utils/display'

const route = useRoute()
const router = useRouter()
const store = useUserStore()
const tickets = ref<SupportTicketSummary[]>([])
const afterSales = ref<AfterSaleRecord[]>([])
const activeTicket = ref<SupportTicketDetail>()
const drawerVisible = ref(false)
const replyText = ref('')
const ticketForm = reactive({
  orderIdText: route.query.orderId ? String(route.query.orderId) : '',
  subject: route.query.subject ? String(route.query.subject) : '订单咨询',
  content: '',
})

async function loadData() {
  if (!store.currentUser) return
  const [ticketList, afterSaleList] = await Promise.all([
    fetchUserSupportTickets(store.currentUser.userId),
    fetchUserAfterSales(store.currentUser.userId),
  ])
  tickets.value = ticketList
  afterSales.value = afterSaleList
}

async function submitTicket() {
  if (!store.currentUser) return
  if (!ticketForm.subject.trim() || !ticketForm.content.trim()) {
    ElMessage.warning('请先填写工单主题和咨询内容')
    return
  }

  const orderId = ticketForm.orderIdText.trim() ? Number(ticketForm.orderIdText.trim()) : null
  if (ticketForm.orderIdText.trim() && Number.isNaN(orderId)) {
    ElMessage.warning('关联订单请输入数字 ID')
    return
  }

  const detail = await createSupportTicket({
    userId: store.currentUser.userId,
    orderId,
    subject: ticketForm.subject.trim(),
    content: ticketForm.content.trim(),
  })

  ElMessage.success('工单已提交')
  emitNotificationRefresh()
  ticketForm.content = ''
  activeTicket.value = detail
  drawerVisible.value = true
  await loadData()
}

async function openTicket(id: number) {
  activeTicket.value = await fetchSupportTicketDetail(id)
  drawerVisible.value = true
}

async function sendReply() {
  if (!store.currentUser || !activeTicket.value || !replyText.value.trim()) {
    return
  }

  activeTicket.value = await sendSupportMessage(activeTicket.value.id, {
    senderId: store.currentUser.userId,
    senderRole: 'CUSTOMER',
    content: replyText.value.trim(),
  })
  replyText.value = ''
  await loadData()
}

async function updateStatus(status: string) {
  if (!activeTicket.value) return
  activeTicket.value = await updateSupportTicketStatus(activeTicket.value.id, status)
  ElMessage.success(status === 'CLOSED' ? '工单已关闭' : '工单已重新打开')
  await loadData()
}

watch(
  () => route.query.orderId,
  (orderId) => {
    ticketForm.orderIdText = orderId ? String(orderId) : ''
  },
)

watch(
  () => route.query.subject,
  (subject) => {
    if (subject) {
      ticketForm.subject = String(subject)
    }
  },
)

onMounted(loadData)
</script>

<style scoped>
.support-page {
  display: flex;
  flex-direction: column;
  gap: 22px;
}

.support-form :deep(.el-button) {
  width: 100%;
}

.support-guide {
  display: grid;
  gap: 16px;
}

.support-guide__item {
  padding: 18px 20px;
  border: 1px solid var(--line);
  border-radius: 20px;
  background: var(--panel-soft);
}

.support-guide__item strong,
.support-guide__item span {
  display: block;
}

.support-guide__item span {
  margin-top: 8px;
  color: var(--muted);
  line-height: 1.6;
}

.support-drawer {
  display: flex;
  flex-direction: column;
  gap: 18px;
}

.support-drawer__meta p {
  margin: 0 0 8px;
}

.support-message-list {
  display: grid;
  gap: 12px;
}

.support-message {
  padding: 16px 18px;
  border: 1px solid var(--line);
  border-radius: 18px;
  background: var(--panel-soft);
}

.support-message--self {
  background: #f8ebe6;
  border-color: #edd6ce;
}

.support-message strong,
.support-message span {
  display: block;
}

.support-message p {
  margin: 8px 0;
  line-height: 1.6;
}

.support-message span {
  color: var(--muted);
  font-size: 0.88rem;
}

.support-reply {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.support-reply__actions {
  justify-content: flex-end;
}
</style>
