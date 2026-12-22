<template>
  <el-tag :type="tagType" size="small" effect="light" round>{{ level }}</el-tag>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({ level: { type: String, default: '低' } })

const tagType = computed(() => {
  if (props.level === '高') return 'danger'
  if (props.level === '中') return 'warning'
  return 'info'
})
</script>
