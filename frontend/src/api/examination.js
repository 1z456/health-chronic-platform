import request from '@/utils/request'

// 体检数据
export const pageExam = (params) => request.get('/examination/page', { params })
export const addExam = (data) => request.post('/examination', data)
export const updateExam = (data) => request.put('/examination', data)
export const deleteExam = (id) => request.delete(`/examination/${id}`)
