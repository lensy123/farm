<template>
  <div class="dish-management">
    <!-- ========================================== -->
    <!-- 页面标题区 -->
    <!-- ========================================== -->
    <el-card class="header-card" shadow="never">
      <div class="header-content">
        <div class="header-left">
          <h2 class="page-title">菜品管理</h2>
          <el-breadcrumb separator="/" class="page-breadcrumb">
            <el-breadcrumb-item :to="{ path: '/dashboard' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item>菜品管理</el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        <el-button type="primary" class="btn-add" @click="openDrawer()">
          <el-icon><Plus /></el-icon>
          <span>新增菜品</span>
        </el-button>
      </div>
    </el-card>

    <!-- ========================================== -->
    <!-- 搜索筛选栏 -->
    <!-- ========================================== -->
    <el-card class="filter-card" shadow="never">
      <div class="filter-wrapper">
        <div class="filter-left">
          <el-select
            v-model="searchForm.categoryId"
            placeholder="全部分类"
            clearable
            class="filter-select-category"
          >
            <el-option
              v-for="cat in categoryList"
              :key="cat.id"
              :label="cat.name"
              :value="cat.id"
            />
          </el-select>

          <el-input
            v-model="searchForm.keyword"
            placeholder="搜索菜品名称"
            clearable
            :prefix-icon="Search"
            class="filter-input-name"
            @keyup.enter="handleSearch"
          />

          <el-select
            v-model="searchForm.status"
            placeholder="全部状态"
            clearable
            class="filter-select-status"
          >
            <el-option label="上架" :value="1" />
            <el-option label="下架" :value="0" />
          </el-select>

          <el-button type="primary" class="btn-search" @click="handleSearch">搜索</el-button>
          <el-button class="btn-reset" @click="handleReset">重置</el-button>
        </div>

        <div class="filter-right">
          <template v-if="selectedIds.length > 0">
            <span class="selection-count">已选 <em>{{ selectedIds.length }}</em> 项</span>
          </template>
          <el-button
            :disabled="selectedIds.length === 0"
            class="btn-batch btn-batch-on"
            @click="handleBatchOn"
          >
            批量上架
          </el-button>
          <el-button
            :disabled="selectedIds.length === 0"
            class="btn-batch btn-batch-off"
            @click="handleBatchOff"
          >
            批量下架
          </el-button>
          <el-button
            :disabled="selectedIds.length === 0"
            class="btn-batch btn-batch-delete"
            @click="handleBatchDelete"
          >
            批量删除
          </el-button>
        </div>
      </div>
    </el-card>

    <!-- ========================================== -->
    <!-- 菜品表格 -->
    <!-- ========================================== -->
    <el-card class="table-card" shadow="never">
      <el-table
        ref="tableRef"
        :data="tableData"
        v-loading="loading"
        stripe
        class="dish-table"
        row-class-name="dish-table-row"
        @selection-change="onSelectionChange"
      >
        <!-- 复选框列 -->
        <el-table-column type="selection" width="55" align="center" />

        <!-- 图片列 -->
        <el-table-column label="图片" width="80" align="center">
          <template #default="{ row }">
            <div class="cell-image-wrap">
              <el-image
                v-if="row.image"
                :src="row.image"
                fit="cover"
                class="cell-image"
              >
                <template #error>
                  <div class="cell-image-fallback">
                    <el-icon><Picture /></el-icon>
                  </div>
                </template>
              </el-image>
              <div v-else class="cell-image-fallback">
                <el-icon><Picture /></el-icon>
              </div>
            </div>
          </template>
        </el-table-column>

        <!-- 菜品名称列 -->
        <el-table-column label="菜品名称" width="180">
          <template #default="{ row }">
            <div class="cell-name-wrap">
              <span class="cell-name">{{ row.name }}</span>
              <span v-if="row.description" class="cell-desc">{{ row.description }}</span>
            </div>
          </template>
        </el-table-column>

        <!-- 分类列 -->
        <el-table-column label="分类" width="100" align="center">
          <template #default="{ row }">
            <el-tag type="info" size="small" effect="plain" class="category-tag">
              {{ row.categoryName || '-' }}
            </el-tag>
          </template>
        </el-table-column>

        <!-- 价格列 -->
        <el-table-column label="价格" width="100" align="right">
          <template #default="{ row }">
            <span class="cell-price">&yen;{{ formatPrice(row.price) }}</span>
          </template>
        </el-table-column>

        <!-- 推荐列 -->
        <el-table-column label="推荐" width="80" align="center">
          <template #default="{ row }">
            <div :class="['cell-recommend', { 'is-recommended': row.isRecommended === 1 }]">
              <el-icon class="star-icon">
                <StarFilled v-if="row.isRecommended === 1" />
                <Star v-else />
              </el-icon>
              <span>{{ row.isRecommended === 1 ? '推荐' : '普通' }}</span>
            </div>
          </template>
        </el-table-column>

        <!-- 月销量列 -->
        <el-table-column label="月销量" width="90" align="center">
          <template #default="{ row }">
            <span class="cell-sales">{{ row.sales ?? 0 }} <em>份</em></span>
          </template>
        </el-table-column>

        <!-- 状态列 -->
        <el-table-column label="状态" width="90" align="center">
          <template #default="{ row }">
            <div class="cell-status">
              <el-switch
                :model-value="row.status === 1"
                size="small"
                @change="(val: boolean) => handleStatusChange(row, val)"
              />
              <span :class="['status-label', row.status === 1 ? 'is-on' : 'is-off']">
                {{ row.status === 1 ? '上架中' : '已下架' }}
              </span>
            </div>
          </template>
        </el-table-column>

        <!-- 操作列 -->
        <el-table-column label="操作" width="140" fixed="right" align="center">
          <template #default="{ row }">
            <div class="cell-actions">
              <el-button type="primary" link class="btn-edit" @click="openDrawer(row)">
                编辑
              </el-button>
              <el-popconfirm
                title="确定要删除该菜品吗？"
                confirm-button-text="确定"
                cancel-button-text="取消"
                @confirm="handleDelete(row.id)"
              >
                <template #reference>
                  <el-button type="danger" link class="btn-delete">删除</el-button>
                </template>
              </el-popconfirm>
            </div>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-wrap">
        <el-pagination
          v-model:current-page="pager.page"
          v-model:page-size="pager.pageSize"
          :total="pager.total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next, jumper"
          background
          @change="fetchList"
        />
      </div>
    </el-card>

    <!-- ========================================== -->
    <!-- 新增/编辑抽屉 -->
    <!-- ========================================== -->
    <el-drawer
      v-model="drawerVisible"
      :title="drawerTitle"
      size="640px"
      direction="rtl"
      class="dish-drawer"
      @close="resetForm"
    >
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-position="top"
        class="dish-form"
      >
        <div class="form-grid">
          <!-- 图片上传区（整行） -->
          <div class="form-item-full">
            <label class="form-label">菜品图片</label>
            <div class="upload-container">
              <el-upload
                :show-file-list="false"
                :before-upload="handleBeforeUpload"
                :http-request="handleUploadRequest"
                accept="image/jpeg,image/png,image/webp"
                drag
                class="upload-dragger"
              >
                <div v-if="!form.image" class="upload-placeholder">
                  <el-icon class="upload-camera-icon"><Camera /></el-icon>
                  <span class="upload-text">点击上传菜品图片</span>
                  <span class="upload-hint">支持 jpg / png / webp，不超过 5MB</span>
                </div>
                <div v-else class="upload-preview-wrap">
                  <el-image :src="form.image" fit="cover" class="upload-preview" />
                  <div class="upload-preview-remove" @click.stop="handleRemoveImage">
                    <el-icon><Close /></el-icon>
                  </div>
                </div>
              </el-upload>
              <span v-if="uploading" class="uploading-tip">上传中...</span>
            </div>
          </div>

          <!-- 左栏：菜品名称 -->
          <el-form-item label="菜品名称" prop="name" class="form-item-left">
            <el-input v-model="form.name" placeholder="请输入菜品名称" maxlength="50" show-word-limit />
          </el-form-item>

          <!-- 右栏：所属分类 -->
          <el-form-item label="所属分类" prop="categoryId" class="form-item-right">
            <el-select v-model="form.categoryId" placeholder="请选择分类" class="w-full">
              <el-option
                v-for="cat in categoryList"
                :key="cat.id"
                :label="cat.name"
                :value="cat.id"
              />
            </el-select>
          </el-form-item>

          <!-- 左栏：价格 -->
          <el-form-item label="价格" prop="priceYuan" class="form-item-left">
            <el-input-number
              v-model="form.priceYuan"
              :min="0"
              :precision="2"
              :step="1"
              placeholder="输入价格（元）"
              class="w-full price-input"
            >
              <template #prefix>
                <span class="price-prefix">&yen;</span>
              </template>
            </el-input-number>
          </el-form-item>

          <!-- 右栏：库存 -->
          <el-form-item label="库存" class="form-item-right">
            <el-input-number
              v-model="form.stock"
              :min="-1"
              :step="1"
              placeholder="库存数量"
              class="w-full"
            />
            <span class="form-help-text">-1 表示不限量</span>
          </el-form-item>

          <!-- 左栏：是否推荐 -->
          <el-form-item label="是否推荐" class="form-item-left">
            <div class="switch-row">
              <el-switch v-model="form.isRecommended" />
              <span class="switch-label">首页展示推荐标签</span>
            </div>
          </el-form-item>

          <!-- 右栏：排序权重 -->
          <el-form-item label="排序权重" class="form-item-right">
            <el-input-number
              v-model="form.sort"
              :min="0"
              :step="1"
              placeholder="排序值"
              class="w-full"
            />
            <span class="form-help-text">越小越靠前</span>
          </el-form-item>

          <!-- 整行：菜品描述 -->
          <el-form-item label="菜品描述" prop="description" class="form-item-full">
            <el-input
              v-model="form.description"
              type="textarea"
              :rows="4"
              maxlength="200"
              show-word-limit
              placeholder="请输入菜品描述信息"
            />
          </el-form-item>

          <!-- 整行：状态 -->
          <el-form-item label="状态" class="form-item-full">
            <el-radio-group v-model="form.status">
              <el-radio :value="1">上架</el-radio>
              <el-radio :value="0">下架</el-radio>
            </el-radio-group>
          </el-form-item>
        </div>
      </el-form>

      <!-- 抽屉底部按钮 -->
      <template #footer>
        <div class="drawer-footer">
          <el-button @click="drawerVisible = false">取消</el-button>
          <el-button type="primary" class="btn-save" :loading="submitting" @click="handleSubmit">
            保存
          </el-button>
        </div>
      </template>
    </el-drawer>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import type { FormInstance, FormRules, UploadFile, UploadRequestOptions } from 'element-plus'
