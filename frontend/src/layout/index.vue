<template>
  <el-container class="layout">
    <el-aside :width="appStore.sidebarCollapsed ? '64px' : '220px'" class="sidebar">
      <div class="logo" :class="{ collapsed: appStore.sidebarCollapsed }">
        <div class="logo-mark">
          <el-icon><FirstAidKit /></el-icon>
        </div>
        <div v-show="!appStore.sidebarCollapsed" class="logo-text">
          <div class="logo-title">社区健康管理</div>
          <div class="logo-sub">慢病干预平台</div>
        </div>
      </div>

      <el-scrollbar class="menu-scroll">
        <el-menu
          :default-active="activeMenu"
          :collapse="appStore.sidebarCollapsed"
          :collapse-transition="false"
          background-color="#0f2b33"
          text-color="#b9c8cd"
          active-text-color="#ffffff"
          router
          unique-opened
        >
          <SidebarItem v-for="menu in userStore.menus" :key="menu.id" :item="menu" />
        </el-menu>
        <div v-if="!userStore.menus.length" class="menu-empty">暂无可访问菜单</div>
      </el-scrollbar>
    </el-aside>

    <el-container class="body">
      <el-header class="header">
        <div class="header-left">
          <el-icon class="collapse-btn" @click="appStore.toggleSidebar()">
            <Expand v-if="appStore.sidebarCollapsed" />
            <Fold v-else />
          </el-icon>
          <el-breadcrumb separator="/">
            <el-breadcrumb-item :to="{ path: '/dashboard' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item>{{ route.meta?.title || '' }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>

        <div class="header-right">
          <el-tooltip content="待处置健康预警" placement="bottom">
            <div class="bell" @click="goAlerts">
              <el-badge :value="appStore.pendingAlerts" :hidden="!appStore.pendingAlerts" :max="99">
                <el-icon><Bell /></el-icon>
              </el-badge>
            </div>
          </el-tooltip>

          <el-dropdown trigger="click" @command="handleCommand">
            <div class="user-info">
              <el-avatar :size="30" class="avatar">{{ avatarText }}</el-avatar>
              <div class="user-meta">
                <div class="user-name">{{ userStore.displayName }}</div>
                <div class="user-role">{{ userStore.roleName }}</div>
              </div>
              <el-icon><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="password">
                  <el-icon><Lock /></el-icon>修改密码
                </el-dropdown-item>
                <el-dropdown-item command="logout" divided>
                  <el-icon><SwitchButton /></el-icon>退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <el-main class="main">
        <router-view v-slot="{ Component }">
          <transition name="fade" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </el-main>
    </el-container>

    <el-dialog v-model="passwordVisible" title="修改密码" width="420px" destroy-on-close>
      <el-form ref="passwordFormRef" :model="passwordForm" :rules="passwordRules" label-width="90px">
        <el-form-item label="原密码" prop="oldPassword">
          <el-input v-model="passwordForm.oldPassword" type="password" show-password placeholder="请输入原密码" />
        </el-form-item>
        <el-form-item label="新密码" prop="newPassword">
          <el-input v-model="passwordForm.newPassword" type="password" show-password placeholder="6-20 位" />
        </el-form-item>
        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input v-model="passwordForm.confirmPassword" type="password" show-password placeholder="请再次输入新密码" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="passwordVisible = false">取消</el-button>
        <el-button type="primary" :loading="passwordSubmitting" @click="submitPassword">确认修改</el-button>
      </template>
    </el-dialog>
  </el-container>
</template>

<script setup>
import { computed, onBeforeUnmount, onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import SidebarItem from './SidebarItem.vue'
import { useAppStore } from '@/stores/app'
import { useUserStore } from '@/stores/user'
import { changePassword } from '@/api/auth'
import { pendingAlertCount } from '@/api/alert'

const route = useRoute()
const router = useRouter()
const appStore = useAppStore()
const userStore = useUserStore()

const activeMenu = computed(() => route.meta?.activeMenu || route.path)
const avatarText = computed(() => (userStore.displayName || '医').slice(0, 1))

const passwordVisible = ref(false)
const passwordSubmitting = ref(false)
const passwordFormRef = ref()
const passwordForm = reactive({ oldPassword: '', newPassword: '', confirmPassword: '' })
const passwordRules = {
  oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度需为 6-20 位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== passwordForm.newPassword) callback(new Error('两次输入的密码不一致'))
        else callback()
      },
      trigger: 'blur'
    }
  ]
}

