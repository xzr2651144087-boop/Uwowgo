<template>
  <section class="filter-bar">
    <div class="page-heading">
      <h1>商品管理</h1>
      <el-button type="primary" round @click="openProductDialog()">新增商品</el-button>
    </div>
    <el-form :inline="true" :model="query">
      <el-form-item>
        <el-input v-model="query.productName" placeholder="商品名称" clearable />
      </el-form-item>
      <el-form-item>
        <el-select v-model="query.categoryId" placeholder="分类" clearable style="width: 170px;">
          <el-option v-for="item in categoryOptions" :key="item.id" :label="item.categoryName" :value="item.id" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-select v-model="query.brandId" placeholder="品牌" clearable style="width: 170px;">
          <el-option v-for="item in brands" :key="item.id" :label="item.brandName" :value="item.id" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-select v-model="query.shopId" placeholder="店铺" clearable style="width: 200px;">
          <el-option v-for="item in shops" :key="item.id" :label="item.shopName" :value="item.id" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-select v-model="query.status" placeholder="状态" clearable style="width: 140px;">
          <el-option label="上架" :value="1" />
          <el-option label="下架" :value="0" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="loadProducts">查询</el-button>
      </el-form-item>
    </el-form>
  </section>

  <section class="table-panel">
    <el-table :data="products" style="width: 100%;">
      <el-table-column label="主图" width="90">
        <template #default="{ row }">
          <img :src="row.mainImage" style="width: 58px; height: 58px; border-radius: 14px; object-fit: cover;" />
        </template>
      </el-table-column>
      <el-table-column label="商品" min-width="220">
        <template #default="{ row }">
          <strong>{{ row.productName }}</strong>
          <p style="margin: 6px 0 0; color: var(--muted);">{{ row.productNo }}</p>
        </template>
      </el-table-column>
      <el-table-column label="店铺" prop="shopName" min-width="160" />
      <el-table-column label="分类" prop="categoryName" />
      <el-table-column label="品牌" prop="brandName" />
      <el-table-column label="价格区间" width="160">
        <template #default="{ row }">￥{{ row.minPrice }} ~ ￥{{ row.maxPrice }}</template>
      </el-table-column>
      <el-table-column label="库存" prop="totalStock" width="90" />
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'info'">{{ row.status === 1 ? '上架' : '下架' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" min-width="260">
        <template #default="{ row }">
          <div class="chip-row">
            <el-button text @click="openProductDialog(row.id)">编辑</el-button>
            <el-button text @click="openSkuDialog(row.id, row.productName)">SKU 管理</el-button>
            <el-button text @click="toggleStatus(row)">{{ row.status === 1 ? '下架' : '上架' }}</el-button>
            <el-button text type="danger" @click="removeProduct(row.id)">删除</el-button>
          </div>
        </template>
      </el-table-column>
    </el-table>

    <div style="display: flex; justify-content: flex-end; margin-top: 18px;">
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

  <el-dialog v-model="productDialogVisible" :title="editingProductId ? '编辑商品' : '新增商品'" width="720px">
    <el-form :model="productForm" label-width="92px">
      <el-form-item label="商品名称"><el-input v-model="productForm.productName" /></el-form-item>
      <el-form-item label="商品编号"><el-input v-model="productForm.productNo" placeholder="留空自动生成" /></el-form-item>
      <el-form-item label="店铺">
        <el-select v-model="productForm.shopId" style="width: 100%;">
          <el-option v-for="item in shops" :key="item.id" :label="item.shopName" :value="item.id" />
        </el-select>
      </el-form-item>
      <el-form-item label="分类">
        <el-select v-model="productForm.categoryId" style="width: 100%;">
          <el-option v-for="item in categoryOptions" :key="item.id" :label="item.categoryName" :value="item.id" />
        </el-select>
      </el-form-item>
      <el-form-item label="品牌">
        <el-select v-model="productForm.brandId" style="width: 100%;" clearable>
          <el-option v-for="item in brands" :key="item.id" :label="item.brandName" :value="item.id" />
        </el-select>
      </el-form-item>
      <el-form-item label="主图链接"><el-input v-model="productForm.mainImage" /></el-form-item>
      <el-form-item label="状态">
        <el-radio-group v-model="productForm.status">
          <el-radio :value="1">上架</el-radio>
          <el-radio :value="0">下架</el-radio>
        </el-radio-group>
      </el-form-item>
      <el-form-item label="商品描述">
        <el-input v-model="productForm.description" type="textarea" :rows="4" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="productDialogVisible = false">取消</el-button>
      <el-button type="primary" @click="saveProduct">保存</el-button>
    </template>
  </el-dialog>

  <el-drawer v-model="skuDrawerVisible" size="680px" :title="`SKU 管理 · ${skuProductName}`">
    <div class="page-heading">
      <h2 style="margin: 0;">SKU 列表</h2>
      <el-button type="primary" round @click="openSkuForm()">新增 SKU</el-button>
    </div>
    <el-table :data="skus" style="width: 100%; margin-bottom: 18px;">
      <el-table-column label="SKU 名称" prop="skuName" />
      <el-table-column label="编号" prop="skuNo" />
      <el-table-column label="价格">
        <template #default="{ row }">￥{{ row.price }}</template>
      </el-table-column>
      <el-table-column label="库存" prop="stock" width="90" />
      <el-table-column label="状态" width="90">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'info'">{{ row.status === 1 ? '启用' : '禁用' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="180">
        <template #default="{ row }">
          <el-button text @click="openSkuForm(row)">编辑</el-button>
          <el-button text @click="switchSkuStatus(row)">{{ row.status === 1 ? '禁用' : '启用' }}</el-button>
          <el-button text type="danger" @click="removeSku(row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="skuDialogVisible" title="SKU 信息" width="620px" append-to-body>
      <el-form :model="skuForm" label-width="100px">
        <el-form-item label="SKU 名称"><el-input v-model="skuForm.skuName" /></el-form-item>
        <el-form-item label="SKU 编号"><el-input v-model="skuForm.skuNo" placeholder="留空自动生成" /></el-form-item>
        <el-form-item label="规格描述"><el-input v-model="skuForm.specData" placeholder="例如 颜色:黑色;存储:256G" /></el-form-item>
        <el-form-item label="销售价"><el-input-number v-model="skuForm.price" :min="0" :precision="2" style="width: 100%;" /></el-form-item>
        <el-form-item label="原价"><el-input-number v-model="skuForm.originalPrice" :min="0" :precision="2" style="width: 100%;" /></el-form-item>
        <el-form-item label="库存"><el-input-number v-model="skuForm.stock" :min="0" style="width: 100%;" /></el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="skuForm.status">
            <el-radio :value="1">启用</el-radio>
            <el-radio :value="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="skuDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveSku">保存 SKU</el-button>
      </template>
    </el-dialog>
  </el-drawer>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import {
  createProduct,
  createSku,
  deleteProduct,
  deleteSku,
  fetchBrands,
  fetchCategories,
  fetchProductDetail,
  fetchProducts,
  fetchSkus,
  updateProduct,
  updateProductStatus,
  updateSku,
  updateSkuStatus,
} from '@/api/product'
import { fetchShops } from '@/api/shop'
import type { BrandItem, ProductSkuItem, ProductSummary, ShopSummary } from '@/types'

