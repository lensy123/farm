<template>
  <div class="reservation-page">
    <h2 class="page-title">预订管理</h2>

    <!-- 待确认提醒条 -->
    <div v-if="reservedCount > 0" class="alert-bar">
      <el-icon><WarningFilled /></el-icon>
      有 <strong>{{ reservedCount }}</strong> 单待确认预订，请及时处理
    </div>

    <!-- Tab 切换 -->
    <el-card class="tabs-card">
      <el-tabs v-model="activeTab" @tab-change="onTabChange">
        <el-tab-pane name="">
          <template #label>全部<span class="tab-count">{{ totalCount }}</span></template>
        </el-tab-pane>
        <el-tab-pane name="RESERVED">
          <template #label>待到店<span class="tab-count tab-count--warn">{{ reservedCount }}</span></template>
        </el-tab-pane>
        <el-tab-pane name="ARRIVED">
          <template #label>已到店<span class="tab-count">{{ arrivedCount }}</span></template>
        </el-tab-pane>
        <el-tab-pane name="COMPLETED">
          <template #label>已完成<span class="tab-count">{{ completedCount }}</span></template>
        </el-tab-pane>
        <el-tab-pane name="CANCELLED">
          <template #label>已取消<span class="tab-count">{{ cancelledCount }}</span></template>
        </el-tab-pane>
      </el-tabs>

      <!-- 搜索栏 -->
      <div class="search-bar">
        <el-date-picker
          v-model="searchDate"
          type="date"
          placeholder="选择预订日期"
          value-format="YYYY-MM-DD"
          style="width: 200px"
        />
        <el-input v-model="keyword" placeholder="联系人/手机号/订单号" clearable style="width: 240px" />
        <el-button type="primary" @click="handleSearch">搜索</el-button>
        <el-button @click="handleReset">重置</el-button>
      </div>
    </el-card>

    <!-- 表格 -->
    <el-card class="table-card">
      <el-table
        :data="tableData"
        v-loading="loading"
        row-key="id"
        @expand-change="onExpand"
      >
        <el-table-column type="expand">
          <template #default="{ row }">
            <div class="expand-content">
              <h4>菜品明细</h4>
              <el-table :data="row.items" size="small">
                <el-table-column label="图片" width="60">
                  <template #default="{ row: item }">
                    <el-image :src="item.dishImage" style="width: 40px; height: 40px; border-radius: 4px" fit="cover" />
                  </template>
                </el-table-column>
                <el-table-column prop="dishName" label="菜品名称" />
                <el-table-column label="单价" width="100">
                  <template #default="{ row: item }">&yen;{{ (item.dishPrice / 100).toFixed(2) }}</template>
                </el-table-column>
                <el-table-column prop="quantity" label="数量" width="70" />
                <el-table-column label="小计" width="100">
                  <template #default="{ row: item }">&yen;{{ (item.subtotal / 100).toFixed(2) }}</template>
                </el-table-column>
              </el-table>

              <el-row :gutter="20" style="margin-top: 16px">
                <el-col :span="12">
                  <div class="info-block">
                    <h4>预订信息</h4>
                    <div class="info-row"><span>预订日期：</span>{{ row.reservation?.reservationDate }}</div>
                    <div class="info-row"><span>预订时间：</span>{{ row.reservation?.reservationTime }}</div>
                    <div class="info-row"><span>联系人：</span>{{ row.reservation?.contactName }}</div>
                    <div class="info-row"><span>手机号：</span>{{ row.reservation?.contactPhone }}</div>
                    <div class="info-row"><span>人数：</span>{{ row.peopleCount }}人</div>
                    <div v-if="row.reservation?.remark" class="info-row"><span>备注：</span>{{ row.reservation.remark }}</div>
                  </div>
                </el-col>
                <el-col :span="12">
                  <div class="info-block">
                    <h4>支付信息</h4>
                    <div class="info-row">
                      <span>订单金额：</span>&yen;{{ (row.totalAmount / 100).toFixed(2) }}
                    </div>
                    <div class="info-row">
                      <span>定金：</span>&yen;{{ ((row.depositAmount || 0) / 100).toFixed(2) }}
                    </div>
                    <div v-if="row.payment" class="info-row">
                      <span>支付状态：</span>{{ payStatusLabel(row.payment.status) }}
                    </div>
                    <div v-if="row.payment?.paidAt" class="info-row">
                      <span>支付时间：</span>{{ row.payment.paidAt?.slice(0, 16).replace('T', ' ') }}
                    </div>
                    <div v-if="!row.payment" class="info-row" style="color: #e6a23c">
                      尚未支付定金
                    </div>
                  </div>
                </el-col>
              </el-row>
            </div>
          </template>
        </el-table-column>

        <el-table-column prop="orderNo" label="订单号" width="180" />
        <el-table-column label="联系人" width="100">
          <template #default="{ row }">{{ row.reservation?.contactName || '-' }}</template>
        </el-table-column>
        <el-table-column label="手机号" width="130">
          <template #default="{ row }">{{ row.reservation?.contactPhone || '-' }}</template>
        </el-table-column>
        <el-table-column label="预订日期" width="120">
          <template #default="{ row }">{{ row.reservation?.reservationDate }}</template>
        </el-table-column>
        <el-table-column label="预订时间" width="100">
          <template #default="{ row }">{{ row.reservation?.reservationTime }}</template>
        </el-table-column>
        <el-table-column label="人数" width="60">
          <template #default="{ row }">{{ row.peopleCount }}人</template>
        </el-table-column>
        <el-table-column label="定金" width="100">
          <template #default="{ row }">&yen;{{ ((row.depositAmount || 0) / 100).toFixed(2) }}</template>
        </el-table-column>
        <el-table-column label="订单金额" width="100">
          <template #default="{ row }">&yen;{{ (row.totalAmount / 100).toFixed(2) }}</template>
        </el-table-column>
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)" size="small">{{ statusLabel(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="创建时间" width="170">
          <template #default="{ row }">{{ row.createdAt?.slice(0, 16).replace('T', ' ') }}</template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button
              v-if="row.status === 'RESERVED'"
              type="success" size="small" @click="handleArrive(row)"
            >标记到店</el-button>
            <el-button
              v-if="row.status === 'ARRIVED'"
              type="primary" size="small" @click="handleComplete(row)"
            >完成</el-button>
            <el-button
              v-if="row.status === 'RESERVED'"
              type="danger" size="small" @click="handleCancel(row)"
            >取消</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrap">
        <el-pagination
          v-model:current-page="pager.page"
          v-model:page-size="pager.pageSize"
          :total="pager.total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next"
          @change="fetchList"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, onUnmounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getReservationList, arriveReservation, cancelReservation } from '@/api/reservation'
