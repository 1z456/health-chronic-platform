<template>
  <el-row :gutter="16">
    <el-col :span="6" v-for="c in cards" :key="c.label">
      <el-card>
        <div>{{ c.label }}</div>
        <div style="font-size:28px; color:#409eff">{{ c.value }}</div>
      </el-card>
    </el-col>
  </el-row>
  <el-card style="margin-top:16px">
    <div ref="chartRef" style="height:360px"></div>
  </el-card>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import * as echarts from 'echarts'
import { getStats } from '@/api/dashboard'

const cards = ref([
  { label: '居民总数', value: 0 },
  { label: '高血压患者', value: 0 },
  { label: '糖尿病患者', value: 0 },
  { label: '待随访', value: 0 }
])

const chartRef = ref(null)
onMounted(async () => {
  const stats = await getStats()
  cards.value[0].value = stats.residentTotal
  cards.value[1].value = stats.hypertension
  cards.value[2].value = stats.diabetes
  cards.value[3].value = stats.pendingFollowup

  const chart = echarts.init(chartRef.value)
  chart.setOption({
    title: { text: '慢病病种分布' },
    tooltip: {},
    legend: { bottom: 0 },
    series: [{
      type: 'pie',
      radius: '55%',
      data: [
        { value: stats.hypertension, name: '高血压' },
        { value: stats.diabetes, name: '糖尿病' }
      ]
    }]
  })
})
</script>
