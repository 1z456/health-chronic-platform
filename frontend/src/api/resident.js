import request from '@/utils/request'

export const pageResidents = (params) => request.get('/residents/page', { params })
export const getResident = (id) => request.get(`/residents/${id}`)
export const createResident = (data) => request.post('/residents', data)
export const updateResident = (id, data) => request.put(`/residents/${id}`, data)
export const deleteResident = (id) => request.delete(`/residents/${id}`)
export const residentOptions = (keyword) => request.get('/residents/options', { params: { keyword } })
