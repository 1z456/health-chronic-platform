<template>
  <el-select
    :model-value="modelValue"
    filterable
    remote
    clearable
    reserve-keyword
    :remote-method="search"
    :loading="loading"
    placeholder="输入姓名或档案编号检索"
    style="width: 100%"
    @update:model-value="handleChange"
  >
    <el-option
      v-for="item in options"
      :key="item.id"
      :label="`${item.name}（${item.archiveNo}）`"
      :value="item.id"
    />
  </el-select>
</template>

<script setup>
import { onMounted, ref, watch } from 'vue'
import { residentOptions } from '@/api/resident'

const props = defineProps({
  modelValue: { type: String, default: '' }
})
const emit = defineEmits(['update:modelValue', 'change'])

const options = ref([])
const loading = ref(false)

async function search(keyword) {
  loading.value = true
  try {
    const res = await residentOptions(keyword)
    options.value = res.data || []
  } finally {
    loading.value = false
  }
}

function handleChange(value) {
  emit('update:modelValue', value)
  const current = options.value.find((item) => item.id === value)
  emit('change', current || null)
}

watch(
  () => props.modelValue,
  (value) => {
    if (value && !options.value.some((item) => item.id === value)) {
      search('')
    }
  }
)

onMounted(() => search(''))
</script>