import {
  Picture,
  Star,
  StarFilled,
  Plus,
  Search,
  Camera,
  Close,
} from '@element-plus/icons-vue'
import { getDishList, createDish, updateDish, deleteDish, updateDishStatus, batchUpdateStatus } from '@/api/dish'
import { getCategoryList } from '@/api/category'
import { uploadImage } from '@/api/upload'
import { formatPrice } from '@/utils/format'
import type { DishVO, CategoryVO } from '@/types'

// ==========================================
// 分类列表
// ==========================================
const categoryList = ref<CategoryVO[]>([])

// ==========================================
// 搜索筛选
// ==========================================
const searchForm = reactive({
  categoryId: undefined as number | undefined,
  keyword: '' as string,
  status: undefined as number | undefined,
})

// ==========================================
// 表格数据
// ==========================================
const tableRef = ref()
const tableData = ref<DishVO[]>([])
const loading = ref(false)
const selectedIds = ref<number[]>([])
const pager = reactive({ page: 1, pageSize: 10, total: 0 })

function onSelectionChange(rows: DishVO[]) {
  selectedIds.value = rows.map((r) => r.id)
}

async function fetchList() {
  loading.value = true
  try {
    const res = await getDishList({
      ...searchForm,
      page: pager.page,
      pageSize: pager.pageSize,
    })
    tableData.value = res.records
    pager.total = res.total
  } catch {
    /* 错误已在拦截器中统一处理 */
  } finally {
    loading.value = false
    // 翻页后清除选中状态
    selectedIds.value = []
    tableRef.value?.clearSelection()
  }
}

