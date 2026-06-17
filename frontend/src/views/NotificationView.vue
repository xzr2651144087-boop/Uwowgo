<template>
  <div class="notification-page">
    <section class="section-card">
      <div class="page-heading">
        <div>
          <h1>消息中心</h1>
          <p>订单、支付、物流、客服和售后更新都会集中提醒。</p>
        </div>
        <el-button v-if="notifications.length" round plain @click="handleMarkAllRead">全部设为已读</el-button>
      </div>

      <div v-if="notifications.length" class="notification-list">
        <article
          v-for="item in notifications"
          :key="item.id"
          class="notification-card"
          :class="{ 'notification-card--unread': item.readStatus === 0 }"
        >
          <div class="notification-card__head">
            <div>
              <h3>{{ item.title }}</h3>
              <p>{{ formatDateTime(item.createdAt) }}</p>
            </div>
            <el-tag :type="item.readStatus === 0 ? 'danger' : 'info'">
              {{ item.readStatus === 0 ? '未读' : '已读' }}
            </el-tag>
          </div>
          <p class="notification-card__content">{{ item.content }}</p>
          <div class="chip-row">
            <el-button v-if="item.readStatus === 0" round plain @click="handleRead(item.id)">标记已读</el-button>
            <el-button round @click="handleJump(item)">查看详情</el-button>
          </div>
        </article>
      </div>
      <el-empty v-else description="暂时没有新消息" />

      <div class="notification-pagination">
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
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  fetchNotifications,
  markAllNotificationsRead,
  markNotificationRead,
} from '@/api/notification'
import { useUserStore } from '@/stores/user'
import { formatDateTime } from '@/utils/display'
import { emitNotificationRefresh } from '@/utils/notificationCenter'
import type { UserNotificationItem } from '@/types'

const router = useRouter()
const store = useUserStore()
const notifications = ref<UserNotificationItem[]>([])
const total = ref(0)
const query = reactive({
  page: 1,
  size: 8,
})

async function loadNotifications() {
  if (!store.currentUser) return
  const page = await fetchNotifications({
    userId: store.currentUser.userId,
    page: query.page,
    size: query.size,
  })
  notifications.value = page.records
  total.value = page.total
}

async function handleRead(id: number) {
  if (!store.currentUser) return
  await markNotificationRead(id, store.currentUser.userId)
  ElMessage.success('已标记为已读')
  emitNotificationRefresh()
  loadNotifications()
}

async function handleMarkAllRead() {
  if (!store.currentUser) return
  await markAllNotificationsRead(store.currentUser.userId)
  ElMessage.success('消息已全部设为已读')
  emitNotificationRefresh()
  loadNotifications()
}

function handleJump(item: UserNotificationItem) {
  if (item.bizType === 'ORDER' || item.bizType === 'PAYMENT') {
    router.push(`/orders/${item.bizId}`)
    return
  }
  if (item.bizType === 'SUPPORT' || item.bizType === 'AFTER_SALE') {
    router.push('/support')
    return
  }
}

function handlePageChange(page: number) {
  query.page = page
  loadNotifications()
}

onMounted(loadNotifications)
</script>

<style scoped>
.notification-page {
  display: flex;
  flex-direction: column;
  gap: 22px;
}

.notification-list {
  display: grid;
  gap: 16px;
}

.notification-card {
  padding: 20px;
  border: 1px solid var(--line);
  border-radius: 22px;
  background: var(--panel-soft);
}

.notification-card--unread {
  border-color: rgba(190, 75, 52, 0.28);
  background: #fcf3ef;
}

.notification-card__head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
}

.notification-card__head h3,
.notification-card__head p,
.notification-card__content {
  margin: 0;
}

.notification-card__head p {
  margin-top: 6px;
  color: var(--muted);
}

.notification-card__content {
  margin-top: 14px;
  color: var(--text);
  line-height: 1.7;
}

.notification-pagination {
  display: flex;
  justify-content: flex-end;
  margin-top: 22px;
}

@media (max-width: 720px) {
  .notification-card__head {
    flex-direction: column;
  }
}
</style>
