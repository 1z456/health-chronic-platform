<template>
  <div class="page">
    <div class="page-card">
      <div class="page-header">
        <div class="page-title">数据字典<span class="page-subtitle">系统下拉选项与业务枚举维护</span></div>
        <el-button type="primary" :icon="Plus" @click="openCreate">新增字典项</el-button>
      </div>

      <div class="search-bar">
        <el-select v-model="dictType" placeholder="字典类型" clearable filterable allow-create default-first-option style="width: 200px" @change="load">
          <el-option v-for="type in types" :key="type" :label="type" :value="type" />
        </el-select>
        <el-input v-model="keyword" placeholder="字典名称 / 编码" clearable style="width: 200px" @keyup.enter="load" />
        <el-button type="primary" :icon="Search" @click="load">查询</el-button>
        <el-button :icon="Refresh" @click="reset">重置</el-button>
      </div>

      <el-table v-loading="loading" :data="list" border stripe>
        <el-table-column prop="dictType" label="字典类型" width="160" />
        <el-table-column prop="dictCode" label="字典编码" width="140" />
        <el-table-column prop="dictName" label="字典名称" min-width="160" />
        <el-table-column prop="sort" label="排序" width="80" align="center" />
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">{{ row.status === 1 ? '启用' : '停用' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="140" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button link type="danger" @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-dialog v-model="formVisible" :title="form.id ? '编辑字典项' : '新增字典项'" width="480px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="字典类型" prop="dictType">
          <el-input v-model="form.dictType" placeholder="如 disease_type" />
        </el-form-item>
        <el-form-item label="字典编码" prop="dictCode">
          <el-input v-model="form.dictCode" placeholder="如 1 / HYPERTENSION" />
        </el-form-item>
        <el-form-item label="字典名称" prop="dictName">
          <el-input v-model="form.dictName" placeholder="显示文本" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sort" :min="0" :max="999" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :value="1">启用</el-radio>
            <el-radio :value="0">停用</el-radio>
          </el-radio-group>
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
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Refresh, Search } from '@element-plus/icons-vue'
import { listDicts, createDict, updateDict, deleteDict } from '@/api/system'

const loading = ref(false)
const allList = ref([])
const dictType = ref('')
const keyword = ref('')

const types = computed(() => [...new Set(allList.value.map((item) => item.dictType))])
const list = computed(() =>
  allList.value.filter((item) => {
    const okType = !dictType.value || item.dictType === dictType.value
    const kw = keyword.value.trim()
    const okKw = !kw || item.dictName.includes(kw) || item.dictCode.includes(kw)
    return okType && okKw
  })
)

const formVisible = ref(false)
const submitting = ref(false)
const formRef = ref(null)
const form = reactive({ id: '', dictType: '', dictCode: '', dictName: '', sort: 0, status: 1 })
const rules = {
  dictType: [{ required: true, message: '请输入字典类型', trigger: 'blur' }],
  dictCode: [{ required: true, message: '请输入字典编码', trigger: 'blur' }],
  dictName: [{ required: true, message: '请输入字典名称', trigger: 'blur' }]
}

async function load() {
  loading.value = true
  try {
    const res = await listDicts(dictType.value || undefined)
    if (dictType.value) {
      // 指定类型时后端只返回该类型，需要与已有全量合并，保证类型下拉完整
      const others = allList.value.filter((item) => item.dictType !== dictType.value)
      allList.value = [...others, ...(res.data || [])]
    } else {
      allList.value = res.data || []
    }
  } finally {
    loading.value = false
  }
}

function reset() {
  dictType.value = ''
  keyword.value = ''
  load()
}

function openCreate() {
  Object.assign(form, { id: '', dictType: dictType.value || '', dictCode: '', dictName: '', sort: 0, status: 1 })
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
      await updateDict(form.id, { ...form })
      ElMessage.success('保存成功')
    } else {
      await createDict({ ...form })
      ElMessage.success('新增成功')
    }
    formVisible.value = false
    dictType.value = ''
    load()
  } finally {
    submitting.value = false
  }
}

function remove(row) {
  ElMessageBox.confirm(`确认删除字典项「${row.dictName}」？`, '删除确认', { type: 'warning' })
    .then(async () => {
      await deleteDict(row.id)
      ElMessage.success('删除成功')
      load()
    })
    .catch(() => {})
}

onMounted(load)
</script>
