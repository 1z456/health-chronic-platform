<template>
  <div class="page">
    <div class="page-card">
      <div class="page-header">
        <div class="page-title">体检数据管理<span class="page-subtitle">结构化录入、批量导入与异常标记</span></div>
        <div class="toolbar-actions">
          <el-button :icon="Download" @click="downloadTpl">下载导入模板</el-button>
          <el-button :icon="Upload" @click="importVisible = true">批量导入</el-button>
          <el-button v-if="canWrite" type="primary" :icon="Plus" @click="openCreate">录入体检</el-button>
        </div>
      </div>

      <div class="search-bar">
        <el-input v-model="query.keyword" placeholder="居民姓名 / 档案编号" clearable @keyup.enter="search" />
        <el-date-picker
          v-model="dateRange"
          type="daterange"
          value-format="YYYY-MM-DD"
          range-separator="至"
          start-placeholder="体检开始日期"
          end-placeholder="体检结束日期"
          style="width: 260px"
        />
        <el-select v-model="query.abnormalFlag" placeholder="指标状态" clearable style="width: 140px">
          <el-option label="存在异常" :value="1" />
          <el-option label="指标正常" :value="0" />
        </el-select>
        <el-button type="primary" :icon="Search" @click="search">查询</el-button>
        <el-button :icon="Refresh" @click="reset">重置</el-button>
      </div>

      <el-table v-loading="loading" :data="list" border stripe>
        <el-table-column label="居民" width="120">
          <template #default="{ row }">
            <el-link type="primary" @click="$router.push(`/residents/${row.residentId}`)">{{ row.residentName }}</el-link>
          </template>
        </el-table-column>
        <el-table-column prop="archiveNo" label="档案编号" width="120" />
        <el-table-column prop="examDate" label="体检日期" width="100" />
        <el-table-column prop="examType" label="类型" width="65" />
        <el-table-column label="血压" width="95">
          <template #default="{ row }">{{ row.sbp || '-' }} / {{ row.dbp || '-' }}</template>
        </el-table-column>
        <el-table-column label="血糖" width="75">
          <template #default="{ row }">{{ row.fbg ?? '-' }}</template>
        </el-table-column>
        <el-table-column label="糖化" width="65">
          <template #default="{ row }">{{ row.hba1c ?? '-' }}</template>
        </el-table-column>
        <el-table-column label="BMI" width="60">
          <template #default="{ row }">{{ row.bmi ?? '-' }}</template>
        </el-table-column>
        <el-table-column label="异常指标" min-width="145">
          <template #default="{ row }">
            <div class="tag-group">
              <el-tag v-for="item in splitTags(row.abnormalItems)" :key="item" type="danger" size="small" effect="plain">{{ item }}</el-tag>
              <el-tag v-if="!splitTags(row.abnormalItems).length" type="success" size="small" effect="plain">正常</el-tag>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="conclusion" label="结论" min-width="145" show-overflow-tooltip />
        <el-table-column label="操作" width="190" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="$router.push(`/residents/${row.residentId}`)">档案</el-button>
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

    <ExamFormDialog v-model="examVisible" :exam="editingExam" @saved="load" />

    <el-dialog v-model="importVisible" title="批量导入体检数据" width="620px" destroy-on-close>
      <el-alert type="info" :closable="false" show-icon style="margin-bottom: 14px">
        <template #title>
          请先下载标准模板，按模板填写后上传；单次建议不超过 1000 条，系统将逐行校验并回报错误明细。
        </template>
      </el-alert>

      <el-upload
        drag
        :auto-upload="false"
        :show-file-list="false"
        accept=".xlsx,.xls"
        :on-change="onFileChange"
      >
        <el-icon class="el-icon--upload"><UploadFilled /></el-icon>
        <div class="el-upload__text">将文件拖到此处，或<em>点击选择文件</em></div>
        <template #tip>
          <div class="el-upload__tip">仅支持 .xlsx / .xls 格式，文件大小不超过 10MB</div>
        </template>
      </el-upload>

      <div v-if="importResult" class="import-result">
        <el-alert
          :type="importResult.failed ? 'warning' : 'success'"
          :closable="false"
          :title="`共解析 ${importResult.total} 条，成功 ${importResult.success} 条，失败 ${importResult.failed} 条`"
        />
        <ul v-if="importResult.errors && importResult.errors.length" class="error-list">
          <li v-for="(item, index) in importResult.errors" :key="index">{{ item }}</li>
        </ul>
      </div>

      <template #footer>
        <el-button @click="importVisible = false">关闭</el-button>
        <el-button type="primary" :loading="importing" :disabled="!selectedFile" @click="doImport">开始导入</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Download, Plus, Refresh, Search, Upload, UploadFilled } from '@element-plus/icons-vue'
import ExamFormDialog from '@/components/ExamFormDialog.vue'
import { pageExams, deleteExam, importExams, downloadTemplate } from '@/api/exam'
import { useUserStore } from '@/stores/user'
import { downloadBlob, splitTags } from '@/utils/format'

const userStore = useUserStore()
const canWrite = computed(() => ['ADMIN', 'DOCTOR', 'MANAGER'].includes(userStore.roleCode))

const loading = ref(false)
const list = ref([])
const total = ref(0)
const dateRange = ref([])
const query = reactive({ current: 1, size: 10, keyword: '', abnormalFlag: null })

const examVisible = ref(false)
const editingExam = ref(null)

const importVisible = ref(false)
const importing = ref(false)
const selectedFile = ref(null)
const importResult = ref(null)

async function load() {
  loading.value = true
  try {
    const res = await pageExams({
      current: query.current,
      size: query.size,
      keyword: query.keyword || undefined,
      abnormalFlag: query.abnormalFlag ?? undefined,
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
  query.abnormalFlag = null
  dateRange.value = []
  query.current = 1
  load()
}

function openCreate() {
  editingExam.value = null
  examVisible.value = true
}

function openEdit(row) {
  editingExam.value = row
  examVisible.value = true
}

function remove(row) {
  ElMessageBox.confirm(`确认删除 ${row.residentName} 于 ${row.examDate} 的体检记录？`, '删除确认', { type: 'warning' })
    .then(async () => {
      await deleteExam(row.id)
      ElMessage.success('删除成功')
      load()
    })
    .catch(() => {})
}

async function downloadTpl() {
  const response = await downloadTemplate()
  downloadBlob(response.data, '体检数据导入模板.xlsx')
}

function onFileChange(file) {
  selectedFile.value = file.raw
  importResult.value = null
}

async function doImport() {
  if (!selectedFile.value) return
  importing.value = true
  try {
    const res = await importExams(selectedFile.value)
    importResult.value = res.data
    ElMessage.success(res.message)
    load()
  } finally {
    importing.value = false
  }
}

onMounted(load)
</script>

<style scoped>
.import-result {
  margin-top: 16px;
}

.error-list {
  margin: 10px 0 0;
  padding-left: 18px;
  max-height: 160px;
  overflow-y: auto;
  color: #c45656;
  font-size: 12px;
  line-height: 22px;
}
</style>
