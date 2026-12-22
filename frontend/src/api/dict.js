import request from '@/utils/request'

export const dictByType = (dictType) => request.get(`/dicts/${dictType}`)
