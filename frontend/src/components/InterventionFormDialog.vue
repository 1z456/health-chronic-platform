<template>
  <el-dialog
    :model-value="modelValue"
    title="记录干预措施"
    width="560px"
    destroy-on-close
    @update:model-value="(val) => emit('update:modelValue', val)"
  >
    <el-form ref="formRef" :model="form" :rules="rules" label-width="96px">
      <el-form-item label="居民" prop="residentId">
        <ResidentSelect v-model="form.residentId" :disabled="!!residentId" />
      </el-form-item>
      <el-form-item label="干预类型" prop="interventionType">
        <el-select v-model="form.interventionType" style="width: 100%">
          <el-option v-for="item in INTERVENTION_TYPE_OPTIONS" :key="item" :label="item" :value="item" />
        </el-select>
      </el-form-item>
      <el-form-item label="干预日期" prop="interventionDate">
        <el-date-picker v-model="form.interventionDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
      </el-form-item>
      <el-form-item label="干预内容" prop="content">
        <el-input v-model="form.content" type="textarea" :rows="3" placeholder="用药调整、饮食运动处方、转诊建议等" />
      </el-form-item>
      <el-form-item label="干预效果">
        <el-input v-model="form.effect" type="textarea" :rows="2" placeholder="本次干预后的指标变化或反馈" />
      </el-form-item>
      <el-form-item label="干预医生">
        <el-input v-model="form.doctorName" placeholder="默认当前登录医生" />
      </el-form-item>
    </el-form>

    <template #footer>
      <el-button @click="emit('update:modelValue', false)">取消</el-button>
      <el-button type="primary" :loading="saving" @click="submit">保存</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { reactive, ref, watch } from 'vue'
import { ElMessage } from 'element-plus'
import ResidentSelect from './ResidentSelect.vue'
import { createIntervention } from '@/api/followup'
import { INTERVENTION_TYPE_OPTIONS } from '@/utils/options'

const props = defineProps({
  modelValue: Boolean,
  residentId: { type: String, default: '' },
  followupId: { type: String, default: '' }
})
const emit = defineEmits(['update:modelValue', 'saved'])

const formRef = ref()
const saving = ref(false)

const emptyForm = () => ({
  residentId: props.residentId,
  followupId: props.followupId || null,
  interventionType: '用药调整',
  interventionDate: new Date().toISOString().slice(0, 10),
  content: '',
  effect: '',
  doctorName: ''
})
const form = reactive(emptyForm())

const rules = {
  residentId: [{ required: true, message: '请选择居民', trigger: 'change' }],
  interventionType: [{ required: true, message: '请选择干预类型', trigger: 'change' }],
  content: [{ required: true, message: '请填写干预内容', trigger: 'blur' }]
}

watch(
  () => props.modelValue,
  (visible) => {
    if (visible) Object.assign(form, emptyForm())
  }
)

async function submit() {
  await formRef.value.validate()
  saving.value = true
  try {
    await createIntervention(form)
    ElMessage.success('干预措施已记录')
    emit('update:modelValue', false)
    emit('saved')
  } finally {
    saving.value = false
  }
}
</script>
