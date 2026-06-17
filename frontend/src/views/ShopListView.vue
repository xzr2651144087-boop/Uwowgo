<template>
  <div class="shop-page">
    <section class="page-heading">
      <div>
        <h1>店铺街</h1>
        <p>按店铺浏览商品，关注常逛店铺后，后续找货会更快。</p>
      </div>
    </section>

    <section v-if="followedShops.length" class="section-card">
      <div class="page-heading shop-section__heading">
        <div>
          <h2>我关注的店铺</h2>
          <p>这里会保留你已经关注的店铺。</p>
        </div>
      </div>
      <div class="shop-grid">
        <article
          v-for="shop in followedShops"
          :key="`followed-${shop.id}`"
          class="shop-card"
          @click="goDetail(shop.id)"
        >
          <div class="shop-card__head">
            <div class="shop-card__logo">{{ getShopInitial(shop.shopName) }}</div>
            <div>
              <strong>{{ shop.shopName }}</strong>
              <p>{{ shop.slogan || '好店持续上新中' }}</p>
            </div>
          </div>
          <div class="shop-card__meta">
            <span>{{ shop.productCount }} 件商品</span>
            <span>{{ shop.followerCount }} 人关注</span>
          </div>
        </article>
      </div>
    </section>

    <section class="content-panel">
      <div class="shop-section__heading shop-section__heading--compact">
        <div>
          <h2>全部店铺</h2>
          <p>进入店铺后可以按店铺维度浏览商品。</p>
        </div>
      </div>
      <div v-if="shops.length" class="shop-grid">
        <article v-for="shop in shops" :key="shop.id" class="shop-card" @click="goDetail(shop.id)">
          <div class="shop-card__head">
            <div class="shop-card__logo">{{ getShopInitial(shop.shopName) }}</div>
            <div>
              <strong>{{ shop.shopName }}</strong>
              <p>{{ shop.slogan || '欢迎进店看看' }}</p>
            </div>
          </div>
          <p class="shop-card__desc">{{ shop.description || '店铺内商品支持下单、评价、售后与客服咨询。' }}</p>
          <div class="shop-card__meta">
            <span>{{ shop.productCount }} 件商品</span>
            <span>{{ shop.followerCount }} 人关注</span>
          </div>
          <div class="chip-row shop-card__actions">
            <el-button round @click.stop="goDetail(shop.id)">进入店铺</el-button>
            <el-button
              v-if="store.currentUser?.role === 'CUSTOMER'"
              round
              plain
              @click.stop="toggleFollow(shop)"
            >
              {{ shop.followed ? '取消关注' : '关注店铺' }}
            </el-button>
          </div>
        </article>
      </div>
      <el-empty v-else description="暂时还没有可展示的店铺" />
    </section>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { fetchFollowedShops, fetchShops, followShop, unfollowShop } from '@/api/shop'
import { useUserStore } from '@/stores/user'
import type { ShopSummary } from '@/types'

const router = useRouter()
const store = useUserStore()
const shops = ref<ShopSummary[]>([])
const followedShops = ref<ShopSummary[]>([])

async function loadData() {
  shops.value = await fetchShops({ status: 1 })
  if (store.currentUser?.role === 'CUSTOMER') {
    followedShops.value = await fetchFollowedShops(store.currentUser.userId)
  } else {
    followedShops.value = []
  }
}

async function toggleFollow(shop: ShopSummary) {
  if (!store.currentUser) {
    router.push('/login')
    return
  }

  if (shop.followed) {
    await unfollowShop(shop.id, store.currentUser.userId)
    ElMessage.success('已取消关注')
  } else {
    await followShop(shop.id, store.currentUser.userId)
    ElMessage.success('已关注店铺')
  }
  await loadData()
}

function goDetail(id: number) {
  router.push(`/shops/${id}`)
}

function getShopInitial(name: string) {
  return name.slice(0, 1)
}

onMounted(loadData)
</script>

<style scoped>
.shop-page {
  display: flex;
  flex-direction: column;
  gap: 22px;
}

.shop-section__heading {
  margin-bottom: 18px;
}

.shop-section__heading--compact {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 18px;
}

.shop-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));
  gap: 16px;
}

.shop-card {
  display: flex;
  flex-direction: column;
  gap: 16px;
  padding: 24px;
  border: 1px solid var(--line);
  border-radius: 26px;
  background: var(--panel);
  cursor: pointer;
  transition: transform 0.2s ease, border-color 0.2s ease, box-shadow 0.2s ease;
}

.shop-card:hover {
  transform: translateY(-2px);
  border-color: var(--line-strong);
  box-shadow: var(--shadow-sm);
}

.shop-card__head {
  display: flex;
  align-items: center;
  gap: 14px;
}

.shop-card__logo {
  display: grid;
  place-items: center;
  width: 56px;
  height: 56px;
  border-radius: 18px;
  background: #f3e4db;
  color: var(--brand);
  font-size: 1.4rem;
  font-weight: 800;
}

.shop-card__head strong,
.shop-card__head p {
  display: block;
}

.shop-card__head p,
.shop-card__desc,
.shop-card__meta {
  margin: 0;
  color: var(--muted);
}

.shop-card__desc {
  line-height: 1.7;
}

.shop-card__meta {
  display: flex;
  justify-content: space-between;
  gap: 12px;
  font-size: 0.92rem;
}

.shop-card__actions {
  margin-top: auto;
}
</style>