import { updateOrderStatus } from '@/api/order'
import type { OrderVO } from '@/types'

// ==========================================
// Tab
// ==========================================
const activeTab = ref('')
const totalCount = ref(0)
const reservedCount = ref(0)
const arrivedCount = ref(0)
const completedCount = ref(0)
const cancelledCount = ref(0)

function onTabChange() {
  pager.page = 1
  fetchList()
}

// ==========================================
// 搜索 & 列表
// ==========================================
const searchDate = ref<string | null>(null)
const keyword = ref('')
const tableData = ref<OrderVO[]>([])
const loading = ref(false)
const pager = reactive({ page: 1, pageSize: 10, total: 0 })
let pollTimer: ReturnType<typeof setInterval> | null = null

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

function payStatusLabel(s: string) {
  const map: Record<string, string> = {
    PENDING: '待支付', PAID: '已支付', REFUNDING: '退款中', REFUNDED: '已退款', CLOSED: '已关闭',
  }
  return map[s] || s
}

async function fetchList() {
  loading.value = true
  try {
    const res = await getReservationList({
      page: pager.page,
      pageSize: pager.pageSize,
      status: activeTab.value || undefined,
      date: searchDate.value || undefined,
      keyword: keyword.value || undefined,
    })
    tableData.value = res.records
    pager.total = res.total
  } catch { /* ignore */ }
  finally { loading.value = false }
}

