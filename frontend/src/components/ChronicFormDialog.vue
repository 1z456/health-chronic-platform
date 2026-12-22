<template>
  <el-dialog
    :model-value="modelValue"
    :title="form.id ? '编辑慢病档案' : '慢病建档'"
    width="560px"
    destroy-on-close
    @update:model-value="(val) => emit('update:modelValue', val)"
  >
    <el-form ref="formRef" :model="form" :rules="rules" label-width="96px">
      <el-form-item label="居民" prop="residentId">
        <ResidentSelect v-model="form.residentId" :disabled="!!residentId" @change="onResidentChange" />
      </el-form-item>
      <el-form-item label="病种" prop="diseaseType">
        <el-select v-model="form.diseaseType" style="width: 100%" @change="onDiseaseChange">
          <el-option v-for="item in DISEASE_OPTIONS" :key="item.value" :label="item.label" :value="item.value" />
        </el-select>
      </el-form-item>
      <el-form-item label="分级分期">
        <el-select v-model="form.grade" style="width: 100%">
          <el-option v-for="item in grades" :key="item" :label="item" :value="item" />
        </el-select>
      </el-form-item>
      <el-form-item label="确诊日期">
        <el-date-picker v-model="form.diagnoseDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
      </el-form-item>
      <el-form-item label="管理状态">
        <el-select v-model="form.manageStatus" style="width: 100%">
          <el-option v-for="item in MANAGE_STATUS_OPTIONS" :key="item" :label="item" :value="item" />
        </el-select>
      </el-form-item>
      <el-form-item label="责任医生">
        <el-input v-model="form.doctorName" placeholder="填写责任医生姓名" />
      </el-form-item>
      <el-form-item label="备注">
        <el-input v-model="form.remark" type="textarea" :rows="2" />
      </el-form-item>
    </el-form>

    <template #footer>
      <el-button @click="emit('update:modelValue', false)">取消</el-button>
      <el-button type="primary" :loading="saving" @click="submit">保存</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { computed, reactive, ref, watch } from 'vue'
import { ElMessage } from 'element-plus'
import ResidentSelect from './ResidentSelect.vue'
import { createChronic, updateChronic } from '@/api/chronic'
import { DISEASE_OPTIONS, HYPERTENSION_GRADES, DIABETES_GRADES, MANAGE_STATUS_OPTIONS } from '@/utils/options'

const props = defineProps({
  modelValue: Boolean,
  chronic: { type: Object, default: null },
  residentId: { type: String, default: '' }
})
const emit = defineEmits(['update:modelValue', 'saved'])

const formRef = ref()
const saving = ref(false)
const residentName = ref('')

const emptyForm = () => ({
  id: null,
  residentId: props.residentId,
  diseaseType: '高血压',
  grade: HYPERTENSION_GRADES[1],
  diagnoseDate: new Date().toISOString().slice(0, 10),
  manageStatus: '管理中',
  doctorName: '',
  remark: ''
})
const form = reactive(emptyForm())

const grades = computed(() => (form.diseaseType === '糖尿病' ? DIABETES_GRADES : HYPERTENSION_GRADES))

const rules = {
  residentId: [{ required: true, message: '请选择居民', trigger: 'change' }],
  diseaseType: [{ required: true, message: '请选择病种', trigger: 'change' }]
}

watch(
  () => props.modelValue,
  (visible) => {
    if (!visible) return
    Object.assign(form, emptyForm(), props.chronic || {})
    form.residentId = props.residentId || props.chronic?.residentId || ''
    residentName.value = props.chronic?.residentName || ''
  }
)

function onDiseaseChange() {
  form.grade = grades.value[0]
}

function onResidentChange(item) {
  residentName.value = item?.name || ''
}

async function submit() {
  await formRef.value.validate()
  saving.value = true
  try {
    if (form.id) {
      await updateChronic(form.id, form)
      ElMessage.success('慢病档案已更新')
    } else {
      await createChronic(form)
      ElMessage.success('慢病建档成功，可继续制定随访计划')
    }
    emit('update:modelValue', false)
    emit('saved')
  } finally {
    saving.value = false
  }
}
</script>
