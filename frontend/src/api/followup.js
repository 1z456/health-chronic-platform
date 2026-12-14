import request from '@/utils/request'

// 随访计划
export const pageFollowup = (params) => request.get('/followup/page', { params })
export const addFollowup = (data) => request.post('/followup', data)
export const updateFollowup = (data) => request.put('/followup', data)
export const finishFollowup = (id) => request.put(`/followup/done/${id}`)
export const deleteFollowup = (id) => request.delete(`/followup/${id}`)
