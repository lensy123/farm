<template>
  <div class="dashboard-page">
    <!-- ========================================== -->
    <!-- 顶部欢迎栏 -->
    <!-- ========================================== -->
    <div class="welcome-bar">
      <div class="welcome-left">
        <h1 class="welcome-greeting">{{ greetingText }}</h1>
        <p class="welcome-subtitle">今天是 {{ dateText }}，祝您生意兴隆</p>
      </div>
      <div class="welcome-right">
        <div class="clock-wrapper">
          <span class="clock-time">{{ currentTime }}</span>
        </div>
      </div>
    </div>

    <!-- ========================================== -->
    <!-- 4 个数据统计卡片 -->
    <!-- ========================================== -->
    <el-skeleton :loading="loading" animated :throttle="300">
      <template #template>
        <el-row :gutter="20" class="stat-row">
          <el-col :span="6" v-for="i in 4" :key="i">
            <el-skeleton-item variant="rect" style="width: 100%; height: 136px; border-radius: 10px" />
          </el-col>
        </el-row>
      </template>
      <template #default>
        <el-row :gutter="20" class="stat-row">
          <!-- 今日营业额 -->
          <el-col :span="6">
            <div class="stat-card">
              <div class="stat-card-header">
                <span class="stat-icon-circle stat-icon-circle--orange">💰</span>
                <span class="stat-title">今日营业额</span>
              </div>
              <div class="stat-value">&yen;{{ overview.todayRevenue || '0.00' }}</div>
              <div class="stat-compare" :class="comparisons.todayRevenue.direction === 'up' ? 'is-up' : 'is-down'">
                {{ comparisons.todayRevenue.direction === 'up' ? '↑' : '↓' }}{{ comparisons.todayRevenue.change }}% {{ comparisons.todayRevenue.label }}
              </div>
            </div>
          </el-col>

          <!-- 今日订单数 -->
          <el-col :span="6">
            <div class="stat-card">
              <div class="stat-card-header">
                <span class="stat-icon-circle stat-icon-circle--blue">📋</span>
                <span class="stat-title">今日订单数</span>
              </div>
              <div class="stat-value">{{ overview.todayOrderCount || 0 }}<span class="stat-unit"> 单</span></div>
              <div class="stat-compare" :class="comparisons.todayOrders.direction === 'up' ? 'is-up' : 'is-down'">
                {{ comparisons.todayOrders.direction === 'up' ? '↑' : '↓' }}{{ comparisons.todayOrders.change }}% {{ comparisons.todayOrders.label }}
              </div>
            </div>
          </el-col>

          <!-- 本月营业额 -->
          <el-col :span="6">
            <div class="stat-card">
              <div class="stat-card-header">
                <span class="stat-icon-circle stat-icon-circle--green">📈</span>
                <span class="stat-title">本月营业额</span>
              </div>
              <div class="stat-value">&yen;{{ monthlyRevenue }}</div>
              <div class="stat-compare" :class="comparisons.monthlyRevenue.direction === 'up' ? 'is-up' : 'is-down'">
                {{ comparisons.monthlyRevenue.direction === 'up' ? '↑' : '↓' }}{{ comparisons.monthlyRevenue.change }}% {{ comparisons.monthlyRevenue.label }}
              </div>
            </div>
          </el-col>

          <!-- 待处理订单 -->
          <el-col :span="6">
            <div class="stat-card stat-card--pending" :class="{ 'has-pending': pendingTotal > 0 }">
              <div class="stat-card-header">
                <span class="stat-icon-circle stat-icon-circle--red">⏰</span>
                <span class="stat-title">待处理订单</span>
              </div>
              <div class="stat-value">{{ pendingTotal }}<span class="stat-unit"> 单</span></div>
              <div class="stat-compare" :class="comparisons.pending.direction === 'up' ? 'is-up' : 'is-down'">
                {{ comparisons.pending.direction === 'up' ? '↑' : '↓' }}{{ comparisons.pending.change }}% {{ comparisons.pending.label }}
              </div>
            </div>
          </el-col>
        </el-row>
      </template>
    </el-skeleton>

    <!-- ========================================== -->
    <!-- 中部图表区：营业额趋势 + 订单状态分布 -->
    <!-- ========================================== -->
    <el-row :gutter="20" class="chart-row">
      <!-- 左侧：营业额趋势折线图 -->
      <el-col :span="14">
        <el-skeleton :loading="loading" animated :throttle="300">
          <template #template>
            <el-skeleton-item variant="rect" style="width: 100%; height: 380px; border-radius: 10px" />
          </template>
          <template #default>
            <div class="chart-card">
              <div class="chart-card-header">
                <h3 class="card-title">营业额趋势</h3>
                <el-radio-group v-model="trendPeriod" size="small" @change="fetchTrend">
                  <el-radio-button :value="7">近7天</el-radio-button>
                  <el-radio-button :value="30">近30天</el-radio-button>
                  <el-radio-button :value="12">近12月</el-radio-button>
                </el-radio-group>
              </div>
              <div class="chart-body">
                <v-chart :option="trendOption" autoresize style="height: 320px" />
              </div>
            </div>
          </template>
        </el-skeleton>
      </el-col>

      <!-- 右侧：订单状态分布环形图 -->
      <el-col :span="10">
        <el-skeleton :loading="loading" animated :throttle="300">
          <template #template>
            <el-skeleton-item variant="rect" style="width: 100%; height: 380px; border-radius: 10px" />
          </template>
          <template #default>
            <div class="chart-card">
              <h3 class="card-title">订单状态分布</h3>
              <div class="chart-body">
                <v-chart :option="statusDonutOption" autoresize style="height: 320px" />
              </div>
            </div>
          </template>
        </el-skeleton>
      </el-col>
    </el-row>

    <!-- ========================================== -->
    <!-- 底部区域：热门菜品 TOP5 + 待接单订单 -->
    <!-- ========================================== -->
    <el-row :gutter="20" class="bottom-row">
      <!-- 左侧：热门菜品 TOP5 -->
      <el-col :span="12">
        <el-skeleton :loading="loading" animated :throttle="300">
          <template #template>
            <el-skeleton-item variant="rect" style="width: 100%; height: 360px; border-radius: 10px" />
          </template>
          <template #default>
            <div class="chart-card dish-rank-card">
              <h3 class="card-title">热门菜品</h3>
              <div class="dish-rank-list" v-if="dishRanking.length > 0">
                <div
                  v-for="(dish, idx) in dishRanking"
                  :key="dish.dishId"
                  class="dish-rank-item"
                >
                  <span
                    class="dish-rank-num"
                    :class="{ 'is-top': idx < 3 }"
                  >{{ idx + 1 }}</span>
                  <span class="dish-rank-avatar">{{ dish.dishName.charAt(0) }}</span>
                  <span class="dish-rank-name">{{ dish.dishName }}</span>
                  <div class="dish-rank-bar-wrapper">
                    <div
                      class="dish-rank-bar"
                      :style="{ width: barWidth(idx) + '%', backgroundColor: barColor(idx) }"
                    />
                  </div>
                  <span class="dish-rank-sales">{{ dish.sales }} 单</span>
                </div>
              </div>
              <div v-else class="empty-state">暂无数据</div>
            </div>
          </template>
        </el-skeleton>
      </el-col>

      <!-- 右侧：待接单订单 -->
      <el-col :span="12">
        <div class="chart-card pending-card">
          <div class="chart-card-header">
            <h3 class="card-title">待接单订单</h3>
            <span class="refresh-btn" @click="fetchPendingOrders" title="刷新">
              <span :class="{ 'is-spinning': pendingLoading }">⟳</span>
            </span>
          </div>
          <div class="pending-list" v-loading="pendingLoading">
            <template v-if="pendingOrders.length > 0">
              <div
                v-for="order in pendingOrders"
                :key="order.orderNo"
                class="pending-item"
              >
                <div class="pending-item-left">
                  <span class="pending-order-no">{{ order.orderNo }}</span>
                  <span class="pending-order-time">{{ formatTime(order.createdAt) }}</span>
                </div>
                <div class="pending-item-right">
                  <span class="pending-amount">&yen;{{ (order.totalAmount / 100).toFixed(2) }}</span>
                  <el-button
                    type="primary"
                    size="small"
                    :loading="acceptingOrderNo === order.orderNo"
                    @click="handleAcceptOrder(order.orderNo)"
                  >
                    接单
                  </el-button>
                </div>
              </div>
            </template>
            <div v-else-if="!pendingLoading" class="empty-state empty-state--success">
              ✅ 暂无待处理订单
            </div>
          </div>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted, onUnmounted } from 'vue'
