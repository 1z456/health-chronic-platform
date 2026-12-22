<template>
  <div class="page">
    <el-alert type="info" :closable="false" show-icon class="sys-tip" title="系统管理仅管理员可见。新建用户默认密码 123456，首次登录后请提醒用户修改密码。" />

    <div class="page-card">
      <div class="page-header">
        <div class="page-title">用户管理<span class="page-subtitle">账号、角色与启停状态</span></div>
        <el-button type="primary" :icon="Plus" @click="openCreate">新增用户</el-button>
      </div>

      <div class="search-bar">
        <el-input v-model="query.keyword" placeholder="账号 / 姓名" clearable @keyup.enter="search" />
        <el-select v-model="query.roleCode" placeholder="角色" clearable style="width: 150px">
          <el-option v-for="role in roles" :key="role.roleCode" :label="role.roleName" :value="role.roleCode" />
        </el-select>
        <el-select v-model="query.status" placeholder="状态" clearable style="width: 120px">
          <el-option label="启用" :value="1" />
          <el-option label="停用" :value="0" />
        </el-select>
        <el-button type="primary" :icon="Search" @click="search">查询</el-button>
        <el-button :icon="Refresh" @click="reset">重置</el-button>
      </div>

      <el-table v-loading="loading" :data="list" border stripe>
        <el-table-column prop="username" label="账号" width="130" />
        <el-table-column prop="realName" label="姓名" width="110" />
        <el-table-column prop="roleName" label="角色" width="140">
          <template #default="{ row }">
            <el-tag size="small" :type="row.roleCode === 'ADMIN' ? 'danger' : 'primary'" effect="plain">{{ row.roleName }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="phone" label="手机号" width="130" />
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-switch
              :model-value="row.status === 1"
              :disabled="row.username === 'admin'"
              @change="(val) => toggleStatus(row, val)"
            />
          </template>
        </el-table-column>
        <el-table-column label="最近登录" width="160">
          <template #default="{ row }">{{ formatDate(row.lastLoginTime, true) }}</template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" min-width="140" show-overflow-tooltip />
        <el-table-column label="操作" width="190" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button link type="warning" @click="resetPwd(row)">重置密码</el-button>
            <el-button link type="danger" :disabled="row.username === 'admin'" @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pager">
        <el-pagination
          v-model:current-page="query.current"
          v-model:page-size="query.size"
          :total="total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="load"
          @current-change="load"
        />
      </div>
    </div>

    <el-dialog v-model="formVisible" :title="form.id ? '编辑用户' : '新增用户'" width="520px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="账号" prop="username">
          <el-input v-model="form.username" :disabled="!!form.id" placeholder="登录账号，如 doctor02" />
        </el-form-item>
        <el-form-item label="姓名" prop="realName">
          <el-input v-model="form.realName" placeholder="真实姓名" />
        </el-form-item>
        <el-form-item label="角色" prop="roleCode">
          <el-select v-model="form.roleCode" placeholder="请选择角色" style="width: 100%">
            <el-option v-for="role in roles" :key="role.roleCode" :label="`${role.roleName}（${role.roleCode}）`" :value="role.roleCode" />
          </el-select>
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="form.phone" placeholder="选填" maxlength="11" />
        </el-form-item>
        <el-form-item v-if="!form.id" label="初始密码">
          <el-input v-model="form.password" placeholder="留空则默认 123456" show-password />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :value="1">启用</el-radio>
            <el-radio :value="0">停用</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" :rows="2" placeholder="选填" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="formVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Refresh, Search } from '@element-plus/icons-vue'
import { pageUsers, createUser, updateUser, changeUserStatus, resetUserPassword, deleteUser, listRoles } from '@/api/system'
import { formatDate } from '@/utils/format'

const loading = ref(false)
const list = ref([])
const total = ref(0)
const roles = ref([])
const query = reactive({ current: 1, size: 10, keyword: '', roleCode: '', status: '' })

const formVisible = ref(false)
const submitting = ref(false)
const formRef = ref(null)
const form = reactive({ id: '', username: '', realName: '', roleCode: '', phone: '', password: '', status: 1, remark: '' })
const rules = {
  username: [{ required: true, message: '请输入登录账号', trigger: 'blur' }],
  realName: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  roleCode: [{ required: true, message: '请选择角色', trigger: 'change' }]
}

async function load() {
  loading.value = true
  try {
    const res = await pageUsers({
      current: query.current,
      size: query.size,
      keyword: query.keyword || undefined,
      roleCode: query.roleCode || undefined,
      status: query.status === '' ? undefined : query.status
    })
    list.value = res.data.records || []
    total.value = Number(res.data.total || 0)
  } finally {
    loading.value = false
  }
}

async function loadRoles() {
  const res = await listRoles()
  roles.value = res.data || []
}

function search() {
  query.current = 1
  load()
}

function reset() {
  Object.assign(query, { keyword: '', roleCode: '', status: '', current: 1 })
  load()
}

function openCreate() {
  Object.assign(form, { id: '', username: '', realName: '', roleCode: '', phone: '', password: '', status: 1, remark: '' })
  formVisible.value = true
}

function openEdit(row) {
  Object.assign(form, { ...row, password: '' })
  formVisible.value = true
}

async function submit() {
  await formRef.value.validate()
  submitting.value = true
  try {
    if (form.id) {
      await updateUser(form.id, { ...form })
      ElMessage.success('保存成功')
    } else {
      await createUser({ ...form })
      ElMessage.success('用户创建成功')
    }
    formVisible.value = false
    load()
  } finally {
    submitting.value = false
  }
}

async function toggleStatus(row, val) {
  try {
    await changeUserStatus(row.id, val ? 1 : 0)
    ElMessage.success(val ? '账号已启用' : '账号已停用')
    load()
  } catch (e) {
    load()
  }
}

function resetPwd(row) {
  ElMessageBox.confirm(`确认将 ${row.realName} 的密码重置为 123456？`, '重置密码', { type: 'warning' })
    .then(async () => {
      await resetUserPassword(row.id)
      ElMessage.success('密码已重置为 123456')
    })
    .catch(() => {})
}

function remove(row) {
  ElMessageBox.confirm(`确认删除用户 ${row.realName}（${row.username}）？`, '删除确认', { type: 'warning' })
    .then(async () => {
      await deleteUser(row.id)
      ElMessage.success('删除成功')
      load()
    })
    .catch(() => {})
}

onMounted(() => {
  loadRoles()
  load()
})
</script>

<style scoped>
.sys-tip {
  margin-bottom: 14px;
}
</style>
