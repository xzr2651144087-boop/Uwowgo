<template>
  <div v-if="product" class="detail-page">
    <section class="detail-page__hero">
      <div class="section-card detail-gallery">
        <div class="detail-gallery__main">
          <img :src="currentImage" :alt="product.productName" />
        </div>
        <div class="detail-gallery__thumbs">
          <button
            v-for="item in product.images"
            :key="item.id"
            type="button"
            class="detail-gallery__thumb"
            :class="{ 'detail-gallery__thumb--active': currentImage === item.imageUrl }"
            @click="currentImage = item.imageUrl"
          >
            <img :src="item.imageUrl" :alt="product.productName" />
          </button>
        </div>
      </div>

      <aside class="section-card detail-summary">
        <div class="chip-row">
          <el-tag type="warning">{{ product.categoryName || '未分类' }}</el-tag>
          <el-tag type="success">{{ product.brandName || 'Uwowgo精选' }}</el-tag>
        </div>
        <h1>{{ product.productName }}</h1>
        <p class="detail-summary__desc">{{ product.description || '商家还没有补充更多商品说明。' }}</p>

        <div class="detail-summary__stats">
          <div class="detail-summary__stat detail-summary__stat--wide">
            <span>商品编号</span>
            <strong>{{ product.productNo }}</strong>
          </div>
          <div class="detail-summary__stat">
            <span>累计销量</span>
            <strong>{{ product.salesCount }}</strong>
          </div>
          <div class="detail-summary__stat">
            <span>用户评价</span>
            <strong>{{ product.reviews.length }}</strong>
          </div>
        </div>

        <div class="detail-summary__price">
          <strong>{{ formatCurrency(activeSku?.price || 0) }}</strong>
          <span v-if="showOriginalPrice">{{ formatCurrency(activeSku?.originalPrice || 0) }}</span>
          <small>{{ activeSku ? `当前可售库存 ${activeSku.stock} 件` : '当前暂无可售规格' }}</small>
        </div>

        <div v-if="product.shop" class="detail-shop">
          <div class="detail-shop__head">
            <div>
              <strong>{{ product.shop.shopName }}</strong>
              <p>{{ product.shop.slogan || '欢迎进店看看更多商品。' }}</p>
            </div>
            <span>{{ product.shop.followerCount }} 人关注</span>
          </div>
          <div class="chip-row">
            <el-button round @click="goShop">进入店铺</el-button>
            <el-button round plain @click="toggleShopFollow">
              {{ product.shop.followed ? '取消关注' : '关注店铺' }}
            </el-button>
            <el-button round plain @click="contactSupport">联系客服</el-button>
          </div>
        </div>

        <div class="detail-summary__block">
          <div class="detail-summary__block-head">
            <h3>选择规格</h3>
            <span>{{ availableSkus.length }} 个可选</span>
          </div>
          <div class="detail-summary__sku-list">
            <button
              v-for="sku in availableSkus"
              :key="sku.id"
              type="button"
              class="detail-sku"
              :class="{ 'detail-sku--active': selectedSkuId === sku.id }"
              @click="selectedSkuId = sku.id"
            >
              <strong>{{ sku.skuName }}</strong>
              <small>{{ formatCurrency(sku.price) }}</small>
            </button>
          </div>
        </div>

        <div class="detail-summary__block">
          <div class="detail-summary__block-head">
            <h3>规格参数</h3>
            <span>下单前可以直接查看</span>
          </div>
          <dl class="detail-specs">
            <div v-for="item in product.specs" :key="item.id" class="detail-specs__row">
              <dt>{{ item.specName }}</dt>
              <dd>{{ item.specValue }}</dd>
            </div>
          </dl>
        </div>

        <div class="detail-summary__purchase">
          <div class="detail-summary__quantity">
            <span>购买数量</span>
            <el-input-number v-model="quantity" :min="1" :max="activeSku?.stock || 1" />
          </div>
          <div class="chip-row">
            <el-button type="primary" size="large" round :disabled="!activeSku" @click="handleAddToCart">
              加入购物车
            </el-button>
            <el-button size="large" round plain @click="toggleFavorite">
              {{ product.favorite ? '取消收藏' : '加入收藏' }}
            </el-button>
            <el-button size="large" round @click="router.push('/products')">继续浏览</el-button>
          </div>
        </div>
      </aside>
    </section>

    <section class="section-card detail-extra">
      <div class="page-heading">
        <div>
          <h2>商品评价</h2>
          <p>评价、晒图、追评和商家回复会集中展示在这里。</p>
        </div>
      </div>
      <div v-if="product.reviews.length" class="detail-review-list">
        <article v-for="review in product.reviews" :key="review.id" class="detail-review">
          <div class="detail-review__head">
            <div>
              <strong>{{ review.username }}</strong>
              <p>{{ formatDateTime(review.createdAt) }}</p>
            </div>
            <el-rate :model-value="review.rating" disabled />
          </div>

          <p class="detail-review__content">{{ review.content || '这位用户没有填写文字评价。' }}</p>

          <div v-if="review.images.length" class="detail-review__images">
            <img v-for="image in review.images" :key="image" :src="image" alt="评价图片" />
          </div>

          <div v-if="review.append" class="detail-review__append">
            <strong>追加评价</strong>
            <p>{{ review.append.content || '用户追加了晒单图片。' }}</p>
            <span>{{ formatDateTime(review.append.createdAt) }}</span>
            <div v-if="review.append.images.length" class="detail-review__images">
              <img v-for="image in review.append.images" :key="image" :src="image" alt="追评图片" />
            </div>
          </div>

          <div v-if="review.reply" class="detail-review__reply">
            <strong>{{ review.reply.replierName }} 回复</strong>
            <p>{{ review.reply.content }}</p>
            <span>{{ formatDateTime(review.reply.createdAt) }}</span>
          </div>
        </article>
      </div>
      <el-empty v-else description="暂时还没有评价内容" />
    </section>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { addToCart } from '@/api/cart'
