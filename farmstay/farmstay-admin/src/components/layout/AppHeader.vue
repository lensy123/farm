<template>
  <el-header class="app-header">
    <div class="header-left">
      <el-icon class="collapse-btn" @click="$emit('toggle')">
        <Fold v-if="!collapsed" />
        <Expand v-else />
      </el-icon>
      <span class="header-title">柴火鸡农家乐管理系统</span>
    </div>
    <div class="header-right">
      <el-badge :value="pendingCount" :hidden="!pendingCount" :max="99" class="notification-badge">
        <el-icon :class="['bell-icon', { 'bell-blink': pendingCount > 0 }]" :size="22">
          <Bell />
        </el-icon>
      </el-badge>
      <el-dropdown trigger="click" @command="handleCommand">
        <div class="user-info">
          <el-avatar :size="32" icon="UserFilled" />
          <span class="username">{{ username }}</span>
          <el-icon class="arrow-icon"><ArrowDown /></el-icon>
        </div>
        <template #dropdown>
          <el-dropdown-menu>
            <el-dropdown-item command="logout">
              <el-icon><SwitchButton /></el-icon>
              退出登录
            </el-dropdown-item>
          </el-dropdown-menu>
        </template>
      </el-dropdown>
    </div>
  </el-header>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { useOrderStore } from '@/stores/order'

defineProps<{ collapsed: boolean }>()
defineEmits<{ toggle: [] }>()

const router = useRouter()
const authStore = useAuthStore()
const orderStore = useOrderStore()

const username = computed(() => authStore.adminInfo.username || '管理员')
const pendingCount = computed(() => orderStore.statusCounts?.PENDING ?? 0)

function handleCommand(cmd: string) {
  if (cmd === 'logout') {
    authStore.logout()
    router.push('/login')
  }
}
</script>

<style scoped lang="scss">
.app-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: #fff;
  border-bottom: 1px solid #e8e8e8;
  padding: 0 20px;
  height: 60px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.06);
}

.header-left {
  display: flex;
  align-items: center;
  gap: 12px;

  .collapse-btn {
    font-size: 20px;
    cursor: pointer;
    color: #666;
    transition: color 0.2s;

    &:hover {
      color: var(--primary);
    }
  }

  .header-title {
    font-size: 16px;
    font-weight: 600;
    color: #333;
    white-space: nowrap;
  }
}

.header-right {
  display: flex;
  align-items: center;
  gap: 20px;

  .notification-badge {
    cursor: pointer;
  }

  .bell-icon {
    color: #666;
    transition: color 0.2s;

    &:hover {
      color: var(--primary);
    }
  }

  .bell-blink {
    animation: bellBlink 0.8s ease-in-out infinite alternate;
    color: var(--primary);
  }
}

@keyframes bellBlink {
  0% { transform: rotate(0deg); }
  25% { transform: rotate(15deg); }
  75% { transform: rotate(-15deg); }
  100% { transform: rotate(0deg); }
}

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding: 4px 8px;
  border-radius: 4px;
  transition: background 0.2s;

  &:hover {
    background: #f5f5f5;
  }

  .username {
    color: #333;
    font-size: 14px;
    max-width: 100px;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }

  .arrow-icon {
    color: #999;
    font-size: 12px;
  }
}
</style>
