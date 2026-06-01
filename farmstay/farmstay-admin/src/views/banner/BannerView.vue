<template>
  <div class="banner-page">
    <div class="page-header">
      <h2 class="page-title">Banner 管理</h2>
      <el-button type="primary" @click="openDialog()">新增 Banner</el-button>
    </div>

    <!-- 预览区 -->
    <el-card class="preview-card">
      <template #header>预览效果</template>
      <div class="preview-row" v-if="enabledBanners.length > 0">
        <div v-for="b in enabledBanners" :key="b.id" class="preview-item">
          <el-image :src="b.imageUrl" fit="cover" class="preview-image" />
          <div class="preview-title">{{ b.title || '无标题' }}</div>
        </div>
      </div>
      <div v-else class="empty-text">暂无启用的 Banner</div>
    </el-card>

    <!-- Banner 卡片网格 -->
    <div ref="sortContainer" class="banner-grid">
      <div
        v-for="b in bannerList"
        :key="b.id"
        class="banner-card"
        :class="{ 'banner-card--off': b.status === 0 }"
        :data-id="b.id"
      >
        <div class="card-drag-handle">
          <el-icon><Rank /></el-icon>
        </div>
        <el-image :src="b.imageUrl" fit="cover" class="card-image" />
        <div class="card-body">
          <div class="card-title">{{ b.title || '无标题' }}</div>
          <div class="card-meta">
            <span>链接：{{ linkLabel(b.linkType, b.linkValue) }}</span>
            <span>排序：{{ b.sort }}</span>
          </div>
          <div class="card-status">
            <el-switch :model-value="b.status === 1" @change="(val: boolean) => handleStatusChange(b, val)" />
            <span class="status-text">{{ b.status === 1 ? '启用' : '停用' }}</span>
          </div>
        </div>
        <div class="card-actions">
          <el-button type="primary" link @click="openDialog(b)">编辑</el-button>
          <el-popconfirm title="确定删除该 Banner？" @confirm="handleDelete(b.id)">
            <template #reference>
              <el-button type="danger" link>删除</el-button>
            </template>
          </el-popconfirm>
        </div>
      </div>

      <div v-if="bannerList.length === 0" class="empty-tip">暂无 Banner，点击右上角新增</div>
    </div>

    <!-- 弹窗 新增/编辑 -->
    <el-dialog
      v-model="dialogVisible"
      :title="editingId ? '编辑 Banner' : '新增 Banner'"
      width="480px"
      @close="resetForm"
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="标题">
          <el-input v-model="form.title" placeholder="Banner 标题" />
        </el-form-item>
        <el-form-item label="图片" prop="imageUrl">
          <el-upload
            :show-file-list="false"
            :before-upload="handleUpload"
            accept="image/*"
          >
            <div class="upload-area" v-if="!form.imageUrl">
              <el-icon><Plus /></el-icon>
              <span>上传图片</span>
            </div>
            <el-image v-else :src="form.imageUrl" fit="cover" class="upload-preview" />
          </el-upload>
          <span v-if="uploading" class="upload-tip">上传中...</span>
        </el-form-item>
        <el-form-item label="链接类型">
          <el-select v-model="form.linkType" placeholder="选择链接类型" style="width: 100%">
            <el-option label="菜品详情" value="dish" />
            <el-option label="分类列表" value="category" />
            <el-option label="自定义页面" value="page" />
            <el-option label="无跳转" value="none" />
          </el-select>
        </el-form-item>
        <el-form-item v-if="form.linkType !== 'none'" label="链接值">
          <el-input v-model="form.linkValue" :placeholder="linkPlaceholder" />
        </el-form-item>
        <el-form-item label="排序值">
          <el-input-number v-model="form.sort" :min="0" />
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
import { ref, reactive, computed, onMounted, onUnmounted, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import type { FormInstance, FormRules, UploadFile } from 'element-plus'
import Sortable from 'sortablejs'
import { getBannerList, createBanner, updateBanner, deleteBanner } from '@/api/banner'
import { uploadImage } from '@/api/upload'
import type { BannerVO, BannerSaveDTO } from '@/types'

const bannerList = ref<BannerVO[]>([])
const enabledBanners = computed(() => bannerList.value.filter((b) => b.status === 1))

const sortContainer = ref<HTMLElement | null>(null)
let sortableInstance: Sortable | null = null

function linkLabel(type: string, value: string) {
  const map: Record<string, string> = { dish: '菜品', category: '分类', page: '页面', none: '无' }
  return `${map[type] || type}${value ? ': ' + value : ''}`
}

async function fetchList() {
  try {
    bannerList.value = await getBannerList()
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
        const items = [...sortContainer.value!.querySelectorAll('.banner-card')]
        for (let i = 0; i < items.length; i++) {
          const id = Number((items[i] as HTMLElement).dataset.id)
          await updateBanner(id, { sort: i } as BannerSaveDTO)
        }
        await fetchList()
        ElMessage.success('排序已更新')
      },
    })
  }
})

onUnmounted(() => {
  sortableInstance?.destroy()
})

