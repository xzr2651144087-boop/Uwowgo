<template>
  <section class="filter-bar">
    <div class="page-heading">
      <div>
        <h1>售后管理</h1>
        <p>处理用户在签收后发起的退款、退货退款和换货申请。</p>
      </div>
    </div>
    <el-form :inline="true" :model="query">
      <el-form-item>
        <el-select v-model="query.status" clearable placeholder="售后状态" style="width: 180px;">
          <el-option
            v-for="item in AFTER_SALE_STATUS_OPTIONS.filter((option) => option.value)"
            :key="item.value"
            :label="item.label"
            :value="item.value"
          />
        </el-select>
      </el-form-item>
      <el-form-item><el-button type="primary" @click="loadRecords">查询</el-button></el-form-item>
    </el-form>
  </section>

  <section class="table-panel">
    <el-table :data="records" style="width: 100%;">
      <el-table-column label="售后单号" prop="afterSaleNo" min-width="170" />
      <el-table-column label="订单ID" prop="orderId" width="100" />
      <el-table-column label="用户ID" prop="userId" width="100" />
      <el-table-column label="类型" min-width="120">
        <template #default="{ row }">{{ formatAfterSaleType(row.serviceType) }}</template>
      </el-table-column>
      <el-table-column label="原因" prop="reason" min-width="220" show-overflow-tooltip />
      <el-table-column label="退款金额" min-width="120">
        <template #default="{ row }">{{ formatCurrency(row.refundAmount) }}</template>
      </el-table-column>
      <el-table-column label="状态" min-width="120">
        <template #default="{ row }">
          <el-tag :type="getAfterSaleTagType(row.status)">{{ formatAfterSaleStatus(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="申请时间" min-width="170">
        <template #default="{ row }">{{ formatDateTime(row.createdAt) }}</template>
      </el-table-column>
      <el-table-column label="操作" min-width="210">
        <template #default="{ row }">
          <div class="chip-row">
            <el-button v-if="row.status === 'APPLYING'" text @click="handle(row.id, 'APPROVED')">同意</el-button>
            <el-button v-if="row.status === 'APPLYING'" text type="danger" @click="handle(row.id, 'REJECTED')">拒绝</el-button>
            <el-button v-if="row.status === 'APPROVED'" text @click="handle(row.id, 'COMPLETED')">办结</el-button>
          </div>
        </template>
      </el-table-column>
    </el-table>

    <div class="page-footer">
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
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { fetchAdminAfterSales, handleAfterSale } from '@/api/afterSale'
import type { AfterSaleRecord } from '@/types'
import {
  AFTER_SALE_STATUS_OPTIONS,
  formatAfterSaleStatus,
  formatAfterSaleType,
  formatCurrency,
  formatDateTime,
  getAfterSaleTagType,
} from '@/utils/display'

const records = ref<AfterSaleRecord[]>([])
const total = ref(0)
const query = reactive({
  status: '',
  page: 1,
  size: 8,
})

async function loadRecords() {
  const page = await fetchAdminAfterSales(query)
  records.value = page.records
  total.value = page.total
}

async function handle(id: number, status: string) {
  await handleAfterSale(id, status)
  ElMessage.success('售后状态已更新')
  loadRecords()
}

function handlePageChange(page: number) {
  query.page = page
  loadRecords()
}

onMounted(loadRecords)
</script>

<style scoped>
.page-footer {
  display: flex;
  justify-content: flex-end;
  margin-top: 18px;
}
</style>
