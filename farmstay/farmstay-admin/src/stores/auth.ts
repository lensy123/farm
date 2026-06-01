import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { post } from '@/utils/request'
import { getStoredToken } from '@/utils/auth'
import type { AdminLoginVO } from '@/types'

export const useAuthStore = defineStore('auth', () => {
  const token = ref(getStoredToken() || '')
  const adminInfo = ref<{ username: string; role: string }>({
    username: '',
    role: '',
  })

  const isLoggedIn = computed(() => !!token.value)

  async function login(username: string, password: string) {
    const data = await post<AdminLoginVO>('/admin/login', { username, password })
    token.value = data.token
    adminInfo.value = {
      username: data.nickname || username,
      role: 'ADMIN',
    }
    localStorage.setItem('token', data.token)
    return data
  }

  function logout() {
    token.value = ''
    adminInfo.value = { username: '', role: '' }
    localStorage.removeItem('token')
  }

  return { token, adminInfo, isLoggedIn, login, logout }
})