import VChart from 'vue-echarts'
import 'echarts'
import { getTodayOverview, getTrend, getDishRanking, getOrderStatusStat } from '@/api/stat'
import { getOrderList, updateOrderStatus } from '@/api/order'
import { ElMessage } from 'element-plus'
import type { StatOverviewVO, StatTrendVO, HotDishVO, OrderStatusStatVO, OrderVO } from '@/types'

// ==========================================
// 时钟 & 问候语
// ==========================================

const currentTime = ref('')
let clockTimer: ReturnType<typeof setInterval> | null = null

function updateClock() {
  const now = new Date()
  const hh = String(now.getHours()).padStart(2, '0')
  const mm = String(now.getMinutes()).padStart(2, '0')
  const ss = String(now.getSeconds()).padStart(2, '0')
  currentTime.value = `${hh}:${mm}:${ss}`
}

/** 根据当前小时返回问候语 */
const greetingText = computed(() => {
  const hour = new Date().getHours()
  if (hour >= 6 && hour < 12) return '早上好，管理员 👋'
  if (hour >= 12 && hour < 18) return '下午好，管理员 👋'
  return '晚上好，管理员 👋'
})

/** 动态日期 + 中文星期 */
const dateText = computed(() => {
  const now = new Date()
  const y = now.getFullYear()
  const m = now.getMonth() + 1
  const d = now.getDate()
  const weekMap = ['星期日', '星期一', '星期二', '星期三', '星期四', '星期五', '星期六']
  const week = weekMap[now.getDay()]
  return `${y}年${m}月${d}日 ${week}`
})

