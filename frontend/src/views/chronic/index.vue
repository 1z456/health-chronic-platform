<template>
  <div class="page">
    <div class="page-card">
      <div class="page-header">
        <div class="page-title">慢病管理<span class="page-subtitle">高血压、糖尿病患者建档与分级管理</span></div>
        <el-button v-if="canWrite" type="primary" :icon="Plus" @click="openCreate">慢病建档</el-button>
      </div>

      <div class="search-bar">
        <el-input v-model="query.keyword" placeholder="居民姓名 / 档案编号" clearable @keyup.enter="search" />
        <el-select v-model="query.diseaseType" placeholder="病种" clearable style="width: 140px">
          <el-option v-for="item in DISEASE_OPTIONS" :key="item.value" :label="item.label" :value="item.value" />
        </el-select>
        <el-select v-model="query.grade" placeholder="分级分期" clearable style="width: 150px">
          <el-option v-for="item in GRADE_OPTIONS" :key="item" :label="item" :value="item" />
        </el-select>
        <el-select v-model="query.manageStatus" placeholder="管理状态" clearable style="width: 130px">
          <el-option v-for="item in MANAGE_STATUS_OPTIONS" :key="item" :label="item" :value="item" />
        </el-select>
        <el-button type="primary" :icon="Search" @click="search">查询</el-button>
        <el-button :icon="Refresh" @click="reset">重置</el-button>
      </div>

      <el-table v-loading="loading" :data="list" border stripe>
        <el-table-column label="居民" width="105">
          <template #default="{ row }">
            <el-link type="primary" @click="$router.push(`/residents/${row.residentId}`)">{{ row.residentName }}</el-link>
          </template>
        </el-table-column>
        <el-table-column prop="archiveNo" label="档案编号" width="120" />
        <el-table-column label="性别" width="60">
          <template #default="{ row }">{{ genderText(row.gender) }}</template>
        </el-table-column>
        <el-table-column prop="diseaseType" label="病种" width="85">
          <template #default="{ row }">
            <el-tag :type="row.diseaseType === '高血压' ? 'danger' : 'warning'" size="small" effect="light">{{ row.diseaseType }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="grade" label="分级分期" width="115" />
        <el-table-column prop="diagnoseDate" label="确诊日期" width="105" />
        <el-table-column label="管理状态" width="95">
          <template #default="{ row }">
            <el-tag :type="row.manageStatus === '管理中' ? 'success' : 'info'" size="small">{{ row.manageStatus }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="doctorName" label="责任医生" width="95" />
        <el-table-column prop="remark" label="备注" min-width="105" show-overflow-tooltip />
        <el-table-column label="操作" width="240" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="$router.push(`/residents/${row.residentId}`)">档案</el-button>
            <template v-if="canWrite">
              <el-button link type="primary" @click="openPlan(row)">随访计划</el-button>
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

    <ChronicFormDialog v-model="formVisible" :chronic="editing" @saved="load" />
    <PlanFormDialog
      v-model="planVisible"
      :resident-id="planResidentId"
      :chronic-id="planChronicId"
      @saved="load"
    />
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Refresh, Search } from '@element-plus/icons-vue'
import ChronicFormDialog from '@/components/ChronicFormDialog.vue'
import PlanFormDialog from '@/components/PlanFormDialog.vue'
import { pageChronics, deleteChronic } from '@/api/chronic'
import { useUserStore } from '@/stores/user'
import { genderText } from '@/utils/format'
import { DISEASE_OPTIONS, GRADE_OPTIONS, MANAGE_STATUS_OPTIONS } from '@/utils/options'

const userStore = useUserStore()
const canWrite = computed(() => ['ADMIN', 'DOCTOR', 'MANAGER'].includes(userStore.roleCode))

const loading = ref(false)
const list = ref([])
const total = ref(0)
const query = reactive({ current: 1, size: 10, keyword: '', diseaseType: '', grade: '', manageStatus: '' })

const formVisible = ref(false)
const editing = ref(null)
const planVisible = ref(false)
const planResidentId = ref('')
const planChronicId = ref('')

async function load() {
  loading.value = true
  try {
    const res = await pageChronics({
      current: query.current,
      size: query.size,
      keyword: query.keyword || undefined,
      diseaseType: query.diseaseType || undefined,
      grade: query.grade || undefined,
      manageStatus: query.manageStatus || undefined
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
  Object.assign(query, { keyword: '', diseaseType: '', grade: '', manageStatus: '', current: 1 })
  load()
}

function openCreate() {
  editing.value = null
  formVisible.value = true
}

function openEdit(row) {
  editing.value = row
  formVisible.value = true
}

function openPlan(row) {
  planResidentId.value = row.residentId
  planChronicId.value = row.id
  planVisible.value = true
}

function remove(row) {
  ElMessageBox.confirm(`确认删除 ${row.residentName} 的${row.diseaseType}慢病档案？`, '删除确认', { type: 'warning' })
    .then(async () => {
      await deleteChronic(row.id)
      ElMessage.success('删除成功')
      load()
    })
    .catch(() => {})
}

onMounted(load)
</script>
