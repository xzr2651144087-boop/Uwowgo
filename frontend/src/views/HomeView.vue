<template>
  <div class="home-page">
    <section class="home-banner" :style="bannerStyle">
      <div class="home-banner__mask"></div>
      <div class="home-banner__content">
        <span class="home-banner__badge">夏季精选</span>
        <h1>{{ bannerTitle }}</h1>
        <p>{{ bannerCopy }}</p>
        <div class="chip-row">
          <el-button type="primary" size="large" round @click="goBannerProduct">立即查看</el-button>
          <el-button size="large" round @click="router.push('/products')">进入商城</el-button>
        </div>
      </div>
    </section>

    <section class="section-card home-service">
      <div class="home-service__item">
        <strong>当日浏览</strong>
        <span>热门商品优先展示</span>
      </div>
      <div class="home-service__item">
        <strong>物流可追踪</strong>
        <span>发货后可查看轨迹</span>
      </div>
      <div class="home-service__item">
        <strong>售后更清楚</strong>
        <span>签收后支持评价与售后</span>
      </div>
      <div class="home-service__item">
        <strong>客服留痕</strong>
        <span>工单消息集中保存</span>
      </div>
    </section>

    <section id="home-categories" class="section-card home-section">
      <div class="page-heading home-section__heading">
        <div>
          <h2>热门分类</h2>
          <p>先从常用分类开始，找商品会更快。</p>
        </div>
        <el-button text @click="router.push('/products')">全部商品</el-button>
      </div>
      <div class="grid-4 home-category-grid">
        <button
          v-for="item in categories.slice(0, 8)"
          :key="item.id"
          type="button"
          class="home-category-card"
          @click="goCategory(item.id)"
        >
          <strong>{{ item.categoryName }}</strong>
          <span>{{ getCategoryHint(item.categoryName) }}</span>
        </button>
      </div>
    </section>

    <section v-if="histories.length" class="section-card home-section">
      <div class="page-heading home-section__heading">
        <div>
          <h2>最近浏览</h2>
          <p>你最近看过的商品会保留在这里。</p>
        </div>
        <el-button text @click="router.push('/history')">查看全部记录</el-button>
      </div>
      <div class="grid-4">
        <article v-for="item in histories" :key="item.id" class="history-mini" @click="router.push(`/products/${item.productId}`)">
          <img :src="item.mainImage || fallbackImage" :alt="item.productName" />
          <strong>{{ item.productName }}</strong>
          <span>{{ formatCurrency(item.minPrice) }}</span>
        </article>
      </div>
    </section>

    <section class="section-card home-section">
      <div class="page-heading home-section__heading">
        <div>
          <h2>热门推荐</h2>
          <p>销量和关注度都比较高，适合直接开始逛。</p>
        </div>
        <el-button text @click="router.push('/products')">查看更多</el-button>
      </div>
      <div class="grid-4">
        <ProductCard v-for="item in featuredProducts" :key="item.id" :product="item" @view="goDetail" />
      </div>
    </section>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { fetchBrowsingHistory } from '@/api/history'
import { fetchCategories, fetchProducts } from '@/api/product'
import ProductCard from '@/components/ProductCard.vue'
import { useUserStore } from '@/stores/user'
import { formatCurrency } from '@/utils/display'
import type { BrowsingHistoryItem, CategoryTree, ProductSummary } from '@/types'

const router = useRouter()
const store = useUserStore()
const categories = ref<CategoryTree[]>([])
const featuredProducts = ref<ProductSummary[]>([])
const histories = ref<BrowsingHistoryItem[]>([])
const fallbackImage = 'https://picsum.photos/seed/uwowgo-home-history/600/600'

const bannerProduct = computed(() => featuredProducts.value[0])
const bannerTitle = computed(() => bannerProduct.value?.productName || '本周精选好物')
const bannerCopy = computed(() => {
  if (!bannerProduct.value) {
    return '从热门分类开始，商品、订单、物流和售后都能在前台清晰查看。'
  }
  return `${bannerProduct.value.brandName || 'Uwowgo精选'} 热门在售，支持下单、物流追踪、售后和评价。`
})

const bannerStyle = computed(() => {
  const imageUrl = bannerProduct.value?.mainImage
  if (!imageUrl) {
    return {}
  }
  return {
    backgroundImage: `url(${imageUrl})`,
  }
})