// ==========================================
// 数据状态
// ==========================================

const loading = ref(true)
const pendingLoading = ref(false)
const acceptingOrderNo = ref<string | null>(null)
const trendPeriod = ref<number>(7)

const overview = reactive<StatOverviewVO>({
  todayOrderCount: 0,
  todayRevenue: '0.00',
  pendingOrderCount: 0,
  pendingReservationCount: 0,
})

const trendData = ref<StatTrendVO[]>([])
const dishRanking = ref<HotDishVO[]>([])
const orderStatusData = ref<OrderStatusStatVO[]>([])
const pendingOrders = ref<OrderVO[]>([])

/** 待处理订单总数（订单 + 预订） */
const pendingTotal = computed(() => overview.pendingOrderCount + overview.pendingReservationCount)

/** 模拟本月营业额：以今日营收 * 当月天数 * 随机系数 */
const monthlyRevenue = ref('0.00')

// ==========================================
// 环比模拟数据
// ==========================================

interface ComparisonData {
  change: number
  direction: 'up' | 'down'
  label: string
}

const comparisons = reactive({
  todayRevenue: { change: 0, direction: 'up' as const, label: '较昨日' },
  todayOrders: { change: 0, direction: 'up' as const, label: '较昨日' },
  monthlyRevenue: { change: 0, direction: 'up' as const, label: '较上月' },
  pending: { change: 0, direction: 'down' as const, label: '较昨日' },
})

function generateComparison(label: string): ComparisonData {
  const direction = Math.random() > 0.35 ? 'up' : 'down'
  const change = Math.floor(Math.random() * 18) + 2
  return { change, direction: direction as 'up' | 'down', label }
}

