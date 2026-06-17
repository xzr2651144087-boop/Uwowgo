<template>
  <section class="stats-grid">
    <div v-for="card in cards" :key="card.label" class="metric-card">
      <p>{{ card.label }}</p>
      <strong>{{ card.value }}</strong>
    </div>
  </section>

  <div class="grid-2 dashboard-grid">
    <section class="table-panel">
      <div class="page-heading">
        <h2>近 7 日订单趋势</h2>
      </div>
      <el-table :data="dashboard?.trend || []" style="width: 100%;">
        <el-table-column label="日期" prop="label" />
        <el-table-column label="订单数" prop="orderCount" />
        <el-table-column label="销售额">
          <template #default="{ row }">{{ formatCurrency(row.salesAmount) }}</template>
        </el-table-column>
      </el-table>
    </section>

    <section class="table-panel">
      <div class="page-heading">
        <h2>最新订单</h2>
      </div>
      <el-table :data="dashboard?.recentOrders || []" style="width: 100%;">
        <el-table-column label="订单号" prop="orderNo" />
        <el-table-column label="用户" prop="username" />
        <el-table-column label="实付">
          <template #default="{ row }">{{ formatCurrency(row.payAmount) }}</template>
        </el-table-column>
        <el-table-column label="状态">
          <template #default="{ row }">{{ formatOrderStatus(row.orderStatus) }}</template>
        </el-table-column>
      </el-table>
    </section>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { fetchDashboard } from '@/api/admin'
import type { DashboardData } from '@/types'
import { formatCurrency, formatOrderStatus } from '@/utils/display'

const dashboard = ref<DashboardData>()

const cards = computed(() => {
  if (!dashboard.value) return []
  return [
    { label: '用户数量', value: dashboard.value.userCount },
    { label: '商品数量', value: dashboard.value.productCount },
    { label: '订单数量', value: dashboard.value.orderCount },
    { label: '销售额', value: formatCurrency(dashboard.value.paidAmount) },
    { label: '待支付订单', value: dashboard.value.pendingOrderCount },
    { label: '低库存 SKU', value: dashboard.value.lowStockSkuCount },
  ]
})

onMounted(async () => {
  dashboard.value = await fetchDashboard()
})
</script>

<style scoped>
.dashboard-grid {
  margin-top: 20px;
}
</style>
