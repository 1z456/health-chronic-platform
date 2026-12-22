<template>
  <div class="page" v-loading="loading">
    <div class="page-header">
      <div class="page-title">
        统计分析看板
        <span class="page-subtitle">辖区居民健康总体状况与慢病管理成效</span>
      </div>
      <div class="search-bar" style="margin-bottom: 0">
        <el-select v-model="query.diseaseType" placeholder="全部病种" clearable style="width: 140px" @change="load">
          <el-option v-for="item in DISEASE_OPTIONS" :key="item.value" :label="item.label" :value="item.value" />
        </el-select>
        <el-date-picker
          v-model="dateRange"
          type="daterange"
          value-format="YYYY-MM-DD"
          range-separator="至"
          start-placeholder="统计开始日期"
          end-placeholder="统计结束日期"
          @change="load"
        />
        <el-button :icon="Refresh" @click="reset">重置</el-button>
      </div>
    </div>

    <div class="stat-grid">
      <StatCard
        label="辖区建档总数"
        :value="dashboard.residentTotal"
        unit="人"
        icon="User"
        color="#14a37f"
        :hint="`本月新增 ${dashboard.newResidentMonth || 0} 人`"
      />
      <StatCard
        label="在管慢病患者"
        :value="dashboard.chronicTotal"
        unit="人"
        icon="FirstAidKit"
        color="#e6a23c"
        :hint="`累计体检记录 ${dashboard.examTotal || 0} 条`"
      />
      <StatCard
        label="本月随访完成率"
        :value="dashboard.followupRate"
        unit="%"
        icon="TrendCharts"
        color="#3f8cff"
        :hint="`应随访 ${dashboard.plansDueMonth || 0} 人 / 已完成 ${dashboard.followupDoneMonth || 0} 人`"
      />
      <StatCard
        label="待处置健康预警"
        :value="dashboard.alertPending"
        unit="条"
        icon="Warning"
        color="#e45656"
        hint="点击右侧菜单进入预警处置"
      />
    </div>

    <div class="chart-grid">
      <ChartCard title="慢病病种分布" :option="diseaseOption" :height="300" />
      <ChartCard title="近十二个月随访完成率" :option="followupOption" :height="300" />
      <ChartCard title="高血压 / 糖尿病控制情况对比" :option="controlOption" :height="300" />
      <ChartCard title="体检异常指标 TOP" :option="abnormalOption" :height="300" />
    </div>

    <div class="page-card" style="margin-top: 14px">
      <div class="page-header" style="margin-bottom: 10px">
        <div class="page-title" style="font-size: 15px">
          近 7 天到期随访提醒
          <span class="page-subtitle">按下次随访日期升序排列</span>
        </div>
        <el-button link type="primary" @click="goPlans">查看全部计划</el-button>
      </div>

      <el-table :data="dueList" size="small" border stripe empty-text="近 7 天暂无到期随访计划">
        <el-table-column prop="residentName" label="居民姓名" width="110" />
        <el-table-column prop="archiveNo" label="档案编号" width="140" />
        <el-table-column prop="diseaseType" label="病种" width="100" />
        <el-table-column prop="followupType" label="随访方式" width="100" />
        <el-table-column prop="doctorName" label="责任医生" width="110" />
        <el-table-column prop="nextDate" label="下次随访日期" width="130">
          <template #default="{ row }">
            <span :class="{ 'text-danger': isOverdue(row.nextDate) }">{{ row.nextDate }}</span>
            <el-tag v-if="isOverdue(row.nextDate)" type="danger" size="small" style="margin-left: 6px">逾期</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="phone" label="联系电话" width="130" />
        <el-table-column label="操作" width="110" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="goRecord(row)">登记随访</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { Refresh } from '@element-plus/icons-vue'
import StatCard from '@/components/StatCard.vue'
import ChartCard from '@/components/ChartCard.vue'
import { getDashboard } from '@/api/stats'
import { duePlans } from '@/api/followup'
import { DISEASE_OPTIONS } from '@/utils/options'

const router = useRouter()
const loading = ref(false)
const dateRange = ref([])
const query = reactive({ diseaseType: '' })
const dashboard = reactive({
  residentTotal: 0,
  chronicTotal: 0,
  examTotal: 0,
  newResidentMonth: 0,
  alertPending: 0,
  plansDueMonth: 0,
  followupDoneMonth: 0,
  followupRate: 0,
  diseaseDistribution: [],
  followupTrend: [],
  controlCompare: [],
  abnormalTop: []
})
const dueList = ref([])

const COLORS = ['#14a37f', '#e6a23c', '#3f8cff', '#e45656', '#8b6ce6', '#36b3c9']

async function load() {
  loading.value = true
  try {
    const params = { diseaseType: query.diseaseType || undefined }
    if (dateRange.value && dateRange.value.length === 2) {
      params.startDate = dateRange.value[0]
      params.endDate = dateRange.value[1]
    }
    const [statsRes, dueRes] = await Promise.all([getDashboard(params), duePlans(7)])
    Object.assign(dashboard, statsRes.data)
    dueList.value = dueRes.data || []
  } finally {
    loading.value = false
  }
}

function reset() {
  query.diseaseType = ''
  dateRange.value = []
  load()
}