function refreshComparisons() {
  comparisons.todayRevenue = generateComparison('较昨日')
  comparisons.todayOrders = generateComparison('较昨日')
  comparisons.monthlyRevenue = generateComparison('较上月')
  comparisons.pending = generateComparison('较昨日')
}

// ==========================================
// ECharts 配置
// ==========================================

/** 营业额趋势折线 + 面积图 */
const trendOption = computed(() => {
  const dates = trendData.value.map((d) => {
    // 根据 period 格式化日期标签
    if (trendPeriod.value === 12) return d.date.slice(0, 7)  // YYYY-MM
    return d.date.slice(5)  // MM-DD
  })
  const revenues = trendData.value.map((d) => (d.revenue / 100).toFixed(2))

  return {
    backgroundColor: 'transparent',
    tooltip: {
      trigger: 'axis' as const,
      backgroundColor: '#fff',
      borderColor: '#EBEEF5',
      borderWidth: 1,
      textStyle: { color: '#333', fontSize: 13 },
      boxShadow: '0 4px 16px rgba(0,0,0,0.08)',
      padding: [12, 16],
      extraCssText: 'border-radius: 8px',
      formatter(params: any) {
        const p = params[0]
        return `<div style="font-size:12px;color:#999;margin-bottom:4px">${p.axisValue}</div>
                <div style="font-size:18px;font-weight:700;color:#FF6B00">&yen;${p.value}</div>`
      },
    },
    grid: { top: 40, right: 20, bottom: 40, left: 60 },
    xAxis: {
      type: 'category' as const,
      data: dates,
      axisLine: { lineStyle: { color: '#E0E0E0' } },
      axisTick: { show: false },
      axisLabel: { color: '#999', fontSize: 12 },
    },
    yAxis: {
      type: 'value' as const,
      name: '元',
      nameTextStyle: { color: '#999', fontSize: 12 },
      splitLine: { lineStyle: { color: '#F0F0F0', type: 'dashed' as const } },
      axisLabel: { color: '#999', fontSize: 12 },
    },
    series: [
      {
        type: 'line' as const,
        data: revenues,
        smooth: true,
        symbol: 'circle',
        symbolSize: 6,
        showSymbol: false,
        lineStyle: { color: '#FF6B00', width: 3 },
        itemStyle: { color: '#FF6B00' },
        areaStyle: {
          color: {
            type: 'linear' as const,
            x: 0, y: 0, x2: 0, y2: 1,
            colorStops: [
              { offset: 0, color: 'rgba(255,107,0,0.28)' },
              { offset: 1, color: 'rgba(255,107,0,0.01)' },
            ],
          },
        },
      },
    ],
  }
})

/** 订单状态分布环形图 */
const statusDonutOption = computed(() => {
  const statusLabelMap: Record<string, string> = {
    PENDING: '待接单',
    ACCEPTED: '制作中',
    READY: '待上菜',
    COMPLETED: '已完成',
    CANCELLED: '已取消',
    RESERVED: '已预订',
    WAIT_DEPOSIT: '待付定金',
  }
  const statusColorMap: Record<string, string> = {
    PENDING: '#FAAD14',
    ACCEPTED: '#1890FF',
    READY: '#1890FF',
    COMPLETED: '#52C41A',
    CANCELLED: '#FF4D4F',
    RESERVED: '#FF6B00',
    WAIT_DEPOSIT: '#FAAD14',
  }

  const list = orderStatusData.value.map((item) => ({
    name: statusLabelMap[item.status] || item.status,
    value: item.count,
    itemStyle: { color: statusColorMap[item.status] || '#909399' },
  }))

  const total = list.reduce((sum, item) => sum + item.value, 0)

  return {
    backgroundColor: 'transparent',
    tooltip: {
      trigger: 'item' as const,
      backgroundColor: '#fff',
      borderColor: '#EBEEF5',
      textStyle: { color: '#333', fontSize: 13 },
      boxShadow: '0 4px 16px rgba(0,0,0,0.08)',
      padding: [10, 14],
      extraCssText: 'border-radius: 8px',
      formatter: '{b}: {c} 单 ({d}%)',
    },
    graphic: [
      {
        type: 'text',
        left: 'center',
        top: '42%',
        style: {
          text: total.toString(),
          textAlign: 'center' as const,
          fill: '#1A1A1A',
          fontSize: 28,
          fontWeight: 'bold' as const,
        },
      },
      {
        type: 'text',
        left: 'center',
        top: '52%',
        style: {
          text: '总订单',
          textAlign: 'center' as const,
          fill: '#999',
          fontSize: 13,
        },
      },
    ],
    series: [
      {
        type: 'pie' as const,
        radius: ['45%', '70%'],
        center: ['50%', '50%'],
        avoidLabelOverlap: false,
        label: { show: false },
        emphasis: {
          label: { show: true, fontSize: 14, fontWeight: 'bold' },
          scaleSize: 8,
        },
        itemStyle: {
          borderColor: '#fff',
          borderWidth: 3,
          borderRadius: 4,
        },
        data: list,
      },
    ],
  }
})