function handleSearch() {
  pager.page = 1
  fetchList()
}

function handleReset() {
  searchForm.categoryId = undefined
  searchForm.keyword = ''
  searchForm.status = undefined
  pager.page = 1
  fetchList()
}

// ==========================================
// 状态切换（内联 switch，失败时回滚）
// ==========================================
async function handleStatusChange(row: DishVO, val: boolean) {
  const newStatus = val ? 1 : 0
  const oldStatus = row.status
  try {
    await updateDishStatus(row.id, newStatus)
    row.status = newStatus
    ElMessage.success(val ? '已上架' : '已下架')
  } catch {
    // 请求失败，回滚状态 —— row.status 没有变（因为没有乐观更新）
    // el-switch 使用 :model-value + @change，失败后视觉不变
  }
}

// ==========================================
// 删除
// ==========================================
async function handleDelete(id: number) {
  try {
    await deleteDish(id)
    ElMessage.success('菜品已删除')
    // 如果删除后当前页无数据，回到上一页
    if (tableData.value.length === 1 && pager.page > 1) {
      pager.page--
    }
    fetchList()
  } catch {
    /* ignore */
  }
}

// ==========================================
// 批量操作
// ==========================================
async function handleBatchOn() {
  if (selectedIds.value.length === 0) return
  try {
    await batchUpdateStatus({ ids: selectedIds.value, status: 1 })
    ElMessage.success(`已批量上架 ${selectedIds.value.length} 个菜品`)
    fetchList()
  } catch {
    /* ignore */
  }
}

