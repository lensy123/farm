<template>
  <div class="stat-page">
    <h2 class="page-title">数据统计</h2>

    <!-- 日期快捷 + 操作 -->
    <el-card class="filter-card">
      <div class="filter-row">
        <div class="date-presets">
          <el-radio-group v-model="datePreset" @change="onPresetChange" size="small">
            <el-radio-button value="7d">近 7 天</el-radio-button>
            <el-radio-button value="30d">近 30 天</el-radio-button>
            <el-radio-button value="thisMonth">本月</el-radio-button>
            <el-radio-button value="custom">自定义</el-radio-button>
          </el-radio-group>
        </div>
        <el-date-picker
          v-if="datePreset === 'custom'"
          v-model="customRange"
          type="daterange"
          range-separator="至"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          value-format="YYYY-MM-DD"
          style="width: 260px"
        />
        <el-button type="primary" @click="fetchCharts">查询</el-button>
        <el-button @click="handleExport">导出报表</el-button>
      </div>
    </el-card>

    <!-- 概览卡片 -->
    <el-row :gutter="16" class="stat-row">
      <el-col :span="6">
        <div class="stat-card">
          <div class="stat-label">今日营业额</div>
          <div class="stat-value">&yen;{{ overview.todayRevenue }}</div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card">
          <div class="stat-label">今日订单数</div>
          <div class="stat-value">{{ overview.todayOrderCount }}<span class="stat-unit"> 单</span></div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card stat-card--warn">
          <div class="stat-label">待接单</div>
          <div class="stat-value">{{ overview.pendingOrderCount }}<span class="stat-unit"> 单</span></div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card stat-card--accent">
          <div class="stat-label">待确认预订</div>
          <div class="stat-value">{{ overview.pendingReservationCount }}<span class="stat-unit"> 单</span></div>
        </div>
      </el-col>
    </el-row>

    <!-- 图表区 -->
    <el-row :gutter="16">
      <el-col :span="14">
        <div class="chart-card" v-loading="chartLoading">
          <h3 class="card-title">营业额趋势</h3>
          <v-chart v-if="trendData.length > 0" :option="trendOption" autoresize style="height: 320px" />
          <div v-else class="empty-chart">暂无数据</div>
        </div>
      </el-col>
      <el-col :span="10">
        <div class="chart-card" v-loading="chartLoading">
          <h3 class="card-title">订单状态分布</h3>
          <v-chart v-if="statusData.length > 0" :option="statusOption" autoresize style="height: 320px" />
          <div v-else class="empty-chart">暂无数据</div>
        </div>
      </el-col>
    </el-row>

    <!-- 热门菜品 -->
    <div class="chart-card" style="margin-top: 16px" v-loading="chartLoading">
      <h3 class="card-title">热门菜品排行</h3>
      <v-chart v-if="dishRanking.length > 0" :option="dishRankOption" autoresize style="height: 300px" />
      <div v-else class="empty-chart">暂无数据</div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import VChart from 'vue-echarts'
import 'echarts'
import { getTodayOverview, getTrend, getDishRanking, getOrderStatusStat, exportStat } from '@/api/stat'
import type { StatOverviewVO, StatTrendVO, HotDishVO, OrderStatusStatVO } from '@/types'

// ==========================================
// 概览
// ==========================================
const overview = reactive<StatOverviewVO>({
  todayOrderCount: 0,
  todayRevenue: '0.00',
  pendingOrderCount: 0,
  pendingReservationCount: 0,
})

async function fetchOverview() {
  try {
    const data = await getTodayOverview()
    Object.assign(overview, data)
  } catch { /* ignore */ }
}

// ==========================================
// 日期范围
// ==========================================
const datePreset = ref('7d')
const customRange = ref<[string, string] | null>(null)

function getDateRange(): { startDate: string; endDate: string } {
  const fmt = (d: Date) => d.toISOString().slice(0, 10)
  if (datePreset.value === 'custom' && customRange.value) {
    return { startDate: customRange.value[0], endDate: customRange.value[1] }
  }
  const end = new Date()
  const start = new Date()
  if (datePreset.value === '30d') {
    start.setDate(start.getDate() - 29)
  } else if (datePreset.value === 'thisMonth') {
    start.setDate(1)
  } else {
    // 7d default
    start.setDate(start.getDate() - 6)
  }
  return { startDate: fmt(start), endDate: fmt(end) }
}

function onPresetChange() {
  if (datePreset.value !== 'custom') {
    fetchCharts()
  }
}

// ==========================================
// ECharts 数据
// ==========================================
const trendData = ref<StatTrendVO[]>([])
const dishRanking = ref<HotDishVO[]>([])
const statusData = ref<OrderStatusStatVO[]>([])
const chartLoading = ref(false)

