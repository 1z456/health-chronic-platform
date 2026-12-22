import request from '@/utils/request'

export const pageChronics = (params) => request.get('/chronics/page', { params })
export const createChronic = (data) => request.post('/chronics', data)
export const updateChronic = (id, data) => request.put(`/chronics/${id}`, data)
export const deleteChronic = (id) => request.delete(`/chronics/${id}`)
export const chronicsByResident = (residentId) => request.get(`/chronics/by-resident/${residentId}`)