async function handleBatchOff() {
  if (selectedIds.value.length === 0) return
  try {
    await batchUpdateStatus({ ids: selectedIds.value, status: 0 })
    ElMessage.success(`已批量下架 ${selectedIds.value.length} 个菜品`)
    fetchList()
  } catch {
    /* ignore */
  }
}

async function handleBatchDelete() {
  if (selectedIds.value.length === 0) return
  try {
    await ElMessageBox.confirm(
      `确定要批量删除选中的 ${selectedIds.value.length} 个菜品吗？此操作不可恢复。`,
      '批量删除确认',
      {
        confirmButtonText: '确定删除',
        cancelButtonText: '取消',
        type: 'warning',
      },
    )
  } catch {
    return // 用户取消
  }

  const deletePromises = selectedIds.value.map((id) =>
    deleteDish(id).catch(() => null),
  )
  const results = await Promise.all(deletePromises)
  const successCount = results.filter((r) => r !== null).length
  const failCount = results.length - successCount

  if (failCount === 0) {
    ElMessage.success(`已批量删除 ${successCount} 个菜品`)
  } else {
    ElMessage.warning(`成功删除 ${successCount} 个，${failCount} 个删除失败`)
  }
  fetchList()
}

// ==========================================
// 新增/编辑 Drawer
// ==========================================
const drawerVisible = ref(false)
const submitting = ref(false)
const uploading = ref(false)
const editingId = ref<number | null>(null)
const formRef = ref<FormInstance>()