const trendOption = computed(() => ({
  tooltip: { trigger: 'axis' },
  grid: { left: 60, right: 20, top: 20, bottom: 30 },
  xAxis: {
    type: 'category',
    data: trendData.value.map((d) => d.date.slice(5)),
    axisLabel: { color: '#999' },
  },
  yAxis: {
    type: 'value',
    axisLabel: { formatter: '¥{value}' },
  },
  series: [{
    type: 'line',
    name: '营业额',
    data: trendData.value.map((d) => (d.revenue / 100).toFixed(2)),
    smooth: true,
    lineStyle: { color: '#c0392b', width: 2 },
    itemStyle: { color: '#c0392b' },
    areaStyle: {
      color: {
        type: 'linear', x: 0, y: 0, x2: 0, y2: 1,
        colorStops: [
          { offset: 0, color: 'rgba(192,57,43,0.3)' },
          { offset: 1, color: 'rgba(192,57,43,0.02)' },
        ],
      },
    },
  }],
}))

const statusOption = computed(() => ({
  tooltip: { trigger: 'item', formatter: '{b}: {c} 单 ({d}%)' },
  legend: { bottom: 0 },
  series: [{
    type: 'pie',
    radius: ['45%', '75%'],
    center: ['50%', '45%'],
    itemStyle: { borderRadius: 4, borderColor: '#fff', borderWidth: 2 },
    label: { show: true, formatter: '{b}\n{d}%' },
    data: statusData.value.map((s) => ({
      name: statusLabel(s.status),
      value: s.count,
    })),
  }],
}))

const dishRankOption = computed(() => ({
  tooltip: { trigger: 'axis' },
  grid: { left: 120, right: 60, top: 10, bottom: 20 },
  xAxis: { type: 'value', axisLabel: { formatter: '{value} 单' } },
  yAxis: {
    type: 'category',
    inverse: true,
    data: dishRanking.value.map((d) => d.dishName),
    axisLabel: { width: 100, overflow: 'truncate' },
  },
  series: [{
    type: 'bar',
    data: dishRanking.value.map((d) => d.sales),
    barWidth: 20,
    itemStyle: {
      color: {
        type: 'linear', x: 0, y: 0, x2: 1, y2: 0,
        colorStops: [
          { offset: 0, color: '#c0392b' },
          { offset: 1, color: '#e74c3c' },
        ],
      },
      borderRadius: [0, 4, 4, 0],
    },
  }],
}))

function statusLabel(s: string) {
  const map: Record<string, string> = {
    PENDING: '待接单', ACCEPTED: '制作中', READY: '待上菜', COMPLETED: '已完成',
    CANCELLED: '已取消', RESERVED: '待到店', WAIT_DEPOSIT: '待付定金',
    ARRIVED: '已到店', SETTLED: '已结账',
  }
  return map[s] || s
}

// ==========================================
// 数据加载
// ==========================================
async function fetchCharts() {
  const { startDate, endDate } = getDateRange()
  chartLoading.value = true
  try {
    const [trend, ranking, status] = await Promise.all([
      getTrend({ startDate, endDate }),
      getDishRanking({ startDate, endDate }),
      getOrderStatusStat(),
    ])
    trendData.value = trend
    dishRanking.value = ranking
    statusData.value = status
  } catch { /* ignore */ }
  finally { chartLoading.value = false }
}

async function handleExport() {
  const { startDate, endDate } = getDateRange()
  try {
    await exportStat({ startDate, endDate })
    // 后端返回文件流或下载链接，由浏览器处理
  } catch { /* ignore */ }
}

onMounted(() => {
  fetchOverview()
  fetchCharts()
})
</script>

<style scoped lang="scss">
.stat-page {
  .page-title {
    font-size: 20px;
    font-weight: 600;
    margin-bottom: 16px;
    color: #333;
  }
}

.filter-card {
  margin-bottom: 16px;

  .filter-row {
    display: flex;
    align-items: center;
    gap: 12px;
    flex-wrap: wrap;
  }
}

.stat-row { margin-bottom: 16px; }

.stat-card {
  background: #fff;
  border-radius: 8px;
  padding: 20px 24px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);

  .stat-label { font-size: 14px; color: #999; margin-bottom: 8px; }
  .stat-value { font-size: 28px; font-weight: 700; color: #333;
    .stat-unit { font-size: 14px; font-weight: 400; color: #999; }
  }

  &--warn .stat-value { color: #e6a23c; }
  &--accent .stat-value { color: #c0392b; }
}

.chart-card {
  background: #fff;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);

  .card-title {
    font-size: 16px;
    font-weight: 600;
    margin-bottom: 16px;
    color: #333;
  }

  .empty-chart {
    text-align: center;
    color: #ccc;
    padding: 60px 0;
    font-size: 14px;
  }
}
</style>
