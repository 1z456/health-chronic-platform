<template>
  <div class="stat-card">
    <div class="stat-icon" :style="{ background: `${color}1a`, color }">
      <el-icon><component :is="icon" /></el-icon>
    </div>
    <div class="stat-content">
      <div class="stat-label">{{ label }}</div>
      <div class="stat-value">
        <span>{{ display }}</span>
        <em v-if="unit">{{ unit }}</em>
      </div>
      <div v-if="hint" class="stat-hint">{{ hint }}</div>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  label: String,
  value: [Number, String],
  unit: { type: String, default: '' },
  icon: { type: String, default: 'DataLine' },
  color: { type: String, default: '#14a37f' },
  hint: { type: String, default: '' }
})

const display = computed(() => {
  if (props.value === null || props.value === undefined || props.value === '') return '0'
  return props.value
})
</script>

<style scoped>
.stat-card {
  background: #fff;
  border-radius: var(--app-card-radius);
  padding: 18px;
  display: flex;
  align-items: center;
  gap: 14px;
  box-shadow: 0 1px 3px rgba(15, 43, 51, 0.06);
}

.stat-icon {
  width: 46px;
  height: 46px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 22px;
  flex-shrink: 0;
}

.stat-label {
  color: var(--app-text-secondary);
  font-size: 13px;
}

.stat-value {
  font-size: 26px;
  font-weight: 700;
  line-height: 34px;
  color: #1d2b31;
  font-variant-numeric: tabular-nums;
}

.stat-value em {
  font-size: 13px;
  font-style: normal;
  font-weight: 500;
  color: var(--app-text-secondary);
  margin-left: 3px;
}

.stat-hint {
  font-size: 12px;
  color: #93a3aa;
}
</style>
