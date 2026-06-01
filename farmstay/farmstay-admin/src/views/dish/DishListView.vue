<template>
  <div class="dish-page">
    <!-- 搜索栏 -->
    <el-card class="search-card">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="分类">
          <el-select v-model="searchForm.categoryId" placeholder="全部分类" clearable style="width: 160px">
            <el-option v-for="c in categoryList" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="菜品名称">
          <el-input v-model="searchForm.keyword" placeholder="输入名称搜索" clearable style="width: 200px" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="全部" clearable style="width: 120px">
            <el-option label="上架" :value="1" />
            <el-option label="下架" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
      <div class="action-bar">
        <el-button type="danger" :disabled="selectedIds.length === 0" @click="handleBatchOff">批量下架</el-button>
        <el-button type="success" :disabled="selectedIds.length === 0" @click="handleBatchOn">批量上架</el-button>
        <el-button type="primary" @click="openDrawer()">新增菜品</el-button>
      </div>
    </el-card>

    <!-- 表格 -->
    <el-card class="table-card">
      <el-table
        :data="tableData"
        v-loading="loading"
        @selection-change="onSelectionChange"
        stripe
      >
        <el-table-column type="selection" width="50" />
        <el-table-column label="图片" width="80">
          <template #default="{ row }">
            <el-image :src="row.image" style="width: 50px; height: 50px; border-radius: 6px" fit="cover" />
          </template>
        </el-table-column>
        <el-table-column prop="name" label="菜品名称" min-width="140" />
        <el-table-column prop="categoryName" label="分类" width="100" />
        <el-table-column label="价格" width="100">
          <template #default="{ row }">&yen;{{ (row.price / 100).toFixed(2) }}</template>
        </el-table-column>
        <el-table-column label="状态" width="80">
          <template #default="{ row }">
            <el-switch
              :model-value="row.status === 1"
              @change="(val: boolean) => handleStatusChange(row, val)"
            />
          </template>
        </el-table-column>
        <el-table-column prop="sort" label="排序" width="70" align="center" />
        <el-table-column label="操作" width="160">
          <template #default="{ row }">
            <el-button type="primary" link @click="openDrawer(row)">编辑</el-button>
            <el-popconfirm title="确定删除该菜品？" @confirm="handleDelete(row.id)">
              <template #reference>
                <el-button type="danger" link>删除</el-button>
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

    <!-- Drawer 新增/编辑 -->
    <el-drawer
      v-model="drawerVisible"
      :title="drawerTitle"
      size="480px"
      @close="resetForm"
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="菜品名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入菜品名称" />
        </el-form-item>
        <el-form-item label="所属分类" prop="categoryId">
          <el-select v-model="form.categoryId" placeholder="请选择分类" style="width: 100%">
            <el-option v-for="c in categoryList" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="价格" prop="priceYuan">
          <el-input-number v-model="form.priceYuan" :min="0" :precision="2" style="width: 100%">
            <template #suffix>元</template>
          </el-input-number>
        </el-form-item>
        <el-form-item label="图片">
          <el-upload
            :show-file-list="false"
            :before-upload="handleUpload"
            accept="image/*"
          >
            <div class="upload-area" v-if="!form.image">
              <el-icon><Plus /></el-icon>
              <span>上传图片</span>
            </div>
            <el-image v-else :src="form.image" fit="cover" class="upload-preview" />
          </el-upload>
          <span v-if="uploading" class="upload-tip">上传中...</span>
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="菜品描述" />
        </el-form-item>
        <el-form-item label="推荐">
          <el-switch v-model="form.isRecommended" :active-value="1" :inactive-value="0" />
        </el-form-item>
        <el-form-item label="排序值">
          <el-input-number v-model="form.sort" :min="0" style="width: 120px" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="drawerVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">保存</el-button>
      </template>
    </el-drawer>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import type { FormInstance, FormRules, UploadFile } from 'element-plus'
import { getDishList, createDish, updateDish, deleteDish, updateDishStatus, batchUpdateStatus } from '@/api/dish'
import { getCategoryList } from '@/api/category'
import { uploadImage } from '@/api/upload'
import type { DishVO, CategoryVO } from '@/types'

// ==========================================
// 分类列表（下拉共用）
// ==========================================
const categoryList = ref<CategoryVO[]>([])
onMounted(async () => {
  try { categoryList.value = await getCategoryList() } catch { /* ignore */ }
  fetchList()
})

// ==========================================
// 搜索 & 列表
// ==========================================
const searchForm = reactive({ categoryId: undefined as number | undefined, keyword: '', status: undefined as number | undefined })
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
    const res = await getDishList({ ...searchForm, page: pager.page, pageSize: pager.pageSize })
    tableData.value = res.records
    pager.total = res.total
  } catch { /* ignore */ }
  finally { loading.value = false }
}

