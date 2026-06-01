<template>
  <div class="table-page">
    <div class="page-header">
      <h2 class="page-title">桌位管理</h2>
      <el-button type="primary" @click="openDialog()">新增桌位</el-button>
    </div>

    <!-- 统计卡片 -->
    <el-row :gutter="16" class="stat-row">
      <el-col :span="8">
        <div class="stat-card">
          <div class="stat-label">桌位总数</div>
          <div class="stat-value">{{ tableList.length }}<span class="stat-unit"> 桌</span></div>
        </div>
      </el-col>
      <el-col :span="8">
        <div class="stat-card stat-card--free">
          <div class="stat-label">空闲桌位</div>
          <div class="stat-value">{{ freeCount }}<span class="stat-unit"> 桌</span></div>
        </div>
      </el-col>
      <el-col :span="8">
        <div class="stat-card stat-card--busy">
          <div class="stat-label">占用桌位</div>
          <div class="stat-value">{{ busyCount }}<span class="stat-unit"> 桌</span></div>
        </div>
      </el-col>
    </el-row>

    <!-- 桌位卡片网格 -->
    <div class="table-grid">
      <div
        v-for="t in tableList"
        :key="t.id"
        class="table-card"
        :class="{ 'table-card--busy': t.status === 1 }"
      >
        <div class="card-top">
          <span class="card-table-no">{{ t.tableNo }}</span>
          <el-tag :type="t.status === 0 ? 'success' : 'danger'" size="small">
            {{ t.status === 0 ? '空闲' : '占用' }}
          </el-tag>
        </div>
        <div class="card-body">
          <div class="card-info">
            <el-icon><User /></el-icon>{{ t.capacity }} 人
          </div>
          <div v-if="t.location" class="card-info">
            <el-icon><Location /></el-icon>{{ t.location }}
          </div>
        </div>
        <div class="card-actions">
          <el-button type="warning" size="small" @click="handleStatusChange(t)">
            {{ t.status === 0 ? '设为占用' : '设为空闲' }}
          </el-button>
          <el-button size="small" @click="handleQrCode(t)">二维码</el-button>
          <el-button type="primary" size="small" link @click="openDialog(t)">编辑</el-button>
          <el-popconfirm title="确定删除该桌位？" @confirm="handleDelete(t.id)">
            <template #reference>
              <el-button type="danger" size="small" link>删除</el-button>
            </template>
          </el-popconfirm>
        </div>
      </div>

      <div v-if="tableList.length === 0" class="empty-tip">暂无桌位，点击右上角新增</div>
    </div>

    <!-- 弹窗 新增/编辑 -->
    <el-dialog
      v-model="dialogVisible"
      :title="editingId ? '编辑桌位' : '新增桌位'"
      width="420px"
      @close="resetForm"
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="桌位号" prop="tableNo">
          <el-input v-model="form.tableNo" placeholder="如 A1、B2" />
        </el-form-item>
        <el-form-item label="容客数">
          <el-input-number v-model="form.capacity" :min="1" :max="20" />
        </el-form-item>
        <el-form-item label="位置">
          <el-input v-model="form.location" placeholder="如 大厅、包间" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">保存</el-button>
      </template>
    </el-dialog>

    <!-- 二维码弹窗 -->
    <el-dialog v-model="qrVisible" title="桌位二维码" width="360px" align-center>
      <div class="qr-wrap" v-if="qrCurrent">
        <el-image v-if="qrCurrent.qrCode" :src="qrCurrent.qrCode" class="qr-image" />
        <div v-else class="qr-empty">暂无二维码，点击下方按钮生成</div>
        <div class="qr-label">{{ qrCurrent.tableNo }}</div>
      </div>
      <template #footer>
        <el-button type="primary" :loading="qrLoading" @click="handleGenerateQr">
          {{ qrCurrent?.qrCode ? '重新生成' : '生成二维码' }}
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import { getTableList, createTable, updateTable, deleteTable, updateTableStatus, generateQrCode } from '@/api/table'
import type { TableVO } from '@/types'

const tableList = ref<TableVO[]>([])
const freeCount = computed(() => tableList.value.filter((t) => t.status === 0).length)
const busyCount = computed(() => tableList.value.filter((t) => t.status === 1).length)

async function fetchList() {
  try {
    tableList.value = await getTableList()
  } catch { /* ignore */ }
}

onMounted(fetchList)