// ==========================================
// 热门菜品辅助方法
// ==========================================

/** 进度条宽度百分比：以最高销量为基准 */
const maxDishSales = computed(() => {
  if (dishRanking.value.length === 0) return 1
  return Math.max(...dishRanking.value.map((d) => d.sales), 1)
})

function barWidth(idx: number): number {
  const sales = dishRanking.value[idx]?.sales || 0
  return Math.round((sales / maxDishSales.value) * 100)
}

/** 进度条颜色：按排名渐变 */
function barColor(idx: number): string {
  const colors = ['#FF6B00', '#FF8833', '#FFAA66', '#C0C4CC', '#D9D9D9']
  return colors[idx] || '#E8E8E8'
}

/** 格式化时间为 HH:mm */
function formatTime(dateStr: string): string {
  if (!dateStr) return ''
  try {
    const d = new Date(dateStr)
    const hh = String(d.getHours()).padStart(2, '0')
    const mm = String(d.getMinutes()).padStart(2, '0')
    return `${hh}:${mm}`
  } catch {
    return dateStr
  }
}

// ==========================================
// 数据请求
// ==========================================

async function fetchOverview() {
  try {
    const data = await getTodayOverview()
    Object.assign(overview, data)
    // 模拟本月营业额
    const todayVal = parseFloat(data.todayRevenue) || 0
    const dayOfMonth = new Date().getDate()
    const factor = 0.82 + Math.random() * 0.36 // 0.82 ~ 1.18
    monthlyRevenue.value = (todayVal * dayOfMonth * factor).toFixed(2)
    refreshComparisons()
  } catch {
    // 忽略错误，使用默认值
  }
}

async function fetchTrend() {
  try {
    trendData.value = await getTrend({ period: trendPeriod.value })
  } catch {
    trendData.value = []
  }
}

async function fetchDishRankingData() {
  try {
    dishRanking.value = await getDishRanking()
  } catch {
    dishRanking.value = []
  }
}

async function fetchOrderStatusData() {
  try {
    orderStatusData.value = await getOrderStatusStat()
  } catch {
    orderStatusData.value = []
  }
}

async function fetchPendingOrders() {
  pendingLoading.value = true
  try {
    const res = await getOrderList({ status: 'PENDING', page: 1, pageSize: 5 })
    pendingOrders.value = res.records || []
  } catch {
    pendingOrders.value = []
  } finally {
    pendingLoading.value = false
  }
}

async function fetchAllData() {
  loading.value = true
  await Promise.all([
    fetchOverview(),
    fetchTrend(),
    fetchDishRankingData(),
    fetchOrderStatusData(),
  ])
  loading.value = false
  // 待接单单独加载（可能较慢），不阻塞主屏
  fetchPendingOrders()
}

