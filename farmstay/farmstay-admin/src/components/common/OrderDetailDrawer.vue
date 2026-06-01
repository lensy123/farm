<template>
  <el-drawer
    :model-value="visible"
    @update:model-value="$emit('update:visible', $event)"
    title="订单详情"
    size="560px"
    @open="fetchDetail"
  >
    <div v-loading="loading">
      <div v-if="detail" class="detail-content">
        <!-- 基本信息 -->
        <h4 class="section-title">基本信息</h4>
        <el-descriptions :column="2" border size="small">
          <el-descriptions-item label="订单号">{{ detail.orderNo }}</el-descriptions-item>
          <el-descriptions-item label="订单类型">{{ detail.orderType === 'reservation' ? '预订订单' : '堂食订单' }}</el-descriptions-item>
          <el-descriptions-item label="状态">
            <StatusTag :status="detail.status" :order-type="detail.orderType" />
          </el-descriptions-item>
          <el-descriptions-item label="人数">{{ detail.peopleCount }}人</el-descriptions-item>
          <el-descriptions-item label="订单金额">&yen;{{ (detail.totalAmount / 100).toFixed(2) }}</el-descriptions-item>
          <el-descriptions-item v-if="detail.depositAmount" label="定金">&yen;{{ (detail.depositAmount / 100).toFixed(2) }}</el-descriptions-item>
          <el-descriptions-item label="下单时间">{{ formatDate(detail.createdAt) }}</el-descriptions-item>
        </el-descriptions>

        <!-- 菜品明细 -->
        <h4 class="section-title">菜品明细</h4>
        <el-table :data="detail.items" size="small" border>
          <el-table-column label="图片" width="60">
            <template #default="{ row: item }">
              <el-image :src="item.dishImage" style="width: 40px; height: 40px; border-radius: 4px" fit="cover" />
            </template>
          </el-table-column>
          <el-table-column prop="dishName" label="菜品名称" />
          <el-table-column label="单价" width="90">
            <template #default="{ row: item }">&yen;{{ (item.dishPrice / 100).toFixed(2) }}</template>
          </el-table-column>
          <el-table-column prop="quantity" label="数量" width="60" />
          <el-table-column label="小计" width="90">
            <template #default="{ row: item }">&yen;{{ (item.subtotal / 100).toFixed(2) }}</template>
          </el-table-column>
        </el-table>
        <div v-if="!detail.items?.length" class="empty-text">无菜品明细</div>

        <!-- 预订信息 -->
        <template v-if="detail.reservation">
          <h4 class="section-title">预订信息</h4>
          <el-descriptions :column="2" border size="small">
            <el-descriptions-item label="预订日期">{{ detail.reservation.reservationDate }}</el-descriptions-item>
            <el-descriptions-item label="预订时间">{{ detail.reservation.reservationTime }}</el-descriptions-item>
            <el-descriptions-item label="联系人">{{ detail.reservation.contactName }}</el-descriptions-item>
            <el-descriptions-item label="手机号">{{ detail.reservation.contactPhone }}</el-descriptions-item>
            <el-descriptions-item v-if="detail.reservation.remark" label="备注" :span="2">{{ detail.reservation.remark }}</el-descriptions-item>
          </el-descriptions>
        </template>

        <!-- 支付记录 -->
        <h4 class="section-title">支付记录</h4>
        <div v-if="detail.payment" class="payment-box">
          <el-descriptions :column="2" border size="small">
            <el-descriptions-item label="支付单号">{{ detail.payment.paymentNo }}</el-descriptions-item>
            <el-descriptions-item v-if="detail.payment.wxTransactionId" label="微信交易号">{{ detail.payment.wxTransactionId }}</el-descriptions-item>
            <el-descriptions-item label="支付金额">&yen;{{ (detail.payment.amount / 100).toFixed(2) }}</el-descriptions-item>
            <el-descriptions-item label="支付方式">{{ payTypeLabel(detail.payment.payType) }}</el-descriptions-item>
            <el-descriptions-item label="支付状态">
              <el-tag :type="payStatusType(detail.payment.status)" size="small">{{ payStatusLabel(detail.payment.status) }}</el-tag>
            </el-descriptions-item>
            <el-descriptions-item v-if="detail.payment.paidAt" label="支付时间">{{ formatDate(detail.payment.paidAt) }}</el-descriptions-item>
          </el-descriptions>
        </div>
        <div v-else class="empty-text">暂无支付记录</div>

        <!-- 备注 -->
        <div v-if="detail.remark" class="remark-box">
          <h4 class="section-title">备注</h4>
          <p>{{ detail.remark }}</p>
        </div>
      </div>
    </div>
  </el-drawer>
</template>

<script setup lang="ts">
import { ref, watch } from 'vue'
import { getOrderDetail } from '@/api/order'
import StatusTag from './StatusTag.vue'
import { formatDate } from '@/utils/format'
import type { OrderVO } from '@/types'

const props = defineProps<{
  visible: boolean
  orderNo: string
}>()

defineEmits<{
  'update:visible': [value: boolean]
}>()

const detail = ref<OrderVO | null>(null)
const loading = ref(false)

async function fetchDetail() {
  if (!props.orderNo) return
  loading.value = true
  try {
    detail.value = await getOrderDetail(props.orderNo)
  } catch { /* ignore */ }
  finally { loading.value = false }
}

function payTypeLabel(s: string) {
  const map: Record<string, string> = { WECHAT: '微信支付', DEPOSIT: '定金', BALANCE: '余额' }
  return map[s] || s
}

function payStatusLabel(s: string) {
  const map: Record<string, string> = {
    PENDING: '待支付', PAID: '已支付', REFUNDING: '退款中', REFUNDED: '已退款', CLOSED: '已关闭',
  }
  return map[s] || s
}

function payStatusType(s: string) {
  const map: Record<string, string> = {
    PENDING: 'warning', PAID: 'success', REFUNDING: '', REFUNDED: 'info', CLOSED: 'danger',
  }
  return map[s] || 'info'
}
</script>

<style scoped lang="scss">
.detail-content {
  .section-title {
    font-size: 15px;
    font-weight: 600;
    color: #333;
    margin: 20px 0 10px;
    padding-bottom: 6px;
    border-bottom: 1px solid #f0f0f0;

    &:first-child { margin-top: 0; }
  }
}

.payment-box {
  // wrapper for spacing
}

.remark-box p {
  margin: 0;
  font-size: 14px;
  color: #666;
  line-height: 1.6;
}

.empty-text {
  text-align: center;
  color: #ccc;
  padding: 24px 0;
  font-size: 13px;
}
</style>
