<template>
  <el-card>
    <div style="margin-bottom:12px">
      <el-select v-model="status" placeholder="状态" style="width:160px; margin-right:8px" clearable>
        <el-option label="待随访" value="PENDING" />
        <el-option label="已完成" value="DONE" />
        <el-option label="已逾期" value="OVERDUE" />
      </el-select>
      <el-button type="primary" @click="load">查询</el-button>
      <el-button type="success" @click="openDialog()">新建随访计划</el-button>
    </div>
    <el-table :data="list" border>
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column prop="residentId" label="居民ID" width="90" />
      <el-table-column prop="diseaseId" label="慢病档案ID" width="110" />
      <el-table-column prop="planDate" label="计划日期" />
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="row.status === 'DONE' ? 'success' : row.status === 'OVERDUE' ? 'danger' : 'warning'">
            {{ row.status === 'PENDING' ? '待随访' : row.status === 'DONE' ? '已完成' : '已逾期' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="content" label="随访内容" />
      <el-table-column label="操作" width="200">
        <template #default="{ row }">
          <el-button v-if="row.status === 'PENDING'" size="small" type="success" @click="onFinish(row)">完成</el-button>
          <el-button size="small" @click="openDialog(row)">编辑</el-button>
          <el-button size="small" type="danger" @click="onDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination style="margin-top:12px; justify-content:flex-end; display:flex"
      :total="total" :page-size="pageSize" :current-page="pageNum"
      @current-change="p => { pageNum = p; load() }" />

    <el-dialog v-model="dialogVisible" title="随访计划">
      <el-form :model="form" label-width="90px">
        <el-form-item label="居民ID"><el-input v-model="form.residentId" /></el-form-item>
        <el-form-item label="慢病档案ID"><el-input v-model="form.diseaseId" /></el-form-item>
        <el-form-item label="计划日期"><el-date-picker v-model="form.planDate" type="date" value-format="YYYY-MM-DD" /></el-form-item>
        <el-form-item label="随访内容"><el-input v-model="form.content" type="textarea" /></el-form-item>
        <el-form-item label="责任医生ID"><el-input v-model="form.doctorId" /></el-form-item>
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
import { pageFollowup, addFollowup, updateFollowup, finishFollowup, deleteFollowup } from '@/api/followup'
import { ElMessage, ElMessageBox } from 'element-plus'

const list = ref([]), total = ref(0), pageNum = ref(1), pageSize = ref(10)
const status = ref('')
const dialogVisible = ref(false)
const form = reactive({ id: null, residentId: null, diseaseId: null, planDate: '', content: '', doctorId: null })

const load = async () => {
  const res = await pageFollowup({ pageNum: pageNum.value, pageSize: pageSize.value, status: status.value })
  list.value = res.records; total.value = res.total
}
const openDialog = (row) => {
  Object.assign(form, { id: null, residentId: null, diseaseId: null, planDate: '', content: '', doctorId: null })
  if (row) Object.assign(form, row)
  dialogVisible.value = true
}
const onSave = async () => {
  form.id ? await updateFollowup(form) : await addFollowup(form)
  ElMessage.success('保存成功'); dialogVisible.value = false; load()
}
const onFinish = async (row) => {
  await finishFollowup(row.id); ElMessage.success('随访已完成'); load()
}
const onDelete = async (row) => {
  await ElMessageBox.confirm('确认删除？', '提示')
  await deleteFollowup(row.id); ElMessage.success('已删除'); load()
}
onMounted(load)
</script>
