<template>
  <el-input
    :model-value="yuanValue"
    @update:model-value="onInput"
    @blur="onBlur"
    :placeholder="placeholder"
    :disabled="disabled"
  >
    <template #suffix>元</template>
  </el-input>
</template>

<script setup lang="ts">
import { ref, watch } from 'vue'

const props = withDefaults(defineProps<{
  modelValue: number
  placeholder?: string
  disabled?: boolean
}>(), {
  placeholder: '请输入价格',
  disabled: false,
})

const emit = defineEmits<{
  'update:modelValue': [value: number]
}>()

const yuanValue = ref(displayYuan(props.modelValue))

watch(() => props.modelValue, (v) => {
  yuanValue.value = displayYuan(v)
})

function displayYuan(fen: number): string {
  if (fen == null || fen === 0) return ''
  return (fen / 100).toFixed(2)
}

function onInput(val: string) {
  // 只允许数字和小数点，最多两位小数
  const cleaned = val.replace(/[^\d.]/g, '')
  // 禁止多个小数点
  const parts = cleaned.split('.')
  if (parts.length > 2) return
  // 限制最多两位小数
  if (parts[1]?.length > 2) return
  yuanValue.value = cleaned
}

function onBlur() {
  const num = parseFloat(yuanValue.value)
  if (isNaN(num) || num <= 0) {
    yuanValue.value = ''
    emit('update:modelValue', 0)
    return
  }
  // 格式化为两位小数显示
  yuanValue.value = num.toFixed(2)
  emit('update:modelValue', Math.round(num * 100))
}
</script>
