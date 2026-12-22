<template>
  <div class="login-page">
    <div class="login-panel">
      <div class="brand">
        <div class="brand-logo">
          <el-icon><FirstAidKit /></el-icon>
        </div>
        <h1>居民健康管理与慢病干预平台</h1>
        <p class="brand-sub">社区卫生服务中心 · 建档 · 体检 · 随访 · 干预 全流程闭环管理</p>

        <div class="feature-list">
          <div class="feature-item">
            <el-icon><FolderOpened /></el-icon>
            <div>
              <strong>居民电子健康档案</strong>
              <span>档案编号自动生成，多条件组合检索</span>
            </div>
          </div>
          <div class="feature-item">
            <el-icon><TrendCharts /></el-icon>
            <div>
              <strong>体检数据与异常预警</strong>
              <span>指标结构化录入，超标自动分级预警</span>
            </div>
          </div>
          <div class="feature-item">
            <el-icon><Calendar /></el-icon>
            <div>
              <strong>慢病随访闭环</strong>
              <span>计划到期提醒，随访与干预全程留痕</span>
            </div>
          </div>
        </div>

        <div class="brand-footer">社区卫生服务中心信息化平台 · V1.0</div>
      </div>

      <div class="login-form-wrap">
        <div class="form-head">
          <h2>账号登录</h2>
          <p>请使用社区健康管理系统账号登录</p>
        </div>

        <el-form ref="formRef" :model="form" :rules="rules" size="large" @keyup.enter="submit">
          <el-form-item prop="username">
            <el-input v-model="form.username" placeholder="请输入账号" :prefix-icon="User" clearable />
          </el-form-item>
          <el-form-item prop="password">
            <el-input
              v-model="form.password"
              type="password"
              placeholder="请输入密码"
              :prefix-icon="Lock"
              show-password
            />
          </el-form-item>

          <el-button type="primary" class="submit-btn" :loading="loading" @click="submit">登 录</el-button>
        </el-form>

        <el-divider>演示账号（密码均为 123456）</el-divider>
        <div class="demo-accounts">
          <div v-for="account in demoAccounts" :key="account.username" class="demo-item" @click="fill(account)">
            <span class="demo-role">{{ account.role }}</span>
            <span class="demo-name">{{ account.username }}</span>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const formRef = ref()
const loading = ref(false)
const form = reactive({ username: 'admin', password: '123456' })

const rules = {
  username: [{ required: true, message: '请输入账号', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const demoAccounts = [
  { role: '系统管理员', username: 'admin' },
  { role: '社区医生', username: 'doctor' },
  { role: '慢病专员', username: 'manager' },
  { role: '统计人员', username: 'statistic' }
]

function fill(account) {
  form.username = account.username
  form.password = '123456'
}

async function submit() {
  await formRef.value.validate()
  loading.value = true
  try {
    await userStore.login({ username: form.username, password: form.password })
    ElMessage.success(`欢迎回来，${userStore.displayName}`)
    router.push(route.query.redirect || '/dashboard')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  background: radial-gradient(circle at 20% 20%, #e6f7f1 0%, #f4f7f9 45%, #eef4f6 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 30px;
}

.login-panel {
  width: 1080px;
  max-width: 100%;
  min-height: 600px;
  background: #fff;
  border-radius: 18px;
  box-shadow: 0 24px 60px rgba(15, 43, 51, 0.14);
  display: grid;
  grid-template-columns: 1.15fr 1fr;
  overflow: hidden;
}

.brand {
  background: linear-gradient(150deg, #0f2b33 0%, #0d3f3a 55%, #106e58 100%);
  color: #fff;
  padding: 52px 46px;
  position: relative;
  display: flex;
  flex-direction: column;
}

.brand::after {
  content: '';
  position: absolute;
  right: -90px;
  bottom: -120px;
  width: 320px;
  height: 320px;
  border-radius: 50%;
  background: rgba(30, 188, 149, 0.18);
}

.brand-logo {
  width: 52px;
  height: 52px;
  border-radius: 14px;
  background: rgba(30, 188, 149, 0.25);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28px;
  color: #5fe0bd;
  margin-bottom: 20px;
}

.brand h1 {
  font-size: 26px;
  line-height: 38px;
  margin: 0 0 10px;
  letter-spacing: 1px;
}

.brand-sub {
  font-size: 13px;
  color: #a7c3c8;
  line-height: 22px;
  margin: 0;
}

.feature-list {
  margin-top: 38px;
  display: flex;
  flex-direction: column;
  gap: 20px;
  position: relative;
  z-index: 1;
}

.feature-item {
  display: flex;
  gap: 12px;
  align-items: flex-start;
}

.feature-item .el-icon {
  width: 34px;
  height: 34px;
  border-radius: 10px;
  background: rgba(255, 255, 255, 0.08);
  display: flex;
  align-items: center;
  justify-content: center;
  color: #5fe0bd;
  font-size: 17px;
  flex-shrink: 0;
}

.feature-item strong {
  display: block;
  font-size: 14px;
  margin-bottom: 2px;
}

.feature-item span {
  font-size: 12px;
  color: #9fb9bf;
}

.brand-footer {
  margin-top: auto;
  font-size: 12px;
  color: #6d8c93;
  padding-top: 30px;
}

.login-form-wrap {
  padding: 62px 54px;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.form-head h2 {
  font-size: 24px;
  margin: 0 0 6px;
}

.form-head p {
  color: var(--app-text-secondary);
  font-size: 13px;
  margin: 0 0 30px;
}

.submit-btn {
  width: 100%;
  height: 44px;
  font-size: 15px;
  letter-spacing: 4px;
  margin-top: 4px;
}

.demo-accounts {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 8px;
}

.demo-item {
  border: 1px solid #e5ecef;
  border-radius: 8px;
  padding: 8px 10px;
  cursor: pointer;
  display: flex;
  justify-content: space-between;
  font-size: 12px;
  transition: all 0.15s;
}

.demo-item:hover {
  border-color: var(--el-color-primary);
  background: var(--el-color-primary-light-9);
}

.demo-role {
  color: #5d7078;
}

.demo-name {
  color: var(--el-color-primary);
  font-weight: 600;
}

@media (max-width: 900px) {
  .login-panel {
    grid-template-columns: 1fr;
  }
  .brand {
    display: none;
  }
  .login-form-wrap {
    padding: 40px 28px;
  }
}
</style>
