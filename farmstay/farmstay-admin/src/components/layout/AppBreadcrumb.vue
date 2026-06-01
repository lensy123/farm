<template>
  <el-breadcrumb separator="/" class="app-breadcrumb">
    <el-breadcrumb-item v-for="item in breadcrumbs" :key="item.path" :to="item.path">
      {{ item.title }}
    </el-breadcrumb-item>
  </el-breadcrumb>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import type { RouteLocationMatched } from 'vue-router'

const route = useRoute()

interface Breadcrumb {
  path: string
  title: string
}

const breadcrumbs = computed<Breadcrumb[]>(() => {
  const items: Breadcrumb[] = [{ path: '/dashboard', title: '首页' }]

  const matched: RouteLocationMatched[] = route.matched.filter(
    (r) => r.meta?.title || r.meta?.breadcrumb,
  )

  for (const record of matched) {
    const title = (record.meta?.breadcrumb as string) || (record.meta?.title as string)
    if (title && record.path !== '/') {
      items.push({
        path: record.redirect ? '' : route.path,
        title,
      })
    }
  }

  return items
})
</script>

<style scoped lang="scss">
.app-breadcrumb {
  padding: 12px 0;
  font-size: 14px;

  :deep(.el-breadcrumb__inner) {
    color: #666;
    font-weight: normal;
    transition: color 0.2s;

    &:hover {
      color: var(--primary);
    }
  }

  :deep(.el-breadcrumb__item:last-child .el-breadcrumb__inner) {
    color: #333;
    font-weight: 500;
  }
}
</style>
