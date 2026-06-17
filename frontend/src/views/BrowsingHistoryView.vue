<template>
  <div class="history-page">
    <section class="section-card">
      <div class="page-heading">
        <div>
          <h1>浏览记录</h1>
          <p>最近看过的商品都会保留在这里，方便继续比较。</p>
        </div>
        <el-button v-if="histories.length" round plain @click="handleClear">清空记录</el-button>
      </div>

      <div v-if="histories.length" class="history-list">
        <article v-for="item in histories" :key="item.id" class="history-card">
          <img :src="item.mainImage || fallbackImage" :alt="item.productName" class="history-card__image" />
          <div class="history-card__body">
            <div class="history-card__head">
              <div>
                <h3>{{ item.productName }}</h3>
                <p>商品编号 {{ item.productNo }}</p>
              </div>
              <strong>{{ formatCurrency(item.minPrice) }}</strong>
            </div>
            <div class="history-card__meta">
              <span>浏览 {{ item.viewCount }} 次</span>
              <span>最近一次 {{ formatDateTime(item.updatedAt) }}</span>
            </div>
            <div class="chip-row">
              <el-button round @click="router.push(`/products/${item.productId}`)">继续查看</el-button>
              <el-button round plain type="danger" @click="handleRemove(item.productId)">删除记录</el-button>
            </div>
          </div>
        </article>
      </div>
      <el-empty v-else description="还没有浏览记录" />
    </section>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { clearBrowsingHistory, fetchBrowsingHistory, removeBrowsingHistory } from '@/api/history'
import { useUserStore } from '@/stores/user'
import { formatCurrency, formatDateTime } from '@/utils/display'
import type { BrowsingHistoryItem } from '@/types'

const router = useRouter()
const store = useUserStore()
const histories = ref<BrowsingHistoryItem[]>([])
const fallbackImage = 'https://picsum.photos/seed/uwowgo-history/600/600'

async function loadHistories() {
  if (!store.currentUser) return
  histories.value = await fetchBrowsingHistory(store.currentUser.userId)
}

async function handleRemove(productId: number) {
  if (!store.currentUser) return
  await removeBrowsingHistory(store.currentUser.userId, productId)
  ElMessage.success('已删除浏览记录')
  loadHistories()
}

async function handleClear() {
  if (!store.currentUser) return
  await clearBrowsingHistory(store.currentUser.userId)
  ElMessage.success('浏览记录已清空')
  loadHistories()
}

onMounted(loadHistories)
</script>

<style scoped>
.history-page {
  display: flex;
  flex-direction: column;
  gap: 22px;
}

.history-list {
  display: grid;
  gap: 16px;
}

.history-card {
  display: grid;
  grid-template-columns: 120px 1fr;
  gap: 18px;
  padding: 18px;
  border: 1px solid var(--line);
  border-radius: 22px;
  background: var(--panel-soft);
}

.history-card__image {
  width: 120px;
  height: 120px;
  border-radius: 18px;
  object-fit: cover;
}

.history-card__body {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.history-card__head,
.history-card__meta {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.history-card__head h3,
.history-card__head p {
  margin: 0;
}

.history-card__head p,
.history-card__meta {
  color: var(--muted);
}

.history-card__head strong {
  font-size: 1.2rem;
  color: var(--brand-deep);
}

@media (max-width: 720px) {
  .history-card,
  .history-card__head,
  .history-card__meta {
    grid-template-columns: 1fr;
    flex-direction: column;
    align-items: flex-start;
  }

  .history-card__image {
    width: 100%;
    height: 220px;
  }
}
</style>
