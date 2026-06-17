<template>
  <section class="filter-bar">
    <div class="page-heading">
      <h1>分类管理</h1>
      <el-button type="primary" round @click="openDialog()">新增分类</el-button>
    </div>
  </section>

  <section class="table-panel">
    <el-table :data="categories" row-key="id" default-expand-all :tree-props="{ children: 'children' }" style="width: 100%;">
      <el-table-column label="分类名称" prop="categoryName" />
      <el-table-column label="排序" prop="sortOrder" width="90" />
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'info'">{{ row.status === 1 ? '启用' : '禁用' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="220">
        <template #default="{ row }">
          <div class="chip-row">
            <el-button text @click="openDialog(row)">编辑</el-button>
            <el-button text type="danger" @click="removeCategory(row.id)">删除</el-button>
          </div>
        </template>
      </el-table-column>
    </el-table>
  </section>

  <el-dialog v-model="dialogVisible" :title="editingId ? '编辑分类' : '新增分类'" width="520px">
    <el-form :model="form" label-width="88px">
      <el-form-item label="父级分类">
        <el-select v-model="form.parentId" clearable style="width: 100%;">
          <el-option label="作为一级分类" :value="undefined" />
          <el-option v-for="item in flatCategories" :key="item.id" :label="item.categoryName" :value="item.id" />
        </el-select>
      </el-form-item>
      <el-form-item label="分类名称"><el-input v-model="form.categoryName" /></el-form-item>
      <el-form-item label="排序"><el-input-number v-model="form.sortOrder" :min="0" style="width: 100%;" /></el-form-item>
      <el-form-item label="状态">
        <el-radio-group v-model="form.status">
          <el-radio :value="1">启用</el-radio>
          <el-radio :value="0">禁用</el-radio>
        </el-radio-group>
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="dialogVisible = false">取消</el-button>
      <el-button type="primary" @click="saveCategory">保存</el-button>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { createCategory, deleteCategory, fetchCategories, updateCategory } from '@/api/product'
import type { CategoryTree } from '@/types'

const categories = ref<CategoryTree[]>([])
const flatCategories = ref<any[]>([])
const dialogVisible = ref(false)
const editingId = ref<number>()
const form = reactive({
  parentId: undefined as number | undefined,
  categoryName: '',
  sortOrder: 0,
  status: 1,
})

async function loadCategories() {
  const [tree, flat] = await Promise.all([fetchCategories(true), fetchCategories(false)])
  categories.value = tree
  flatCategories.value = flat as any[]
}

function openDialog(row?: any) {
  editingId.value = row?.id
  Object.assign(form, {
    parentId: row?.parentId,
    categoryName: row?.categoryName || '',
    sortOrder: row?.sortOrder ?? 0,
    status: row?.status ?? 1,
  })
  dialogVisible.value = true
}

async function saveCategory() {
  if (editingId.value) {
    await updateCategory(editingId.value, form)
    ElMessage.success('分类已更新')
  } else {
    await createCategory(form)
    ElMessage.success('分类已新增')
  }
  dialogVisible.value = false
  loadCategories()
}

async function removeCategory(id: number) {
  await deleteCategory(id)
  ElMessage.success('分类已删除')
  loadCategories()
}

onMounted(loadCategories)
</script>