/** 接单操作 */
async function handleAcceptOrder(orderNo: string) {
  acceptingOrderNo.value = orderNo
  try {
    await updateOrderStatus(orderNo, { status: 'ACCEPTED' })
    ElMessage.success(`订单 ${orderNo} 已接单`)
    // 刷新待接单列表 & 概览数据
    await Promise.all([fetchPendingOrders(), fetchOverview()])
  } catch {
    ElMessage.error('接单失败，请重试')
  } finally {
    acceptingOrderNo.value = null
  }
}

// ==========================================
// 生命周期
// ==========================================

let pendingTimer: ReturnType<typeof setInterval> | null = null

onMounted(() => {
  updateClock()
  clockTimer = setInterval(updateClock, 1000)
  fetchAllData()
  // 待接单订单 30 秒自动刷新
  pendingTimer = setInterval(fetchPendingOrders, 30_000)
})

onUnmounted(() => {
  if (clockTimer) clearInterval(clockTimer)
  if (pendingTimer) clearInterval(pendingTimer)
})
</script>

<style scoped lang="scss">
/* ==========================================
   页面整体
   ========================================== */
.dashboard-page {
  padding: 4px 0 20px;
}

/* ==========================================
   顶部欢迎栏
   ========================================== */
.welcome-bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: #fff;
  border-radius: var(--radius-md, 10px);
  box-shadow: var(--shadow-card);
  padding: 24px 32px;
  margin-bottom: 20px;
}

