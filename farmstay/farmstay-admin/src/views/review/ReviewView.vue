<template>
  <div class="review-page">
    <h2 class="page-title">评价管理</h2>

    <!-- 评分概览 -->
    <el-card class="rating-card" v-if="dishRatings.length > 0">
      <h3 class="section-title">菜品评分概览</h3>
      <div class="rating-grid">
        <div v-for="r in dishRatings" :key="r.dishId" class="rating-item">
          <div class="rating-dish-name">{{ r.dishName }}</div>
          <div class="rating-star">
            <el-rate :model-value="r.avgRating" disabled show-score size="small" />
          </div>
          <div class="rating-count">{{ r.reviewCount }} 条评价</div>
        </div>
      </div>
    </el-card>

    <!-- 搜索栏 -->
    <el-card class="search-card">
      <el-form :inline="true">
        <el-form-item label="菜品">
          <el-select v-model="filterDishId" placeholder="全部菜品" clearable style="width: 200px">
            <el-option v-for="d in dishList" :key="d.id" :label="d.name" :value="d.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="filterStatus" placeholder="全部" clearable style="width: 120px">
            <el-option label="已展示" :value="1" />
            <el-option label="已隐藏" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 表格 -->
    <el-card class="table-card">
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column label="用户" width="160">
          <template #default="{ row }">
            <div class="user-cell">
              <el-avatar :src="row.userAvatar" :size="32" />
              <span class="user-name">{{ row.userNickname || '匿名用户' }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="dishName" label="菜品" width="120" />
        <el-table-column label="评分" width="180">
          <template #default="{ row }">
            <el-rate :model-value="row.rating" disabled size="small" />
          </template>
        </el-table-column>
        <el-table-column prop="content" label="评价内容" min-width="200" show-overflow-tooltip />
        <el-table-column label="图片" width="80">
          <template #default="{ row }">
            <div v-if="row.images?.length" class="img-stack" @click="previewImages = row.images; previewVisible = true">
              <el-image :src="row.images[0]" fit="cover" class="review-thumb" />
              <span v-if="row.images.length > 1" class="img-count">+{{ row.images.length - 1 }}</span>
            </div>
            <span v-else class="no-img">-</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">
              {{ row.status === 1 ? '展示' : '隐藏' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="时间" width="170">
          <template #default="{ row }">{{ row.createdAt?.slice(0, 16).replace('T', ' ') }}</template>
        </el-table-column>
        <el-table-column label="操作" width="140">
          <template #default="{ row }">
            <el-button
              :type="row.status === 1 ? 'warning' : 'success'"
              size="small"
              @click="handleToggleStatus(row)"
            >{{ row.status === 1 ? '隐藏' : '展示' }}</el-button>
            <el-popconfirm title="确定删除该评价？" @confirm="handleDelete(row.id)">
              <template #reference>
                <el-button type="danger" size="small" link>删除</el-button>
              </template>
            </el-popconfirm>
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

    <!-- 图片预览 -->
    <el-dialog v-model="previewVisible" title="评价图片" width="520px">
      <div class="preview-grid">
        <el-image
          v-for="(url, i) in previewImages"
          :key="i"
          :src="url"
          fit="cover"
          class="preview-img"
          :preview-src-list="previewImages"
          :initial-index="i"
        />
      </div>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getReviewList, updateReviewStatus, deleteReview, getDishRating } from '@/api/review'
import { getDishList } from '@/api/dish'
import type { ReviewVO, DishRatingVO, DishVO } from '@/types'

// ==========================================
// 评分概览
// ==========================================
const dishRatings = ref<DishRatingVO[]>([])

async function fetchDishRatings() {
  try {
    dishRatings.value = await getDishRating()
  } catch { /* ignore */ }
}

// ==========================================
// 筛选
// ==========================================
const dishList = ref<DishVO[]>([])
const filterDishId = ref<number | undefined>()
const filterStatus = ref<number | undefined>()

async function fetchDishList() {
  try {
    const res = await getDishList({ page: 1, pageSize: 200 })
    dishList.value = res.records
  } catch { /* ignore */ }
}

// ==========================================
// 列表
// ==========================================
const tableData = ref<ReviewVO[]>([])
const loading = ref(false)
const pager = reactive({ page: 1, pageSize: 10, total: 0 })

async function fetchList() {
  loading.value = true
  try {
    const res = await getReviewList({
      page: pager.page,
      pageSize: pager.pageSize,
      dishId: filterDishId.value,
      status: filterStatus.value,
    })
    tableData.value = res.records
    pager.total = res.total
  } catch { /* ignore */ }
  finally { loading.value = false }
}

function handleSearch() { pager.page = 1; fetchList() }
function handleReset() { filterDishId.value = undefined; filterStatus.value = undefined; pager.page = 1; fetchList() }

// ==========================================
// 操作
// ==========================================
async function handleToggleStatus(row: ReviewVO) {
  const newStatus = row.status === 1 ? 0 : 1
  try {
    await updateReviewStatus(row.id, newStatus)
    row.status = newStatus
    ElMessage.success(newStatus === 1 ? '已展示' : '已隐藏')
  } catch { /* ignore */ }
}

async function handleDelete(id: number) {
  try {
    await deleteReview(id)
    ElMessage.success('已删除')
    fetchList()
    fetchDishRatings()
  } catch { /* ignore */ }
}

// ==========================================
// 图片预览
// ==========================================
const previewVisible = ref(false)
const previewImages = ref<string[]>([])

onMounted(() => {
  fetchDishRatings()
  fetchDishList()
  fetchList()
})
</script>

<style scoped lang="scss">
.review-page {
  .page-title {
    font-size: 20px;
    font-weight: 600;
    margin-bottom: 16px;
    color: #333;
  }
}

.section-title {
  font-size: 16px;
  font-weight: 600;
  color: #333;
  margin: 0 0 12px;
}

.rating-card { margin-bottom: 16px; }
.search-card { margin-bottom: 16px; }
.table-card { margin-bottom: 16px; }

.rating-grid {
  display: flex;
  flex-wrap: wrap;
  gap: 16px;
}

.rating-item {
  background: #fafafa;
  border-radius: 8px;
  padding: 12px 16px;
  min-width: 180px;

  .rating-dish-name { font-size: 14px; font-weight: 600; color: #333; margin-bottom: 6px; }
  .rating-count { font-size: 12px; color: #999; margin-top: 4px; }
}

.user-cell {
  display: flex;
  align-items: center;
  gap: 8px;

  .user-name { font-size: 13px; color: #333; }
}

.img-stack {
  position: relative;
  cursor: pointer;
  display: inline-block;

  .review-thumb { width: 40px; height: 40px; border-radius: 4px; }
  .img-count {
    position: absolute;
    right: -8px;
    bottom: -4px;
    background: #666;
    color: #fff;
    font-size: 10px;
    padding: 1px 5px;
    border-radius: 10px;
  }
}

.no-img { color: #ccc; }

.preview-grid {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;

  .preview-img { width: 120px; height: 120px; border-radius: 6px; cursor: pointer; }
}

.pagination-wrap {
  display: flex;
  justify-content: flex-end;
  padding-top: 16px;
}
</style>
