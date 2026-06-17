<template>
  <section class="filter-bar">
    <div class="page-heading">
      <h1>品牌管理</h1>
      <el-button type="primary" round @click="openDialog()">新增品牌</el-button>
    </div>
  </section>

  <section class="table-panel">
    <el-table :data="brands" style="width: 100%;">
      <el-table-column label="Logo" width="90">
        <template #default="{ row }">
          <img :src="row.logoUrl" style="width: 56px; height: 56px; border-radius: 14px; object-fit: cover;" />
        </template>
      </el-table-column>
      <el-table-column label="品牌名称" prop="brandName" />
      <el-table-column label="简介" prop="description" />
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'info'">{{ row.status === 1 ? '启用' : '禁用' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="180">
        <template #default="{ row }">
          <div class="chip-row">
            <el-button text @click="openDialog(row)">编辑</el-button>
            <el-button text type="danger" @click="removeBrand(row.id)">删除</el-button>
          </div>
        </template>
      </el-table-column>
    </el-table>
  </section>

  <el-dialog v-model="dialogVisible" :title="editingId ? '编辑品牌' : '新增品牌'" width="560px">
    <el-form :model="form" label-width="88px">
      <el-form-item label="品牌名称"><el-input v-model="form.brandName" /></el-form-item>
      <el-form-item label="Logo 链接"><el-input v-model="form.logoUrl" /></el-form-item>
      <el-form-item label="简介"><el-input v-model="form.description" type="textarea" :rows="3" /></el-form-item>
      <el-form-item label="状态">
        <el-radio-group v-model="form.status">
          <el-radio :value="1">启用</el-radio>
          <el-radio :value="0">禁用</el-radio>
        </el-radio-group>
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="dialogVisible = false">取消</el-button>
      <el-button type="primary" @click="saveBrand">保存</el-button>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { createBrand, deleteBrand, fetchBrands, updateBrand } from '@/api/product'
import type { BrandItem } from '@/types'

const brands = ref<BrandItem[]>([])
const dialogVisible = ref(false)
const editingId = ref<number>()
const form = reactive({
  brandName: '',
  logoUrl: '',
  description: '',
  status: 1,
})

async function loadBrands() {
  brands.value = await fetchBrands()
}

function openDialog(row?: BrandItem) {
  editingId.value = row?.id
  Object.assign(form, {
    brandName: row?.brandName || '',
    logoUrl: row?.logoUrl || '',
    description: row?.description || '',
    status: row?.status ?? 1,
  })
  dialogVisible.value = true
}

async function saveBrand() {
  if (editingId.value) {
    await updateBrand(editingId.value, form)
    ElMessage.success('品牌已更新')
  } else {
    await createBrand(form)
    ElMessage.success('品牌已新增')
  }
  dialogVisible.value = false
  loadBrands()
}

async function removeBrand(id: number) {
  await deleteBrand(id)
  ElMessage.success('品牌已删除')
  loadBrands()
}

onMounted(loadBrands)
</script>
