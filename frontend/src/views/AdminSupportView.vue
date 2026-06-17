<template>
  <section class="filter-bar">
    <div class="page-heading">
      <div>
        <h1>客服工单</h1>
        <p>查看用户工单、继续回复，并根据处理结果关闭或重开工单。</p>
      </div>
    </div>
    <el-form :inline="true" :model="query">
      <el-form-item>
        <el-select v-model="query.status" clearable placeholder="工单状态" style="width: 180px;">
          <el-option
            v-for="item in SUPPORT_STATUS_OPTIONS.filter((option) => option.value)"
            :key="item.value"
            :label="item.label"
            :value="item.value"
          />
        </el-select>
      </el-form-item>
      <el-form-item><el-button type="primary" @click="loadTickets">查询</el-button></el-form-item>
    </el-form>
  </section>

  <section class="table-panel">
    <el-table :data="tickets" style="width: 100%;">
      <el-table-column label="工单号" prop="ticketNo" min-width="170" />
      <el-table-column label="用户" prop="username" min-width="120" />
      <el-table-column label="关联订单" min-width="110">
        <template #default="{ row }">{{ row.orderId || '--' }}</template>
      </el-table-column>
      <el-table-column label="主题" prop="subject" min-width="200" show-overflow-tooltip />
      <el-table-column label="状态" min-width="120">
        <template #default="{ row }">
          <el-tag :type="getSupportTagType(row.status)">{{ formatSupportStatus(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="最近消息" min-width="170">
        <template #default="{ row }">{{ formatDateTime(row.lastMessageAt || row.createdAt) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="140">
        <template #default="{ row }">
          <el-button text @click="openDetail(row.id)">查看</el-button>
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

  <el-drawer v-model="drawerVisible" size="760px" title="工单详情">
    <div v-if="detail" class="support-admin-drawer">
      <div class="support-admin-drawer__meta">
        <p><strong>工单号：</strong>{{ detail.ticketNo }}</p>
        <p><strong>用户：</strong>{{ detail.username || detail.userId }}</p>
        <p><strong>主题：</strong>{{ detail.subject }}</p>
        <p><strong>状态：</strong>{{ formatSupportStatus(detail.status) }}</p>
      </div>

      <div class="support-admin-drawer__messages">
        <article
          v-for="message in detail.messages"
          :key="message.id"
          class="support-admin-message"
          :class="{ 'support-admin-message--admin': message.senderRole === 'ADMIN' }"
        >
          <strong>{{ message.senderRole === 'ADMIN' ? '客服' : '用户' }}</strong>
          <p>{{ message.content }}</p>
          <span>{{ formatDateTime(message.createdAt) }}</span>
        </article>
      </div>

      <el-input
        v-model="replyText"
        type="textarea"
        :rows="4"
        maxlength="300"
        show-word-limit
        placeholder="继续回复用户"
      />

      <div class="chip-row support-admin-drawer__actions">
        <el-button v-if="detail.status !== 'CLOSED'" round plain @click="changeStatus('CLOSED')">关闭工单</el-button>
        <el-button v-else round plain @click="changeStatus('PROCESSING')">重新打开</el-button>
        <el-button type="primary" @click="sendReply">发送回复</el-button>
      </div>
    </div>
  </el-drawer>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import {
  fetchAdminSupportTickets,
  fetchSupportTicketDetail,
  sendSupportMessage,
  updateSupportTicketStatus,
} from '@/api/support'
import { useUserStore } from '@/stores/user'
import type { SupportTicketDetail, SupportTicketSummary } from '@/types'
import {
  SUPPORT_STATUS_OPTIONS,
  formatDateTime,
  formatSupportStatus,
  getSupportTagType,
} from '@/utils/display'

const store = useUserStore()
const tickets = ref<SupportTicketSummary[]>([])
const detail = ref<SupportTicketDetail>()
const total = ref(0)
const drawerVisible = ref(false)
const replyText = ref('')
const query = reactive({
  status: '',
  page: 1,
  size: 8,
})

async function loadTickets() {
  const page = await fetchAdminSupportTickets(query)
  tickets.value = page.records
  total.value = page.total
}

async function openDetail(id: number) {
  detail.value = await fetchSupportTicketDetail(id)
  drawerVisible.value = true
}

async function sendReply() {
  if (!store.currentUser || !detail.value || !replyText.value.trim()) return
  detail.value = await sendSupportMessage(detail.value.id, {
    senderId: store.currentUser.userId,
    senderRole: 'ADMIN',
    content: replyText.value.trim(),
  })
  replyText.value = ''
  ElMessage.success('回复已发送')
  loadTickets()
}

async function changeStatus(status: string) {
  if (!detail.value) return
  detail.value = await updateSupportTicketStatus(detail.value.id, status)
  ElMessage.success(status === 'CLOSED' ? '工单已关闭' : '工单已重新打开')
  loadTickets()
}

function handlePageChange(page: number) {
  query.page = page
  loadTickets()
}

onMounted(loadTickets)
</script>

<style scoped>
.page-footer {
  display: flex;
  justify-content: flex-end;
  margin-top: 18px;
}

.support-admin-drawer {
  display: flex;
  flex-direction: column;
  gap: 18px;
}

.support-admin-drawer__meta p {
  margin: 0 0 8px;
}

.support-admin-drawer__messages {
  display: grid;
  gap: 12px;
}

.support-admin-message {
  padding: 16px 18px;
  border: 1px solid var(--line);
  border-radius: 18px;
  background: var(--panel-soft);
}

.support-admin-message--admin {
  background: #f8ebe6;
  border-color: #edd6ce;
}

.support-admin-message p {
  margin: 8px 0;
  line-height: 1.6;
}

.support-admin-message span {
  color: var(--muted);
  font-size: 0.88rem;
}

.support-admin-drawer__actions {
  justify-content: flex-end;
}
</style>