interface DishFormState {
  image: string
  name: string
  categoryId: number | null
  priceYuan: number
  stock: number
  isRecommended: boolean
  sort: number
  description: string
  status: number
}

const defaultForm = (): DishFormState => ({
  image: '',
  name: '',
  categoryId: null,
  priceYuan: 0,
  stock: -1,
  isRecommended: false,
  sort: 0,
  description: '',
  status: 1,
})

const form = reactive<DishFormState>(defaultForm())

const rules: FormRules = {
  name: [
    { required: true, message: '请输入菜品名称', trigger: 'blur' },
  ],
  categoryId: [
    { required: true, message: '请选择所属分类', trigger: 'change' },
  ],
  priceYuan: [
    { required: true, message: '请输入价格', trigger: 'blur' },
  ],
}

const drawerTitle = computed(() =>
  editingId.value ? '编辑菜品' : '新增菜品',
)

function openDrawer(row?: DishVO) {
  if (row) {
    editingId.value = row.id
    form.image = row.image || ''
    form.name = row.name
    form.categoryId = row.categoryId
    form.priceYuan = row.price / 100
    form.stock = row.stock ?? -1
    form.isRecommended = row.isRecommended === 1
    form.sort = row.sort ?? 0
    form.description = row.description || ''
    form.status = row.status
  } else {
    editingId.value = null
    Object.assign(form, defaultForm())
  }
  drawerVisible.value = true
}

function resetForm() {
  editingId.value = null
  Object.assign(form, defaultForm())
  submitting.value = false
  uploading.value = false
  formRef.value?.resetFields()
}

// ==========================================
// 图片上传
// ==========================================
function handleBeforeUpload(file: File) {
  const ext = file.name.split('.').pop()?.toLowerCase() || ''
  const allowed = ['jpg', 'jpeg', 'png', 'webp']
  if (!allowed.includes(ext)) {
    ElMessage.error(`不支持的文件类型 .${ext}，请上传 jpg / png / webp 格式图片`)
    return false
  }
  if (file.size > 5 * 1024 * 1024) {
    ElMessage.error('图片大小不能超过 5MB')
    return false
  }
  return true
}

async function handleUploadRequest(options: UploadRequestOptions) {
  uploading.value = true
  try {
    const data = await uploadImage(options.file as File)
    form.image = data.url
    ElMessage.success('图片上传成功')
  } catch {
    /* ignore */
  } finally {
    uploading.value = false
  }
}

function handleRemoveImage() {
  form.image = ''
}

// ==========================================
// 表单提交
// ==========================================
async function handleSubmit() {
  if (!formRef.value) return
  try {
    await formRef.value.validate()
  } catch {
    return
  }

  submitting.value = true
  const payload = {
    categoryId: form.categoryId!,
    name: form.name,
    image: form.image || undefined,
    price: Math.round(form.priceYuan * 100),
    originalPrice: undefined as number | undefined,
    unit: undefined as string | undefined,
    stock: form.stock,
    description: form.description || undefined,
    isRecommended: form.isRecommended ? 1 : 0,
    sort: form.sort,
  }

  try {
    if (editingId.value) {
      await updateDish(editingId.value, payload as any)
      ElMessage.success('菜品修改成功')
    } else {
      await createDish(payload as any)
      ElMessage.success('菜品新增成功')
    }
    drawerVisible.value = false
    fetchList()
  } catch {
    /* ignore */
  } finally {
    submitting.value = false
  }
}

// ==========================================
// 初始化
// ==========================================
onMounted(async () => {
  try {
    categoryList.value = await getCategoryList()
  } catch {
    /* ignore */
  }
  fetchList()
})
</script>

