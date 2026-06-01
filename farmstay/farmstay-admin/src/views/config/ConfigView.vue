<template>
  <div class="config-page">
    <h2 class="page-title">系统配置</h2>

    <template v-if="groupedConfigs.length > 0">
      <el-card v-for="group in groupedConfigs" :key="group.label" class="config-card">
        <template #header>
          <span class="card-header-title">{{ group.label }}</span>
        </template>
        <el-form label-width="120px">
          <el-form-item
            v-for="c in group.items"
            :key="c.configKey"
            :label="configLabel(c.configKey)"
          >
            <template v-if="c.configKey === 'deposit_percent' || c.configKey === 'service_fee_percent'">
              <el-input-number
                v-model="formValues[c.configKey]"
                :min="0"
                :max="100"
                style="width: 160px"
              >
                <template #suffix>%</template>
              </el-input-number>
            </template>
            <template v-else-if="c.configKey.includes('time') || c.configKey.includes('hour')">
              <el-time-picker
                v-model="formValues[c.configKey]"
                format="HH:mm"
                value-format="HH:mm"
                placeholder="选择时间"
              />
            </template>
            <template v-else-if="c.configKey === 'deposit_amount'">
              <el-input-number
                v-model="formValues[c.configKey]"
                :min="0"
                :precision="2"
                style="width: 200px"
              >
                <template #prefix>¥</template>
              </el-input-number>
            </template>
            <template v-else-if="c.configValue === 'true' || c.configValue === 'false'">
              <el-switch
                v-model="formValues[c.configKey]"
                active-value="true"
                inactive-value="false"
              />
            </template>
            <template v-else>
              <el-input v-model="formValues[c.configKey]" style="width: 320px" />
            </template>
            <span v-if="c.description" class="config-desc">{{ c.description }}</span>
          </el-form-item>
        </el-form>
      </el-card>

      <div class="save-bar">
        <el-button type="primary" :loading="saving" @click="handleSave">保存配置</el-button>
      </div>
    </template>

    <div v-else v-loading="loading" class="empty-text">暂无配置项</div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getConfigList, batchUpdateConfig } from '@/api/config'
import type { SystemConfigVO } from '@/types'

const configList = ref<SystemConfigVO[]>([])
const formValues = reactive<Record<string, string>>({})
const loading = ref(false)
const saving = ref(false)

// 分组规则
const groupRules: { label: string; keys: RegExp[] }[] = [
  { label: '定金设置', keys: [/deposit/i] },
  { label: '营业设置', keys: [/time|hour|opening|closing/i] },
  { label: '联系方式', keys: [/phone|contact|address/i] },
  { label: '基础设置', keys: [/name|title|notice/i] },
]

const groupedConfigs = computed(() => {
  const assigned = new Set<string>()
  const groups: { label: string; items: SystemConfigVO[] }[] = []

  for (const rule of groupRules) {
    const items = configList.value.filter((c) =>
      rule.keys.some((re) => re.test(c.configKey)) && !assigned.has(c.configKey)
    )
    if (items.length > 0) {
      groups.push({ label: rule.label, items })
      items.forEach((i) => assigned.add(i.configKey))
    }
  }

  const others = configList.value.filter((c) => !assigned.has(c.configKey))
  if (others.length > 0) {
    groups.push({ label: '其他设置', items: others })
  }

  return groups
})

function configLabel(key: string): string {
  const map: Record<string, string> = {
    deposit_amount: '固定定金金额',
    deposit_percent: '定金比例',
    opening_time: '营业开始时间',
    closing_time: '营业结束时间',
    contact_phone: '联系电话',
    store_name: '门店名称',
    store_address: '门店地址',
    notice: '公告内容',
  }
  return map[key] || key.replace(/_/g, ' ')
}

async function fetchList() {
  loading.value = true
  try {
    configList.value = await getConfigList()
    // 初始化表单值
    for (const c of configList.value) {
      formValues[c.configKey] = c.configValue
    }
  } catch { /* ignore */ }
  finally { loading.value = false }
}

async function handleSave() {
  saving.value = true
  try {
    const configs = configList.value.map((c) => ({
      configKey: c.configKey,
      configValue: formValues[c.configKey] ?? c.configValue,
    }))
    await batchUpdateConfig({ configs })
    ElMessage.success('配置已保存')
    fetchList()
  } catch { /* ignore */ }
  finally { saving.value = false }
}

onMounted(fetchList)
</script>

<style scoped lang="scss">
.config-page {
  max-width: 720px;

  .page-title {
    font-size: 20px;
    font-weight: 600;
    margin-bottom: 16px;
    color: #333;
  }
}

.config-card {
  margin-bottom: 16px;

  .card-header-title {
    font-size: 15px;
    font-weight: 600;
    color: #333;
  }
}

.config-desc {
  margin-left: 12px;
  font-size: 12px;
  color: #bbb;
}

.save-bar {
  display: flex;
  justify-content: flex-end;
  padding-top: 8px;
}

.empty-text {
  text-align: center;
  color: #ccc;
  padding: 80px 0;
  font-size: 14px;
}
</style>
