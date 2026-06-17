<template>
  <section class="filter-bar">
    <div class="page-heading">
      <h1>优惠券管理</h1>
      <el-button type="primary" round @click="openDialog()">新增优惠券</el-button>
    </div>
  </section>

  <section class="table-panel">
    <el-table :data="coupons" style="width: 100%;">
      <el-table-column label="名称" prop="couponName" />
      <el-table-column label="类型" prop="couponType" width="120" />
      <el-table-column label="优惠">
        <template #default="{ row }">
          <span v-if="row.couponType === 'AMOUNT'">￥{{ row.discountAmount }}</span>
          <span v-else>{{ row.discountRate }} 折</span>
        </template>
      </el-table-column>
      <el-table-column label="门槛">
        <template #default="{ row }">￥{{ row.minAmount }}</template>
      </el-table-column>
      <el-table-column label="已领取 / 总数">
        <template #default="{ row }">{{ row.receivedCount }} / {{ row.totalCount }}</template>
      </el-table-column>
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'info'">{{ row.status === 1 ? '启用' : '禁用' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="180">
        <template #default="{ row }">
          <div class="chip-row">
            <el-button text @click="openDialog(row)">编辑</el-button>
            <el-button text type="danger" @click="removeCoupon(row.id)">删除</el-button>
          </div>
        </template>
      </el-table-column>
    </el-table>
  </section>

  <el-dialog v-model="dialogVisible" :title="editingId ? '编辑优惠券' : '新增优惠券'" width="640px">
    <el-form :model="form" label-width="100px">
      <el-form-item label="优惠券名称"><el-input v-model="form.couponName" /></el-form-item>
      <el-form-item label="优惠券类型">
        <el-radio-group v-model="form.couponType">
          <el-radio value="AMOUNT">满减券</el-radio>
          <el-radio value="DISCOUNT">折扣券</el-radio>
        </el-radio-group>
      </el-form-item>
      <el-form-item label="优惠金额" v-if="form.couponType === 'AMOUNT'">
        <el-input-number v-model="form.discountAmount" :min="0" :precision="2" style="width: 100%;" />
      </el-form-item>
      <el-form-item label="折扣比例" v-else>
        <el-input-number v-model="form.discountRate" :min="0" :max="10" :precision="2" style="width: 100%;" />
      </el-form-item>
      <el-form-item label="使用门槛"><el-input-number v-model="form.minAmount" :min="0" :precision="2" style="width: 100%;" /></el-form-item>
      <el-form-item label="开始时间">
        <el-date-picker v-model="form.startTime" type="datetime" value-format="YYYY-MM-DD HH:mm:ss" style="width: 100%;" />
      </el-form-item>
      <el-form-item label="结束时间">
        <el-date-picker v-model="form.endTime" type="datetime" value-format="YYYY-MM-DD HH:mm:ss" style="width: 100%;" />
      </el-form-item>
      <el-form-item label="发行数量"><el-input-number v-model="form.totalCount" :min="0" style="width: 100%;" /></el-form-item>
      <el-form-item label="状态">
        <el-radio-group v-model="form.status">
          <el-radio :value="1">启用</el-radio>
          <el-radio :value="0">禁用</el-radio>
        </el-radio-group>
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="dialogVisible = false">取消</el-button>
      <el-button type="primary" @click="saveCoupon">保存</el-button>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { createCoupon, deleteCoupon, fetchCoupons, updateCoupon } from '@/api/admin'
import type { CouponItem } from '@/types'

const coupons = ref<CouponItem[]>([])
const dialogVisible = ref(false)
const editingId = ref<number>()
const form = reactive({
  couponName: '',
  couponType: 'AMOUNT',
  discountAmount: 0,
  discountRate: 9,
  minAmount: 0,
  startTime: '',
  endTime: '',
  totalCount: 100,
  status: 1,
})

async function loadCoupons() {
  coupons.value = await fetchCoupons()
}

function openDialog(row?: CouponItem) {
  editingId.value = row?.id
  Object.assign(form, {
    couponName: row?.couponName || '',
    couponType: row?.couponType || 'AMOUNT',
    discountAmount: row?.discountAmount || 0,
    discountRate: row?.discountRate || 9,
    minAmount: row?.minAmount || 0,
    startTime: row?.startTime || '',
    endTime: row?.endTime || '',
    totalCount: row?.totalCount || 100,
    status: row?.status ?? 1,
  })
  dialogVisible.value = true
}

async function saveCoupon() {
  const payload = {
    ...form,
    discountAmount: form.couponType === 'AMOUNT' ? form.discountAmount : 0,
    discountRate: form.couponType === 'DISCOUNT' ? form.discountRate : null,
  }
  if (editingId.value) {
    await updateCoupon(editingId.value, payload)
    ElMessage.success('优惠券已更新')
  } else {
    await createCoupon(payload)
    ElMessage.success('优惠券已新增')
  }
  dialogVisible.value = false
  loadCoupons()
}

async function removeCoupon(id: number) {
  await deleteCoupon(id)
  ElMessage.success('优惠券已删除')
  loadCoupons()
}

onMounted(loadCoupons)
</script>
