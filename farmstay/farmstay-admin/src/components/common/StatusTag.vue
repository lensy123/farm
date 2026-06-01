<template>
  <el-tag :type="tagType" :size="size" :effect="effect">
    {{ label }}
  </el-tag>
</template>

<script setup lang="ts">
import { computed } from 'vue'

const props = withDefaults(defineProps<{
  status: string
  orderType?: string
  size?: 'small' | 'default' | 'large'
  effect?: 'light' | 'dark' | 'plain'
}>(), {
  orderType: '',
  size: 'small',
  effect: 'light',
})

const label = computed(() => {
  const map: Record<string, string> = {
    PENDING: '待接单',
    ACCEPTED: '制作中',
    READY: '待上菜',
    COMPLETED: '已完成',
    CANCELLED: '已取消',
    WAIT_DEPOSIT: '待付定金',
    RESERVED: '已预订',
    ARRIVED: '已到店',
    SETTLED: '已结账',
  }
  return map[props.status] || props.status
})

const tagType = computed(() => {
  const s = props.status
  if (s === 'PENDING') return 'info'
  if (s === 'ACCEPTED' || s === 'RESERVED') return 'primary'
  if (s === 'READY' || s === 'ARRIVED') return 'warning'
  if (s === 'COMPLETED' || s === 'SETTLED') return 'success'
  if (s === 'CANCELLED') return 'danger'
  if (s === 'WAIT_DEPOSIT') return 'warning'
  return 'info'
})
</script>
