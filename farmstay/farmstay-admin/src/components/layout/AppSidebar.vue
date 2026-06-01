<template>
  <el-aside :width="collapsed ? '64px' : '220px'" class="app-sidebar">
    <div class="logo" @click="$router.push('/dashboard')">
      <span v-if="!collapsed" class="logo-text">柴火鸡农家乐</span>
      <span v-else class="logo-short">柴火鸡</span>
    </div>

    <el-menu
      :default-active="activeMenu"
      :collapse="collapsed"
      :collapse-transition="false"
      background-color="#2c2c2c"
      text-color="#d4d4d4"
      active-text-color="#ffffff"
      router
    >
      <el-menu-item index="/dashboard">
        <el-icon><HomeFilled /></el-icon>
        <template #title>首页概览</template>
      </el-menu-item>

      <el-sub-menu index="/dish">
        <template #title>
          <el-icon><DishDot /></el-icon>
          <span>菜品管理</span>
        </template>
        <el-menu-item index="/dish/list">菜品列表</el-menu-item>
        <el-menu-item index="/category">分类管理</el-menu-item>
      </el-sub-menu>

      <el-sub-menu index="/order">
        <template #title>
          <el-icon><Document /></el-icon>
          <span>订单管理</span>
        </template>
        <el-menu-item index="/order/list">
          <span>堂食订单</span>
          <el-badge :value="orderStore.statusCounts?.PENDING" :hidden="!orderStore.statusCounts?.PENDING" class="menu-badge" />
        </el-menu-item>
        <el-menu-item index="/order/reservation">
          <span>预订管理</span>
          <el-badge :value="orderStore.statusCounts?.RESERVED" :hidden="!orderStore.statusCounts?.RESERVED" class="menu-badge" />
        </el-menu-item>
        <el-menu-item index="/order/reservation/calendar">预订日历</el-menu-item>
      </el-sub-menu>

      <el-menu-item index="/table">
        <el-icon><Platform /></el-icon>
        <template #title>桌位管理</template>
      </el-menu-item>
      <el-menu-item index="/review">
        <el-icon><StarFilled /></el-icon>
        <template #title>评价管理</template>
      </el-menu-item>
      <el-menu-item index="/banner">
        <el-icon><PictureFilled /></el-icon>
        <template #title>Banner 管理</template>
      </el-menu-item>
      <el-menu-item index="/stat">
        <el-icon><TrendCharts /></el-icon>
        <template #title>数据统计</template>
      </el-menu-item>
      <el-menu-item index="/config">
        <el-icon><Setting /></el-icon>
        <template #title>系统配置</template>
      </el-menu-item>
    </el-menu>
  </el-aside>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import { useOrderStore } from '@/stores/order'

defineProps<{ collapsed: boolean }>()

const route = useRoute()
const orderStore = useOrderStore()

const activeMenu = computed(() => {
  const path = route.path
  if (path.startsWith('/dish') || path.startsWith('/category')) return '/dish'
  if (path.startsWith('/order')) return '/order'
  return path
})
</script>

<style scoped lang="scss">
.app-sidebar {
  background-color: #2c2c2c;
  overflow-x: hidden;
  transition: width 0.3s ease;

  .logo {
    height: 60px;
    display: flex;
    align-items: center;
    justify-content: center;
    color: #fff;
    font-size: 18px;
    font-weight: bold;
    cursor: pointer;
    white-space: nowrap;
    overflow: hidden;
    border-bottom: 1px solid rgba(255, 255, 255, 0.08);
    user-select: none;

    .logo-short {
      font-size: 14px;
    }
  }

  :deep(.el-menu) {
    border-right: none;

    .el-sub-menu__title {
      color: #d4d4d4;
      &:hover {
        color: #fff;
        background-color: rgba(192, 57, 43, 0.3);
      }
    }

    .el-menu-item {
      color: #d4d4d4;
      display: flex;
      align-items: center;

      &:hover {
        color: #fff;
        background-color: rgba(192, 57, 43, 0.3);
      }

      &.is-active {
        color: #fff;
        background-color: #c0392b;
      }
    }
  }

  :deep(.el-sub-menu.is-active > .el-sub-menu__title) {
    color: #fff;
  }

  :deep(.el-sub-menu.is-opened > .el-sub-menu__title) {
    color: #fff;
  }

  .menu-badge {
    margin-left: auto;
    margin-right: 8px;

    :deep(.el-badge__content) {
      top: 50%;
      transform: translateY(-50%);
    }
  }
}
</style>
