<template>
  <div class="chart-card">
    <div class="chart-head">
      <div class="chart-title">{{ title }}</div>
      <div class="chart-extra">
        <slot name="extra" />
      </div>
    </div>
    <div ref="chartRef" class="chart-body" :style="{ height: `${height}px` }" />
  </div>
</template>

<script setup>
import { onBeforeUnmount, onMounted, ref, watch } from 'vue'
import * as echarts from 'echarts'

const props = defineProps({
  title: { type: String, default: '' },
  option: { type: Object, required: true },
  height: { type: Number, default: 300 }
})

const chartRef = ref()
let chart = null
let observer = null

function render() {
  if (!chart) return
  chart.setOption(props.option || {}, true)
}

onMounted(() => {
  chart = echarts.init(chartRef.value)
  render()
  // 容器尺寸变化时自适应重绘
  observer = new ResizeObserver(() => chart && chart.resize())
  observer.observe(chartRef.value)
})

watch(() => props.option, render, { deep: true })

onBeforeUnmount(() => {
  if (observer) observer.disconnect()
  if (chart) {
    chart.dispose()
    chart = null
  }
})
</script>

<style scoped>
.chart-card {
  background: #fff;
  border-radius: var(--app-card-radius);
  padding: 14px 16px 6px;
  box-shadow: 0 1px 3px rgba(15, 43, 51, 0.06);
}

.chart-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 6px;
}

.chart-title {
  font-size: 14px;
  font-weight: 600;
  color: #253238;
  display: flex;
  align-items: center;
  gap: 8px;
}

.chart-title::before {
  content: '';
  width: 3px;
  height: 13px;
  border-radius: 2px;
  background: var(--el-color-primary);
}

.chart-body {
  width: 100%;
}
</style>