function handleSearch() { pager.page = 1; fetchList() }
function handleReset() {
  searchForm.categoryId = undefined
  searchForm.keyword = ''
  searchForm.status = undefined
  pager.page = 1
  fetchList()
}

// ==========================================
// 状态切换 / 批量操作
// ==========================================
async function handleStatusChange(row: DishVO, val: boolean) {
  try {
    await updateDishStatus(row.id, val ? 1 : 0)
    row.status = val ? 1 : 0
    ElMessage.success(val ? '已上架' : '已下架')
  } catch { /* ignore */ }
}

async function handleBatchOff() {
  try {
    await batchUpdateStatus({ ids: selectedIds.value, status: 0 })
    ElMessage.success('批量下架成功')
    fetchList()
  } catch { /* ignore */ }
}

async function handleBatchOn() {
  try {
    await batchUpdateStatus({ ids: selectedIds.value, status: 1 })
    ElMessage.success('批量上架成功')
    fetchList()
  } catch { /* ignore */ }
}

async function handleDelete(id: number) {
  try {
    await deleteDish(id)
    ElMessage.success('已删除')
    fetchList()
  } catch { /* ignore */ }
}

// ==========================================
// 新增 / 编辑 Drawer
// ==========================================
const drawerVisible = ref(false)
const submitting = ref(false)
const uploading = ref(false)
const editingId = ref<number | null>(null)
const formRef = ref<FormInstance>()

const form = reactive({
  categoryId: null as number | null,
  name: '',
  image: '',
  priceYuan: 0,
  description: '',
  isRecommended: 0,
  sort: 0,
})

const rules: FormRules = {
  categoryId: [{ required: true, message: '请选择分类', trigger: 'change' }],
  name: [{ required: true, message: '请输入菜品名称', trigger: 'blur' }],
  priceYuan: [{ required: true, message: '请输入价格', trigger: 'blur' }],
}

const drawerTitle = computed(() => (editingId.value ? '编辑菜品' : '新增菜品'))

function openDrawer(row?: DishVO) {
  if (row) {
    editingId.value = row.id
    form.categoryId = row.categoryId
    form.name = row.name
    form.image = row.image || ''
    form.priceYuan = row.price / 100
    form.description = row.description || ''
    form.isRecommended = row.isRecommended ?? 0
    form.sort = row.sort ?? 0
  } else {
    editingId.value = null
  }
  drawerVisible.value = true
}

function resetForm() {
  editingId.value = null
  form.categoryId = null
  form.name = ''
  form.image = ''
  form.priceYuan = 0
  form.description = ''
  form.isRecommended = 0
  form.sort = 0
  submitting.value = false
  uploading.value = false
  formRef.value?.resetFields()
}

async function handleUpload(file: UploadFile) {
  uploading.value = true
  try {
    const data = await uploadImage(file as unknown as File)
    form.image = data.url
    ElMessage.success('上传成功')
  } catch { /* ignore */ }
  finally { uploading.value = false }
  return false
}

async function handleSubmit() {
  if (!formRef.value) return
  try { await formRef.value.validate() } catch { return }

  submitting.value = true
  const payload = {
    categoryId: form.categoryId!,
    name: form.name,
    image: form.image || undefined,
    price: Math.round(form.priceYuan * 100),
    description: form.description || undefined,
    isRecommended: form.isRecommended,
    sort: form.sort,
  }

  try {
    if (editingId.value) {
      await updateDish(editingId.value, payload)
      ElMessage.success('修改成功')
    } else {
      await createDish(payload)
      ElMessage.success('新增成功')
    }
    drawerVisible.value = false
    fetchList()
  } catch { /* ignore */ }
  finally { submitting.value = false }
}
</script>

<style scoped lang="scss">
.dish-page {
  .search-card { margin-bottom: 16px; }
  .table-card { margin-bottom: 16px; }
}

.action-bar {
  display: flex;
  gap: 10px;
  padding-top: 12px;
  border-top: 1px solid #f0f0f0;
  margin-top: 8px;
}

.pagination-wrap {
  display: flex;
  justify-content: flex-end;
  padding-top: 16px;
}

.upload-area {
  width: 120px;
  height: 120px;
  border: 2px dashed #d9d9d9;
  border-radius: 8px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  color: #999;
  transition: border-color 0.2s;

  &:hover { border-color: var(--primary); color: var(--primary); }

  .el-icon { font-size: 24px; margin-bottom: 4px; }
}

.upload-preview {
  width: 120px;
  height: 120px;
  border-radius: 8px;
  object-fit: cover;
}

.upload-tip {
  font-size: 12px;
  color: #999;
  margin-left: 8px;
}
</style>
