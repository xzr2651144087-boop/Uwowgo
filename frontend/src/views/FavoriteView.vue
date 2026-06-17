<template>
  <div class="favorites-page">
    <section class="section-card">
      <div class="page-heading">
        <div>
          <h1>收藏夹</h1>
          <p>常看的商品先收起来，后面下单更方便。</p>
        </div>
        <el-button round @click="router.push('/products')">继续逛逛</el-button>
      </div>

      <div v-if="favorites.length" class="favorites-grid">
        <article v-for="item in favorites" :key="item.id" class="favorite-card">
          <img :src="item.mainImage || fallbackImage" :alt="item.productName" class="favorite-card__image" />
          <div class="favorite-card__body">
            <h3>{{ item.productName }}</h3>
            <p>到手价 {{ formatCurrency(item.minPrice) }}</p>
            <div class="chip-row">
              <el-button round @click="router.push(`/products/${item.productId}`)">查看商品</el-button>
              <el-button round plain type="danger" @click="handleRemove(item.productId)">取消收藏</el-button>
            </div>
          </div>
        </article>
      </div>
      <el-empty v-else description="还没有收藏商品" />
    </section>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { fetchFavorites, removeFavorite } from '@/api/favorite'
import { useUserStore } from '@/stores/user'
import { formatCurrency } from '@/utils/display'
import type { FavoriteItem } from '@/types'

const router = useRouter()
const store = useUserStore()
const favorites = ref<FavoriteItem[]>([])
const fallbackImage = 'https://picsum.photos/seed/uwowgo-favorite/600/600'

async function loadFavorites() {
  if (!store.currentUser) return
  favorites.value = await fetchFavorites(store.currentUser.userId)
}

async function handleRemove(productId: number) {
  if (!store.currentUser) return
  await removeFavorite(store.currentUser.userId, productId)
  ElMessage.success('已取消收藏')
  loadFavorites()
}

onMounted(loadFavorites)
</script>

<style scoped>
.favorites-page {
  display: flex;
  flex-direction: column;
  gap: 22px;
}

.favorites-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 16px;
}

.favorite-card {
  display: grid;
  grid-template-columns: 160px 1fr;
  gap: 18px;
  padding: 18px;
  border: 1px solid var(--line);
  border-radius: 22px;
  background: var(--panel-soft);
}

.favorite-card__image {
  width: 100%;
  height: 160px;
  border-radius: 18px;
  object-fit: cover;
}

.favorite-card__body {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.favorite-card__body h3,
.favorite-card__body p {
  margin: 0;
}

.favorite-card__body p {
  color: var(--muted);
}

@media (max-width: 960px) {
  .favorites-grid,
  .favorite-card {
    grid-template-columns: 1fr;
  }
}
</style>