type CategoryOption = {
  id: number
  categoryName: string
}

const products = ref<ProductSummary[]>([])
const brands = ref<BrandItem[]>([])
const shops = ref<ShopSummary[]>([])
const categoryOptions = ref<CategoryOption[]>([])
const total = ref(0)
const query = reactive({
  productName: '',
  categoryId: undefined as number | undefined,
  brandId: undefined as number | undefined,
  shopId: undefined as number | undefined,
  status: undefined as number | undefined,
  page: 1,
  size: 8,
})

const productDialogVisible = ref(false)
const editingProductId = ref<number>()
const productForm = reactive({
  productNo: '',
  productName: '',
  categoryId: undefined as number | undefined,
  brandId: undefined as number | undefined,
  shopId: undefined as number | undefined,
  mainImage: '',
  description: '',
  status: 1,
})

const skuDrawerVisible = ref(false)
const skuDialogVisible = ref(false)
const currentProductId = ref<number>()
const skuProductName = ref('')
const skus = ref<ProductSkuItem[]>([])
const editingSkuId = ref<number>()
const skuForm = reactive({
  skuNo: '',
  skuName: '',
  price: 0,
  originalPrice: 0,
  stock: 0,
  specData: '',
  status: 1,
})

async function loadProducts() {
  const page = await fetchProducts(query)
  products.value = page.records
  total.value = page.total
}