function isOverdue(date) {
  if (!date) return false
  const today = new Date().toISOString().slice(0, 10)
  return date < today
}

function goPlans() {
  router.push('/followups/plans')
}

function goRecord(plan) {
  router.push({ path: '/followups/records', query: { planId: plan.id, residentId: plan.residentId } })
}

const diseaseOption = computed(() => ({
  tooltip: { trigger: 'item', formatter: '{b}<br/>在管人数：{c} 人（{d}%）' },
  legend: { bottom: 0, icon: 'circle', itemWidth: 8 },
  color: COLORS,
  series: [
    {
      name: '慢病病种',
      type: 'pie',
      radius: ['45%', '70%'],
      center: ['50%', '45%'],
      avoidLabelOverlap: true,
      itemStyle: { borderRadius: 6, borderColor: '#fff', borderWidth: 2 },
      label: { formatter: '{b}\n{c} 人', fontSize: 12, color: '#4b5c63' },
      data: dashboard.diseaseDistribution || []
    }
  ]
}))

const followupOption = computed(() => {
  const trend = dashboard.followupTrend || []
  return {
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    legend: { bottom: 0, itemWidth: 10 },
    grid: { left: 40, right: 48, top: 24, bottom: 46 },
    color: ['#14a37f', '#9bd6c5', '#e6a23c'],
    xAxis: {
      type: 'category',
      data: trend.map((item) => item.month.slice(5) + '月'),
      axisTick: { show: false },
      axisLine: { lineStyle: { color: '#dfe6e9' } },
      axisLabel: { color: '#7b8b92', fontSize: 11 }
    },
    yAxis: [
      { type: 'value', name: '人数', nameTextStyle: { color: '#93a3aa' }, splitLine: { lineStyle: { color: '#f0f3f5' } } },
      {
        type: 'value',
        name: '完成率%',
        max: 100,
        nameTextStyle: { color: '#93a3aa' },
        splitLine: { show: false },
        axisLabel: { formatter: '{value}%' }
      }
    ],
    series: [
      {
        name: '应随访',
        type: 'bar',
        barWidth: 10,
        itemStyle: { borderRadius: [3, 3, 0, 0] },
        data: trend.map((item) => item.due)
      },
      {
        name: '已完成',
        type: 'bar',
        barWidth: 10,
        itemStyle: { borderRadius: [3, 3, 0, 0] },
        data: trend.map((item) => item.done)
      },
      {
        name: '完成率',
        type: 'line',
        yAxisIndex: 1,
        smooth: true,
        symbolSize: 6,
        connectNulls: false,
        // 当月无应随访计划时不连线，避免出现无意义的 0%
        data: trend.map((item) => (item.due ? item.rate : null))
      }
    ]
  }
})

const controlOption = computed(() => {
  const data = dashboard.controlCompare || []
  return {
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    legend: { bottom: 0, itemWidth: 10 },
    grid: { left: 70, right: 110, top: 20, bottom: 46 },
    color: ['#14a37f', '#f0b3b3'],
    xAxis: { type: 'value', splitLine: { lineStyle: { color: '#f0f3f5' } } },
    yAxis: {
      type: 'category',
      data: data.map((item) => item.disease),
      axisTick: { show: false },
      axisLine: { lineStyle: { color: '#dfe6e9' } }
    },
    series: [
      {
        name: '控制达标',
        type: 'bar',
        stack: 'total',
        barWidth: 22,
        label: { show: true, color: '#fff', fontSize: 11 },
        itemStyle: { borderRadius: [4, 0, 0, 4] },
        data: data.map((item) => item.controlled)
      },
      {
        name: '未达标',
        type: 'bar',
        stack: 'total',
        barWidth: 22,
        label: {
          show: true,
          position: 'right',
          fontSize: 11,
          color: '#7b8b92',
          formatter: (params) => {
            const item = data[params.dataIndex]
            return item ? `达标率 ${item.rate}%` : ''
          }
        },
        itemStyle: { borderRadius: [0, 4, 4, 0] },
        data: data.map((item) => item.uncontrolled)
      }
    ]
  }
})

const abnormalOption = computed(() => {
  const data = [...(dashboard.abnormalTop || [])].reverse()
  return {
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' }, formatter: '{b}：{c} 人次' },
    grid: { left: 100, right: 40, top: 16, bottom: 20 },
    xAxis: { type: 'value', splitLine: { lineStyle: { color: '#f0f3f5' } } },
    yAxis: {
      type: 'category',
      data: data.map((item) => item.name),
      axisTick: { show: false },
      axisLine: { show: false },
      axisLabel: { color: '#5d7078', fontSize: 12 }
    },
    series: [
      {
        type: 'bar',
        barWidth: 14,
        label: { show: true, position: 'right', color: '#7b8b92' },
        itemStyle: {
          borderRadius: [0, 6, 6, 0],
          color: {
            type: 'linear',
            x: 0,
            y: 0,
            x2: 1,
            y2: 0,
            colorStops: [
              { offset: 0, color: '#7fd7bd' },
              { offset: 1, color: '#14a37f' }
            ]
          }
        },
        data: data.map((item) => item.value)
      }
    ]
  }
})

onMounted(load)
</script>
