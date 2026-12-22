<template>
  <div class="error-page">
    <div class="code">404</div>
    <h2>页面不存在</h2>
    <p>访问的地址不存在或已被移除，请检查链接是否正确。</p>
    <el-button type="primary" @click="$router.push('/dashboard')">返回看板</el-button>
  </div>
</template>

<style scoped>
.error-page {
  height: 100vh;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 8px;
  background: var(--app-bg);
}
.code {
  font-size: 86px;
  font-weight: 800;
  color: var(--el-color-primary);
  letter-spacing: 4px;
}
h2 {
  margin: 0;
  font-size: 20px;
}
p {
  color: var(--app-text-secondary);
  font-size: 13px;
  margin-bottom: 12px;
}
</style>
