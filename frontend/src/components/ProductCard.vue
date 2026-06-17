<template>
  <el-card class="product-card" shadow="never">
    <div class="product-card__cover">
      <img :src="product.mainImage || fallbackImage" class="product-card__image" :alt="product.productName" />
      <span class="product-card__badge">{{ product.categoryName || '精选商品' }}</span>
    </div>
    <div class="product-card__body">
      <div class="product-card__meta">
        <el-tag size="small" effect="plain">{{ product.brandName || 'Uwowgo精选' }}</el-tag>
        <span v-if="product.shopName" class="product-card__shop">{{ product.shopName }}</span>
      </div>
      <h3>{{ product.productName }}</h3>
      <p class="product-card__no">商品编号 {{ product.productNo }}</p>
      <div class="product-card__price">
        <strong>{{ priceText }}</strong>
        <span>销量 {{ product.salesCount }}</span>
      </div>
      <div class="product-card__foot">
        <span>库存 {{ product.totalStock }}</span>
        <span>{{ stockText }}</span>
      </div>
      <el-button class="product-card__button" type="primary" round @click="$emit('view', product.id)">
        查看详情
      </el-button>
    </div>
  </el-card>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { formatCurrency } from '@/utils/display'
import type { ProductSummary } from '@/types'

const props = defineProps<{
  product: ProductSummary
}>()

defineEmits<{
  view: [id: number]
}>()

const fallbackImage = 'https://picsum.photos/seed/uwowgo-fallback/600/600'

const priceText = computed(() => {
  if (props.product.minPrice === props.product.maxPrice) {
    return formatCurrency(props.product.minPrice)
  }
  return `${formatCurrency(props.product.minPrice)} 起`
})

const stockText = computed(() => {
  if (props.product.totalStock > 20) {
    return '现货充足'
  }
  if (props.product.totalStock > 0) {
    return '少量现货'
  }
  return '暂时缺货'
})
</script>

<style scoped>
.product-card {
  height: 100%;
  border-radius: 24px;
  border: 1px solid var(--line);
  background: var(--panel);
}

.product-card__cover {
  position: relative;
}

.product-card__image {
  width: 100%;
  aspect-ratio: 1 / 1;
  border-radius: 20px;
  object-fit: cover;
}

.product-card__badge {
  position: absolute;
  top: 14px;
  left: 14px;
  display: inline-flex;
  align-items: center;
  padding: 6px 12px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.92);
  color: var(--text);
  font-size: 0.82rem;
  box-shadow: 0 6px 16px rgba(27, 23, 19, 0.08);
}

.product-card__body {
  display: flex;
  flex-direction: column;
  gap: 12px;
  padding-top: 6px;
}

.product-card__meta {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
}

.product-card__shop,
.product-card__no,
.product-card__price span,
.product-card__foot {
  color: var(--muted);
}

.product-card__shop {
  font-size: 0.86rem;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.product-card h3 {
  margin: 0;
  font-size: 1.18rem;
  line-height: 1.35;
}

.product-card__no {
  margin: 0;
  font-size: 0.9rem;
}

.product-card__price,
.product-card__foot {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.product-card__price strong {
  font-size: 1.5rem;
  color: var(--brand-deep);
}

.product-card__foot {
  font-size: 0.92rem;
}

.product-card__button {
  width: 100%;
  margin-top: auto;
}
</style>
