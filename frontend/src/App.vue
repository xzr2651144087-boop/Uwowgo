<template>
  <div class="app-shell">
    <AppHeader v-if="showHeader" />
    <main :class="['app-main', { 'app-main--admin': route.path.startsWith('/admin') }]">
      <RouterView />
    </main>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { RouterView, useRoute } from 'vue-router'
import AppHeader from '@/components/AppHeader.vue'

const route = useRoute()
const showHeader = computed(() => route.path !== '/login' && !route.path.startsWith('/admin'))
</script>