async function loadData() {
  const [categoryData, productPage] = await Promise.all([
    fetchCategories(false),
    fetchProducts({ status: 1, page: 1, size: 8 }),
  ])
  categories.value = categoryData
  featuredProducts.value = productPage.records

  if (store.currentUser?.role === 'CUSTOMER') {
    histories.value = await fetchBrowsingHistory(store.currentUser.userId, 4)
  }
}

function goDetail(id: number) {
  router.push(`/products/${id}`)
}

function goBannerProduct() {
  if (!bannerProduct.value) {
    router.push('/products')
    return
  }
  goDetail(bannerProduct.value.id)
}

function goCategory(categoryId: number) {
  router.push({ path: '/products', query: { categoryId: String(categoryId) } })
}

function getCategoryHint(categoryName: string) {
  const hintMap: Record<string, string> = {
    数码电器: '手机、电脑和智能设备',
    智能手机: '热门机型和大牌新款',
    笔记本电脑: '学习办公常用设备',
    智能穿戴: '手表、手环和运动记录',
    品质生活: '家居与日常精选',
    厨房电器: '实用小家电集中查看',
  }
  return hintMap[categoryName] || '进入分类后可继续筛选品牌和名称'
}

onMounted(loadData)
</script>

<style scoped>
.home-page {
  display: flex;
  flex-direction: column;
  gap: 22px;
}

.home-banner {
  position: relative;
  min-height: 420px;
  padding: 34px;
  border: 1px solid var(--line);
  border-radius: 32px;
  background-color: #efe5dc;
  background-position: center;
  background-repeat: no-repeat;
  background-size: cover;
  overflow: hidden;
  box-shadow: var(--shadow-sm);
}

.home-banner__mask {
  position: absolute;
  inset: 0;
  background: rgba(16, 14, 12, 0.32);
}

.home-banner__content {
  position: relative;
  z-index: 1;
  display: flex;
  flex-direction: column;
  justify-content: flex-end;
  gap: 18px;
  height: 100%;
  max-width: 520px;
  color: #fff;
}

.home-banner__badge {
  display: inline-flex;
  align-items: center;
  width: fit-content;
  padding: 8px 14px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.16);
  backdrop-filter: blur(8px);
}

.home-banner__content h1 {
  margin: 0;
  font-size: clamp(2.4rem, 5vw, 4.2rem);
  line-height: 1.06;
}

.home-banner__content p {
  margin: 0;
  color: rgba(255, 255, 255, 0.9);
}

.home-service {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 16px;
}

.home-service__item {
  padding: 18px 20px;
  border: 1px solid var(--line);
  border-radius: 22px;
  background: var(--panel-soft);
}

.home-service__item strong,
.home-service__item span,
.history-mini strong,
.history-mini span {
  display: block;
}

.home-service__item span,
.history-mini span {
  margin-top: 8px;
  color: var(--muted);
}

.home-section__heading {
  align-items: center;
}

.home-section__heading :deep(.el-button.is-text) {
  color: var(--brand);
}

.home-category-grid {
  gap: 16px;
}

.home-category-card {
  width: 100%;
  padding: 20px 18px;
  border: 1px solid var(--line);
  border-radius: 20px;
  background: var(--panel-soft);
  color: var(--text);
  text-align: left;
  cursor: pointer;
  transition: transform 0.2s ease, border-color 0.2s ease, box-shadow 0.2s ease;
}

.home-category-card strong {
  display: block;
  font-size: 1.08rem;
}

.home-category-card span {
  display: block;
  margin-top: 10px;
  color: var(--muted);
  line-height: 1.5;
}

.home-category-card:hover,
.history-mini:hover {
  transform: translateY(-2px);
  border-color: var(--line-strong);
  box-shadow: var(--shadow-sm);
}

.history-mini {
  padding: 14px;
  border: 1px solid var(--line);
  border-radius: 20px;
  background: var(--panel-soft);
  cursor: pointer;
  transition: transform 0.2s ease, border-color 0.2s ease, box-shadow 0.2s ease;
}

.history-mini img {
  width: 100%;
  aspect-ratio: 1 / 1;
  border-radius: 16px;
  object-fit: cover;
  margin-bottom: 12px;
}

@media (max-width: 960px) {
  .home-service {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 720px) {
  .home-banner {
    min-height: 320px;
    padding: 22px;
  }

  .home-service {
    grid-template-columns: 1fr;
  }
}
</style>
