<template>
  <section class="filter-bar">
    <div class="page-heading">
      <h1>评价管理</h1>
    </div>
    <el-form :inline="true">
      <el-form-item>
        <el-select v-model="query.shopId" placeholder="店铺" clearable style="width: 220px;">
          <el-option v-for="item in shops" :key="item.id" :label="item.shopName" :value="item.id" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="handleSearch">查询</el-button>
      </el-form-item>
    </el-form>
  </section>

  <section class="table-panel">
    <el-table :data="reviews" style="width: 100%;">
      <el-table-column label="商品" min-width="220">
        <template #default="{ row }">
          <div class="review-product">
            <img v-if="row.productImage" :src="row.productImage" :alt="row.productName || '商品图片'" />
            <div>
              <strong>{{ row.productName || '商品已删除' }}</strong>
              <p>{{ row.shopName || '平台商品' }}</p>
            </div>
          </div>
        </template>
      </el-table-column>
      <el-table-column label="用户" min-width="120">
        <template #default="{ row }">{{ row.username }}</template>
      </el-table-column>
      <el-table-column label="评分" width="120">
        <template #default="{ row }">
          <el-rate :model-value="row.rating" disabled />
        </template>
      </el-table-column>
      <el-table-column label="评价内容" min-width="280">
        <template #default="{ row }">
          <p class="review-text">{{ row.content || '用户未填写文字评价' }}</p>
          <div v-if="row.images.length" class="review-image-list">
            <img v-for="image in row.images.slice(0, 3)" :key="image" :src="image" alt="评价图片" />
          </div>
          <p v-if="row.append" class="review-append">追评：{{ row.append.content || '已追加图片' }}</p>
          <p v-if="row.reply" class="review-reply">商家回复：{{ row.reply.content }}</p>
        </template>
      </el-table-column>
      <el-table-column label="创建时间" min-width="180">
        <template #default="{ row }">{{ formatDateTime(row.createdAt) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="140">
        <template #default="{ row }">
          <el-button text @click="openReplyDialog(row)">{{ row.reply ? '修改回复' : '回复评价' }}</el-button>
        </template>
      </el-table-column>
    </el-table>

    <div class="review-pagination">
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

  <el-dialog v-model="replyDialogVisible" :title="currentReview?.reply ? '修改回复' : '回复评价'" width="560px">
    <div v-if="currentReview" class="reply-dialog__summary">
      <strong>{{ currentReview.productName }}</strong>
      <p>{{ currentReview.username }} · {{ formatDateTime(currentReview.createdAt) }}</p>
      <p>{{ currentReview.content || '用户未填写文字评价' }}</p>
    </div>
    <el-form label-position="top">
      <el-form-item label="回复内容">
        <el-input
          v-model="replyForm.content"
          type="textarea"
          :rows="4"
          maxlength="200"
          show-word-limit
          placeholder="请输入商家回复内容"
        />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="replyDialogVisible = false">取消</el-button>
      <el-button type="primary" @click="submitReply">保存回复</el-button>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { fetchAdminReviews, replyReview } from '@/api/review'
import { fetchShops } from '@/api/shop'
import { formatDateTime } from '@/utils/display'
import type { ReviewRecord, ShopSummary } from '@/types'

const shops = ref<ShopSummary[]>([])
const reviews = ref<ReviewRecord[]>([])
const total = ref(0)
const currentReview = ref<ReviewRecord>()
const replyDialogVisible = ref(false)
const replyForm = reactive({
  content: '',
})
const query = reactive({
  shopId: undefined as number | undefined,
  page: 1,
  size: 8,
})

async function loadShops() {
  shops.value = await fetchShops({ status: 1 })
}

async function loadReviews() {
  const page = await fetchAdminReviews(query)
  reviews.value = page.records
  total.value = page.total
}

function handleSearch() {
  query.page = 1
  loadReviews()
}

function handlePageChange(page: number) {
  query.page = page
  loadReviews()
}

function openReplyDialog(review: ReviewRecord) {
  currentReview.value = review
  replyForm.content = review.reply?.content || ''
  replyDialogVisible.value = true
}

async function submitReply() {
  if (!currentReview.value) return
  await replyReview(currentReview.value.id, { content: replyForm.content })
  ElMessage.success('回复已保存')
  replyDialogVisible.value = false
  await loadReviews()
}

onMounted(async () => {
  await Promise.all([loadShops(), loadReviews()])
})
</script>

<style scoped>
.review-product {
  display: flex;
  align-items: center;
  gap: 12px;
}

.review-product img {
  width: 58px;
  height: 58px;
  border-radius: 16px;
  object-fit: cover;
}

.review-product p,
.review-text,
.review-append,
.review-reply,
.reply-dialog__summary p {
  margin: 6px 0 0;
  color: var(--muted);
}

.review-image-list {
  display: flex;
  gap: 8px;
  margin-top: 10px;
}

.review-image-list img {
  width: 52px;
  height: 52px;
  border-radius: 12px;
  object-fit: cover;
}

.review-append,
.review-reply {
  line-height: 1.6;
}

.review-pagination {
  display: flex;
  justify-content: flex-end;
  margin-top: 18px;
}

.reply-dialog__summary {
  padding: 14px 16px;
  margin-bottom: 16px;
  border: 1px solid var(--line);
  border-radius: 18px;
  background: var(--panel-soft);
}
</style>
