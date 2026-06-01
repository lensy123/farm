// ==========================================
// 通用类型
// ==========================================

/** 统一响应体 */
export interface ApiResponse<T = any> {
  code: number
  message: string
  data: T
}

/** 分页结果 */
export interface PageResult<T> {
  total: number
  pages: number
  current: number
  size: number
  records: T[]
}

/** 分页查询参数 */
export interface PageQuery {
  page?: number
  pageSize?: number
}

// ==========================================
// 管理员认证
// ==========================================

export interface AdminLoginVO {
  token: string
  nickname: string
  avatar?: string
}

export interface AdminLoginDTO {
  username: string
  password: string
}

// ==========================================
// 分类
// ==========================================

export interface CategoryVO {
  id: number
  name: string
  sort: number
  status: number
}

export interface CategorySaveDTO {
  id?: number
  name: string
  sort?: number
}

export interface BatchSortDTO {
  id: number
  sort: number
}

// ==========================================
// 菜品
// ==========================================

export interface DishVO {
  id: number
  categoryId: number
  name: string
  image: string
  price: number        // 单位：分，展示时除以100
  originalPrice: number // 单位：分，展示时除以100
  unit: string
  stock: number
  description: string
  isRecommended: number
  sort: number
  status: number
  sales: number
  avgRating?: number
  reviewCount?: number
  categoryName?: string
  createdAt?: string
}

export interface DishSaveDTO {
  id?: number
  categoryId: number
  name: string
  image?: string
  price: number         // 单位：分
  originalPrice?: number // 单位：分
  unit?: string
  stock?: number
  description?: string
  isRecommended?: number
  sort?: number
}

export interface BatchStatusDTO {
  ids: number[]
  status: number
}

// ==========================================
// 订单
// ==========================================

export interface OrderVO {
  id: number
  orderNo: string
  userId: number
  orderType: string        // reservation | dine_in
  status: string
  totalAmount: number      // 单位：分，展示时除以100
  depositAmount: number    // 单位：分，展示时除以100
  peopleCount: number
  remark: string
  cancelReason?: string
  items: OrderItemVO[]
  reservation: ReservationVO | null
  payment: PaymentVO | null
  createdAt: string
}

export interface OrderItemVO {
  dishId: number
  dishName: string
  dishImage: string
  dishPrice: number   // 单位：分
  quantity: number
  subtotal: number    // 单位：分
}

export interface OrderStatusUpdateDTO {
  status: string
  reason?: string
}

// ==========================================
// 预订
// ==========================================

export interface ReservationVO {
  id: number
  orderId: number
  orderNo: string
  userId: number
  contactName: string
  contactPhone: string
  reservationDate: string
  reservationTime: string
  peopleCount: number
  remark: string
  status: string
  createdAt: string
}

export interface ReservationCalendarVO {
  date: string
  count: number
}

// ==========================================
// 支付
// ==========================================

export interface PaymentVO {
  paymentNo: string
  wxTransactionId: string
  amount: number     // 单位：分
  payType: string
  status: string
  paidAt: string
}

// ==========================================
// 桌位
// ==========================================

export interface TableVO {
  id: number
  tableNo: string
  capacity: number
  location: string
  status: number      // 0空闲 1占用
  qrCode: string
  createdAt: string
}

export interface TableSaveDTO {
  tableNo: string
  capacity: number
  location?: string
}

// ==========================================
// 评价
// ==========================================

export interface ReviewVO {
  id: number
  userId: number
  userNickname?: string
  userAvatar?: string
  orderId: number
  orderNo?: string
  dishId: number
  dishName?: string
  rating: number
  content: string
  images: string[]
  status: number
  createdAt: string
}

export interface ReviewStatusDTO {
  status: number
}

export interface DishRatingVO {
  dishId: number
  dishName: string
  avgRating: number
  reviewCount: number
  ratingDistribution: Record<string, number>
}

// ==========================================
// Banner
// ==========================================

export interface BannerVO {
  id: number
  title: string
  imageUrl: string
  linkType: string    // dish | category | page | none
  linkValue: string
  sort: number
  status: number
  createdAt: string
}

export interface BannerSaveDTO {
  id?: number
  title?: string
  imageUrl: string
  linkType: string
  linkValue?: string
  sort: number
}

// ==========================================
// 系统配置
// ==========================================

export interface SystemConfigVO {
  id: number
  configKey: string
  configValue: string
  description: string
}

export interface SystemConfigUpdateDTO {
  configs: { configKey: string; configValue: string }[]
}

// ==========================================
// 图片上传
// ==========================================

export interface UploadVO {
  url: string
}

// ==========================================
// 统计
// ==========================================

export interface StatOverviewVO {
  todayOrderCount: number
  todayRevenue: string        // 今日营业额（元），已转换
  pendingOrderCount: number
  pendingReservationCount: number
}

export interface StatTrendVO {
  date: string
  orderCount: number
  revenue: number             // 单位：分
}

export interface HotDishVO {
  dishId: number
  dishName: string
  sales: number
  revenue: number             // 单位：分
}

export interface OrderStatusStatVO {
  status: string
  count: number
}