async function loadPending() {
  try {
    const res = await pendingAlertCount()
    appStore.setPendingAlerts(res.data)
  } catch (e) {
    // 未登录或接口异常时忽略
  }
}

let timer = null
onMounted(() => {
  loadPending()
  timer = setInterval(loadPending, 60000)
})
onBeforeUnmount(() => clearInterval(timer))

function goAlerts() {
  if (userStore.hasAccess('/alerts')) router.push('/alerts')
}

function handleCommand(command) {
  if (command === 'password') {
    passwordForm.oldPassword = ''
    passwordForm.newPassword = ''
    passwordForm.confirmPassword = ''
    passwordVisible.value = true
  } else if (command === 'logout') {
    ElMessageBox.confirm('确认退出当前账号？', '提示', { type: 'warning' }).then(async () => {
      await userStore.logout()
      router.push('/login')
    })
  }
}

async function submitPassword() {
  await passwordFormRef.value.validate()
  passwordSubmitting.value = true
  try {
    await changePassword({
      oldPassword: passwordForm.oldPassword,
      newPassword: passwordForm.newPassword
    })
    ElMessage.success('密码修改成功，请重新登录')
    passwordVisible.value = false
    await userStore.logout()
    router.push('/login')
  } finally {
    passwordSubmitting.value = false
  }
}
</script>

<style scoped>
.layout {
  height: 100vh;
}

.sidebar {
  background: var(--app-sidebar);
  transition: width 0.2s ease;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.logo {
  height: 68px;
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 0 16px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.07);
  flex-shrink: 0;
}

.logo.collapsed {
  justify-content: center;
  padding: 0;
}

.logo-mark {
  width: 34px;
  height: 34px;
  border-radius: 9px;
  background: linear-gradient(135deg, #1ebc95, #0f8869);
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 19px;
  flex-shrink: 0;
}

.logo-title {
  color: #fff;
  font-size: 15px;
  font-weight: 600;
  letter-spacing: 0.5px;
  line-height: 20px;
}

.logo-sub {
  color: #8fa6ad;
  font-size: 11px;
  letter-spacing: 2px;
  line-height: 16px;
}

.menu-scroll {
  flex: 1;
  padding-top: 8px;
}

.menu-scroll :deep(.el-menu) {
  border-right: none;
}

.menu-scroll :deep(.el-menu-item.is-active) {
  background: linear-gradient(90deg, rgba(20, 163, 127, 0.9), rgba(20, 163, 127, 0.45));
  font-weight: 600;
}

.menu-scroll :deep(.el-menu-item:hover),
.menu-scroll :deep(.el-sub-menu__title:hover) {
  background-color: rgba(255, 255, 255, 0.06);
}

.menu-empty {
  color: #6d858d;
  text-align: center;
  padding: 20px 0;
  font-size: 12px;
}

.body {
  min-width: 0;
}

.header {
  height: 60px;
  background: #fff;
  display: flex;
  align-items: center;
  justify-content: space-between;
  border-bottom: 1px solid #e9eef1;
  padding: 0 18px;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.collapse-btn {
  font-size: 19px;
  cursor: pointer;
  color: #55686f;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 20px;
}

.bell {
  cursor: pointer;
  font-size: 19px;
  color: #55686f;
  display: flex;
  align-items: center;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
}

.avatar {
  background: var(--el-color-primary);
  color: #fff;
  font-size: 13px;
}

.user-meta {
  line-height: 16px;
}

.user-name {
  font-size: 13px;
  font-weight: 600;
}

.user-role {
  font-size: 11px;
  color: #8a9aa1;
}

.main {
  padding: 0;
  background: var(--app-bg);
  overflow-y: auto;
}

.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.15s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>
