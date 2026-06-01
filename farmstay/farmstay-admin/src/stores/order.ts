import { defineStore } from 'pinia'
import { ref } from 'vue'
import { get } from '@/utils/request'

export const useOrderStore = defineStore('order', () => {
  const statusCounts = ref<Record<string, number>>({})
  let timer: ReturnType<typeof setInterval> | null = null

  async function fetchStatusCounts() {
    try {
      const data = await get<Record<string, number>>('/admin/orders/count-by-status')
      statusCounts.value = data
    } catch {
      // 静默失败
    }
  }

  function startPolling() {
    fetchStatusCounts()
    timer = setInterval(fetchStatusCounts, 60_000)
  }

  function stopPolling() {
    if (timer) {
      clearInterval(timer)
      timer = null
    }
  }

  return { statusCounts, fetchStatusCounts, startPolling, stopPolling }
})
