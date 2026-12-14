<template>
  <div style="height:100vh; display:flex; align-items:center; justify-content:center; background:#f0f2f5">
    <el-card style="width:380px">
      <h2 style="text-align:center">居民健康管理与慢病干预平台</h2>
      <el-form :model="form" @submit.prevent>
        <el-form-item label="账号">
          <el-input v-model="form.username" placeholder="请输入账号" />
        </el-form-item>
        <el-form-item label="密码">
          <el-input v-model="form.password" type="password" placeholder="请输入密码" @keyup.enter="onLogin" />
        </el-form-item>
        <el-button type="primary" style="width:100%" @click="onLogin">登 录</el-button>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { reactive } from 'vue'
import { useRouter } from 'vue-router'
import { login } from '@/api/auth'
import { ElMessage } from 'element-plus'

const router = useRouter()
const form = reactive({ username: 'admin', password: '' })

const onLogin = async () => {
  try {
    const res = await login(form)
    localStorage.setItem('token', res.token)
    localStorage.setItem('user', JSON.stringify({ realName: res.realName, role: res.role }))
    ElMessage.success('登录成功')
    router.push('/dashboard')
  } catch (e) { /* 拦截器已提示 */ }
}
</script>
