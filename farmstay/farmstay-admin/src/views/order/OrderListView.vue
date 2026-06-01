<template>
  <div class="order-page">
    <h2 class="page-title">堂食订单</h2>

    <!-- 待接单提醒条 -->
    <div v-if="statusCounts.PENDING > 0" class="alert-bar">
      <el-icon><WarningFilled /></el-icon>
      有 <strong>{{ statusCounts.PENDING }}</strong> 单待接单订单，请及时处理
    </div>

    <!-- Tab 切换 -->
    <el-card class="tabs-card">
      <el-tabs v-model="activeTab" @tab-change="onTabChange">
        <el-tab-pane name="">
          <template #label>全部<span class="tab-count">{{ statusCounts.total || 0 }}</span></template>
        </el-tab-pane>
        <el-tab-pane name="PENDING">
          <template #label>待接单<span class="tab-count tab-count--warn">{{ statusCounts.PENDING || 0 }}</span></template>
        </el-tab-pane>
        <el-tab-pane name="ACCEPTED">
          <template #label>制作中<span class="tab-count">{{ statusCounts.ACCEPTED || 0 }}</span></template>
        </el-tab-pane>
        <el-tab-pane name="READY">
          <template #label>待上菜<span class="tab-count">{{ statusCounts.READY || 0 }}</span></template>
        </el-tab-pane>
        <el-tab-pane name="COMPLETED">
          <template #label>已完成<span class="tab-count">{{ statusCounts.COMPLETED || 0 }}</span></template>
        </el-tab-pane>
      </el-tabs>

      <!-- 搜索栏 -->
      <div class="search-bar">
        <el-date-picker
          v-model="dateRange"
          type="daterange"
          range-separator="至"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          value-format="YYYY-MM-DD"
          style="width: 260px"
        />
        <el-input v-model="keyword" placeholder="订单号搜索" clearable style="width: 220px" />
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
              <div v-if="row.remark" class="expand-remark">
                <strong>备注：</strong>{{ row.remark }}
              </div>
            </div>
          </template>
        </el-table-column>

        <el-table-column prop="orderNo" label="订单号" width="180" />
        <el-table-column label="人数" width="60">
          <template #default="{ row }">{{ row.peopleCount }}人</template>
        </el-table-column>
        <el-table-column label="菜品摘要" min-width="200">
          <template #default="{ row }">
            <span class="dish-summary">
              {{ row.items?.map((i: any) => i.dishName).join('、') || '-' }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="金额" width="100">
          <template #default="{ row }">&yen;{{ (row.totalAmount / 100).toFixed(2) }}</template>
        </el-table-column>
        <el-table-column label="下单时间" width="170">
          <template #default="{ row }">{{ row.createdAt?.slice(0, 16).replace('T', ' ') }}</template>
        </el-table-column>
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)" size="small">{{ statusLabel(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <el-button
              v-if="row.status === 'PENDING'"
              type="success" size="small" @click="handleAccept(row)"
            >接单</el-button>
            <el-button
              v-if="row.status === 'PENDING'"
              type="danger" size="small" @click="handleReject(row)"
            >拒单</el-button>
            <el-button
              v-if="row.status === 'ACCEPTED'"
              type="warning" size="small" @click="handleReady(row)"
            >备好了</el-button>
            <el-button
              v-if="row.status === 'READY'"
              type="primary" size="small" @click="handleComplete(row)"
            >完成</el-button>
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
import { getOrderList, getStatusCounts, updateOrderStatus, cancelOrder } from '@/api/order'
import type { OrderVO } from '@/types'

// ==========================================
// 状态计数 + Tab
// ==========================================
const statusCounts = reactive<Record<string, number>>({})
const activeTab = ref('')

async function fetchStatusCounts() {
  try {
    const data = await getStatusCounts()
    Object.keys(statusCounts).forEach((k) => delete statusCounts[k])
    Object.assign(statusCounts, data)
    // 计算 total
    statusCounts.total = Object.values(data).reduce((s, v) => s + v, 0)
  } catch { /* ignore */ }
}

function onTabChange() {
  pager.page = 1
  fetchList()
}

// ==========================================
// 搜索 & 列表
// ==========================================
const dateRange = ref<[string, string] | null>(null)
const keyword = ref('')
const tableData = ref<OrderVO[]>([])
const loading = ref(false)
const pager = reactive({ page: 1, pageSize: 10, total: 0 })
let pollTimer: ReturnType<typeof setInterval> | null = null

function statusLabel(s: string) {
  const map: Record<string, string> = {
    PENDING: '待接单', ACCEPTED: '制作中', READY: '待上菜', COMPLETED: '已完成', CANCELLED: '已取消',
  }
  return map[s] || s
}

function statusType(s: string) {
  const map: Record<string, string> = {
    PENDING: 'warning', ACCEPTED: '', READY: 'success', COMPLETED: 'info', CANCELLED: 'danger',
  }
  return map[s] || 'info'
}

async function fetchList() {
  loading.value = true
  try {
    const res = await getOrderList({
      page: pager.page,
      pageSize: pager.pageSize,
      orderType: 'dine_in',
      status: activeTab.value || undefined,
      keyword: keyword.value || undefined,
    })
    tableData.value = res.records
    pager.total = res.total
  } catch { /* ignore */ }
  finally { loading.value = false }
}

function handleSearch() { pager.page = 1; fetchList() }
function handleReset() { dateRange.value = null; keyword.value = ''; pager.page = 1; fetchList() }

// ==========================================
// 展开行
// ==========================================
function onExpand(row: OrderVO, expandedRows: OrderVO[]) {
  // 不需要额外加载，items 已包含在列表数据中
}

// ==========================================
// 操作按钮
// ==========================================
async function handleAccept(row: OrderVO) {
  try {
    await updateOrderStatus(row.orderNo, { status: 'ACCEPTED' })
    ElMessage.success('已接单')
    refreshAll()
  } catch { /* ignore */ }
}

async function handleReject(row: OrderVO) {
  try {
    await ElMessageBox.prompt('请输入拒单原因', '拒单', { type: 'warning', confirmButtonText: '确定拒单' })
  } catch { return }

  try {
    await cancelOrder(row.orderNo, '商家拒单')
    ElMessage.success('已拒单')
    refreshAll()
  } catch { /* ignore */ }
}

async function handleReady(row: OrderVO) {
  try {
    await updateOrderStatus(row.orderNo, { status: 'READY' })
    ElMessage.success('已标记备好')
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

function refreshAll() {
  fetchList()
  fetchStatusCounts()
}

onMounted(() => {
  fetchStatusCounts()
  fetchList()
  pollTimer = setInterval(() => { fetchStatusCounts(); fetchList() }, 60_000)
})

onUnmounted(() => {
  if (pollTimer) clearInterval(pollTimer)
})
</script>

<style scoped lang="scss">
.order-page {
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

.dish-summary {
  color: #666;
  font-size: 13px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  display: block;
  max-width: 300px;
}

.expand-content {
  padding: 16px 20px;
  background: #fafafa;

  h4 { margin: 0 0 10px; font-size: 14px; color: #333; }

  .expand-remark {
    margin-top: 10px;
    font-size: 13px;
    color: #666;
  }
}

.pagination-wrap {
  display: flex;
  justify-content: flex-end;
  padding-top: 16px;
}
</style>
