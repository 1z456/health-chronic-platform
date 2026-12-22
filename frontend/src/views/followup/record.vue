<template>
  <div class="page">
    <div class="page-card">
      <div class="page-header">
        <div class="page-title">随访记录<span class="page-subtitle">随访结果、指标与干预措施留痕</span></div>
        <el-button v-if="canWrite" type="primary" :icon="Plus" @click="openCreate">登记随访</el-button>
      </div>

      <div class="search-bar">
        <el-input v-model="query.keyword" placeholder="居民姓名 / 档案编号" clearable @keyup.enter="search" />
        <el-date-picker
          v-model="dateRange"
          type="daterange"
          value-format="YYYY-MM-DD"
          range-separator="至"
          start-placeholder="随访开始日期"
          end-placeholder="随访结束日期"
          style="width: 260px"
        />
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
        <el-table-column prop="diseaseType" label="病种" width="80" />
        <el-table-column prop="followupDate" label="随访日期" width="105" />
        <el-table-column prop="followupType" label="方式" width="70" />
        <el-table-column label="血压" width="100">
          <template #default="{ row }">{{ row.sbp || '-' }} / {{ row.dbp || '-' }}</template>
        </el-table-column>
        <el-table-column label="血糖" width="80">
          <template #default="{ row }">{{ row.fbg ?? '-' }}</template>
        </el-table-column>
        <el-table-column prop="medicationCompliance" label="服药依从性" width="105" />
        <el-table-column prop="symptoms" label="症状体征" min-width="120" show-overflow-tooltip />
        <el-table-column prop="doctorName" label="随访医生" width="95" />
        <el-table-column label="操作" width="210" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openInterventions(row)">干预记录</el-button>
            <template v-if="canWrite">
              <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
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

    <RecordFormDialog v-model="formVisible" :record="editing" :plan="presetPlan" @saved="load" />

    <el-dialog v-model="interventionVisible" title="干预措施记录" width="720px">
      <div class="dialog-head">
        <span>居民：{{ currentRecord?.residentName }} · 随访日期：{{ currentRecord?.followupDate }}</span>
        <el-button v-if="canWrite" type="primary" size="small" :icon="Plus" @click="interventionFormVisible = true">新增干预</el-button>
      </div>
      <el-table :data="interventions" border size="small" empty-text="暂无干预记录">
        <el-table-column prop="interventionDate" label="干预日期" width="110" />
        <el-table-column prop="interventionType" label="类型" width="100" />
        <el-table-column prop="content" label="干预内容" min-width="220" show-overflow-tooltip />
        <el-table-column prop="effect" label="效果" min-width="140" show-overflow-tooltip />
        <el-table-column v-if="canWrite" label="操作" width="70">
          <template #default="{ row }">
            <el-button link type="danger" @click="removeIntervention(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>

    <InterventionFormDialog
      v-model="interventionFormVisible"
      :resident-id="currentRecord?.residentId"
      :followup-id="currentRecord?.id"
      @saved="reloadInterventions"
    />
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Refresh, Search } from '@element-plus/icons-vue'
import RecordFormDialog from '@/components/RecordFormDialog.vue'
import InterventionFormDialog from '@/components/InterventionFormDialog.vue'
import { pageRecords, deleteRecord, getPlan, listInterventionsByFollowup, deleteIntervention } from '@/api/followup'
import { useUserStore } from '@/stores/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const canWrite = computed(() => ['ADMIN', 'DOCTOR', 'MANAGER'].includes(userStore.roleCode))

const loading = ref(false)
const list = ref([])
const total = ref(0)
const dateRange = ref([])
const query = reactive({ current: 1, size: 10, keyword: '' })

const formVisible = ref(false)
const editing = ref(null)
const presetPlan = ref(null)

const interventionVisible = ref(false)
const interventionFormVisible = ref(false)
const currentRecord = ref(null)
const interventions = ref([])

async function load() {
  loading.value = true
  try {
    const res = await pageRecords({
      current: query.current,
      size: query.size,
      keyword: query.keyword || undefined,
      startDate: dateRange.value?.[0],
      endDate: dateRange.value?.[1]
    })
    list.value = res.data.records || []
    total.value = Number(res.data.total || 0)
  } finally {
    loading.value = false
  }
}

function search() {
  query.current = 1
  load()
}

function reset() {
  query.keyword = ''
  dateRange.value = []
  query.current = 1
  load()
}

function openCreate() {
  editing.value = null
  presetPlan.value = null
  formVisible.value = true
}

function openEdit(row) {
  editing.value = row
  presetPlan.value = null
  formVisible.value = true
}

async function openInterventions(row) {
  currentRecord.value = row
  interventionVisible.value = true
  await reloadInterventions()
}

async function reloadInterventions() {
  if (!currentRecord.value) return
  const res = await listInterventionsByFollowup(currentRecord.value.id)
  interventions.value = res.data || []
}

function removeIntervention(row) {
  ElMessageBox.confirm('确认删除该条干预记录？', '删除确认', { type: 'warning' })
    .then(async () => {
      await deleteIntervention(row.id)
      ElMessage.success('删除成功')
      reloadInterventions()
    })
    .catch(() => {})
}

function remove(row) {
  ElMessageBox.confirm('确认删除该随访记录？删除后对应计划的下次随访日期不会自动回滚。', '删除确认', { type: 'warning' })
    .then(async () => {
      await deleteRecord(row.id)
      ElMessage.success('删除成功')
      load()
    })
    .catch(() => {})
}

onMounted(async () => {
  if (route.query.planId) {
    try {
      const res = await getPlan(route.query.planId)
      presetPlan.value = res.data
      editing.value = null
      formVisible.value = true
    } catch (e) {
      // 计划不存在时直接打开空白登记
    }
    router.replace({ path: '/followups/records' })
  }
  load()
})
</script>

<style scoped>
.dialog-head {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
  color: #5d7078;
  font-size: 13px;
}
</style>
