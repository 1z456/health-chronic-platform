<template>
  <el-card>
    <div style="margin-bottom:12px">
      <el-select v-model="diseaseType" placeholder="病种" style="width:160px; margin-right:8px" clearable>
        <el-option label="高血压" value="HYPERTENSION" />
        <el-option label="糖尿病" value="DIABETES" />
      </el-select>
      <el-button type="primary" @click="load">查询</el-button>
      <el-button type="success" @click="openDialog()">新增慢病档案</el-button>
    </div>
    <el-table :data="list" border>
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column prop="residentId" label="居民ID" width="90" />
      <el-table-column label="病种" width="100">
        <template #default="{ row }">
          {{ row.diseaseType === 'HYPERTENSION' ? '高血压' : row.diseaseType === 'DIABETES' ? '糖尿病' : row.diseaseType }}
        </template>
      </el-table-column>
      <el-table-column prop="diagnoseDate" label="确诊日期" />
      <el-table-column prop="stage" label="分级/分期" />
      <el-table-column prop="medication" label="用药情况" />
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

    <el-dialog v-model="dialogVisible" title="慢病档案">
      <el-form :model="form" label-width="90px">
        <el-form-item label="居民ID"><el-input v-model="form.residentId" /></el-form-item>
        <el-form-item label="病种">
          <el-select v-model="form.diseaseType" style="width:100%">
            <el-option label="高血压" value="HYPERTENSION" />
            <el-option label="糖尿病" value="DIABETES" />
          </el-select>
        </el-form-item>
        <el-form-item label="确诊日期"><el-date-picker v-model="form.diagnoseDate" type="date" value-format="YYYY-MM-DD" /></el-form-item>
        <el-form-item label="分级/分期"><el-input v-model="form.stage" /></el-form-item>
        <el-form-item label="用药情况"><el-input v-model="form.medication" type="textarea" /></el-form-item>
        <el-form-item label="备注"><el-input v-model="form.notes" type="textarea" /></el-form-item>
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
import { pageChronic, addChronic, updateChronic, deleteChronic } from '@/api/chronic'
import { ElMessage, ElMessageBox } from 'element-plus'

const list = ref([]), total = ref(0), pageNum = ref(1), pageSize = ref(10)
const diseaseType = ref('')
const dialogVisible = ref(false)
const form = reactive({ id: null, residentId: null, diseaseType: '', diagnoseDate: '', stage: '', medication: '', notes: '' })

const load = async () => {
  const res = await pageChronic({ pageNum: pageNum.value, pageSize: pageSize.value, diseaseType: diseaseType.value })
  list.value = res.records; total.value = res.total
}
const openDialog = (row) => {
  Object.assign(form, { id: null, residentId: null, diseaseType: '', diagnoseDate: '', stage: '', medication: '', notes: '' })
  if (row) Object.assign(form, row)
  dialogVisible.value = true
}
const onSave = async () => {
  form.id ? await updateChronic(form) : await addChronic(form)
  ElMessage.success('保存成功'); dialogVisible.value = false; load()
}
const onDelete = async (row) => {
  await ElMessageBox.confirm('确认删除？', '提示')
  await deleteChronic(row.id); ElMessage.success('已删除'); load()
}
onMounted(load)
</script>
