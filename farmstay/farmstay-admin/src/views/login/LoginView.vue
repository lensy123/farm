<template>
  <div class="login-container">
    <div class="login-card">
      <div class="login-logo">
        <span class="logo-fire">&#x1F525;</span>
        <h1 class="logo-text">柴火鸡农家乐</h1>
        <p class="logo-subtitle">管理后台</p>
      </div>

      <el-form ref="formRef" :model="form" :rules="rules" size="large" @keyup.enter="handleLogin">
        <el-form-item prop="username">
          <el-input
            v-model="form.username"
            placeholder="请输入用户名"
            :prefix-icon="User"
            autocomplete="username"
          />
        </el-form-item>

        <el-form-item prop="password">
          <el-input
            v-model="form.password"
            type="password"
            placeholder="请输入密码"
            :prefix-icon="Lock"
            show-password
            autocomplete="current-password"
          />
        </el-form-item>

        <el-form-item class="error-item" v-if="errorMsg">
          <span class="error-text">{{ errorMsg }}</span>
        </el-form-item>

        <el-form-item>
          <el-button type="primary" :loading="loading" class="login-btn" @click="handleLogin">
            {{ loading ? '登录中...' : '登 录' }}
          </el-button>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { User, Lock } from '@element-plus/icons-vue'
import type { FormInstance, FormRules } from 'element-plus'
import { useAuthStore } from '@/stores/auth'

const router = useRouter()
const authStore = useAuthStore()
const formRef = ref<FormInstance>()
const loading = ref(false)
const errorMsg = ref('')

const form = reactive({
  username: '',
  password: '',
})

const rules: FormRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
}

async function handleLogin() {
  if (!formRef.value) return
  errorMsg.value = ''
  try {
    await formRef.value.validate()
  } catch {
    return
  }

  loading.value = true
  try {
    await authStore.login(form.username, form.password)
    router.push('/dashboard')
  } catch (e: any) {
    errorMsg.value = e?.message || '登录失败，请检查用户名和密码'
  } finally {
    loading.value = false
  }
}
</script>

<style scoped lang="scss">
.login-container {
  height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: radial-gradient(ellipse at center, #3a3a3a 0%, #1a1a1a 70%);
}

.login-card {
  width: 420px;
  padding: 48px 40px 36px;
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 12px 48px rgba(0, 0, 0, 0.4);
}

.login-logo {
  text-align: center;
  margin-bottom: 36px;

  .logo-fire {
    font-size: 40px;
    display: block;
    margin-bottom: 8px;
  }

  .logo-text {
    font-size: 24px;
    color: #c0392b;
    margin: 0;
    font-weight: 700;
    letter-spacing: 2px;
  }

  .logo-subtitle {
    font-size: 13px;
    color: #999;
    margin-top: 6px;
    letter-spacing: 4px;
  }
}

.error-item {
  margin-bottom: 8px;
}

.error-text {
  color: #e74c3c;
  font-size: 13px;
}

.login-btn {
  width: 100%;
  height: 44px;
  font-size: 16px;
  letter-spacing: 4px;
  background-color: #c0392b;
  border-color: #c0392b;

  &:hover {
    background-color: #e74c3c;
    border-color: #e74c3c;
  }
}
</style>