// ==========================================
// 状态切换
// ==========================================
async function handleStatusChange(row: BannerVO, val: boolean) {
  try {
    await updateBanner(row.id, { imageUrl: row.imageUrl, linkType: row.linkType, sort: row.sort, status: val ? 1 : 0 } as any)
    row.status = val ? 1 : 0
    ElMessage.success(val ? '已启用' : '已停用')
  } catch { /* ignore */ }
}

// ==========================================
// 弹窗
// ==========================================
const dialogVisible = ref(false)
const submitting = ref(false)
const uploading = ref(false)
const editingId = ref<number | null>(null)
const formRef = ref<FormInstance>()

const form = reactive({
  title: '',
  imageUrl: '',
  linkType: 'none' as string,
  linkValue: '',
  sort: 0,
})

const rules: FormRules = {
  imageUrl: [{ required: true, message: '请上传图片', trigger: 'change' }],
}

const linkPlaceholder = computed(() => {
  const map: Record<string, string> = {
    dish: '菜品ID',
    category: '分类ID',
    page: '页面路径',
  }
  return map[form.linkType] || ''
})

function openDialog(row?: BannerVO) {
  if (row) {
    editingId.value = row.id
    form.title = row.title || ''
    form.imageUrl = row.imageUrl
    form.linkType = row.linkType || 'none'
    form.linkValue = row.linkValue || ''
    form.sort = row.sort
  } else {
    editingId.value = null
  }
  dialogVisible.value = true
}

function resetForm() {
  editingId.value = null
  form.title = ''
  form.imageUrl = ''
  form.linkType = 'none'
  form.linkValue = ''
  form.sort = 0
  submitting.value = false
  uploading.value = false
  formRef.value?.resetFields()
}

async function handleUpload(file: UploadFile) {
  uploading.value = true
  try {
    const data = await uploadImage(file as unknown as File)
    form.imageUrl = data.url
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
    title: form.title || undefined,
    imageUrl: form.imageUrl,
    linkType: form.linkType,
    linkValue: form.linkValue || undefined,
    sort: form.sort,
  }

  try {
    if (editingId.value) {
      await updateBanner(editingId.value, payload)
      ElMessage.success('修改成功')
    } else {
      await createBanner(payload)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    fetchList()
  } catch { /* ignore */ }
  finally { submitting.value = false }
}

async function handleDelete(id: number) {
  try {
    await deleteBanner(id)
    ElMessage.success('已删除')
    fetchList()
  } catch { /* ignore */ }
}
</script>

<style scoped lang="scss">
.banner-page {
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

.preview-card {
  margin-bottom: 20px;

  .preview-row {
    display: flex;
    gap: 12px;
    overflow-x: auto;
    padding-bottom: 8px;
  }

  .preview-item {
    flex-shrink: 0;
    width: 240px;
    border-radius: 8px;
    overflow: hidden;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);

    .preview-image {
      width: 240px;
      height: 120px;
      display: block;
    }

    .preview-title {
      padding: 6px 10px;
      font-size: 13px;
      color: #666;
      background: #fff;
    }
  }

  .empty-text {
    text-align: center;
    color: #ccc;
    padding: 20px 0;
  }
}

.banner-grid {
  display: flex;
  flex-wrap: wrap;
  gap: 16px;
}

.banner-card {
  width: 260px;
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  overflow: hidden;
  display: flex;
  transition: box-shadow 0.2s;

  &:hover { box-shadow: 0 4px 16px rgba(0, 0, 0, 0.1); }

  &--off { opacity: 0.6; }
}

.card-drag-handle {
  cursor: grab;
  color: #ccc;
  font-size: 18px;
  flex-shrink: 0;
  display: flex;
  align-items: center;
  padding: 0 8px;

  &:active { cursor: grabbing; }
}

.card-image {
  width: 80px;
  height: 60px;
  border-radius: 4px;
  flex-shrink: 0;
  margin: 12px 0 12px 0;
}

.card-body {
  flex: 1;
  min-width: 0;
  padding: 12px 12px 12px 0;

  .card-title {
    font-size: 14px;
    font-weight: 600;
    color: #333;
    margin-bottom: 4px;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }

  .card-meta {
    font-size: 12px;
    color: #999;
    display: flex;
    flex-direction: column;
    gap: 2px;
    margin-bottom: 6px;
  }

  .card-status {
    display: flex;
    align-items: center;
    gap: 6px;
    .status-text { font-size: 12px; color: #999; }
  }
}

.card-actions {
  display: flex;
  flex-direction: column;
  gap: 2px;
  flex-shrink: 0;
  padding: 12px 12px 12px 0;
}

.empty-tip {
  width: 100%;
  text-align: center;
  color: #ccc;
  padding: 60px 0;
  font-size: 14px;
}

.upload-area {
  width: 200px;
  height: 100px;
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
  width: 200px;
  height: 100px;
  border-radius: 8px;
  object-fit: cover;
}

.upload-tip {
  font-size: 12px;
  color: #999;
  margin-left: 8px;
}
</style>
