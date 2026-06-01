/**
 * 金额：分 → 元，保留两位小数
 */
export function formatPrice(fen: number): string {
  if (fen == null || isNaN(fen)) return '0.00'
  return (fen / 100).toFixed(2)
}

/**
 * 日期字符串 → YYYY-MM-DD HH:mm
 */
export function formatDate(dateStr: string): string {
  if (!dateStr) return '-'
  return dateStr.slice(0, 16).replace('T', ' ')
}

/**
 * 订单状态 → 中文
 */
export function formatOrderStatus(status: string, orderType?: string): string {
  const map: Record<string, string> = {
    PENDING: '待接单',
    ACCEPTED: '制作中',
    READY: '待上菜',
    COMPLETED: '已完成',
    CANCELLED: '已取消',
    WAIT_DEPOSIT: '待付定金',
    RESERVED: '已预订',
    ARRIVED: '已到店',
    SETTLED: '已结账',
  }
  return map[status] || status
}

/**
 * 手机号脱敏：138****8888
 */
export function formatPhone(phone: string): string {
  if (!phone || phone.length !== 11) return phone || '-'
  return phone.slice(0, 3) + '****' + phone.slice(7)
}