.welcome-left {
  .welcome-greeting {
    font-size: 22px;
    font-weight: 700;
    color: var(--text-primary, #1A1A1A);
    margin: 0 0 6px;
  }

  .welcome-subtitle {
    font-size: 14px;
    color: var(--text-secondary, #606266);
    margin: 0;
  }
}

.welcome-right {
  .clock-wrapper {
    .clock-time {
      font-size: 20px;
      font-weight: 700;
      color: var(--primary, #FF6B00);
      font-variant-numeric: tabular-nums;
      letter-spacing: 1px;
      user-select: none;
    }
  }
}

/* ==========================================
   统计卡片行
   ========================================== */
.stat-row {
  margin-bottom: 20px;
}

.stat-card {
  background: #fff;
  border-radius: var(--radius-md, 10px);
  box-shadow: var(--shadow-card);
  padding: 22px 20px;
  transition: box-shadow 0.3s, transform 0.2s;

  &:hover {
    box-shadow: var(--shadow-hover);
    transform: translateY(-2px);
  }
}

.stat-card-header {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 14px;
}

.stat-icon-circle {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 40px;
  height: 40px;
  border-radius: 50%;
  font-size: 18px;
  flex-shrink: 0;

  &--orange { background: #FFF3E8; color: #FF6B00; }
  &--blue   { background: #E8F4FF; color: #1890FF; }
  &--green  { background: #E8F9EE; color: #52C41A; }
  &--red    { background: #FFF1F0; color: #FF4D4F; }
}

.stat-title {
  font-size: 14px;
  color: #999;
  white-space: nowrap;
}

.stat-value {
  font-size: 28px;
  font-weight: 700;
  color: var(--text-primary, #1A1A1A);
  margin-bottom: 10px;
  line-height: 1.2;

  .stat-unit {
    font-size: 14px;
    font-weight: 400;
    color: #999;
    margin-left: 2px;
  }
}

.stat-compare {
  font-size: 12px;
  line-height: 1;

  &.is-up   { color: var(--success, #52C41A); }
  &.is-down { color: var(--danger, #FF4D4F); }
}

/* 待处理订单卡片闪烁 */
.stat-card--pending {
  position: relative;
  overflow: hidden;
  transition: border-left-color 0.4s;

  &.has-pending {
    border-left: 4px solid var(--danger, #FF4D4F);
    animation: pendingPulse 2s ease-in-out infinite;
  }
}

@keyframes pendingPulse {
  0%, 100% {
    border-left-color: var(--danger, #FF4D4F);
    box-shadow: var(--shadow-card);
  }
  50% {
    border-left-color: rgba(255, 77, 79, 0.25);
    box-shadow: 0 2px 16px rgba(255, 77, 79, 0.18);
  }
}

/* ==========================================
   图表卡片通用
   ========================================== */
.chart-row {
  margin-bottom: 20px;
}

.chart-card {
  background: #fff;
  border-radius: var(--radius-md, 10px);
  box-shadow: var(--shadow-card);
  padding: 20px 24px 16px;

  .card-title {
    font-size: 16px;
    font-weight: 600;
    color: var(--text-primary, #1A1A1A);
    margin: 0;
  }
}

.chart-card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 12px;
}

.chart-body {
  min-height: 320px;
}

/* ==========================================
   底部区域
   ========================================== */
.bottom-row {
  /* gutter handled by el-row */
}

/* ==========================================
   热门菜品 TOP5
   ========================================== */
.dish-rank-card {
  min-height: 360px;
}

.dish-rank-list {
  margin-top: 16px;
}

.dish-rank-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 10px 0;
  border-bottom: 1px solid #f5f5f5;

  &:last-child {
    border-bottom: none;
  }
}

.dish-rank-num {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 24px;
  height: 24px;
  border-radius: 50%;
  font-size: 12px;
  font-weight: 700;
  color: #999;
  background: #F0F0F0;
  flex-shrink: 0;

  &.is-top {
    color: #fff;
    background: var(--primary, #FF6B00);
  }
}

.dish-rank-avatar {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 36px;
  height: 36px;
  border-radius: 8px;
  background: var(--primary-light, #FFF3E8);
  color: var(--primary, #FF6B00);
  font-size: 15px;
  font-weight: 600;
  flex-shrink: 0;
}

.dish-rank-name {
  width: 80px;
  font-size: 14px;
  color: var(--text-primary, #1A1A1A);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  flex-shrink: 0;
}

.dish-rank-bar-wrapper {
  flex: 1;
  height: 8px;
  background: #F5F6FA;
  border-radius: 4px;
  overflow: hidden;
  min-width: 60px;
}

.dish-rank-bar {
  height: 100%;
  border-radius: 4px;
  transition: width 0.6s ease;
  min-width: 4px;
}

.dish-rank-sales {
  font-size: 13px;
  color: var(--text-secondary, #606266);
  flex-shrink: 0;
  min-width: 40px;
  text-align: right;
}

/* ==========================================
   待接单订单
   ========================================== */
.pending-card {
  min-height: 360px;
  display: flex;
  flex-direction: column;

  .pending-list {
    flex: 1;
    margin-top: 8px;
    min-height: 200px;
  }
}

.refresh-btn {
  cursor: pointer;
  font-size: 20px;
  color: #999;
  transition: color 0.2s;
  user-select: none;
  line-height: 1;

  &:hover {
    color: var(--primary, #FF6B00);
  }

  .is-spinning {
    display: inline-block;
    animation: spin 0.8s linear infinite;
  }
}

@keyframes spin {
  from { transform: rotate(0deg); }
  to   { transform: rotate(360deg); }
}

.pending-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 14px 0;
  border-bottom: 1px solid #f5f5f5;

  &:last-child {
    border-bottom: none;
  }
}

.pending-item-left {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.pending-order-no {
  font-size: 13px;
  color: #999;
  font-family: 'SF Mono', 'Menlo', monospace;
}

.pending-order-time {
  font-size: 12px;
  color: #c0c4cc;
}

.pending-item-right {
  display: flex;
  align-items: center;
  gap: 14px;
}

.pending-amount {
  font-size: 16px;
  font-weight: 700;
  color: var(--primary, #FF6B00);
  white-space: nowrap;
}

/* ==========================================
   空状态
   ========================================== */
.empty-state {
  text-align: center;
  padding: 80px 0;
  color: #c0c4cc;
  font-size: 14px;

  &--success {
    color: var(--success, #52C41A);
    font-size: 15px;
  }
}
</style>
