import request from '@/utils/request'

// 慢病档案
export const pageChronic = (params) => request.get('/chronic/page', { params })
export const addChronic = (data) => request.post('/chronic', data)
export const updateChronic = (data) => request.put('/chronic', data)
export const deleteChronic = (id) => request.delete(`/chronic/${id}`)
