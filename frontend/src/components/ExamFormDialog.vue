<template>
  <el-dialog
    :model-value="modelValue"
    :title="form.id ? '编辑体检记录' : '录入体检数据'"
    width="820px"
    destroy-on-close
    @update:model-value="(val) => emit('update:modelValue', val)"
  >
    <div v-if="residentName" class="resident-tip">
      本次体检居民：<strong>{{ residentName }}</strong>
    </div>

    <el-form ref="formRef" :model="form" :rules="rules" label-width="110px">
      <el-form-item v-if="!residentId" label="居民" prop="residentId">
        <ResidentSelect v-model="form.residentId" />
      </el-form-item>
      <el-row :gutter="16">
        <el-col :span="8">
          <el-form-item label="体检日期" prop="examDate">
            <el-date-picker v-model="form.examDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item label="体检类型" prop="examType">
            <el-select v-model="form.examType" style="width: 100%">
              <el-option label="体检" value="体检" />
              <el-option label="门诊" value="门诊" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item label="体检医生">
            <el-input v-model="form.examiner" placeholder="填写体检医生姓名" />
          </el-form-item>
        </el-col>

        <el-col :span="8">
          <el-form-item label="身高(cm)">
            <el-input-number v-model="form.height" :min="50" :max="250" :precision="1" controls-position="right" style="width: 100%" />
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item label="体重(kg)">
            <el-input-number v-model="form.weight" :min="10" :max="200" :precision="1" controls-position="right" style="width: 100%" />
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item label="BMI">
            <el-input :model-value="bmi" disabled placeholder="自动计算" />
          </el-form-item>
        </el-col>

        <el-col :span="8">
          <el-form-item label="收缩压">
            <el-input-number v-model="form.sbp" :min="50" :max="260" controls-position="right" style="width: 100%" />
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item label="舒张压">
            <el-input-number v-model="form.dbp" :min="30" :max="160" controls-position="right" style="width: 100%" />
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item label="空腹血糖">
            <el-input-number v-model="form.fbg" :min="0" :max="40" :precision="1" :step="0.1" controls-position="right" style="width: 100%" />
          </el-form-item>
        </el-col>

        <el-col :span="8">
          <el-form-item label="糖化血红蛋白">
            <el-input-number v-model="form.hba1c" :min="0" :max="20" :precision="1" :step="0.1" controls-position="right" style="width: 100%" />
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item label="总胆固醇">
            <el-input-number v-model="form.tc" :min="0" :max="20" :precision="2" :step="0.1" controls-position="right" style="width: 100%" />
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item label="甘油三酯">
            <el-input-number v-model="form.tg" :min="0" :max="20" :precision="2" :step="0.1" controls-position="right" style="width: 100%" />
          </el-form-item>
        </el-col>

        <el-col :span="8">
          <el-form-item label="高密度脂蛋白">
            <el-input-number v-model="form.hdl" :min="0" :max="10" :precision="2" :step="0.1" controls-position="right" style="width: 100%" />
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item label="低密度脂蛋白">
            <el-input-number v-model="form.ldl" :min="0" :max="10" :precision="2" :step="0.1" controls-position="right" style="width: 100%" />
          </el-form-item>
        </el-col>
        <el-col :span="24">
          <el-form-item label="体检结论">
            <el-input v-model="form.conclusion" type="textarea" :rows="2" placeholder="留空则根据异常指标自动生成" />
          </el-form-item>
        </el-col>
      </el-row>
      <el-alert
        type="info"
        :closable="false"
        show-icon
        title="保存时系统将按参考范围自动判定异常指标，并生成对应等级的健康预警"
      />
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
import { createExam, updateExam } from '@/api/exam'
import ResidentSelect from './ResidentSelect.vue'

const props = defineProps({
  modelValue: Boolean,
  exam: { type: Object, default: null },
  residentId: { type: String, default: '' },
  residentName: { type: String, default: '' }
})
const emit = defineEmits(['update:modelValue', 'saved'])

const formRef = ref()
const saving = ref(false)

const emptyForm = () => ({
  id: null,
  residentId: props.residentId,
  examDate: new Date().toISOString().slice(0, 10),
  examType: '体检',
  height: null,
  weight: null,
  sbp: null,
  dbp: null,
  fbg: null,
  hba1c: null,
  tc: null,
  tg: null,
  hdl: null,
  ldl: null,
  conclusion: '',
  examiner: ''
})
const form = reactive(emptyForm())

const bmi = computed(() => {
  if (!form.height || !form.weight) return ''
  return (form.weight / ((form.height / 100) ** 2)).toFixed(1)
})

const rules = {
  residentId: [{ required: true, message: '请选择居民', trigger: 'change' }],
  examDate: [{ required: true, message: '请选择体检日期', trigger: 'change' }],
  sbp: [{ type: 'number', min: 0, max: 300, message: '收缩压超出合理范围', trigger: 'blur' }],
  dbp: [{ type: 'number', min: 0, max: 200, message: '舒张压超出合理范围', trigger: 'blur' }]
}

watch(
  () => props.modelValue,
  (visible) => {
    if (!visible) return
    Object.assign(form, emptyForm(), props.exam || {})
    form.residentId = props.residentId || props.exam?.residentId || ''
  }
)

async function submit() {
  await formRef.value.validate()
  if (!form.residentId) {
    ElMessage.warning('请先选择居民')
    return
  }
  saving.value = true
  try {
    const payload = { ...form, bmi: bmi.value ? Number(bmi.value) : null }
    if (payload.id) {
      await updateExam(payload.id, payload)
      ElMessage.success('体检记录已更新')
    } else {
      await createExam(payload)
      ElMessage.success('体检记录已保存，异常指标已生成预警')
    }
    emit('update:modelValue', false)
    emit('saved')
  } finally {
    saving.value = false
  }
}
</script>

<style scoped>
.resident-tip {
  background: var(--el-color-primary-light-9);
  border-radius: 8px;
  padding: 8px 12px;
  font-size: 13px;
  color: #2c6e5d;
  margin-bottom: 14px;
}
</style>
