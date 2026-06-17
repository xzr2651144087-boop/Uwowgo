<template>
  <section class="filter-bar">
    <div class="page-heading">
      <h1>用户管理</h1>
      <el-button type="primary" round @click="openDialog()">新增用户</el-button>
    </div>
    <el-form :inline="true" :model="query">
      <el-form-item><el-input v-model="query.keyword" placeholder="用户名 / 昵称 / 手机号" clearable /></el-form-item>
      <el-form-item>
        <el-select v-model="query.role" clearable placeholder="角色" style="width: 140px;">
          <el-option label="管理员" value="ADMIN" />
          <el-option label="普通用户" value="CUSTOMER" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-select v-model="query.status" clearable placeholder="状态" style="width: 140px;">
          <el-option label="正常" :value="1" />
          <el-option label="禁用" :value="0" />
        </el-select>
      </el-form-item>
      <el-form-item><el-button type="primary" @click="loadUsers">查询</el-button></el-form-item>
    </el-form>
  </section>

  <section class="table-panel">
    <el-table :data="users" style="width: 100%;">
      <el-table-column label="用户名" prop="username" />
      <el-table-column label="昵称" prop="nickname" />
      <el-table-column label="手机号" prop="phone" />
      <el-table-column label="角色" prop="role" />
      <el-table-column label="状态">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'info'">{{ row.status === 1 ? '正常' : '禁用' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="创建时间" prop="createdAt" />
      <el-table-column label="操作" width="220">
        <template #default="{ row }">
          <div class="chip-row">
            <el-button text @click="openDialog(row)">编辑</el-button>
            <el-button text @click="switchStatus(row)">{{ row.status === 1 ? '禁用' : '启用' }}</el-button>
            <el-button text type="danger" @click="removeUser(row.id)">删除</el-button>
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

  <el-dialog v-model="dialogVisible" :title="editingId ? '编辑用户' : '新增用户'" width="620px">
    <el-form :model="form" label-width="88px">
      <el-form-item label="用户名"><el-input v-model="form.username" /></el-form-item>
      <el-form-item label="密码"><el-input v-model="form.password" show-password /></el-form-item>
      <el-form-item label="昵称"><el-input v-model="form.nickname" /></el-form-item>
      <el-form-item label="手机号"><el-input v-model="form.phone" /></el-form-item>
      <el-form-item label="邮箱"><el-input v-model="form.email" /></el-form-item>
      <el-form-item label="角色">
        <el-radio-group v-model="form.role">
          <el-radio value="ADMIN">管理员</el-radio>
          <el-radio value="CUSTOMER">普通用户</el-radio>
        </el-radio-group>
      </el-form-item>
      <el-form-item label="状态">
        <el-radio-group v-model="form.status">
          <el-radio :value="1">正常</el-radio>
          <el-radio :value="0">禁用</el-radio>
        </el-radio-group>
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="dialogVisible = false">取消</el-button>
      <el-button type="primary" @click="saveUserInfo">保存</el-button>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { createUser, deleteUser, fetchUsers, updateUser, updateUserStatus } from '@/api/user'
import type { UserInfo } from '@/types'

const users = ref<UserInfo[]>([])
const total = ref(0)
const query = reactive({
  keyword: '',
  role: '',
  status: undefined as number | undefined,
  page: 1,
  size: 8,
})

const dialogVisible = ref(false)
const editingId = ref<number>()
const form = reactive({
  username: '',
  password: '123456',
  nickname: '',
  phone: '',
  email: '',
  role: 'CUSTOMER',
  status: 1,
})

async function loadUsers() {
  const page = await fetchUsers(query)
  users.value = page.records
  total.value = page.total
}

function openDialog(row?: UserInfo) {
  editingId.value = row?.id
  Object.assign(form, {
    username: row?.username || '',
    password: '123456',
    nickname: row?.nickname || '',
    phone: row?.phone || '',
    email: row?.email || '',
    role: row?.role || 'CUSTOMER',
    status: row?.status ?? 1,
  })
  dialogVisible.value = true
}

async function saveUserInfo() {
  if (editingId.value) {
    await updateUser(editingId.value, form)
    ElMessage.success('用户已更新')
  } else {
    await createUser(form)
    ElMessage.success('用户已创建')
  }
  dialogVisible.value = false
  loadUsers()
}

async function switchStatus(row: UserInfo) {
  await updateUserStatus(row.id, row.status === 1 ? 0 : 1)
  loadUsers()
}

async function removeUser(id: number) {
  await deleteUser(id)
  ElMessage.success('用户已删除')
  loadUsers()
}

function handlePageChange(page: number) {
  query.page = page
  loadUsers()
}

onMounted(loadUsers)
</script>
