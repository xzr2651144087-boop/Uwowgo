<template>
  <header class="topbar">
    <div class="topbar__brand" @click="router.push('/')">
      <BrandLogo size="sm" subtitle="简单挑选，放心下单" />
    </div>

    <nav class="topbar__nav" aria-label="主导航">
      <button
        v-for="item in navItems"
        :key="item.path"
        type="button"
        class="topbar__nav-item"
        :class="{ 'topbar__nav-item--active': isActive(item.path) }"
        @click="router.push(item.path)"
      >
        <span>{{ item.label }}</span>
        <em v-if="item.path === '/notifications' && unreadCount > 0" class="topbar__badge">
          {{ unreadCount > 99 ? '99+' : unreadCount }}
        </em>
      </button>
    </nav>

    <div class="topbar__actions">
      <template v-if="store.currentUser">
        <div class="topbar__user">
          <span>{{ store.currentUser.nickname || store.currentUser.username }}</span>
          <small>{{ store.isAdmin ? '管理员账号' : '会员账号' }}</small>
        </div>
        <el-button round plain @click="handleLogout">退出登录</el-button>
      </template>
      <template v-else>
        <el-button type="primary" round @click="router.push('/login')">登录 / 注册</el-button>
      </template>
    </div>
  </header>
</template>

<script setup lang="ts">
import { computed, onMounted, onUnmounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import BrandLogo from '@/components/BrandLogo.vue'
import { fetchUnreadNotificationCount } from '@/api/notification'
import { useUserStore } from '@/stores/user'
import { NOTIFICATION_REFRESH_EVENT } from '@/utils/notificationCenter'

const route = useRoute()
const router = useRouter()
const store = useUserStore()
const unreadCount = ref(0)

const navItems = computed(() => {
  const items = [
    { label: '首页', path: '/' },
    { label: '全部商品', path: '/products' },
    { label: '店铺街', path: '/shops' },
  ]

  if (store.currentUser?.role === 'CUSTOMER') {
    items.push(
      { label: '购物车', path: '/cart' },
      { label: '收藏夹', path: '/favorites' },
      { label: '浏览记录', path: '/history' },
      { label: '收货地址', path: '/addresses' },
      { label: '我的订单', path: '/orders' },
      { label: '消息中心', path: '/notifications' },
      { label: '客服售后', path: '/support' },
    )
  }

  if (store.isAdmin) {
    items.push({ label: '后台管理', path: '/admin/dashboard' })
  }

  return items
})

async function loadUnreadCount() {
  if (store.currentUser?.role !== 'CUSTOMER') {
    unreadCount.value = 0
    return
  }
  unreadCount.value = await fetchUnreadNotificationCount(store.currentUser.userId)
}

function isActive(path: string) {
  if (path === '/') {
    return route.path === '/'
  }
  return route.path.startsWith(path)
}

function handleLogout() {
  store.logout()
  router.push('/login')
}

watch(
  () => [store.currentUser?.userId, route.fullPath],
  () => {
    loadUnreadCount()
  },
  { immediate: true },
)

onMounted(loadUnreadCount)
onMounted(() => {
  window.addEventListener(NOTIFICATION_REFRESH_EVENT, loadUnreadCount)
})

onUnmounted(() => {
  window.removeEventListener(NOTIFICATION_REFRESH_EVENT, loadUnreadCount)
})
</script>

<style scoped>
.topbar {
  display: grid;
  grid-template-columns: auto 1fr auto;
  align-items: center;
  gap: 18px;
  padding: 16px 0 24px;
}

.topbar__brand {
  cursor: pointer;
}

.topbar__nav {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.topbar__nav-item {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 10px 16px;
  border: 1px solid var(--line);
  border-radius: 999px;
  background: var(--panel);
  color: var(--muted);
  cursor: pointer;
  transition: color 0.2s ease, border-color 0.2s ease, background 0.2s ease;
}

.topbar__nav-item--active {
  color: var(--brand);
  border-color: rgba(190, 75, 52, 0.2);
  background: #f9eee9;
}

.topbar__badge {
  padding: 2px 8px;
  border-radius: 999px;
  background: var(--brand);
  color: #fff;
  font-style: normal;
  font-size: 0.78rem;
  line-height: 1.5;
}

.topbar__actions {
  display: flex;
  align-items: center;
  gap: 12px;
}

.topbar__user {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
}

.topbar__user span {
  font-weight: 600;
}

.topbar__user small {
  color: var(--muted);
}

@media (max-width: 1080px) {
  .topbar {
    grid-template-columns: 1fr;
    align-items: flex-start;
  }

  .topbar__actions,
  .topbar__user {
    align-items: flex-start;
  }
}
</style>