<style scoped lang="scss">
// ==========================================
// Design Tokens
// ==========================================
$primary: #FF6B35;
$primary-hover: #E55A2B;
$primary-light: #FFF5F0;
$primary-gradient: linear-gradient(135deg, #FF6B35, #FF8F5E);
$bg-page: #F5F6FA;
$bg-card: #FFFFFF;
$bg-filter: #F5F6FA;
$text-primary: #1A1A1A;
$text-secondary: #606266;
$text-muted: #999;
$border-color: #EBEEF5;
$danger: #FF4D4F;
$radius-sm: 6px;
$radius-md: 8px;
$radius-lg: 12px;
$shadow-sm: 0 1px 3px rgba(0, 0, 0, 0.04);
$shadow-card: 0 2px 12px rgba(0, 0, 0, 0.06);

.dish-management {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

// ==========================================
// 标题区卡片
// ==========================================
.header-card {
  :deep(.el-card__body) {
    padding: 20px 24px;
  }

  .header-content {
    display: flex;
    align-items: center;
    justify-content: space-between;
  }

  .header-left {
    display: flex;
    align-items: baseline;
    gap: 16px;
  }

  .page-title {
    font-size: 20px;
    font-weight: 700;
    color: $text-primary;
    margin: 0;
    letter-spacing: 0.5px;
  }

  .page-breadcrumb {
    :deep(.el-breadcrumb__inner) {
      color: $text-muted;
      font-weight: 400;
      transition: color 0.2s;

      &:hover {
        color: $primary;
      }
    }

    :deep(.el-breadcrumb__item:last-child .el-breadcrumb__inner) {
      color: $text-secondary;
      font-weight: 500;
    }
  }

  .btn-add {
    background: $primary;
    border-color: $primary;
    font-weight: 500;
    padding: 10px 20px;
    border-radius: $radius-sm;
    transition: all 0.25s;

    &:hover,
    &:focus {
      background: $primary-hover;
      border-color: $primary-hover;
      box-shadow: 0 4px 14px rgba($primary, 0.35);
      transform: translateY(-1px);
    }

    &:active {
      transform: translateY(0);
    }

    .el-icon {
      margin-right: 4px;
    }
  }
}

// ==========================================
// 搜索筛选卡片
// ==========================================
.filter-card {
  :deep(.el-card__body) {
    padding: 16px 20px;
  }

  .filter-wrapper {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 16px;
    background: $bg-filter;
    border-radius: $radius-md;
    padding: 16px;
    flex-wrap: wrap;
  }

  .filter-left {
    display: flex;
    align-items: center;
    gap: 12px;
    flex-wrap: wrap;
  }

  .filter-select-category {
    width: 160px;
  }

  .filter-input-name {
    width: 220px;
  }

  .filter-select-status {
    width: 120px;
  }

  .btn-search {
    background: $primary;
    border-color: $primary;
    font-weight: 500;
    border-radius: $radius-sm;
    padding: 8px 18px;

    &:hover {
      background: $primary-hover;
      border-color: $primary-hover;
    }
  }

  .btn-reset {
    border-radius: $radius-sm;
    padding: 8px 18px;
  }

  .filter-right {
    display: flex;
    align-items: center;
    gap: 8px;
    flex-shrink: 0;
  }

  .selection-count {
    font-size: 13px;
    color: $text-secondary;

    em {
      font-style: normal;
      color: $danger;
      font-weight: 600;
      margin: 0 2px;
    }
  }

  .btn-batch {
    border-radius: $radius-sm;
    font-size: 13px;
    padding: 8px 14px;

    &.btn-batch-on {
      color: $primary;
      border-color: rgba($primary, 0.4);

      &:not(:disabled):hover {
        color: #fff;
        background: $primary;
        border-color: $primary;
      }
    }

    &.btn-batch-off {
      color: #E6A23C;
      border-color: rgba(#E6A23C, 0.4);

      &:not(:disabled):hover {
        color: #fff;
        background: #E6A23C;
        border-color: #E6A23C;
      }
    }

    &.btn-batch-delete {
      color: $danger;
      border-color: rgba($danger, 0.4);

      &:not(:disabled):hover {
        color: #fff;
        background: $danger;
        border-color: $danger;
      }
    }

    &:disabled {
      color: #C0C4CC;
      border-color: #E4E7ED;
      background: #FAFAFA;
      cursor: not-allowed;
    }
  }
}

// ==========================================
// 表格卡片
// ==========================================
.table-card {
  :deep(.el-card__body) {
    padding: 0 0 16px;
  }

  .dish-table {
    border-radius: $radius-md;
    overflow: hidden;

    // 表头
    :deep(.el-table__header) {
      th.el-table__cell {
        background: $bg-filter !important;
        color: $text-secondary;
        font-weight: 600;
        font-size: 13px;
        border-bottom: 2px solid $border-color;
        padding: 14px 0;
      }
    }

    // 行 hover
    :deep(.el-table__body) {
      .el-table__row {
        td.el-table__cell {
          padding: 12px 0;
        }

        &:hover > td.el-table__cell {
          background: #FFF9F5 !important;
        }
      }
    }

    // stripe
    :deep(.el-table__body-wrapper .el-table__row--striped td.el-table__cell) {
      background: #FAFAFA;
    }

    :deep(.el-table__body-wrapper .el-table__row--striped:hover td.el-table__cell) {
      background: #FFF9F5 !important;
    }
  }
}

// 图片单元格
.cell-image-wrap {
  display: flex;
  justify-content: center;
}

.cell-image {
  width: 60px;
  height: 60px;
  border-radius: $radius-md;
  display: block;
  object-fit: cover;
}

.cell-image-fallback {
  width: 60px;
  height: 60px;
  border-radius: $radius-md;
  background: $bg-filter;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #C0C4CC;
  font-size: 22px;
}

// 菜品名称
.cell-name-wrap {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.cell-name {
  font-size: 14px;
  font-weight: 600;
  color: $text-primary;
  line-height: 1.4;
}

.cell-desc {
  font-size: 12px;
  color: $text-muted;
  line-height: 1.3;
  display: -webkit-box;
  -webkit-line-clamp: 1;
  -webkit-box-orient: vertical;
  overflow: hidden;
  text-overflow: ellipsis;
}

// 分类标签
.category-tag {
  font-weight: 400;
  letter-spacing: 0.3px;
}

// 价格
.cell-price {
  font-size: 14px;
  font-weight: 700;
  color: $primary;
  letter-spacing: 0.5px;
}

// 推荐
.cell-recommend {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  color: #C0C4CC;

  .star-icon {
    font-size: 14px;
  }

  &.is-recommended {
    color: #F59E0B;

    .star-icon {
      color: #F59E0B;
    }
  }
}

// 月销量
.cell-sales {
  font-size: 14px;
  color: $text-primary;
  font-weight: 500;

  em {
    font-style: normal;
    font-size: 12px;
    color: $text-muted;
    font-weight: 400;
  }
}

// 状态
.cell-status {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;

  .status-label {
    font-size: 12px;

    &.is-on {
      color: #52C41A;
    }

    &.is-off {
      color: #909399;
    }
  }
}

// 操作按钮
.cell-actions {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 4px;

  .btn-edit {
    color: #409EFF;
    font-weight: 500;
    padding: 4px 8px;

    &:hover {
      color: #66B1FF;
    }
  }

  .btn-delete {
    font-weight: 500;
    padding: 4px 8px;
  }
}

// 分页
.pagination-wrap {
  display: flex;
  justify-content: flex-end;
  padding: 16px 20px 0;
  background: #fff;

  :deep(.el-pagination) {
    font-weight: 400;
  }

  :deep(.el-pagination.is-background .el-pager li:not(.is-disabled).is-active) {
    background-color: $primary;
  }
}

// ==========================================
// 抽屉
// ==========================================
.dish-drawer {
  :deep(.el-drawer__header) {
    margin-bottom: 0;
    padding: 20px 24px;
    border-bottom: 1px solid $border-color;
    font-size: 18px;
    font-weight: 600;
    color: $text-primary;
  }

  :deep(.el-drawer__body) {
    padding: 24px;
    padding-bottom: 80px; // 留出底部按钮空间
    overflow-y: auto;
  }

  :deep(.el-drawer__footer) {
    padding: 16px 24px;
    border-top: 1px solid $border-color;
    background: #fff;
  }
}

// 表单网格布局
.form-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 0 20px;
}

.form-item-left {
  grid-column: 1;
}

.form-item-right {
  grid-column: 2;
}

.form-item-full {
  grid-column: 1 / -1;
  margin-bottom: 18px;
}

.form-label {
  display: block;
  font-size: 14px;
  font-weight: 500;
  color: $text-primary;
  margin-bottom: 8px;
}

.form-help-text {
  display: block;
  margin-top: 4px;
  font-size: 12px;
  color: $text-muted;
  line-height: 1.5;
}

.switch-row {
  display: flex;
  align-items: center;
  gap: 10px;
}

.switch-label {
  font-size: 13px;
  color: $text-secondary;
}

.price-prefix {
  color: $text-secondary;
  font-weight: 500;
  margin-right: 2px;
}

.w-full {
  width: 100%;
}

// 图片上传区
.upload-container {
  position: relative;
}

.upload-dragger {
  :deep(.el-upload) {
    width: 100%;
  }

  :deep(.el-upload-dragger) {
    width: 160px;
    height: 160px;
    padding: 0;
    border: 2px dashed #D9D9D9;
    border-radius: $radius-lg;
    display: flex;
    align-items: center;
    justify-content: center;
    background: #FAFAFA;
    transition: all 0.25s;
    overflow: hidden;

    &:hover {
      border-color: $primary;
      background: $primary-light;
    }
  }
}

.upload-placeholder {
  width: 160px;
  height: 160px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 6px;
  cursor: pointer;
}

.upload-camera-icon {
  font-size: 32px;
  color: #C0C4CC;
  transition: color 0.25s;

  .upload-dragger:hover & {
    color: $primary;
  }
}

.upload-text {
  font-size: 13px;
  color: $text-secondary;
  font-weight: 500;
}

.upload-hint {
  font-size: 11px;
  color: #C0C4CC;
}

.upload-preview-wrap {
  position: relative;
  width: 160px;
  height: 160px;
}

.upload-preview {
  width: 160px;
  height: 160px;
  display: block;
  border-radius: $radius-lg;
  object-fit: cover;
}

.upload-preview-remove {
  position: absolute;
  top: 6px;
  right: 6px;
  width: 24px;
  height: 24px;
  border-radius: 50%;
  background: rgba(0, 0, 0, 0.55);
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  font-size: 14px;
  transition: background 0.2s;

  &:hover {
    background: rgba(0, 0, 0, 0.75);
  }
}

.uploading-tip {
  display: block;
  margin-top: 8px;
  font-size: 12px;
  color: $primary;
}

// 抽屉底部按钮
.drawer-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;

  .btn-save {
    background: $primary;
    border-color: $primary;
    font-weight: 500;
    padding: 10px 28px;
    border-radius: $radius-sm;
    transition: all 0.25s;

    &:hover:not(:disabled) {
      background: $primary-hover;
      border-color: $primary-hover;
      box-shadow: 0 4px 14px rgba($primary, 0.35);
    }
  }
}

// ==========================================
// 响应式：窄屏时搜索栏换行
// ==========================================
@media (max-width: 1200px) {
  .filter-wrapper {
    flex-direction: column;
    align-items: flex-start;
  }

  .filter-right {
    width: 100%;
    justify-content: flex-start;
  }

  .form-grid {
    grid-template-columns: 1fr;
  }

  .form-item-left,
  .form-item-right {
    grid-column: 1 / -1;
  }
}
</style>
