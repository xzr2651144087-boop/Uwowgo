<template>
  <section class="page-heading">
    <div>
      <h1>购物车</h1>
      <p>确认规格、数量和地址后，可以直接提交订单。</p>
    </div>
    <el-button v-if="cart.items.length" round @click="refreshCart">刷新购物车</el-button>
  </section>

  <div class="grid-2">
    <section class="table-panel">
      <el-table v-if="cart.items.length" :data="cart.items" style="width: 100%;">
        <el-table-column label="选择" width="90">
          <template #default="{ row }">
            <el-switch :model-value="row.selected === 1" @change="toggleSelected(row.id, $event)" />
          </template>
        </el-table-column>
        <el-table-column label="商品">
          <template #default="{ row }">
            <div class="cart-product">
              <img :src="row.mainImage" :alt="row.productName" class="cart-product__image" />
              <div>
                <strong>{{ row.productName }}</strong>
                <p>{{ row.skuName }}</p>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="单价" width="120">
          <template #default="{ row }">{{ formatCurrency(row.price) }}</template>
        </el-table-column>
        <el-table-column label="数量" width="170">
          <template #default="{ row }">
            <el-input-number
              :model-value="row.quantity"
              :min="1"
              :max="row.stock"
              @change="updateQuantity(row.id, Number($event))"
            />
          </template>
        </el-table-column>
        <el-table-column label="小计" width="120">
          <template #default="{ row }">{{ formatCurrency(row.subtotal) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="120">
          <template #default="{ row }">
            <el-button text type="danger" @click="removeItem(row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-else description="购物车还是空的，先去挑些商品吧" />
    </section>

    <section class="section-card">
      <div class="cart-summary__head">
        <div>
          <h2 class="cart-summary__title">结算信息</h2>
          <div class="cart-summary__meta">已选 {{ cart.selectedCount }} 件</div>
        </div>
        <el-button text @click="router.push('/addresses')">管理地址</el-button>
      </div>

      <strong class="cart-summary__amount">{{ formatCurrency(cart.totalAmount || 0) }}</strong>

      <el-form label-position="top">
        <el-form-item label="收货地址">
          <div v-if="addresses.length" class="address-option-list">
            <label v-for="item in addresses" :key="item.id" class="address-option">
              <input v-model="selectedAddressId" type="radio" :value="item.id" class="address-option__radio" />
              <div class="address-option__body">
                <div class="address-option__head">
                  <strong>{{ item.receiverName }}</strong>
                  <span>{{ item.receiverPhone }}</span>
                  <el-tag v-if="item.isDefault === 1" size="small" type="success">默认</el-tag>
                </div>
                <p>{{ item.province }}{{ item.city }}{{ item.district }} {{ item.detailAddress }}</p>
              </div>
            </label>
          </div>
          <el-empty v-else description="还没有收货地址，请先新增地址" />
        </el-form-item>

        <el-form-item label="优惠券">
          <el-select v-model="selectedCouponId" clearable placeholder="不使用优惠券" style="width: 100%;">
            <el-option
              v-for="item in coupons"
              :key="item.id"
              :label="`${item.couponName}（${item.status}）`"
              :value="item.id"
              :disabled="item.status !== 'UNUSED'"
            />
          </el-select>
        </el-form-item>
      </el-form>

      <div class="chip-row cart-summary__actions">
        <el-button type="primary" size="large" round :disabled="!cart.selectedCount || !selectedAddressId" @click="submitOrder">
          提交订单
        </el-button>
        <el-button size="large" round @click="router.push('/products')">继续购物</el-button>
      </div>
    </section>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { deleteCartItem, fetchCart, updateCartQuantity, updateCartSelected } from '@/api/cart'
import { fetchUserCoupons } from '@/api/admin'
import { createOrderFromCart } from '@/api/order'
import { fetchAddresses } from '@/api/user'
import { useUserStore } from '@/stores/user'
import { formatCurrency } from '@/utils/display'
import type { AddressItem, CartSummary } from '@/types'

const router = useRouter()
const store = useUserStore()
const cart = reactive<CartSummary>({ items: [], totalAmount: 0, selectedCount: 0 })
const addresses = ref<AddressItem[]>([])
const coupons = ref<any[]>([])
const selectedAddressId = ref<number>()
const selectedCouponId = ref<number>()

async function refreshCart() {
  if (!store.currentUser) return
  const data = await fetchCart(store.currentUser.userId)
  cart.items = data.items
  cart.totalAmount = data.totalAmount
  cart.selectedCount = data.selectedCount
}

async function loadSupportData() {
  if (!store.currentUser) return
  addresses.value = await fetchAddresses(store.currentUser.userId)
  coupons.value = await fetchUserCoupons(store.currentUser.userId)
  selectedAddressId.value = addresses.value.find((item) => item.isDefault === 1)?.id || addresses.value[0]?.id
}

async function updateQuantity(id: number, quantity: number) {
  if (!store.currentUser) return
  await updateCartQuantity(id, { userId: store.currentUser.userId, quantity })
  await refreshCart()
}

async function toggleSelected(id: number, checked: boolean | string | number) {
  if (!store.currentUser) return
  await updateCartSelected(id, { userId: store.currentUser.userId, selected: checked ? 1 : 0 })
  await refreshCart()
}

async function removeItem(id: number) {
  if (!store.currentUser) return
  await deleteCartItem(id, store.currentUser.userId)
  ElMessage.success('已删除购物车商品')
  await refreshCart()
}

async function submitOrder() {
  if (!store.currentUser) return
  if (!selectedAddressId.value) {
    ElMessage.warning('请先选择收货地址')
    return
  }
  const order = await createOrderFromCart({
    userId: store.currentUser.userId,
    addressId: selectedAddressId.value,
    userCouponId: selectedCouponId.value,
    remark: '前台购物车提交订单',
  })
  ElMessage.success('订单创建成功')
  router.push(`/orders/${order.id}`)
}

onMounted(async () => {
  if (!store.currentUser) {
    await ElMessageBox.alert('请先登录后再查看购物车')
    router.push('/login')
    return
  }
  await Promise.all([refreshCart(), loadSupportData()])
})
</script>

<style scoped>
.cart-product {
  display: flex;
  gap: 12px;
  align-items: center;
}

.cart-product__image {
  width: 72px;
  height: 72px;
  border-radius: 16px;
  object-fit: cover;
}

.cart-product p {
  margin: 6px 0 0;
  color: var(--muted);
}

.cart-summary__head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
}

.cart-summary__title {
  margin: 0;
}

.cart-summary__meta {
  margin: 10px 0 0;
  color: var(--muted);
}

.cart-summary__amount {
  display: block;
  margin: 12px 0 18px;
  font-size: 2rem;
  color: var(--brand-deep);
}

.cart-summary__actions {
  margin-top: 20px;
}

.address-option-list {
  display: grid;
  gap: 12px;
}

.address-option {
  display: grid;
  grid-template-columns: auto 1fr;
  gap: 12px;
  align-items: flex-start;
  padding: 14px 16px;
  border: 1px solid var(--line);
  border-radius: 18px;
  cursor: pointer;
}

.address-option__radio {
  margin-top: 4px;
}

.address-option__head {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 8px;
}

.address-option__head span,
.address-option__body p {
  color: var(--muted);
}

.address-option__body p {
  margin: 8px 0 0;
  line-height: 1.6;
}
</style>
