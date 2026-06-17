<template>
  <div class="admin-layout">
    <aside class="admin-layout__aside">
      <div class="admin-layout__logo">
        <BrandLogo size="sm" subtitle="运营后台" />
      </div>
      <el-menu :default-active="route.path" router class="admin-layout__menu">
        <el-menu-item index="/admin/dashboard">数据看板</el-menu-item>
        <el-menu-item index="/admin/products">商品管理</el-menu-item>
        <el-menu-item index="/admin/reviews">评价管理</el-menu-item>
        <el-menu-item index="/admin/users">用户管理</el-menu-item>
        <el-menu-item index="/admin/orders">订单管理</el-menu-item>
        <el-menu-item index="/admin/after-sales">售后管理</el-menu-item>
        <el-menu-item index="/admin/support">客服工单</el-menu-item>
        <el-menu-item index="/admin/categories">分类管理</el-menu-item>
        <el-menu-item index="/admin/brands">品牌管理</el-menu-item>
        <el-menu-item index="/admin/coupons">优惠券管理</el-menu-item>
      </el-menu>
    </aside>

    <section class="admin-layout__content">
      <header class="admin-layout__topbar">
        <div>
          <strong>{{ route.meta.title || '后台管理' }}</strong>
        </div>
        <div class="admin-layout__user">
          <span>{{ store.currentUser?.nickname || store.currentUser?.username }}</span>
          <el-button round @click="goHome">返回商城</el-button>
        </div>
      </header>
      <div class="admin-layout__page">
        <RouterView />
      </div>
    </section>
  </div>
</template>

<script setup lang="ts">
import { RouterView, useRoute, useRouter } from 'vue-router'
import BrandLogo from '@/components/BrandLogo.vue'
import { useUserStore } from '@/stores/user'

const route = useRoute()
const router = useRouter()
const store = useUserStore()

function goHome() {
  router.push('/')
}
</script>

<style scoped>
.admin-layout {
  display: grid;
  grid-template-columns: 260px 1fr;
  min-height: 100vh;
  background: #f5f1ec;
}

.admin-layout__aside {
  padding: 24px 18px;
  border-right: 1px solid var(--line);
  background: #fffaf7;
}

.admin-layout__logo {
  margin-bottom: 20px;
}

.admin-layout__menu {
  border-right: none;
  background: transparent;
}

.admin-layout__content {
  display: flex;
  flex-direction: column;
}

.admin-layout__topbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  padding: 20px 28px;
  border-bottom: 1px solid var(--line);
  background: #fffdfb;
}

.admin-layout__user {
  display: flex;
  align-items: center;
  gap: 12px;
}

.admin-layout__page {
  padding: 22px 28px 28px;
}

@media (max-width: 1080px) {
  .admin-layout {
    grid-template-columns: 1fr;
  }

  .admin-layout__aside {
    border-right: none;
    border-bottom: 1px solid var(--line);
  }
}
</style>
