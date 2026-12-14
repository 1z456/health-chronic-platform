<template>
  <el-card>
    <div style="margin-bottom:12px">
      <el-input v-model="residentId" placeholder="居民ID" style="width:180px; margin-right:8px" />
      <el-button type="primary" @click="load">查询</el-button>
      <el-button type="success" @click="openDialog()">新增测量记录</el-button>
    </div>
    <el-table :data="list" border>
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column prop="residentId" label="居民ID" width="90" />
      <el-table-column prop="examDate" label="测量日期" />
      <el-table-column prop="height" label="身高(cm)" />
      <el-table-column prop="weight" label="体重(kg)" />
      <el-table-column prop="systolic" label="收缩压" />
      <el-table-column prop="diastolic" label="舒张压" />
      <el-table-column prop="bloodSugar" label="空腹血糖" />
      <el-table-column prop="bmi" label="BMI" />
      <el-table-column label="操作" width="160">
        <template #default="{ row }">
          <el-button size="small" @click="openDialog(row)">编辑</el-button>
          <el-button size="small" type="danger" @click="onDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination style="margin-top:12px; justify-content:flex-end; display:flex"
      :total="total" :page-size="pageSize" :current-page="pageNum"
      @current-change="p => { pageNum = p; load() }" />

    <el-dialog v-model="dialogVisible" title="体检/测量记录">
      <el-form :model="form" label-width="90px">
        <el-form-item label="居民ID"><el-input v-model="form.residentId" /></el-form-item>
        <el-form-item label="测量日期"><el-date-picker v-model="form.examDate" type="date" value-format="YYYY-MM-DD" /></el-form-item>
        <el-form-item label="身高cm"><el-input v-model="form.height" type="number" /></el-form-item>
        <el-form-item label="体重kg"><el-input v-model="form.weight" type="number" /></el-form-item>
        <el-form-item label="收缩压"><el-input v-model="form.systolic" type="number" /></el-form-item>
        <el-form-item label="舒张压"><el-input v-model="form.diastolic" type="number" /></el-form-item>
        <el-form-item label="空腹血糖"><el-input v-model="form.bloodSugar" type="number" /></el-form-item>
        <el-form-item label="备注"><el-input v-model="form.remark" type="textarea" /></el-form-item>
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
import { pageExam, addExam, updateExam, deleteExam } from '@/api/examination'
import { ElMessage, ElMessageBox } from 'element-plus'

const list = ref([]), total = ref(0), pageNum = ref(1), pageSize = ref(10)
const residentId = ref('')
const dialogVisible = ref(false)
const form = reactive({ id: null, residentId: null, examDate: '', height: null, weight: null, systolic: null, diastolic: null, bloodSugar: null, remark: '' })

const load = async () => {
  const res = await pageExam({ pageNum: pageNum.value, pageSize: pageSize.value, residentId: residentId.value || null })
  list.value = res.records; total.value = res.total
}
const openDialog = (row) => {
  Object.assign(form, { id: null, residentId: null, examDate: '', height: null, weight: null, systolic: null, diastolic: null, bloodSugar: null, remark: '' })
  if (row) Object.assign(form, row)
  dialogVisible.value = true
}
const onSave = async () => {
  form.id ? await updateExam(form) : await addExam(form)
  ElMessage.success('保存成功'); dialogVisible.value = false; load()
}
const onDelete = async (row) => {
  await ElMessageBox.confirm('确认删除？', '提示')
  await deleteExam(row.id); ElMessage.success('已删除'); load()
}
onMounted(load)
</script>
