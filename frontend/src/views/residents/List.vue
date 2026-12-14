<template>
  <el-card>
    <div style="margin-bottom:12px">
      <el-input v-model="keyword" placeholder="姓名/身份证/手机号" style="width:240px" @clear="load" @keyup.enter="load" />
      <el-button type="primary" style="margin-left:8px" @click="load">查询</el-button>
      <el-button type="success" @click="dialogVisible = true">新增居民</el-button>
    </div>
    <el-table :data="list" border>
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column prop="name" label="姓名" />
      <el-table-column prop="gender" label="性别" width="80" />
      <el-table-column prop="idCard" label="身份证" />
      <el-table-column prop="phone" label="手机号" />
      <el-table-column prop="address" label="住址" />
      <el-table-column label="操作" width="160">
        <template #default="{ row }">
          <el-button size="small" @click="onEdit(row)">编辑</el-button>
          <el-button size="small" type="danger" @click="onDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination
      style="margin-top:12px; justify-content:flex-end; display:flex"
      :total="total" :page-size="pageSize" :current-page="pageNum"
      @current-change="p => { pageNum = p; load() }" />

    <el-dialog v-model="dialogVisible" title="居民信息">
      <el-form :model="form" label-width="80px">
        <el-form-item label="姓名"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="身份证"><el-input v-model="form.idCard" /></el-form-item>
        <el-form-item label="性别"><el-input v-model="form.gender" /></el-form-item>
        <el-form-item label="手机号"><el-input v-model="form.phone" /></el-form-item>
        <el-form-item label="住址"><el-input v-model="form.address" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="onSave">保存</el-button>
      </template>
    </el-dialog>
  </el-card>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { pageResident, addResident, updateResident, deleteResident } from '@/api/resident'
import { ElMessage, ElMessageBox } from 'element-plus'

const list = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const keyword = ref('')
const dialogVisible = ref(false)
const form = reactive({ id: null, name: '', idCard: '', gender: '', phone: '', address: '' })

const load = async () => {
  const res = await pageResident({ pageNum: pageNum.value, pageSize: pageSize.value, keyword: keyword.value })
  list.value = res.records
  total.value = res.total
}

const onSave = async () => {
  form.id ? await updateResident(form) : await addResident(form)
  ElMessage.success('保存成功')
  dialogVisible.value = false
  load()
}

const onEdit = (row) => Object.assign(form, row)
const onDelete = async (row) => {
  await ElMessageBox.confirm('确认删除该居民档案？', '提示')
  await deleteResident(row.id)
  ElMessage.success('已删除')
  load()
}

onMounted(load)
</script>
