<template>
  <div class="page">
    <div class="page-card">
      <div class="page-header">
        <div class="page-title">健康预警<span class="page-subtitle">体检与随访异常指标分级预警处置</span></div>
        <el-button :icon="Refresh" @click="load">刷新</el-button>
      </div>

      <div class="alert-summary">
        <div class="summary-item danger">
          <span class="num">{{ pendingCount }}</span>
          <span class="label">待处置预警</span>
        </div>
        <div class="summary-item">
          <span class="num">{{ total }}</span>
          <span class="label">当前筛选结果</span>
        </div>
        <div class="summary-tip">
          <el-icon><InfoFilled /></el-icon>
          高危预警建议 24 小时内电话随访，中低危预警可结合下次门诊随访处置
        </div>
      </div>

      <div class="search-bar">
        <el-input v-model="query.keyword" placeholder="居民姓名 / 档案编号" clearable @keyup.enter="search" />
        <el-select v-model="query.status" placeholder="处置状态" clearable style="width: 130px">
          <el-option v-for="item in ALERT_STATUS_OPTIONS" :key="item" :label="item" :value="item" />
        </el-select>
        <el-select v-model="query.alertLevel" placeholder="预警等级" clearable style="width: 120px">
          <el-option v-for="item in ALERT_LEVEL_OPTIONS" :key="item" :label="item" :value="item" />
        </el-select>
        <el-select v-model="query.sourceType" placeholder="预警来源" clearable style="width: 120px">
          <el-option label="体检" value="体检" />
          <el-option label="随访" value="随访" />
        </el-select>
        <el-button type="primary" :icon="Search" @click="search">查询</el-button>
        <el-button :icon="Refresh" @click="reset">重置</el-button>
      </div>

      <el-table v-loading="loading" :data="list" border stripe>
        <el-table-column label="产生时间" width="145">
          <template #default="{ row }">{{ formatDate(row.createTime, true) }}</template>
        </el-table-column>
        <el-table-column label="居民" width="100">
          <template #default="{ row }">
            <el-link type="primary" @click="$router.push(`/residents/${row.residentId}`)">{{ row.residentName }}</el-link>
          </template>
        </el-table-column>
        <el-table-column prop="archiveNo" label="档案编号" width="125" />
        <el-table-column prop="indicator" label="异常指标" width="115" />
        <el-table-column prop="indicatorValue" label="指标值" width="95" />
        <el-table-column prop="referenceRange" label="参考范围" width="115" />
        <el-table-column label="等级" width="70">
          <template #default="{ row }"><AlertTag :level="row.alertLevel" /></template>
        </el-table-column>
        <el-table-column label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === '待处置' ? 'danger' : 'success'" size="small" effect="plain">{{ row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="handleUser" label="处置人" width="85" />
        <el-table-column prop="handleRemark" label="处置意见" min-width="130" show-overflow-tooltip />
        <el-table-column v-if="canWrite" label="操作" width="70" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" :disabled="row.status !== '待处置'" @click="openHandle(row)">处置</el-button>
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

    <el-dialog v-model="handleVisible" title="健康预警处置" width="480px">
      <el-descriptions :column="1" border size="small" style="margin-bottom: 16px">
        <el-descriptions-item label="居民">{{ current?.residentName }}（{{ current?.archiveNo }}）</el-descriptions-item>
        <el-descriptions-item label="异常指标">{{ current?.indicator }}</el-descriptions-item>
        <el-descriptions-item label="指标值 / 参考范围">{{ current?.indicatorValue }} / {{ current?.referenceRange }}</el-descriptions-item>
      </el-descriptions>
      <el-form label-width="90px">
        <el-form-item label="处置结果">
          <el-radio-group v-model="handleForm.status">
            <el-radio value="已处置">已处置</el-radio>
            <el-radio value="已忽略">已忽略</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="处置意见">
          <el-input v-model="handleForm.handleRemark" type="textarea" :rows="3" placeholder="如：已电话通知居民复诊，调整降压药方案" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="handleVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submit">确认处置</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { InfoFilled, Refresh, Search } from '@element-plus/icons-vue'
import AlertTag from '@/components/AlertTag.vue'
import { pageAlerts, pendingAlertCount, handleAlert } from '@/api/alert'
import { useUserStore } from '@/stores/user'
import { formatDate } from '@/utils/format'
import { ALERT_LEVEL_OPTIONS, ALERT_STATUS_OPTIONS } from '@/utils/options'

const userStore = useUserStore()
const canWrite = computed(() => ['ADMIN', 'DOCTOR', 'MANAGER'].includes(userStore.roleCode))

const loading = ref(false)
const list = ref([])
const total = ref(0)
const pendingCount = ref(0)
const query = reactive({ current: 1, size: 10, keyword: '', status: '待处置', alertLevel: '', sourceType: '' })

const handleVisible = ref(false)
const submitting = ref(false)
const current = ref(null)
const handleForm = reactive({ status: '已处置', handleRemark: '' })

async function load() {
  loading.value = true
  try {
    const [res, pending] = await Promise.all([
      pageAlerts({
        current: query.current,
        size: query.size,
        keyword: query.keyword || undefined,
        status: query.status || undefined,
        alertLevel: query.alertLevel || undefined,
        sourceType: query.sourceType || undefined
      }),
      pendingAlertCount()
    ])
    list.value = res.data.records || []
    total.value = Number(res.data.total || 0)
    pendingCount.value = pending.data || 0
  } finally {
    loading.value = false
  }
}

function search() {
  query.current = 1
  load()
}

function reset() {
  Object.assign(query, { keyword: '', status: '待处置', alertLevel: '', sourceType: '', current: 1 })
  load()
}

function openHandle(row) {
  current.value = row
  handleForm.status = '已处置'
  handleForm.handleRemark = ''
  handleVisible.value = true
}

async function submit() {
  submitting.value = true
  try {
    await handleAlert(current.value.id, { ...handleForm })
    ElMessage.success('预警处置完成')
    handleVisible.value = false
    load()
  } finally {
    submitting.value = false
  }
}

onMounted(load)
</script>

<style scoped>
.alert-summary {
  display: flex;
  align-items: center;
  gap: 26px;
  padding: 12px 16px;
  background: #f8fbfb;
  border-radius: 8px;
  margin-bottom: 14px;
  flex-wrap: wrap;
}

.summary-item {
  display: flex;
  align-items: baseline;
  gap: 8px;
}

.summary-item .num {
  font-size: 22px;
  font-weight: 700;
  color: var(--el-color-primary);
}

.summary-item .label {
  font-size: 12px;
  color: #6b7c85;
}

.summary-item.danger .num {
  color: #e45656;
}

.summary-tip {
  margin-left: auto;
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 12px;
  color: #8a9aa1;
}
</style>
