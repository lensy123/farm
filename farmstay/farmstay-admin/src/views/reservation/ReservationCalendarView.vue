<template>
  <div class="calendar-page">
    <h2 class="page-title">预订日历</h2>

    <el-card>
      <el-calendar v-model="currentDate">
        <template #date-cell="{ data }">
          <div
            class="calendar-day"
            :class="{ 'has-reservation': getCount(data.day) > 0 }"
            @click="openDay(data.day)"
          >
            <span class="day-num">{{ data.day.split('-')[2] }}</span>
            <el-badge
              v-if="getCount(data.day) > 0"
              :value="getCount(data.day)"
              :type="getCount(data.day) >= 5 ? 'danger' : 'warning'"
              class="day-badge"
            />
          </div>
        </template>
      </el-calendar>
    </el-card>

    <!-- 日期详情 Drawer -->
    <el-drawer
      v-model="drawerVisible"
      :title="drawerTitle"
      size="520px"
    >
      <div v-loading="drawerLoading">
        <div v-if="drawerList.length === 0" class="empty-text">当日无预订</div>
        <div v-for="o in drawerList" :key="o.orderNo" class="drawer-item">
          <div class="drawer-item-head">
            <span class="drawer-order-no">{{ o.orderNo }}</span>
            <el-tag :type="statusType(o.status)" size="small">{{ statusLabel(o.status) }}</el-tag>
          </div>
          <div class="drawer-item-body">
            <span>{{ o.reservation?.contactName }} {{ o.reservation?.contactPhone }}</span>
            <span>{{ o.reservation?.reservationTime }} / {{ o.peopleCount }}人</span>
            <span>&yen;{{ (o.totalAmount / 100).toFixed(2) }}</span>
          </div>
        </div>
      </div>
    </el-drawer>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, watch } from 'vue'
import { getReservationCalendar } from '@/api/reservation'
import { getReservationList } from '@/api/reservation'
import type { OrderVO } from '@/types'

// ==========================================
// 日历
// ==========================================
const currentDate = ref(new Date())
const calendarCounts = ref<Record<string, number>>({})

// el-calendar 的 data.day 格式是 YYYY-MM-DD
function getCount(day: string): number {
  return calendarCounts.value[day] || 0
}

async function fetchCalendar() {
  const d = currentDate.value
  const year = d.getFullYear()
  const month = d.getMonth() + 1
  try {
    calendarCounts.value = await getReservationCalendar(year, month)
  } catch { /* ignore */ }
}

// 月份变化时重新加载
watch(currentDate, () => {
  fetchCalendar()
})

// ==========================================
// Drawer 日期详情
// ==========================================
const drawerVisible = ref(false)
const drawerTitle = ref('')
const drawerList = ref<OrderVO[]>([])
const drawerLoading = ref(false)

function statusLabel(s: string) {
  const map: Record<string, string> = {
    WAIT_DEPOSIT: '待付定金', RESERVED: '待到店', ARRIVED: '已到店',
    COMPLETED: '已完成', CANCELLED: '已取消', SETTLED: '已结账',
  }
  return map[s] || s
}

function statusType(s: string) {
  const map: Record<string, string> = {
    WAIT_DEPOSIT: 'warning', RESERVED: '', ARRIVED: 'success',
    COMPLETED: 'info', CANCELLED: 'danger', SETTLED: '',
  }
  return map[s] || 'info'
}

async function openDay(day: string) {
  if (getCount(day) === 0) return
  drawerVisible.value = true
  drawerTitle.value = `${day} 预订列表`
  drawerLoading.value = true
  try {
    const res = await getReservationList({ date: day, page: 1, pageSize: 50 })
    drawerList.value = res.records
  } catch { /* ignore */ }
  finally { drawerLoading.value = false }
}

// 初始化
fetchCalendar()
</script>

<style scoped lang="scss">
.calendar-page {
  .page-title {
    font-size: 20px;
    font-weight: 600;
    margin-bottom: 16px;
    color: #333;
  }
}

.calendar-day {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 4px;
  cursor: default;
  min-height: 50px;

  &.has-reservation {
    cursor: pointer;
    background: #fef0f0;
    border-radius: 6px;

    &:hover { background: #fde2e2; }
  }

  .day-num {
    font-size: 14px;
    font-weight: 500;
    color: #333;
  }

  .day-badge {
    margin-top: 4px;
  }
}

.empty-text {
  text-align: center;
  color: #ccc;
  padding: 40px 0;
  font-size: 14px;
}

.drawer-item {
  padding: 12px 0;
  border-bottom: 1px solid #f0f0f0;

  .drawer-item-head {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 6px;
  }

  .drawer-order-no {
    font-size: 13px;
    color: #666;
    font-family: monospace;
  }

  .drawer-item-body {
    display: flex;
    gap: 16px;
    font-size: 13px;
    color: #999;
  }
}
</style>
