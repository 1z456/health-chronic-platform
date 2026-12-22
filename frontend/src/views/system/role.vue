<template>
  <div class="page">
    <div class="page-card">
      <div class="page-header">
        <div class="page-title">角色与权限<span class="page-subtitle">角色维护与菜单授权，决定登录后可见菜单</span></div>
        <el-button type="primary" :icon="Plus" @click="openCreate">新增角色</el-button>
      </div>

      <el-table v-loading="loading" :data="list" border stripe>
        <el-table-column prop="roleCode" label="角色编码" width="150" />
        <el-table-column prop="roleName" label="角色名称" width="180" />
        <el-table-column prop="remark" label="职责说明" min-width="240" show-overflow-tooltip />
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openAssign(row)">菜单授权</el-button>
            <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button link type="danger" :disabled="row.roleCode === 'ADMIN'" @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-dialog v-model="formVisible" :title="form.id ? '编辑角色' : '新增角色'" width="500px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="角色编码" prop="roleCode">
          <el-input v-model="form.roleCode" :disabled="!!form.id" placeholder="大写英文，如 NURSE" />
        </el-form-item>
        <el-form-item label="角色名称" prop="roleName">
          <el-input v-model="form.roleName" placeholder="如 社区护士" />
        </el-form-item>
        <el-form-item label="职责说明">
          <el-input v-model="form.remark" type="textarea" :rows="3" placeholder="描述该角色的职责范围" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="formVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submit">保存</el-button>
      </template>
    </el-dialog>

    <el-drawer v-model="assignVisible" :title="`菜单授权 · ${currentRole?.roleName || ''}`" size="440px">
      <div class="assign-tip">勾选后该角色登录可见对应菜单；目录节点会自动包含其下已勾选的子菜单。</div>
      <el-tree
        ref="treeRef"
        :data="menuTreeData"
        :props="{ label: 'menuName', children: 'children' }"
        node-key="id"
        show-checkbox
        default-expand-all
        class="menu-tree"
      />
      <template #footer>
        <el-button @click="assignVisible = false">取消</el-button>
        <el-button type="primary" :loading="assigning" @click="saveAssign">保存授权</el-button>
      </template>
    </el-drawer>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { listRoles, createRole, updateRole, deleteRole, menuTree, roleMenus, assignMenus } from '@/api/system'

const loading = ref(false)
const list = ref([])

const formVisible = ref(false)
const submitting = ref(false)
const formRef = ref(null)
const form = reactive({ id: '', roleCode: '', roleName: '', remark: '' })
const rules = {
  roleCode: [{ required: true, message: '请输入角色编码', trigger: 'blur' }],
  roleName: [{ required: true, message: '请输入角色名称', trigger: 'blur' }]
}

const assignVisible = ref(false)
const assigning = ref(false)
const treeRef = ref(null)
const menuTreeData = ref([])
const currentRole = ref(null)
const flatMenus = ref({})

async function load() {
  loading.value = true
  try {
    const res = await listRoles()
    list.value = res.data || []
  } finally {
    loading.value = false
  }
}

async function loadMenuTree() {
  const res = await menuTree()
  menuTreeData.value = res.data || []
  const map = {}
  const walk = (nodes) => {
    nodes.forEach((node) => {
      map[node.id] = node
      if (node.children?.length) walk(node.children)
    })
  }
  walk(menuTreeData.value)
  flatMenus.value = map
}

function parentChain(id, acc = []) {
  const node = flatMenus.value[id]
  if (!node || !node.parentId || !flatMenus.value[node.parentId]) return acc
  acc.push(node.parentId)
  return parentChain(node.parentId, acc)
}

function openCreate() {
  Object.assign(form, { id: '', roleCode: '', roleName: '', remark: '' })
  formVisible.value = true
}

function openEdit(row) {
  Object.assign(form, { ...row })
  formVisible.value = true
}

async function submit() {
  await formRef.value.validate()
  submitting.value = true
  try {
    if (form.id) {
      await updateRole(form.id, { ...form })
      ElMessage.success('保存成功')
    } else {
      await createRole({ ...form })
      ElMessage.success('角色创建成功')
    }
    formVisible.value = false
    load()
  } finally {
    submitting.value = false
  }
}

function remove(row) {
  ElMessageBox.confirm(`确认删除角色 ${row.roleName}？已使用该角色的账号将无法登录。`, '删除确认', { type: 'warning' })
    .then(async () => {
      await deleteRole(row.id)
      ElMessage.success('删除成功')
      load()
    })
    .catch(() => {})
}

async function openAssign(row) {
  currentRole.value = row
  if (!menuTreeData.value.length) await loadMenuTree()
  assignVisible.value = true
  const res = await roleMenus(row.id)
  const saved = res.data || []
  // 只回填叶子节点，父节点由组件自动半选，避免误勾选全部子项
  const leaves = saved.filter((id) => !(flatMenus.value[id]?.children?.length))
  treeRef.value?.setCheckedKeys(leaves, false)
}

async function saveAssign() {
  assigning.value = true
  try {
    const checked = treeRef.value?.getCheckedKeys(false) || []
    const leaves = checked.filter((id) => !(flatMenus.value[id]?.children?.length))
    const all = new Set(leaves)
    leaves.forEach((id) => parentChain(id).forEach((pid) => all.add(pid)))
    await assignMenus(currentRole.value.id, [...all])
    ElMessage.success('授权成功，相关账号重新登录后生效')
    assignVisible.value = false
  } finally {
    assigning.value = false
  }
}

onMounted(async () => {
  await loadMenuTree()
  load()
})
</script>

<style scoped>
.assign-tip {
  font-size: 12px;
  color: #8a9aa1;
  margin-bottom: 10px;
  line-height: 1.6;
}

.menu-tree {
  --el-tree-node-content-height: 34px;
}
</style>
