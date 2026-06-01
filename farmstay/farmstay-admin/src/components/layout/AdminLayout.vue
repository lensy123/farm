<template>
  <el-container class="admin-layout">
    <AppSidebar :collapsed="collapsed" />
    <el-container>
      <AppHeader :collapsed="collapsed" @toggle="collapsed = !collapsed" />
      <div class="main-content">
        <AppBreadcrumb />
        <div class="content-body">
          <router-view />
        </div>
      </div>
    </el-container>
  </el-container>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted } from 'vue'
import { useOrderStore } from '@/stores/order'
import AppHeader from './AppHeader.vue'
import AppSidebar from './AppSidebar.vue'
import AppBreadcrumb from './AppBreadcrumb.vue'

const collapsed = ref(false)
const orderStore = useOrderStore()

onMounted(() => {
  orderStore.startPolling()
})

onUnmounted(() => {
  orderStore.stopPolling()
})
</script>

<style scoped lang="scss">
.admin-layout {
  height: 100vh;
  overflow: hidden;
}

.main-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  background: #f0f2f5;
  padding: 0 20px;

  .content-body {
    flex: 1;
    overflow-y: auto;
    padding-bottom: 20px;
  }
}
</style>
