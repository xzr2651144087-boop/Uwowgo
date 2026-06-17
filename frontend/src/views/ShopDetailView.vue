<template>
  <div v-if="shop" class="shop-detail-page">
    <section class="section-card shop-hero">
      <div class="shop-hero__main">
        <div class="shop-hero__logo">{{ shop.shopName.slice(0, 1) }}</div>
        <div>
          <h1>{{ shop.shopName }}</h1>
          <p>{{ shop.slogan || '精选商品持续上新，欢迎进店选购。' }}</p>
          <div class="chip-row">
            <span class="shop-chip">{{ shop.productCount }} 件商品</span>
            <span class="shop-chip">{{ shop.followerCount }} 人关注</span>
            <span class="shop-chip">创建于 {{ formatDateTime(shop.createdAt) }}</span>
          </div>
        </div>
      </div>
      <div class="shop-hero__side">
        <p class="shop-hero__desc">{{ shop.description || '店铺支持下单、评价、售后与客服咨询。' }}</p>
        <p v-if="merchantText" class="shop-hero__desc">店铺成员：{{ merchantText }}</p>
        <div class="chip-row">
          <el-button type="primary" round @click="contactSupport">联系客服</el-button>
          <el-button
            v-if="store.currentUser?.role === 'CUSTOMER'"
            round
            plain
            @click="toggleFollow"
          >
            {{ shop.followed ? '取消关注' : '关注店铺' }}
          </el-button>
          <el-button round @click="router.push({ path: '/products', query: { shopId: String(shop.id) } })">
            按店铺筛选
          </el-button>
        </div>
      </div>
    </section>

    <section class="content-panel">
      <div class="shop-product-head">
        <div>
          <h2>店铺商品</h2>
          <p>当前店铺在售商品如下。</p>
        </div>
        <span>共 {{ total }} 件</span>
      </div>

      <div v-if="products.length" class="grid-4">
        <ProductCard v-for="item in products" :key="item.id" :product="item" @view="goDetail" />
      </div>
      <el-empty v-else description="店铺暂时还没有上架商品" />

      <div class="shop-pagination">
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
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { fetchProducts } from '@/api/product'
import { fetchShopDetail, followShop, unfollowShop } from '@/api/shop'
import ProductCard from '@/components/ProductCard.vue'
import { useUserStore } from '@/stores/user'
import { formatDateTime } from '@/utils/display'
import type { ProductSummary, ShopDetail } from '@/types'

const route = useRoute()
const router = useRouter()
const store = useUserStore()
const shop = ref<ShopDetail>()
const products = ref<ProductSummary[]>([])
const total = ref(0)
const query = reactive({
  page: 1,
  size: 8,
})

const merchantText = computed(() =>
  shop.value?.merchants
    ?.map((item) => item.nickname || item.username)
    .filter(Boolean)
    .join('、') || '',
)

async function loadData() {
  const shopId = Number(route.params.id)
  shop.value = await fetchShopDetail(shopId)
  const page = await fetchProducts({ shopId, status: 1, page: query.page, size: query.size })
  products.value = page.records
  total.value = page.total
}

async function toggleFollow() {
  if (!shop.value) return
  if (!store.currentUser) {
    router.push('/login')
    return
  }

  if (shop.value.followed) {
    await unfollowShop(shop.value.id, store.currentUser.userId)
    ElMessage.success('已取消关注')
  } else {
    await followShop(shop.value.id, store.currentUser.userId)
    ElMessage.success('已关注店铺')
  }
  await loadData()
}

function contactSupport() {
  if (!shop.value) return
  router.push({
    path: '/support',
    query: {
      subject: `店铺咨询 - ${shop.value.shopName}`,
    },
  })
}

function goDetail(id: number) {
  router.push(`/products/${id}`)
}

function handlePageChange(page: number) {
  query.page = page
  loadData()
}

watch(
  () => route.params.id,
  () => {
    query.page = 1
    loadData()
  },
)

onMounted(loadData)
</script>

<style scoped>
.shop-detail-page {
  display: flex;
  flex-direction: column;
  gap: 22px;
}

.shop-hero {
  display: grid;
  grid-template-columns: minmax(0, 1.2fr) minmax(280px, 0.8fr);
  gap: 22px;
}

.shop-hero__main {
  display: flex;
  gap: 18px;
}

.shop-hero__logo {
  display: grid;
  place-items: center;
  width: 88px;
  height: 88px;
  border-radius: 24px;
  background: #f3e4db;
  color: var(--brand);
  font-size: 2rem;
  font-weight: 800;
}

.shop-hero h1 {
  margin: 0 0 10px;
  font-size: clamp(2rem, 4vw, 3rem);
}

.shop-hero p {
  margin: 0;
  color: var(--muted);
}

.shop-chip {
  display: inline-flex;
  align-items: center;
  padding: 8px 12px;
  border: 1px solid var(--line);
  border-radius: 999px;
  background: var(--panel-soft);
  color: var(--muted);
  font-size: 0.9rem;
}

.shop-hero__side {
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  gap: 16px;
}

.shop-hero__desc {
  line-height: 1.7;
}

.shop-product-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 18px;
}

.shop-product-head h2 {
  margin: 0 0 6px;
}

.shop-product-head p,
.shop-product-head span {
  margin: 0;
  color: var(--muted);
}

.shop-pagination {
  display: flex;
  justify-content: flex-end;
  margin-top: 22px;
}

@media (max-width: 960px) {
  .shop-hero {
    grid-template-columns: 1fr;
  }
}
</style>
