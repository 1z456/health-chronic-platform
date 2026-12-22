<template>
  <el-dialog
    :model-value="modelValue"
    :title="form.id ? '编辑随访计划' : '制定随访计划'"
    width="620px"
    destroy-on-close
    @update:model-value="(val) => emit('update:modelValue', val)"
  >
    <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
      <el-form-item label="居民" prop="residentId">
        <ResidentSelect v-model="form.residentId" :disabled="lockResident" @change="onResidentChange" />
      </el-form-item>
      <el-form-item label="慢病档案" prop="chronicId">
        <el-select v-model="form.chronicId" placeholder="请选择慢病档案" style="width: 100%" :disabled="lockChronic" no-data-text="该居民暂无慢病档案，请先建立慢病档案">
          <el-option
            v-for="item in chronicOptions"
            :key="item.id"
            :label="`${item.diseaseType} · ${item.grade || '未分级'}（确诊 ${item.diagnoseDate || '未填写'}）`"
            :value="item.id"
          />
        </el-select>
      </el-form-item>
      <el-row :gutter="16">
        <el-col :span="12">
          <el-form-item label="随访周期" prop="cycleType">
            <el-select v-model="form.cycleType" style="width: 100%" @change="onCycleChange">
              <el-option v-for="item in CYCLE_OPTIONS" :key="item.value" :label="item.label" :value="item.value" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="随访方式" prop="followupType">
            <el-select v-model="form.followupType" style="width: 100%">
              <el-option v-for="item in FOLLOWUP_TYPE_OPTIONS" :key="item" :label="item" :value="item" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="计划开始" prop="startDate">
            <el-date-picker v-model="form.startDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" @change="onStartChange" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="计划结束" prop="endDate">
            <el-date-picker v-model="form.endDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="下次随访" prop="nextDate">
            <el-date-picker v-model="form.nextDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="责任医生">
            <el-input v-model="form.doctorName" placeholder="默认当前登录医生" />
          </el-form-item>
        </el-col>
      </el-row>
      <el-form-item label="备注">
        <el-input v-model="form.remark" type="textarea" :rows="2" placeholder="随访重点、注意事项" />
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
import { createPlan, updatePlan } from '@/api/followup'
import { chronicsByResident } from '@/api/chronic'
import { CYCLE_OPTIONS, FOLLOWUP_TYPE_OPTIONS } from '@/utils/options'

const props = defineProps({
  modelValue: Boolean,
  plan: { type: Object, default: null },
  residentId: { type: String, default: '' },
  chronicId: { type: String, default: '' }
})
const emit = defineEmits(['update:modelValue', 'saved'])

const formRef = ref()
const saving = ref(false)
const chronicOptions = ref([])

const lockResident = computed(() => !!props.residentId || !!props.chronicId || !!props.plan?.id)
const lockChronic = computed(() => !!props.chronicId || !!props.plan?.id)

const emptyForm = () => ({
  id: null,
  residentId: props.residentId,
  chronicId: props.chronicId,
  cycleType: '每季度一次',
  cycleDays: 90,
  followupType: '门诊',
  doctorName: '',
  startDate: new Date().toISOString().slice(0, 10),
  endDate: '',
  nextDate: '',
  remark: ''
})
const form = reactive(emptyForm())

const rules = {
  residentId: [{ required: true, message: '请选择居民', trigger: 'change' }],
  chronicId: [{ required: true, message: '请选择慢病档案', trigger: 'change' }],
  cycleType: [{ required: true, message: '请选择随访周期', trigger: 'change' }],
  startDate: [{ required: true, message: '请选择计划开始日期', trigger: 'change' }]
}

watch(
  () => props.modelValue,
  async (visible) => {
    if (!visible) return
    Object.assign(form, emptyForm(), props.plan || {})
    form.residentId = props.residentId || props.plan?.residentId || ''
    form.chronicId = props.chronicId || props.plan?.chronicId || ''
    if (form.startDate && !form.endDate) {
      form.endDate = shiftYear(form.startDate)
    }
    if (form.startDate && !form.nextDate) {
      form.nextDate = form.startDate
    }
    if (form.residentId) {
      await loadChronics(form.residentId)
    }
  }
)

function shiftYear(dateText) {
  const date = new Date(dateText)
  date.setFullYear(date.getFullYear() + 1)
  return date.toISOString().slice(0, 10)
}

async function loadChronics(residentId) {
  if (!residentId) {
    chronicOptions.value = []
    return
  }
  const res = await chronicsByResident(residentId)
  chronicOptions.value = (res.data || []).filter((item) => item.manageStatus !== '已结案')
  if (!form.chronicId && chronicOptions.value.length) {
    form.chronicId = chronicOptions.value[0].id
  }
}

function onResidentChange() {
  form.chronicId = ''
  loadChronics(form.residentId)
}

function onCycleChange(value) {
  const item = CYCLE_OPTIONS.find((option) => option.value === value)
  if (item) form.cycleDays = item.days
}

function onStartChange(value) {
  if (value && !form.nextDate) form.nextDate = value
  if (value && !form.endDate) form.endDate = shiftYear(value)
}

async function submit() {
  await formRef.value.validate()
  saving.value = true
  try {
    if (form.id) {
      await updatePlan(form.id, form)
      ElMessage.success('随访计划已更新')
    } else {
      await createPlan(form)
      ElMessage.success('随访计划创建成功')
    }
    emit('update:modelValue', false)
    emit('saved')
  } finally {
    saving.value = false
  }
}
</script>
