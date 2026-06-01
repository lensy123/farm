<template>
  <div class="error-page">
    <div class="error-code">404</div>
    <div class="error-msg">页面不存在</div>
    <el-button type="primary" @click="$router.replace('/dashboard')">返回首页</el-button>
  </div>
</template>

<style scoped lang="scss">
.error-page {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 60vh;
  gap: 16px;
}

.error-code {
  font-size: 80px;
  font-weight: 700;
  color: #c0392b;
  line-height: 1;
}

.error-msg {
  font-size: 18px;
  color: #999;
}
</style>
