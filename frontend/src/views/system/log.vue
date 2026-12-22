<template>
  <div class="page">
    <div class="page-card">
      <div class="page-header">
        <div class="page-title">操作日志<span class="page-subtitle">通过 AOP 切面自动记录关键写操作</span></div>
        <el-button :icon="Refresh" @click="load">刷新</el-button>
      </div>

      <div class="search-bar">
        <el-input v-model="query.keyword" placeholder="操作人 / 操作内容" clearable @keyup.enter="search" />
        <el-select v-model="query.operationType" placeholder="操作类型" clearable style="width: 130px">
          <el-option v-for="item in OP_TYPES" :key="item" :label="item" :value="item" />
        </el-select>
        <el-date-picker
          v-model="dateRange"
          type="daterange"
          value-format="YYYY-MM-DD"
          range-separator="至"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          style="width: 250px"
        />
        <el-button type="primary" :icon="Search" @click="search">查询</el-button>
        <el-button :icon="Refresh" @click="reset">重置</el-button>
      </div>

      <el-table v-loading="loading" :data="list" border stripe>
        <el-table-column label="操作时间" width="160">
          <template #default="{ row }">{{ formatDate(row.createTime, true) }}</template>
        </el-table-column>
        <el-table-column prop="username" label="操作人" width="110" />
        <el-table-column prop="module" label="功能模块" width="150" />
        <el-table-column label="类型" width="90">
          <template #default="{ row }">
            <el-tag size="small" :type="typeTag(row.operationType)" effect="plain">{{ row.operationType }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="content" label="操作内容" min-width="200" show-overflow-tooltip />
        <el-table-column label="请求" width="220">
          <template #default="{ row }">
            <span class="mono">{{ row.requestMethod }} {{ row.requestUrl }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="ip" label="IP" width="130" />
        <el-table-column label="耗时" width="90" align="right">
          <template #default="{ row }">{{ row.costTime ?? '-' }} ms</template>
        </el-table-column>
        <el-table-column label="结果" width="80">
          <template #default="{ row }">
            <el-tag size="small" :type="row.status === 1 ? 'success' : 'danger'">{{ row.status === 1 ? '成功' : '失败' }}</el-tag>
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
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { Refresh, Search } from '@element-plus/icons-vue'
import { pageLogs } from '@/api/system'
import { formatDate } from '@/utils/format'

const OP_TYPES = ['新增', '修改', '删除', '启停', '重置密码', '菜单授权', '登录', '导入']
const loading = ref(false)
const list = ref([])
const total = ref(0)
const dateRange = ref([])
const query = reactive({ current: 1, size: 10, keyword: '', operationType: '' })

async function load() {
  loading.value = true
  try {
    const res = await pageLogs({
      current: query.current,
      size: query.size,
      keyword: query.keyword || undefined,
      operationType: query.operationType || undefined,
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
  Object.assign(query, { keyword: '', operationType: '', current: 1 })
  dateRange.value = []
  load()
}

function typeTag(type) {
  if (type === '删除') return 'danger'
  if (type === '新增') return 'success'
  if (type === '修改' || type === '菜单授权') return 'warning'
  return 'info'
}

onMounted(load)
</script>

<style scoped>
.mono {
  font-family: Menlo, Consolas, monospace;
  font-size: 12px;
  color: #5d7078;
}
</style>