async function loadBaseOptions() {
  const [brandData, categoryData, shopData] = await Promise.all([
    fetchBrands(),
    fetchCategories(false),
    fetchShops({ status: 1 }),
  ])
  brands.value = brandData
  categoryOptions.value = categoryData as CategoryOption[]
  shops.value = shopData
}

async function openProductDialog(id?: number) {
  editingProductId.value = id
  Object.assign(productForm, {
    productNo: '',
    productName: '',
    categoryId: undefined,
    brandId: undefined,
    shopId: shops.value[0]?.id,
    mainImage: '',
    description: '',
    status: 1,
  })
  if (id) {
    const detail = await fetchProductDetail(id)
    Object.assign(productForm, {
      productNo: detail.productNo,
      productName: detail.productName,
      categoryId: detail.categoryId,
      brandId: detail.brandId,
      shopId: detail.shop?.id,
      mainImage: detail.mainImage,
      description: detail.description,
      status: detail.status,
    })
  }
  productDialogVisible.value = true
}

async function saveProduct() {
  const payload = { ...productForm, images: [], specs: [] }
  if (editingProductId.value) {
    await updateProduct(editingProductId.value, payload)
    ElMessage.success('商品已更新')
  } else {
    await createProduct(payload)
    ElMessage.success('商品已创建')
  }
  productDialogVisible.value = false
  await loadProducts()
}

async function toggleStatus(row: ProductSummary) {
  await updateProductStatus(row.id, row.status === 1 ? 0 : 1)
  ElMessage.success('商品状态已更新')
  await loadProducts()
}

async function removeProduct(id: number) {
  await deleteProduct(id)
  ElMessage.success('商品已删除')
  await loadProducts()
}

async function openSkuDialog(productId: number, productName: string) {
  currentProductId.value = productId
  skuProductName.value = productName
  skuDrawerVisible.value = true
  skus.value = await fetchSkus(productId)
}

function openSkuForm(row?: ProductSkuItem) {
  editingSkuId.value = row?.id
  Object.assign(skuForm, {
    skuNo: row?.skuNo || '',
    skuName: row?.skuName || '',
    price: row?.price || 0,
    originalPrice: row?.originalPrice || 0,
    stock: row?.stock || 0,
    specData: row?.specData || '',
    status: row?.status ?? 1,
  })
  skuDialogVisible.value = true
}

async function saveSku() {
  if (!currentProductId.value) return
  if (editingSkuId.value) {
    await updateSku(editingSkuId.value, { id: editingSkuId.value, ...skuForm })
    ElMessage.success('SKU 已更新')
  } else {
    await createSku(currentProductId.value, skuForm)
    ElMessage.success('SKU 已创建')
  }
  skuDialogVisible.value = false
  skus.value = await fetchSkus(currentProductId.value)
}

async function switchSkuStatus(row: ProductSkuItem) {
  await updateSkuStatus(row.id, row.status === 1 ? 0 : 1)
  skus.value = await fetchSkus(currentProductId.value!)
}

async function removeSku(id: number) {
  await deleteSku(id)
  ElMessage.success('SKU 已删除')
  skus.value = await fetchSkus(currentProductId.value!)
}

function handlePageChange(page: number) {
  query.page = page
  loadProducts()
}

onMounted(async () => {
  await Promise.all([loadBaseOptions(), loadProducts()])
})
</script>
