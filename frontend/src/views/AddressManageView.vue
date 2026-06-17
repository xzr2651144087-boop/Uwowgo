<template>
  <section class="page-heading">
    <div>
      <h1>收货地址</h1>
      <p>支持新增、编辑、删除和默认地址管理，下单时会优先带出默认地址。</p>
    </div>
    <el-button type="primary" round @click="openCreateDialog">新增地址</el-button>
  </section>

  <section class="content-panel">
    <div v-if="addresses.length" class="address-grid">
      <article v-for="item in addresses" :key="item.id" class="address-card">
        <div class="address-card__head">
          <div>
            <strong>{{ item.receiverName }}</strong>
            <span>{{ item.receiverPhone }}</span>
          </div>
          <el-tag v-if="item.isDefault === 1" type="success">默认地址</el-tag>
        </div>

        <p class="address-card__text">
          {{ item.province }}{{ item.city }}{{ item.district }} {{ item.detailAddress }}
        </p>

        <div class="chip-row">
          <el-button v-if="item.isDefault !== 1" round plain @click="handleSetDefault(item.id)">设为默认</el-button>
          <el-button round @click="openEditDialog(item)">编辑</el-button>
          <el-button round plain type="danger" @click="handleDelete(item.id)">删除</el-button>
        </div>
      </article>
    </div>
    <el-empty v-else description="还没有收货地址，先新增一个吧" />
  </section>

  <el-dialog v-model="dialogVisible" :title="editingId ? '编辑地址' : '新增地址'" width="560px">
    <el-form label-position="top">
      <el-form-item label="收货人">
        <el-input v-model="form.receiverName" placeholder="请输入收货人姓名" />
      </el-form-item>
      <el-form-item label="手机号">
        <el-input v-model="form.receiverPhone" placeholder="请输入 11 位手机号" />
      </el-form-item>
      <div class="address-form-grid">
        <el-form-item label="省份">
          <el-input v-model="form.province" placeholder="例如：广东省" />
        </el-form-item>
        <el-form-item label="城市">
          <el-input v-model="form.city" placeholder="例如：深圳市" />
        </el-form-item>
        <el-form-item label="区县">
          <el-input v-model="form.district" placeholder="例如：南山区" />
        </el-form-item>
      </div>
      <el-form-item label="详细地址">
        <el-input
          v-model="form.detailAddress"
          type="textarea"
          :rows="3"
          maxlength="120"
          show-word-limit
          placeholder="请输入街道、门牌号、楼层等信息"
        />
      </el-form-item>
      <el-form-item>
        <el-switch v-model="form.isDefault" :active-value="1" :inactive-value="0" />
        <span class="address-form__default-label">保存为默认地址</span>
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="dialogVisible = false">取消</el-button>
      <el-button type="primary" @click="submitForm">保存</el-button>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { createAddress, deleteAddress, fetchAddresses, setDefaultAddress, updateAddress } from '@/api/user'
import { useUserStore } from '@/stores/user'
import type { AddressItem } from '@/types'

const router = useRouter()
const store = useUserStore()
const addresses = ref<AddressItem[]>([])
const dialogVisible = ref(false)
const editingId = ref<number>()
const form = reactive({
  receiverName: '',
  receiverPhone: '',
  province: '',
  city: '',
  district: '',
  detailAddress: '',
  isDefault: 0,
})

async function loadAddresses() {
  if (!store.currentUser) {
    router.push('/login')
    return
  }
  addresses.value = await fetchAddresses(store.currentUser.userId)
}

function resetForm() {
  Object.assign(form, {
    receiverName: '',
    receiverPhone: '',
    province: '',
    city: '',
    district: '',
    detailAddress: '',
    isDefault: addresses.value.length === 0 ? 1 : 0,
  })
}

function openCreateDialog() {
  editingId.value = undefined
  resetForm()
  dialogVisible.value = true
}

function openEditDialog(item: AddressItem) {
  editingId.value = item.id
  Object.assign(form, {
    receiverName: item.receiverName,
    receiverPhone: item.receiverPhone,
    province: item.province,
    city: item.city,
    district: item.district,
    detailAddress: item.detailAddress,
    isDefault: item.isDefault,
  })
  dialogVisible.value = true
}

async function submitForm() {
  if (!store.currentUser) return

  const payload = {
    userId: store.currentUser.userId,
    receiverName: form.receiverName,
    receiverPhone: form.receiverPhone,
    province: form.province,
    city: form.city,
    district: form.district,
    detailAddress: form.detailAddress,
    isDefault: form.isDefault,
  }

  if (editingId.value) {
    await updateAddress(editingId.value, payload)
    ElMessage.success('地址已更新')
  } else {
    await createAddress(payload)
    ElMessage.success('地址已新增')
  }

  dialogVisible.value = false
  await loadAddresses()
}

async function handleSetDefault(id: number) {
  if (!store.currentUser) return
  await setDefaultAddress(id, store.currentUser.userId)
  ElMessage.success('默认地址已更新')
  await loadAddresses()
}

async function handleDelete(id: number) {
  if (!store.currentUser) return
  await ElMessageBox.confirm('删除后将无法继续用于下单，确认删除吗？', '删除地址', { type: 'warning' })
  await deleteAddress(id, store.currentUser.userId)
  ElMessage.success('地址已删除')
  await loadAddresses()
}

onMounted(loadAddresses)
</script>

<style scoped>
.address-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));
  gap: 16px;
}

.address-card {
  display: flex;
  flex-direction: column;
  gap: 16px;
  padding: 22px;
  border: 1px solid var(--line);
  border-radius: 24px;
  background: var(--panel);
}

.address-card__head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 12px;
}

.address-card__head strong,
.address-card__head span {
  display: block;
}

.address-card__head span,
.address-card__text,
.address-form__default-label {
  color: var(--muted);
}

.address-card__head span {
  margin-top: 6px;
}

.address-card__text {
  margin: 0;
  line-height: 1.7;
}

.address-form-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 12px;
}

.address-form__default-label {
  margin-left: 10px;
}

@media (max-width: 720px) {
  .address-form-grid {
    grid-template-columns: 1fr;
  }
}
</style>