import { addFavorite, removeFavorite } from '@/api/favorite'
import { recordBrowsingHistory } from '@/api/history'
import { fetchProductDetail } from '@/api/product'
import { followShop, unfollowShop } from '@/api/shop'
import { formatCurrency, formatDateTime } from '@/utils/display'
import { useUserStore } from '@/stores/user'
import type { ProductDetail } from '@/types'

const route = useRoute()
const router = useRouter()
const store = useUserStore()
const product = ref<ProductDetail>()
const currentImage = ref('')
const selectedSkuId = ref<number>()
const quantity = ref(1)

const availableSkus = computed(
  () => product.value?.skus.filter((item) => item.status === 1 && item.stock > 0) || [],
)

const activeSku = computed(
  () => availableSkus.value.find((item) => item.id === selectedSkuId.value) || availableSkus.value[0],
)

const showOriginalPrice = computed(
  () => Boolean(activeSku.value && activeSku.value.originalPrice > activeSku.value.price),
)

async function loadDetail() {
  const detail = await fetchProductDetail(Number(route.params.id))
  product.value = {
    ...detail,
    favorite: Boolean(detail.favorite),
  }
  currentImage.value = detail.mainImage || detail.images[0]?.imageUrl || ''
  selectedSkuId.value = detail.skus.find((item) => item.status === 1 && item.stock > 0)?.id
  quantity.value = 1

  if (store.currentUser?.role === 'CUSTOMER') {
    await recordBrowsingHistory(store.currentUser.userId, detail.id)
  }
}

async function handleAddToCart() {
  if (!store.currentUser) {
    router.push('/login')
    return
  }
  if (!product.value || !activeSku.value) {
    ElMessage.warning('请先选择可售规格')
    return
  }
  await addToCart({
    userId: store.currentUser.userId,
    productId: product.value.id,
    skuId: activeSku.value.id,
    quantity: quantity.value,
  })
  ElMessage.success('已加入购物车')
  router.push('/cart')
}

async function toggleFavorite() {
  if (!store.currentUser) {
    router.push('/login')
    return
  }
  if (!product.value) return

  if (product.value.favorite) {
    await removeFavorite(store.currentUser.userId, product.value.id)
    product.value.favorite = false
    ElMessage.success('已取消收藏')
    return
  }

  await addFavorite(store.currentUser.userId, product.value.id)
  product.value.favorite = true
  ElMessage.success('已加入收藏')
}

async function toggleShopFollow() {
  if (!product.value?.shop) return
  if (!store.currentUser) {
    router.push('/login')
    return
  }

  if (product.value.shop.followed) {
    await unfollowShop(product.value.shop.id, store.currentUser.userId)
    product.value.shop.followed = false
    product.value.shop.followerCount = Math.max(0, product.value.shop.followerCount - 1)
    ElMessage.success('已取消关注店铺')
  } else {
    await followShop(product.value.shop.id, store.currentUser.userId)
    product.value.shop.followed = true
    product.value.shop.followerCount += 1
    ElMessage.success('已关注店铺')
  }
}

function goShop() {
  if (!product.value?.shop) return
  router.push(`/shops/${product.value.shop.id}`)
}

function contactSupport() {
  if (!product.value) return
  router.push({
    path: '/support',
    query: {
      subject: `商品咨询 - ${product.value.productName}`,
    },
  })
}

watch(activeSku, (sku) => {
  if (!sku) {
    quantity.value = 1
    return
  }
  if (quantity.value > sku.stock) {
    quantity.value = sku.stock
  }
})

watch(
  () => route.params.id,
  () => {
    loadDetail()
  },
)

onMounted(loadDetail)
</script>

<style scoped>
.detail-page {
  display: flex;
  flex-direction: column;
  gap: 22px;
}

