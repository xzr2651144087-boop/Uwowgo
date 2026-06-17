import { computed, ref } from 'vue'
import { defineStore } from 'pinia'
import { USER_STORAGE_KEY } from '@/constants'
import type { LoginUser } from '@/types'

function loadUser(): LoginUser | null {
  const raw = localStorage.getItem(USER_STORAGE_KEY)
  return raw ? (JSON.parse(raw) as LoginUser) : null
}

export const useUserStore = defineStore('user', () => {
  const currentUser = ref<LoginUser | null>(loadUser())

  const isLoggedIn = computed(() => Boolean(currentUser.value))
  const isAdmin = computed(() => currentUser.value?.role === 'ADMIN')

  function setUser(user: LoginUser) {
    currentUser.value = user
    localStorage.setItem(USER_STORAGE_KEY, JSON.stringify(user))
  }

  function logout() {
    currentUser.value = null
    localStorage.removeItem(USER_STORAGE_KEY)
  }

  return {
    currentUser,
    isLoggedIn,
    isAdmin,
    setUser,
    logout,
  }
})
