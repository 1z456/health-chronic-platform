import { defineStore } from 'pinia'
import { dictByType } from '@/api/dict'

export const useDictStore = defineStore('dict', {
  state: () => ({
    cache: {}
  }),
  actions: {
    async load(dictType) {
      if (this.cache[dictType]) return this.cache[dictType]
      const res = await dictByType(dictType)
      this.cache[dictType] = (res.data || []).map((item) => ({
        label: item.dictName,
        value: item.dictName
      }))
      return this.cache[dictType]
    }
  }
})
