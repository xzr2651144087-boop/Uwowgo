<template>
  <div class="catalog-page">
    <section class="filter-bar catalog-filter">
      <div class="page-heading catalog-filter__heading">
        <div>
          <h1>全部商品</h1>
          <p>支持按名称、分类、品牌和店铺筛选，找货路径更接近真实电商平台。</p>
        </div>
      </div>

      <div class="catalog-filter__row">
        <el-input
          v-model="query.productName"
          placeholder="搜索商品名称"
          clearable
          class="catalog-filter__field"
          @keyup.enter="handleSearch"
        />
        <el-select v-model="query.categoryId" placeholder="选择分类" clearable class="catalog-filter__field">
          <el-option v-for="item in categoryOptions" :key="item.id" :label="item.categoryName" :value="item.id" />
        </el-select>
        <el-select v-model="query.brandId" placeholder="选择品牌" clearable class="catalog-filter__field">
          <el-option v-for="item in brands" :key="item.id" :label="item.brandName" :value="item.id" />
        </el-select>
        <el-select v-model="query.shopId" placeholder="选择店铺" clearable class="catalog-filter__field">
          <el-option v-for="item in shops" :key="item.id" :label="item.shopName" :value="item.id" />
        </el-select>
        <div class="catalog-filter__actions">
          <el-button type="primary" @click="handleSearch">查看结果</el-button>
          <el-button plain @click="resetFilters">重置</el-button>
        </div>
      </div>

      <div
        v-if="query.productName || selectedCategoryLabel || selectedBrandLabel || selectedShopLabel"
        class="catalog-filter__chips"
      >
        <span v-if="query.productName" class="catalog-chip">关键词：{{ query.productName }}</span>
        <span v-if="selectedCategoryLabel" class="catalog-chip">分类：{{ selectedCategoryLabel }}</span>
        <span v-if="selectedBrandLabel" class="catalog-chip">品牌：{{ selectedBrandLabel }}</span>
        <span v-if="selectedShopLabel" class="catalog-chip">店铺：{{ selectedShopLabel }}</span>
      </div>
    </section>

    <section class="content-panel">
      <div class="catalog-result__head">
        <h2>商品列表</h2>
        <span>共 {{ total }} 件</span>
      </div>

      <div v-if="products.length" class="grid-4">
        <ProductCard v-for="item in products" :key="item.id" :product="item" @view="goDetail" />
      </div>
      <el-empty v-else description="没有找到符合条件的商品" />

      <div class="catalog-pagination">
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
import { fetchBrands, fetchCategories, fetchProducts } from '@/api/product'
import { fetchShops } from '@/api/shop'
import ProductCard from '@/components/ProductCard.vue'
import type { BrandItem, ProductSummary, ShopSummary } from '@/types'

type CategoryOption = {
  id: number
  categoryName: string
}

const route = useRoute()
const router = useRouter()
const products = ref<ProductSummary[]>([])
const brands = ref<BrandItem[]>([])
const shops = ref<ShopSummary[]>([])
const categoryOptions = ref<CategoryOption[]>([])
const total = ref(0)
const query = reactive({
  productName: '',
  categoryId: parseNumberQuery(route.query.categoryId),
  brandId: undefined as number | undefined,
  shopId: parseNumberQuery(route.query.shopId),
  page: 1,
  size: 8,
})

const selectedCategoryLabel = computed(
  () => categoryOptions.value.find((item) => item.id === query.categoryId)?.categoryName || '',
)

const selectedBrandLabel = computed(
  () => brands.value.find((item) => item.id === query.brandId)?.brandName || '',
)

const selectedShopLabel = computed(
  () => shops.value.find((item) => item.id === query.shopId)?.shopName || '',
)

async function loadProducts() {
  const page = await fetchProducts(query)
  products.value = page.records
  total.value = page.total
}

function handleSearch() {
  query.page = 1
  loadProducts()
}

function resetFilters() {
  query.productName = ''
  query.categoryId = undefined
  query.brandId = undefined
  query.shopId = undefined
  query.page = 1
  loadProducts()
}

function handlePageChange(page: number) {
  query.page = page
  loadProducts()
}

function goDetail(id: number) {
  router.push(`/products/${id}`)
}

function parseNumberQuery(value: unknown) {
  const raw = Array.isArray(value) ? value[0] : value
  const result = Number(raw)
  return Number.isFinite(result) && result > 0 ? result : undefined
}

watch(
  () => [route.query.categoryId, route.query.shopId],
  ([categoryValue, shopValue]) => {
    const nextCategoryId = parseNumberQuery(categoryValue)
    const nextShopId = parseNumberQuery(shopValue)
    if (nextCategoryId === query.categoryId && nextShopId === query.shopId) {
      return
    }
    query.categoryId = nextCategoryId
    query.shopId = nextShopId
    query.page = 1
    loadProducts()
  },
)

onMounted(async () => {
  const [brandData, categoryData, shopData] = await Promise.all([
    fetchBrands(),
    fetchCategories(false),
    fetchShops({ status: 1 }),
  ])
  brands.value = brandData
  categoryOptions.value = categoryData as CategoryOption[]
  shops.value = shopData
  await loadProducts()
})
</script>

<style scoped>
.catalog-page {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.catalog-filter__heading {
  margin-bottom: 16px;
}

.catalog-filter__row {
  display: grid;
  grid-template-columns: minmax(220px, 1.4fr) repeat(3, minmax(160px, 1fr)) auto;
  gap: 12px;
  align-items: center;
}

.catalog-filter__field {
  width: 100%;
}

.catalog-filter__actions {
  display: flex;
  gap: 10px;
}

.catalog-filter__chips {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin-top: 16px;
}

.catalog-chip {
  display: inline-flex;
  align-items: center;
  padding: 8px 12px;
  border-radius: 999px;
  background: var(--bg-soft);
  color: var(--muted);
  font-size: 0.9rem;
}

.catalog-result__head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 18px;
}

.catalog-result__head h2 {
  margin: 0;
  font-size: 1.4rem;
}

.catalog-result__head span {
  color: var(--muted);
}

.catalog-pagination {
  display: flex;
  justify-content: flex-end;
  margin-top: 22px;
}

@media (max-width: 1200px) {
  .catalog-filter__row {
    grid-template-columns: 1fr 1fr;
  }
}

@media (max-width: 720px) {
  .catalog-filter__row {
    grid-template-columns: 1fr;
  }

  .catalog-result__head {
    flex-direction: column;
    align-items: flex-start;
  }
}
</style>