// 加载各状态计数（并行请求每个 tab 的前几条来获取 total）
async function fetchCounts() {
  try {
    const [r1, r2, r3, r4] = await Promise.all([
      getReservationList({ page: 1, pageSize: 1, status: 'RESERVED', date: searchDate.value || undefined }),
      getReservationList({ page: 1, pageSize: 1, status: 'ARRIVED', date: searchDate.value || undefined }),
      getReservationList({ page: 1, pageSize: 1, status: 'COMPLETED', date: searchDate.value || undefined }),
      getReservationList({ page: 1, pageSize: 1, status: 'CANCELLED', date: searchDate.value || undefined }),
    ])
    reservedCount.value = r1.total
    arrivedCount.value = r2.total
    completedCount.value = r3.total
    cancelledCount.value = r4.total
    totalCount.value = reservedCount.value + arrivedCount.value + completedCount.value + cancelledCount.value
  } catch { /* ignore */ }
}

function handleSearch() { pager.page = 1; fetchList() }
function handleReset() { searchDate.value = null; keyword.value = ''; pager.page = 1; fetchList() }

// ==========================================
// 展开行
// ==========================================
function onExpand(row: OrderVO, expandedRows: OrderVO[]) {
  // items + reservation + payment 已包含在列表数据中
}

// ==========================================
// 操作按钮
// ==========================================
async function handleArrive(row: OrderVO) {
  try {
    await arriveReservation(row.id)
    ElMessage.success('已标记到店')
    refreshAll()
  } catch { /* ignore */ }
}

async function handleComplete(row: OrderVO) {
  try {
    await updateOrderStatus(row.orderNo, { status: 'COMPLETED' })
    ElMessage.success('订单已完成')
    refreshAll()
  } catch { /* ignore */ }
}

async function handleCancel(row: OrderVO) {
  try {
    await ElMessageBox.prompt('请输入取消原因', '取消预订', { type: 'warning', confirmButtonText: '确定取消' })
  } catch { return }

  try {
    await cancelReservation(row.id, '商家取消')
    ElMessage.success('已取消')
    refreshAll()
  } catch { /* ignore */ }
}

function refreshAll() {
  fetchList()
  fetchCounts()
}

onMounted(() => {
  fetchCounts()
  fetchList()
  pollTimer = setInterval(refreshAll, 60_000)
})

onUnmounted(() => {
  if (pollTimer) clearInterval(pollTimer)
})
</script>

<style scoped lang="scss">
.reservation-page {
  .page-title {
    font-size: 20px;
    font-weight: 600;
    margin-bottom: 16px;
    color: #333;
  }
}

.alert-bar {
  background: #fdf6ec;
  border: 1px solid #faecd8;
  color: #e6a23c;
  padding: 10px 16px;
  border-radius: 6px;
  margin-bottom: 12px;
  font-size: 14px;
  display: flex;
  align-items: center;
  gap: 6px;
}

.tabs-card { margin-bottom: 16px; }

.tab-count {
  margin-left: 4px;
  font-size: 12px;
  color: #999;
  &--warn { color: #e6a23c; }
}

.search-bar {
  display: flex;
  gap: 10px;
  padding-top: 12px;
  border-top: 1px solid #f0f0f0;
  margin-top: 8px;
  align-items: center;
}

.table-card { margin-bottom: 16px; }

.expand-content {
  padding: 16px 20px;
  background: #fafafa;

  h4 { margin: 0 0 10px; font-size: 14px; color: #333; }

  .info-block {
    h4 { margin: 0 0 8px; font-size: 14px; color: #333; padding-bottom: 6px; border-bottom: 1px solid #eee; }
    .info-row { font-size: 13px; color: #666; margin-bottom: 6px; line-height: 1.8;
      span { color: #999; }
    }
  }
}

.pagination-wrap {
  display: flex;
  justify-content: flex-end;
  padding-top: 16px;
}
</style>
