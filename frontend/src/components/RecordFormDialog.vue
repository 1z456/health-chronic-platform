<template>
  <el-dialog
    :model-value="modelValue"
    :title="form.id ? '编辑随访记录' : '登记随访记录'"
    width="760px"
    destroy-on-close
    @update:model-value="(val) => emit('update:modelValue', val)"
  >
    <el-form ref="formRef" :model="form" :rules="rules" label-width="104px">
      <el-form-item v-if="!plan" label="居民" prop="residentId">
        <ResidentSelect v-model="form.residentId" @change="onResidentChange" />
      </el-form-item>
      <el-form-item v-if="!plan" label="随访计划" prop="planId">
        <el-select v-model="form.planId" placeholder="请选择待执行的随访计划" style="width: 100%" no-data-text="该居民暂无随访计划">
          <el-option
            v-for="item in planOptions"
            :key="item.id"
            :label="`${item.diseaseType || ''} · ${item.followupType || ''} · 下次随访 ${item.nextDate || '未设置'}（${item.status}）`"
            :value="item.id"
          />
        </el-select>
      </el-form-item>

      <div v-if="plan" class="plan-tip">
        随访计划：{{ plan.diseaseType || '-' }} · {{ plan.followupType || '-' }} ·
        责任医生 {{ plan.doctorName || '-' }} · 本次应随访 {{ plan.nextDate || '-' }}
      </div>

      <el-row :gutter="16">
        <el-col :span="8">
          <el-form-item label="随访日期" prop="followupDate">
            <el-date-picker v-model="form.followupDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item label="随访方式" prop="followupType">
            <el-select v-model="form.followupType" style="width: 100%">
              <el-option v-for="item in FOLLOWUP_TYPE_OPTIONS" :key="item" :label="item" :value="item" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item label="随访医生">
            <el-input v-model="form.doctorName" placeholder="默认当前登录医生" />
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
          <el-form-item label="体重(kg)">
            <el-input-number v-model="form.weight" :min="10" :max="200" :precision="1" controls-position="right" style="width: 100%" />
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item label="服药依从性" prop="medicationCompliance">
            <el-select v-model="form.medicationCompliance" style="width: 100%">
              <el-option v-for="item in COMPLIANCE_OPTIONS" :key="item" :label="item" :value="item" />
            </el-select>
          </el-form-item>
        </el-col>
      </el-row>

      <el-form-item label="症状体征">
        <el-input v-model="form.symptoms" type="textarea" :rows="2" placeholder="主诉、症状、体征变化" />
      </el-form-item>
      <el-form-item label="生活方式指导">
        <el-input v-model="form.lifestyleGuide" type="textarea" :rows="2" placeholder="饮食、运动、戒烟限酒等指导内容" />
      </el-form-item>
      <el-row :gutter="16">
        <el-col :span="12">
          <el-form-item label="下次随访日期">
            <el-date-picker v-model="form.nextDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="备注">
            <el-input v-model="form.remark" placeholder="其他说明" />
          </el-form-item>
        </el-col>
      </el-row>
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
import { createRecord, pagePlans, updateRecord } from '@/api/followup'
import { COMPLIANCE_OPTIONS, FOLLOWUP_TYPE_OPTIONS } from '@/utils/options'

const props = defineProps({
  modelValue: Boolean,
  plan: { type: Object, default: null },
  record: { type: Object, default: null },
  residentId: { type: String, default: '' }
})
const emit = defineEmits(['update:modelValue', 'saved'])

const formRef = ref()
const saving = ref(false)
const planOptions = ref([])

const emptyForm = () => ({
  id: null,
  planId: props.plan?.id || '',
  residentId: props.residentId || props.plan?.residentId || '',
  followupDate: new Date().toISOString().slice(0, 10),
  followupType: props.plan?.followupType || '门诊',
  symptoms: '',
  sbp: null,
  dbp: null,
  fbg: null,
  hba1c: null,
  weight: null,
  medicationCompliance: '规律',
  lifestyleGuide: '',
  nextDate: '',
  doctorName: '',
  remark: ''
})
const form = reactive(emptyForm())

const rules = {
  residentId: [{ required: true, message: '请选择居民', trigger: 'change' }],
  planId: [{ required: true, message: '请选择随访计划', trigger: 'change' }],
  followupDate: [{ required: true, message: '请选择随访日期', trigger: 'change' }]
}

watch(
  () => props.modelValue,
  async (visible) => {
    if (!visible) return
    Object.assign(form, emptyForm(), props.record || {})
    form.planId = props.plan?.id || props.record?.planId || ''
    form.residentId = props.residentId || props.plan?.residentId || props.record?.residentId || ''
    if (!props.plan && form.residentId) {
      await loadPlans(form.residentId)
    }
  }
)

async function loadPlans(residentId) {
  const res = await pagePlans({ residentId, size: 50 })
  planOptions.value = (res.data.records || []).filter((item) => item.status !== '已中止')
}

function onResidentChange() {
  form.planId = ''
  loadPlans(form.residentId)
}

async function submit() {
  await formRef.value.validate()
  saving.value = true
  try {
    if (form.id) {
      await updateRecord(form.id, form)
      ElMessage.success('随访记录已更新')
    } else {
      await createRecord(form)
      ElMessage.success('随访记录登记成功，计划状态已自动推进')
    }
    emit('update:modelValue', false)
    emit('saved')
  } finally {
    saving.value = false
  }
}
</script>

<style scoped>
.plan-tip {
  background: var(--el-color-primary-light-9);
  border-radius: 8px;
  padding: 8px 12px;
  font-size: 13px;
  color: #2c6e5d;
  margin-bottom: 14px;
}
</style>
