<template>
  <div class="category-page">
    <div class="page-header">
      <h2 class="page-title">分类管理</h2>
      <el-button type="primary" @click="openDialog()">新增分类</el-button>
    </div>

    <div ref="sortContainer" class="category-grid">
      <div
        v-for="item in categoryList"
        :key="item.id"
        class="category-card"
        :data-id="item.id"
      >
        <div class="card-drag-handle">
          <el-icon><Rank /></el-icon>
        </div>
        <div class="card-body">
          <div class="card-name">{{ item.name }}</div>
          <div class="card-meta">
            <span class="card-sort">排序: {{ item.sort }}</span>
          </div>
          <div class="card-status">
            <el-tag :type="item.status === 1 ? 'success' : 'info'" size="small">
              {{ item.status === 1 ? '启用' : '停用' }}
            </el-tag>
          </div>
        </div>
        <div class="card-actions">
          <el-button type="primary" link @click="openDialog(item)">编辑</el-button>
          <el-popconfirm title="确定删除该分类？" @confirm="handleDelete(item.id)">
            <template #reference>
              <el-button type="danger" link>删除</el-button>
            </template>
          </el-popconfirm>
        </div>
      </div>

      <div v-if="categoryList.length === 0" class="empty-tip">暂无分类，点击右上角新增</div>
    </div>

    <!-- 弹窗 新增/编辑 -->
    <el-dialog
      v-model="dialogVisible"
      :title="editingId ? '编辑分类' : '新增分类'"
      width="440px"
      @close="resetForm"
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="分类名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入分类名称" />
        </el-form-item>
        <el-form-item label="排序值">
          <el-input-number v-model="form.sort" :min="0" />
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="form.statusBool" />
          <span class="status-label">{{ form.statusBool ? '启用' : '停用' }}</span>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, onUnmounted, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import Sortable from 'sortablejs'
import { getCategoryList, saveCategory, updateCategory, deleteCategory, batchSort } from '@/api/category'
import type { CategoryVO } from '@/types'

const categoryList = ref<CategoryVO[]>([])
const sortContainer = ref<HTMLElement | null>(null)
let sortableInstance: Sortable | null = null

async function fetchList() {
  try {
    categoryList.value = await getCategoryList()
  } catch { /* ignore */ }
}

onMounted(async () => {
  await fetchList()
  await nextTick()
  if (sortContainer.value) {
    sortableInstance = Sortable.create(sortContainer.value, {
      handle: '.card-drag-handle',
      animation: 200,
      onEnd: async () => {
        const items = [...sortContainer.value!.querySelectorAll('.category-card')]
        const sorted = items.map((el, idx) => ({
          id: Number((el as HTMLElement).dataset.id),
          sort: idx,
        }))
        try {
          await batchSort(sorted)
          await fetchList()
          ElMessage.success('排序已更新')
        } catch { /* ignore */ }
      },
    })
  }
})

onUnmounted(() => {
  sortableInstance?.destroy()
})

// ==========================================
// 弹窗
// ==========================================
const dialogVisible = ref(false)
const submitting = ref(false)
const editingId = ref<number | null>(null)
const formRef = ref<FormInstance>()

const form = reactive({
  name: '',
  sort: 0,
  statusBool: true,
})

const rules: FormRules = {
  name: [{ required: true, message: '请输入分类名称', trigger: 'blur' }],
}

function openDialog(row?: CategoryVO) {
  if (row) {
    editingId.value = row.id
    form.name = row.name
    form.sort = row.sort
    form.statusBool = row.status === 1
  } else {
    editingId.value = null
  }
  dialogVisible.value = true
}

function resetForm() {
  editingId.value = null
  form.name = ''
  form.sort = 0
  form.statusBool = true
  submitting.value = false
  formRef.value?.resetFields()
}

async function handleSubmit() {
  if (!formRef.value) return
  try { await formRef.value.validate() } catch { return }

  submitting.value = true
  const payload = {
    name: form.name,
    sort: form.sort,
    status: form.statusBool ? 1 : 0,
  }

  try {
    if (editingId.value) {
      await updateCategory(editingId.value, payload)
      ElMessage.success('修改成功')
    } else {
      await saveCategory(payload)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    fetchList()
  } catch { /* ignore */ }
  finally { submitting.value = false }
}

async function handleDelete(id: number) {
  try {
    await deleteCategory(id)
    ElMessage.success('已删除')
    fetchList()
  } catch { /* ignore */ }
}
</script>

<style scoped lang="scss">
.category-page {
  .page-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    margin-bottom: 20px;

    .page-title {
      font-size: 20px;
      font-weight: 600;
      color: #333;
      margin: 0;
    }
  }
}

.category-grid {
  display: flex;
  flex-wrap: wrap;
  gap: 16px;
}

.category-card {
  width: 240px;
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  padding: 16px;
  display: flex;
  align-items: center;
  gap: 12px;
  transition: box-shadow 0.2s;

  &:hover {
    box-shadow: 0 4px 16px rgba(0, 0, 0, 0.1);
  }
}

.card-drag-handle {
  cursor: grab;
  color: #ccc;
  font-size: 18px;
  flex-shrink: 0;

  &:active { cursor: grabbing; }
}

.card-body {
  flex: 1;
  min-width: 0;

  .card-name {
    font-size: 16px;
    font-weight: 600;
    color: #333;
    margin-bottom: 6px;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }

  .card-meta {
    font-size: 12px;
    color: #999;
    margin-bottom: 6px;
  }
}

.card-actions {
  display: flex;
  flex-direction: column;
  gap: 4px;
  flex-shrink: 0;
}

.empty-tip {
  width: 100%;
  text-align: center;
  color: #ccc;
  padding: 60px 0;
  font-size: 14px;
}

.status-label {
  margin-left: 8px;
  font-size: 13px;
  color: #666;
}
</style>