// ==========================================
// 状态切换
// ==========================================
async function handleStatusChange(row: TableVO) {
  const newStatus = row.status === 0 ? 1 : 0
  try {
    await updateTableStatus(row.id, newStatus)
    row.status = newStatus
    ElMessage.success(newStatus === 0 ? '已设为空闲' : '已设为占用')
  } catch { /* ignore */ }
}

// ==========================================
// 弹窗 新增/编辑
// ==========================================
const dialogVisible = ref(false)
const submitting = ref(false)
const editingId = ref<number | null>(null)
const formRef = ref<FormInstance>()

const form = reactive({
  tableNo: '',
  capacity: 4,
  location: '',
})

const rules: FormRules = {
  tableNo: [{ required: true, message: '请输入桌位号', trigger: 'blur' }],
}

function openDialog(row?: TableVO) {
  if (row) {
    editingId.value = row.id
    form.tableNo = row.tableNo
    form.capacity = row.capacity
    form.location = row.location || ''
  } else {
    editingId.value = null
  }
  dialogVisible.value = true
}

function resetForm() {
  editingId.value = null
  form.tableNo = ''
  form.capacity = 4
  form.location = ''
  submitting.value = false
  formRef.value?.resetFields()
}

async function handleSubmit() {
  if (!formRef.value) return
  try { await formRef.value.validate() } catch { return }

  submitting.value = true
  const payload = {
    tableNo: form.tableNo,
    capacity: form.capacity,
    location: form.location || undefined,
  }

  try {
    if (editingId.value) {
      await updateTable(editingId.value, payload)
      ElMessage.success('修改成功')
    } else {
      await createTable(payload)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    fetchList()
  } catch { /* ignore */ }
  finally { submitting.value = false }
}

async function handleDelete(id: number) {
  try {
    await deleteTable(id)
    ElMessage.success('已删除')
    fetchList()
  } catch { /* ignore */ }
}

// ==========================================
// 二维码
// ==========================================
const qrVisible = ref(false)
const qrLoading = ref(false)
const qrCurrent = ref<TableVO | null>(null)

function handleQrCode(row: TableVO) {
  qrCurrent.value = row
  qrVisible.value = true
}

async function handleGenerateQr() {
  if (!qrCurrent.value) return
  qrLoading.value = true
  try {
    const data = await generateQrCode(qrCurrent.value.id)
    qrCurrent.value.qrCode = data.qrCode
    ElMessage.success('二维码已生成')
  } catch { /* ignore */ }
  finally { qrLoading.value = false }
}
</script>

<style scoped lang="scss">
.table-page {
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

.stat-row { margin-bottom: 20px; }

.stat-card {
  background: #fff;
  border-radius: 8px;
  padding: 20px 24px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);

  .stat-label { font-size: 14px; color: #999; margin-bottom: 8px; }
  .stat-value { font-size: 28px; font-weight: 700; color: #333;
    .stat-unit { font-size: 14px; font-weight: 400; color: #999; }
  }

  &--free .stat-value { color: #67c23a; }
  &--busy .stat-value { color: #e6a23c; }
}

.table-grid {
  display: flex;
  flex-wrap: wrap;
  gap: 16px;
}

.table-card {
  width: 220px;
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  padding: 16px;
  display: flex;
  flex-direction: column;
  gap: 12px;
  border-left: 4px solid #67c23a;
  transition: box-shadow 0.2s;

  &:hover { box-shadow: 0 4px 16px rgba(0, 0, 0, 0.1); }

  &--busy { border-left-color: #e6a23c; }

  .card-top {
    display: flex;
    align-items: center;
    justify-content: space-between;

    .card-table-no {
      font-size: 20px;
      font-weight: 700;
      color: #333;
    }
  }

  .card-body {
    display: flex;
    flex-direction: column;
    gap: 6px;

    .card-info {
      font-size: 13px;
      color: #999;
      display: flex;
      align-items: center;
      gap: 4px;
    }
  }

  .card-actions {
    display: flex;
    flex-wrap: wrap;
    gap: 4px;
    align-items: center;
  }
}

.empty-tip {
  width: 100%;
  text-align: center;
  color: #ccc;
  padding: 60px 0;
  font-size: 14px;
}

.qr-wrap {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 16px;

  .qr-image { width: 240px; height: 240px; border: 1px solid #f0f0f0; border-radius: 8px; }
  .qr-empty { color: #ccc; font-size: 14px; padding: 40px 0; }
  .qr-label { font-size: 18px; font-weight: 600; color: #333; }
}
</style>