.detail-page__hero {
  display: grid;
  grid-template-columns: minmax(0, 1.08fr) minmax(360px, 0.92fr);
  gap: 20px;
}

.detail-gallery__main img {
  width: 100%;
  aspect-ratio: 1 / 1;
  border-radius: 22px;
  object-fit: cover;
}

.detail-gallery__thumbs {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(84px, 1fr));
  gap: 12px;
  margin-top: 14px;
}

.detail-gallery__thumb {
  padding: 0;
  border: 1px solid var(--line);
  border-radius: 16px;
  background: transparent;
  overflow: hidden;
  cursor: pointer;
}

.detail-gallery__thumb img {
  width: 100%;
  aspect-ratio: 1 / 1;
  object-fit: cover;
}

.detail-gallery__thumb--active {
  border-color: var(--brand);
}

.detail-summary h1 {
  margin: 18px 0 12px;
  font-size: clamp(1.9rem, 4vw, 2.8rem);
  line-height: 1.15;
}

.detail-summary__desc {
  margin: 0;
  color: var(--muted);
}

.detail-summary__stats {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 12px;
  margin: 24px 0;
}

.detail-summary__stat {
  min-width: 0;
  padding: 16px;
  border-radius: 18px;
  background: var(--bg-soft);
  border: 1px solid var(--line);
}

.detail-summary__stat--wide {
  grid-column: 1 / -1;
}

.detail-summary__stats span,
.detail-summary__price small,
.detail-summary__block-head span,
.detail-review__head p,
.detail-review__append span,
.detail-review__reply span {
  color: var(--muted);
  font-size: 0.88rem;
}

.detail-summary__stats strong {
  display: block;
  margin-top: 8px;
  font-size: 1.3rem;
}

.detail-summary__stat--wide strong {
  font-size: clamp(1rem, 1.6vw, 1.45rem);
  word-break: break-all;
}

.detail-summary__price {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.detail-summary__price strong {
  font-size: 2.35rem;
  color: var(--brand-deep);
  line-height: 1.1;
}

.detail-summary__price span {
  color: var(--muted);
  text-decoration: line-through;
}

.detail-shop {
  padding: 16px 18px;
  margin-top: 20px;
  border: 1px solid var(--line);
  border-radius: 20px;
  background: var(--panel-soft);
}

.detail-shop__head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 14px;
}

.detail-shop__head p {
  margin: 6px 0 0;
  color: var(--muted);
}

.detail-shop__head span {
  color: var(--muted);
  white-space: nowrap;
}

.detail-summary__block {
  margin-top: 28px;
}

.detail-summary__block-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 14px;
}

.detail-summary__block-head h3 {
  margin: 0;
}

.detail-summary__sku-list {
  display: grid;
  gap: 12px;
}

.detail-sku {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  width: 100%;
  padding: 16px 18px;
  border: 1px solid var(--line);
  border-radius: 18px;
  background: var(--panel);
  cursor: pointer;
  text-align: left;
}

.detail-sku strong,
.detail-sku small {
  display: block;
}

.detail-sku small,
.detail-specs dt {
  color: var(--muted);
}

.detail-sku--active {
  border-color: rgba(190, 75, 52, 0.3);
  background: #fbf3ee;
}

.detail-specs {
  display: grid;
  gap: 12px;
  margin: 0;
}

.detail-specs__row {
  display: grid;
  grid-template-columns: 120px 1fr;
  gap: 14px;
  padding-bottom: 12px;
  border-bottom: 1px solid var(--line);
}

.detail-specs__row:last-child {
  border-bottom: none;
  padding-bottom: 0;
}

.detail-specs dt,
.detail-specs dd {
  margin: 0;
}

.detail-summary__purchase {
  margin-top: 28px;
}

.detail-summary__quantity {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 16px;
}

.detail-review-list {
  display: grid;
  gap: 18px;
}

.detail-review {
  padding: 20px;
  border: 1px solid var(--line);
  border-radius: 24px;
  background: var(--panel-soft);
}

.detail-review__head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
}

.detail-review__head strong,
.detail-review__head p {
  display: block;
}

.detail-review__content,
.detail-review__append p,
.detail-review__reply p {
  margin: 12px 0 0;
  line-height: 1.75;
}

.detail-review__images {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin-top: 14px;
}

.detail-review__images img {
  width: 84px;
  height: 84px;
  border-radius: 16px;
  object-fit: cover;
}

.detail-review__append,
.detail-review__reply {
  padding: 14px 16px;
  margin-top: 14px;
  border-radius: 18px;
  background: #fff;
  border: 1px solid var(--line);
}

@media (max-width: 1080px) {
  .detail-page__hero {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 720px) {
  .detail-summary__stats,
  .detail-specs__row {
    grid-template-columns: 1fr;
  }

  .detail-review__head,
  .detail-shop__head,
  .detail-summary__quantity {
    flex-direction: column;
    align-items: flex-start;
  }
}
</style>
