<template>
  <el-container style="height: 100%">
    <el-aside width="220px" style="background:#1f2d3d">
      <div style="color:#fff; padding:18px; font-size:16px; font-weight:bold">居民健康管理平台</div>
      <el-menu background-color="#1f2d3d" text-color="#fff" router>
        <el-menu-item index="/dashboard">数据看板</el-menu-item>
        <el-menu-item index="/residents">居民档案</el-menu-item>
        <el-menu-item index="/chronic">慢病管理</el-menu-item>
        <el-menu-item index="/followup">随访计划</el-menu-item>
        <el-menu-item index="/examination">体检数据</el-menu-item>
        <el-menu-item index="/system">系统管理</el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header style="background:#fff; border-bottom:1px solid #eee; display:flex; align-items:center; justify-content:space-between">
        <span>{{ $route.meta.title }}</span>
        <span>
          {{ user.realName }}（{{ user.role }}）
          <el-button size="small" @click="logout" style="margin-left:12px">退出登录</el-button>
        </span>
      </el-header>
      <el-main>
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'

const router = useRouter()
const user = reactive({ realName: '', role: '' })

onMounted(() => {
  const raw = localStorage.getItem('user')
  if (raw) Object.assign(user, JSON.parse(raw))
})

const logout = () => {
  localStorage.removeItem('token')
  localStorage.removeItem('user')
  router.push('/login')
}
</script>
