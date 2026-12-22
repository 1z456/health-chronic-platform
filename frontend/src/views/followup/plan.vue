<template>
  <div class="page">
    <div class="page-card">
      <div class="page-header">
        <div class="page-title">随访计划<span class="page-subtitle">按慢病规范生成周期计划并跟踪执行</span></div>
        <el-button v-if="canWrite" type="primary" :icon="Plus" @click="openCreate">制定随访计划</el-button>
      </div>

      <div class="status-chips">
        <div v-for="item in statusList" :key="item.label" class="chip" :class="{ active: query.status === item.label }" @click="toggleStatus(item.label)">
          <span class="chip-label">{{ item.label }}</span>
          <span class="chip-value">{{ item.count }}</span>
        </div>
      </div>

      <div class="search-bar">
        <el-input v-model="query.keyword" placeholder="居民姓名 / 档案编号" clearable @keyup.enter="search" />
        <el-select v-model="query.diseaseType" placeholder="病种" clearable style="width: 130px">
          <el-option v-for="item in DISEASE_OPTIONS" :key="item.value" :label="item.label" :value="item.value" />
        </el-select>
        <el-input v-model="query.doctorName" placeholder="责任医生" clearable style="width: 140px" @keyup.enter="search" />
        <el-checkbox v-model="query.due" label="仅看 7 天内到期" @change="search" />
        <el-button type="primary" :icon="Search" @click="search">查询</el-button>
        <el-button :icon="Refresh" @click="reset">重置</el-button>
      </div>

      <el-table v-loading="loading" :data="list" border stripe>
        <el-table-column label="居民" width="110">
          <template #default="{ row }">
            <el-link type="primary" @click="$router.push(`/residents/${row.residentId}`)">{{ row.residentName }}</el-link>
          </template>
        </el-table-column>
        <el-table-column prop="archiveNo" label="档案编号" width="125" />
        <el-table-column prop="diseaseType" label="病种" width="90" />
        <el-table-column prop="cycleType" label="随访周期" width="110" />
        <el-table-column prop="followupType" label="方式" width="80" />
        <el-table-column label="下次随访" width="130">
          <template #default="{ row }">
            <span :class="{ 'text-danger': overdue(row) }">{{ row.nextDate || '-' }}</span>
            <el-tag v-if="overdue(row)" type="danger" size="small" style="margin-left: 4px">逾期</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)" size="small">{{ row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="doctorName" label="责任医生" width="100" />
        <el-table-column prop="phone" label="联系电话" width="120" />
        <el-table-column label="操作" width="250" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" :disabled="row.status === '已中止'" @click="openRecord(row)">登记随访</el-button>
            <template v-if="canWrite">
              <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
              <el-button v-if="row.status !== '已完成' && row.status !== '已中止'" link type="warning" @click="abort(row)">中止</el-button>
              <el-button link type="danger" @click="remove(row)">删除</el-button>
            </template>
          </template>
        </el-table-column>
      </el-table>

      <div class="pager">
        <el-pagination
          v-model:current-page="query.current"
          v-model:page-size="query.size"
          :total="total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="load"
          @current-change="load"
        />
      </div>
    </div>

    <PlanFormDialog v-model="formVisible" :plan="editing" :resident-id="presetResidentId" :chronic-id="presetChronicId" @saved="load" />
    <RecordFormDialog v-model="recordVisible" :plan="selectedPlan" @saved="load" />
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Refresh, Search } from '@element-plus/icons-vue'
import PlanFormDialog from '@/components/PlanFormDialog.vue'
import RecordFormDialog from '@/components/RecordFormDialog.vue'
import { pagePlans, planSummary, abortPlan, deletePlan } from '@/api/followup'
import { useUserStore } from '@/stores/user'
import { DISEASE_OPTIONS, PLAN_STATUS_OPTIONS } from '@/utils/options'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const canWrite = computed(() => ['ADMIN', 'DOCTOR', 'MANAGER'].includes(userStore.roleCode))

const loading = ref(false)
const list = ref([])
const total = ref(0)
const query = reactive({ current: 1, size: 10, keyword: '', diseaseType: '', doctorName: '', status: '', due: false })
const summary = ref({})
const statusList = computed(() => PLAN_STATUS_OPTIONS.map((label) => ({ label, count: summary.value[label] || 0 })))

const formVisible = ref(false)
const editing = ref(null)
const presetResidentId = ref('')
const presetChronicId = ref('')
const recordVisible = ref(false)
const selectedPlan = ref(null)

async function load() {
  loading.value = true
  try {
    const [res, summaryRes] = await Promise.all([
      pagePlans({
        current: query.current,
        size: query.size,
        keyword: query.keyword || undefined,
        diseaseType: query.diseaseType || undefined,
        doctorName: query.doctorName || undefined,
        status: query.status || undefined,
        due: query.due || undefined
      }),
      planSummary()
    ])
    list.value = res.data.records || []
    total.value = Number(res.data.total || 0)
    summary.value = summaryRes.data || {}
  } finally {
    loading.value = false
  }
}

function search() {
  query.current = 1
  load()
}

function reset() {
  Object.assign(query, { keyword: '', diseaseType: '', doctorName: '', status: '', due: false, current: 1 })
  load()
}

function toggleStatus(status) {
  query.status = query.status === status ? '' : status
  search()
}

function overdue(row) {
  if (!row.nextDate || row.status === '已完成' || row.status === '已中止') return false
  return row.nextDate < new Date().toISOString().slice(0, 10)
}

function statusType(status) {
  if (status === '已完成') return 'success'
  if (status === '已中止') return 'info'
  if (status === '进行中') return 'warning'
  return 'primary'
}

function openCreate() {
  editing.value = null
  presetResidentId.value = ''
  presetChronicId.value = ''
  formVisible.value = true
}

function openEdit(row) {
  editing.value = row
  presetResidentId.value = ''
  presetChronicId.value = ''
  formVisible.value = true
}

function openRecord(row) {
  selectedPlan.value = row
  recordVisible.value = true
}

function abort(row) {
  ElMessageBox.confirm(`确认中止 ${row.residentName} 的随访计划？中止后仍可查看历史记录。`, '中止确认', { type: 'warning' })
    .then(async () => {
      await abortPlan(row.id)
      ElMessage.success('计划已中止')
      load()
    })
    .catch(() => {})
}

function remove(row) {
  ElMessageBox.confirm('确认删除该随访计划？', '删除确认', { type: 'warning' })
    .then(async () => {
      await deletePlan(row.id)
      ElMessage.success('删除成功')
      load()
    })
    .catch(() => {})
}

onMounted(() => {
  if (route.query.open === '1') {
    editing.value = null
    presetResidentId.value = route.query.residentId || ''
    presetChronicId.value = route.query.chronicId || ''
    formVisible.value = true
    router.replace({ path: '/followups/plans' })
  }
  load()
})
</script>

<style scoped>
.status-chips {
  display: flex;
  gap: 10px;
  margin-bottom: 14px;
  flex-wrap: wrap;
}

.chip {
  border: 1px solid #e3eaed;
  border-radius: 8px;
  padding: 8px 16px;
  cursor: pointer;
  display: flex;
  align-items: center;
  gap: 10px;
  min-width: 110px;
  transition: all 0.15s;
}

.chip:hover {
  border-color: var(--el-color-primary);
}

.chip.active {
  border-color: var(--el-color-primary);
  background: var(--el-color-primary-light-9);
}

.chip-label {
  font-size: 13px;
  color: #5d7078;
}

.chip-value {
  font-size: 17px;
  font-weight: 700;
  color: var(--el-color-primary);
}
</style>
