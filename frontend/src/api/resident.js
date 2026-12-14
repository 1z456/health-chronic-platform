import request from '@/utils/request'

export const pageResident = (params) => request.get('/resident/page', { params })
export const addResident = (data) => request.post('/resident', data)
export const updateResident = (data) => request.put('/resident', data)
export const deleteResident = (id) => request.delete(`/resident/${id}`)
export const getResident = (id) => request.get(`/resident/${id}`)
