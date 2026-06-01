<template>
  <div class="image-upload">
    <el-upload
      :show-file-list="false"
      :accept="accept"
      :before-upload="beforeUpload"
      :http-request="doUpload"
      :disabled="uploading"
    >
      <div v-if="!modelValue" class="upload-area" :class="{ 'is-uploading': uploading }">
        <el-icon v-if="!uploading"><Plus /></el-icon>
        <el-icon v-else class="is-loading"><Loading /></el-icon>
        <span>{{ uploading ? '上传中...' : '点击上传' }}</span>
      </div>
      <div v-else class="upload-preview-wrap">
        <el-image :src="modelValue" fit="cover" class="upload-preview" />
        <div class="preview-mask">
          <el-icon @click.stop="handleRemove"><Delete /></el-icon>
        </div>
      </div>
    </el-upload>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import { uploadImage } from '@/api/upload'

const props = withDefaults(defineProps<{
  modelValue: string
  limit?: number
  accept?: string
  maxSize?: number
}>(), {
  limit: 1,
  accept: 'image/*',
  maxSize: 5,
})

const emit = defineEmits<{
  'update:modelValue': [value: string]
}>()

const uploading = ref(false)

function beforeUpload(file: File) {
  const ext = file.name.split('.').pop()?.toLowerCase() || ''
  const allowed = ['jpg', 'jpeg', 'png', 'gif', 'webp', 'bmp']
  if (!allowed.includes(ext)) {
    ElMessage.error(`不支持的文件类型 .${ext}，请上传图片`)
    return false
  }
  if (file.size > props.maxSize * 1024 * 1024) {
    ElMessage.error(`图片大小不能超过 ${props.maxSize}MB`)
    return false
  }
  return true
}

async function doUpload({ file }: { file: File }) {
  uploading.value = true
  try {
    const data = await uploadImage(file)
    emit('update:modelValue', data.url)
    ElMessage.success('上传成功')
  } catch { /* ignore */ }
  finally { uploading.value = false }
}

function handleRemove() {
  emit('update:modelValue', '')
}
</script>

<style scoped lang="scss">
.image-upload {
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
    transition: border-color 0.2s, color 0.2s;
    gap: 4px;

    &:hover { border-color: #c0392b; color: #c0392b; }
    &.is-uploading { cursor: not-allowed; color: #bbb; }

    .el-icon { font-size: 24px; }
    span { font-size: 12px; }

    .is-loading { animation: spin 1s linear infinite; }
  }

  .upload-preview-wrap {
    position: relative;
    width: 120px;
    height: 120px;
    border-radius: 8px;
    overflow: hidden;
    cursor: default;

    .upload-preview {
      width: 100%;
      height: 100%;
      display: block;
    }

    .preview-mask {
      position: absolute;
      inset: 0;
      background: rgba(0, 0, 0, 0.4);
      display: flex;
      align-items: center;
      justify-content: center;
      opacity: 0;
      transition: opacity 0.2s;
      color: #fff;
      font-size: 20px;
      cursor: pointer;
    }

    &:hover .preview-mask { opacity: 1; }
  }
}

@keyframes spin {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}
</style>
