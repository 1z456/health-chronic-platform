<template>
  <div class="page" v-loading="loading">
    <div class="page-card">
      <div class="profile-head">
        <div class="profile-main">
          <el-button :icon="ArrowLeft" circle @click="$router.push('/residents')" />
          <div class="avatar">{{ detail.resident?.name?.slice(0, 1) || '居' }}</div>
          <div>
            <div class="name-row">
              <span class="name">{{ detail.resident?.name }}</span>
              <el-tag size="small" effect="plain">{{ genderText(detail.resident?.gender) }}</el-tag>
              <el-tag size="small" type="info" effect="plain">{{ calcAge(detail.resident?.birthDate) }} 岁</el-tag>
              <el-tag v-for="tag in splitTags(detail.resident?.healthTags)" :key="tag" size="small" effect="light">{{ tag }}</el-tag>
            </div>
            <div class="sub-row">
              档案编号 {{ detail.resident?.archiveNo }} · 联系电话 {{ detail.resident?.phone || '-' }} ·
              建档时间 {{ formatDate(detail.resident?.createTime) }}
            </div>
          </div>
        </div>
        <div class="profile-actions">
          <el-button v-if="canEdit" type="primary" :icon="Plus" @click="examVisible = true">录入体检</el-button>
          <el-button v-if="canWrite" :icon="FirstAidKit" @click="chronicVisible = true">慢病建档</el-button>
          <el-button :icon="Refresh" @click="load">刷新</el-button>
        </div>
      </div>

      <el-descriptions :column="3" border size="small" class="profile-desc">
        <el-descriptions-item label="身份证号">{{ maskIdCard(detail.resident?.idCard) }}</el-descriptions-item>
        <el-descriptions-item label="出生日期">{{ detail.resident?.birthDate || '-' }}</el-descriptions-item>
        <el-descriptions-item label="现住址" :span="1">{{ detail.resident?.address || '-' }}</el-descriptions-item>
        <el-descriptions-item label="既往史" :span="3">{{ detail.resident?.pastHistory || '-' }}</el-descriptions-item>
        <el-descriptions-item label="家族史" :span="3">{{ detail.resident?.familyHistory || '-' }}</el-descriptions-item>
      </el-descriptions>
    </div>

    <div class="page-card">
      <el-tabs v-model="activeTab">
        <el-tab-pane label="体检记录" name="exam">
          <ChartCard title="关键指标历史趋势" :option="trendOption" :height="280" />
          <el-table :data="detail.exams" border stripe size="small" style="margin-top: 12px" empty-text="暂无体检记录">
            <el-table-column prop="examDate" label="体检日期" width="110" />
            <el-table-column prop="examType" label="类型" width="80" />
            <el-table-column label="血压(mmHg)" width="120">
              <template #default="{ row }">{{ row.sbp || '-' }} / {{ row.dbp || '-' }}</template>
            </el-table-column>
            <el-table-column label="血糖(mmol/L)" width="110">
              <template #default="{ row }">{{ row.fbg ?? '-' }}</template>
            </el-table-column>
            <el-table-column label="糖化(%)" width="90">
              <template #default="{ row }">{{ row.hba1c ?? '-' }}</template>
            </el-table-column>
            <el-table-column label="BMI" width="80">
              <template #default="{ row }">{{ row.bmi ?? '-' }}</template>
            </el-table-column>
            <el-table-column label="异常指标" min-width="160">
              <template #default="{ row }">
                <div class="tag-group">
                  <el-tag v-for="item in splitTags(row.abnormalItems)" :key="item" size="small" type="danger" effect="plain">{{ item }}</el-tag>
                  <span v-if="!splitTags(row.abnormalItems).length" class="muted">正常</span>
                </div>
              </template>
            </el-table-column>
            <el-table-column prop="conclusion" label="结论" min-width="180" show-overflow-tooltip />
            <el-table-column prop="examiner" label="医生" width="90" />
            <el-table-column v-if="canEdit" label="操作" width="80" fixed="right">
              <template #default="{ row }">
                <el-button link type="primary" @click="editExam(row)">编辑</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <el-tab-pane label="慢病档案" name="chronic">
          <el-table :data="detail.chronics" border stripe size="small" empty-text="暂无慢病档案">
            <el-table-column prop="diseaseType" label="病种" width="110" />
            <el-table-column prop="grade" label="分级分期" width="140" />
            <el-table-column prop="diagnoseDate" label="确诊日期" width="120" />
            <el-table-column prop="manageStatus" label="管理状态" width="110">
              <template #default="{ row }">
                <el-tag :type="row.manageStatus === '管理中' ? 'success' : 'info'" size="small">{{ row.manageStatus }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="doctorName" label="责任医生" width="110" />
            <el-table-column prop="remark" label="备注" min-width="180" show-overflow-tooltip />
            <el-table-column v-if="canWrite" label="操作" width="130" fixed="right">
              <template #default="{ row }">
                <el-button link type="primary" @click="openPlan(row)">制定随访</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <el-tab-pane label="随访计划" name="plan">
          <el-table :data="detail.plans" border stripe size="small" empty-text="暂无随访计划">
            <el-table-column prop="cycleType" label="随访周期" width="120" />
            <el-table-column prop="followupType" label="方式" width="80" />
            <el-table-column prop="nextDate" label="下次随访" width="120" />
            <el-table-column prop="doctorName" label="责任医生" width="110" />
            <el-table-column prop="status" label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="statusType(row.status)" size="small">{{ row.status }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="remark" label="备注" min-width="180" show-overflow-tooltip />
            <el-table-column v-if="canWrite" label="操作" width="110" fixed="right">
              <template #default="{ row }">
                <el-button link type="primary" :disabled="row.status === '已中止'" @click="openRecord(row)">登记随访</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <el-tab-pane label="随访记录" name="record">
          <el-table :data="detail.records" border stripe size="small" empty-text="暂无随访记录">
            <el-table-column prop="followupDate" label="随访日期" width="110" />
            <el-table-column prop="followupType" label="方式" width="80" />
            <el-table-column label="血压" width="110">
              <template #default="{ row }">{{ row.sbp || '-' }} / {{ row.dbp || '-' }}</template>
            </el-table-column>
            <el-table-column label="血糖" width="90">
              <template #default="{ row }">{{ row.fbg ?? '-' }}</template>
            </el-table-column>
            <el-table-column prop="medicationCompliance" label="服药依从性" width="110" />
            <el-table-column prop="symptoms" label="症状体征" min-width="160" show-overflow-tooltip />
            <el-table-column prop="doctorName" label="随访医生" width="100" />
            <el-table-column v-if="canWrite" label="操作" width="110" fixed="right">
              <template #default="{ row }">
                <el-button link type="primary" @click="openIntervention(row)">记录干预</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <el-tab-pane label="干预记录" name="intervention">
          <el-table :data="detail.interventions" border stripe size="small" empty-text="暂无干预记录">
            <el-table-column prop="interventionDate" label="干预日期" width="110" />
            <el-table-column prop="interventionType" label="干预类型" width="110" />
            <el-table-column prop="content" label="干预内容" min-width="240" show-overflow-tooltip />
            <el-table-column prop="effect" label="干预效果" min-width="180" show-overflow-tooltip />
            <el-table-column prop="doctorName" label="干预医生" width="100" />
          </el-table>
        </el-tab-pane>

        <el-tab-pane label="健康预警" name="alert">
          <el-table :data="detail.alerts" border stripe size="small" empty-text="暂无预警记录">
            <el-table-column label="产生时间" width="150">
              <template #default="{ row }">{{ formatDate(row.createTime, true) }}</template>
            </el-table-column>
            <el-table-column prop="sourceType" label="来源" width="80" />
            <el-table-column prop="indicator" label="异常指标" width="150" />
            <el-table-column prop="indicatorValue" label="指标值" width="130" />
            <el-table-column label="等级" width="80">
              <template #default="{ row }"><AlertTag :level="row.alertLevel" /></template>
            </el-table-column>
            <el-table-column label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="row.status === '待处置' ? 'danger' : 'success'" size="small" effect="plain">{{ row.status }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="handleUser" label="处置人" width="100" />
            <el-table-column prop="handleRemark" label="处置意见" min-width="160" show-overflow-tooltip />
            <el-table-column v-if="canWrite" label="操作" width="90" fixed="right">
              <template #default="{ row }">
                <el-button link type="primary" :disabled="row.status !== '待处置'" @click="openHandle(row)">处置</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>
      </el-tabs>
    </div>

    <ExamFormDialog
      v-model="examVisible"
      :exam="editingExam"
      :resident-id="residentId"
      :resident-name="detail.resident?.name"
      @saved="load"
    />
    <ChronicFormDialog v-model="chronicVisible" :resident-id="residentId" @saved="load" />
    <PlanFormDialog v-model="planVisible" :resident-id="residentId" :chronic-id="selectedChronicId" @saved="load" />
    <RecordFormDialog v-model="recordVisible" :plan="selectedPlan" @saved="load" />
    <InterventionFormDialog
      v-model="interventionVisible"
      :resident-id="residentId"
      :followup-id="selectedFollowupId"
      @saved="load"
    />

    <el-dialog v-model="handleVisible" title="预警处置" width="460px">
      <el-form label-width="90px">
        <el-form-item label="异常指标">
          <span>{{ handlingAlert?.indicator }}（{{ handlingAlert?.indicatorValue }}）</span>
        </el-form-item>
        <el-form-item label="处置结果">
          <el-radio-group v-model="handleForm.status">
            <el-radio value="已处置">已处置</el-radio>
            <el-radio value="已忽略">已忽略</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="处置意见">
          <el-input v-model="handleForm.handleRemark" type="textarea" :rows="3" placeholder="记录处置措施与反馈" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="handleVisible = false">取消</el-button>
        <el-button type="primary" :loading="handling" @click="submitHandle">确认处置</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowLeft, FirstAidKit, Plus, Refresh } from '@element-plus/icons-vue'
import ChartCard from '@/components/ChartCard.vue'
import AlertTag from '@/components/AlertTag.vue'
import ExamFormDialog from '@/components/ExamFormDialog.vue'
import ChronicFormDialog from '@/components/ChronicFormDialog.vue'
import PlanFormDialog from '@/components/PlanFormDialog.vue'
import RecordFormDialog from '@/components/RecordFormDialog.vue'
import InterventionFormDialog from '@/components/InterventionFormDialog.vue'
import { getResident } from '@/api/resident'
import { handleAlert } from '@/api/alert'
import { useUserStore } from '@/stores/user'
import { calcAge, formatDate, genderText, maskIdCard, splitTags } from '@/utils/format'

const route = useRoute()
const userStore = useUserStore()
const residentId = route.params.id

const canEdit = computed(() => ['ADMIN', 'DOCTOR'].includes(userStore.roleCode))
const canWrite = computed(() => ['ADMIN', 'DOCTOR', 'MANAGER'].includes(userStore.roleCode))

const loading = ref(false)
const activeTab = ref('exam')
const detail = reactive({
  resident: {},
  exams: [],
  chronics: [],
  plans: [],
  records: [],
  interventions: [],
  alerts: [],
  trend: []
})

const examVisible = ref(false)
const editingExam = ref(null)
const chronicVisible = ref(false)
const planVisible = ref(false)
const selectedChronicId = ref('')
const recordVisible = ref(false)
const selectedPlan = ref(null)
const interventionVisible = ref(false)
const selectedFollowupId = ref('')
const handleVisible = ref(false)
const handling = ref(false)
const handlingAlert = ref(null)
const handleForm = reactive({ status: '已处置', handleRemark: '' })

async function load() {
  loading.value = true
  try {
    const res = await getResident(residentId)
    Object.assign(detail, res.data)
  } finally {
    loading.value = false
  }
}

function statusType(status) {
  if (status === '已完成') return 'success'
  if (status === '已中止') return 'info'
  if (status === '进行中') return 'warning'
  return 'primary'
}

function editExam(row) {
  editingExam.value = row
  examVisible.value = true
}

function openPlan(chronic) {
  selectedChronicId.value = chronic.id
  planVisible.value = true
}

function openRecord(plan) {
  selectedPlan.value = plan
  recordVisible.value = true
}

function openIntervention(record) {
  selectedFollowupId.value = record.id
  interventionVisible.value = true
}

function openHandle(alert) {
  handlingAlert.value = alert
  handleForm.status = '已处置'
  handleForm.handleRemark = ''
  handleVisible.value = true
}

async function submitHandle() {
  handling.value = true
  try {
    await handleAlert(handlingAlert.value.id, { ...handleForm })
    ElMessage.success('预警已处置')
    handleVisible.value = false
    load()
  } finally {
    handling.value = false
  }
}

const trendOption = computed(() => {
  const trend = detail.trend || []
  return {
    tooltip: { trigger: 'axis' },
    legend: { bottom: 0, itemWidth: 12 },
    grid: { left: 44, right: 48, top: 24, bottom: 46 },
    color: ['#e45656', '#3f8cff', '#14a37f'],
    xAxis: {
      type: 'category',
      data: trend.map((item) => item.examDate),
      axisTick: { show: false },
      axisLine: { lineStyle: { color: '#dfe6e9' } }
    },
    yAxis: [
      { type: 'value', name: '血压 mmHg', splitLine: { lineStyle: { color: '#f0f3f5' } } },
      { type: 'value', name: '血糖 mmol/L', splitLine: { show: false } }
    ],
    series: [
      { name: '收缩压', type: 'line', smooth: true, symbolSize: 6, data: trend.map((item) => item.sbp) },
      { name: '舒张压', type: 'line', smooth: true, symbolSize: 6, data: trend.map((item) => item.dbp) },
      { name: '空腹血糖', type: 'line', yAxisIndex: 1, smooth: true, symbolSize: 6, data: trend.map((item) => item.fbg) }
    ]
  }
})

onMounted(load)
</script>

<style scoped>
.profile-head {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 16px;
  flex-wrap: wrap;
}

.profile-main {
  display: flex;
  gap: 14px;
  align-items: center;
}

.avatar {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  background: linear-gradient(135deg, #1ebc95, #0f8869);
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  font-weight: 600;
}

.name-row {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
}

.name {
  font-size: 20px;
  font-weight: 700;
}

.sub-row {
  color: var(--app-text-secondary);
  font-size: 12px;
  margin-top: 6px;
}

.profile-actions {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.profile-desc {
  margin-top: 16px;
}
</style>
