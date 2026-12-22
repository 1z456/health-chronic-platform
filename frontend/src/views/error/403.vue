<template>
  <div class="error-page">
    <div class="code">403</div>
    <h2>无权访问该页面</h2>
    <p>当前角色未被授予该菜单权限，请联系系统管理员在「角色管理」中授权。</p>
    <div class="actions">
      <el-button type="primary" @click="$router.push('/dashboard')">返回看板</el-button>
      <el-button @click="$router.back()">返回上一页</el-button>
    </div>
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
}
.actions {
  margin-top: 16px;
  display: flex;
  gap: 10px;
}
</style>
