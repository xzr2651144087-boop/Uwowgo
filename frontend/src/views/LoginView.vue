<template>
  <div class="login-view">
    <section class="login-card">
      <div class="login-card__intro">
        <div class="login-card__intro-shell">
          <BrandLogo size="lg" stacked subtitle="欢迎回来，继续挑你喜欢的商品" />
          <div class="login-card__copy">
            <h1>登录后继续下单、查物流和处理售后。</h1>
            <p>商品收藏、浏览记录、订单消息和客服工单都会跟着账号同步保存。</p>
          </div>
          <ul class="login-card__points">
            <li>订单状态、支付状态和物流轨迹全部中文展示。</li>
            <li>签收后可直接评价商品，申请退款、退货退款或换货。</li>
            <li>客服消息集中留档，后续沟通不用重复描述。</li>
          </ul>
        </div>
      </div>

      <div class="login-form-panel">
        <div class="login-form-panel__head">
          <h2>登录账号</h2>
          <p>输入商城账号后即可继续浏览和下单。</p>
        </div>
        <el-form :model="form" label-position="top" class="login-form" @submit.prevent="handleLogin">
          <el-form-item label="用户名">
            <el-input v-model="form.username" placeholder="请输入用户名" />
          </el-form-item>
          <el-form-item label="密码">
            <el-input v-model="form.password" type="password" show-password placeholder="请输入密码" />
          </el-form-item>
          <el-button type="primary" size="large" class="login-form__submit" :loading="loading" @click="handleLogin">
            登录
          </el-button>
        </el-form>
        <div class="login-form-panel__demo">
          <span>演示账号：</span>
          <strong>user1 / 123456</strong>
          <strong>admin / 123456</strong>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import BrandLogo from '@/components/BrandLogo.vue'
import { loginApi } from '@/api/user'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const store = useUserStore()
const loading = ref(false)
const form = reactive({
  username: 'user1',
  password: '123456',
})

async function handleLogin() {
  if (!form.username || !form.password) {
    ElMessage.warning('请输入用户名和密码')
    return
  }

  loading.value = true
  try {
    const user = await loginApi(form)
    store.setUser(user)
    ElMessage.success('登录成功')
    router.push(user.role === 'ADMIN' ? '/admin/dashboard' : '/products')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-view {
  min-height: calc(100vh - 32px);
  display: grid;
  place-items: center;
}

.login-card {
  width: min(1080px, 100%);
  overflow: hidden;
  display: grid;
  grid-template-columns: 1.05fr 0.95fr;
  border: 1px solid var(--line);
  border-radius: 30px;
  background: var(--panel);
  box-shadow: var(--shadow-md);
}

.login-card__intro {
  padding: 24px;
  background: #f7eee9;
  border-right: 1px solid var(--line);
}

.login-card__intro-shell {
  position: relative;
  height: 100%;
  padding: 36px 34px;
  border-radius: 24px;
  background: #f2e5df;
  overflow: hidden;
}

.login-card__intro-shell::before,
.login-card__intro-shell::after {
  content: '';
  position: absolute;
  border-radius: 999px;
  background: rgba(190, 75, 52, 0.09);
}

.login-card__intro-shell::before {
  top: -48px;
  left: -30px;
  width: 180px;
  height: 180px;
}

.login-card__intro-shell::after {
  right: -38px;
  bottom: -60px;
  width: 210px;
  height: 210px;
}

.login-card__copy,
.login-card__points {
  position: relative;
  z-index: 1;
}

.login-card__copy h1 {
  margin: 26px 0 12px;
  max-width: 460px;
  font-size: clamp(1.6rem, 2.7vw, 2.25rem);
  line-height: 1.24;
  letter-spacing: -0.03em;
}

.login-card__copy p {
  margin: 0;
  max-width: 430px;
  color: var(--muted);
}

.login-card__points {
  margin: 28px 0 0;
  padding-left: 18px;
  color: var(--text);
}

.login-card__points li + li {
  margin-top: 10px;
}

.login-form-panel {
  padding: 42px 38px;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.login-form-panel__head h2 {
  margin: 0;
  font-size: 1.9rem;
}

.login-form-panel__head p {
  margin: 10px 0 0;
  color: var(--muted);
}

.login-form {
  margin-top: 24px;
}

.login-form__submit {
  width: 100%;
  margin-top: 8px;
}

.login-form-panel__demo {
  display: flex;
  flex-wrap: wrap;
  gap: 10px 14px;
  margin-top: 22px;
  padding-top: 18px;
  border-top: 1px solid var(--line);
  color: var(--muted);
}

.login-form-panel__demo strong {
  color: var(--text);
  font-weight: 600;
}

@media (max-width: 860px) {
  .login-card {
    grid-template-columns: 1fr;
  }

  .login-card__intro {
    border-right: none;
    border-bottom: 1px solid var(--line);
  }
}
</style>
