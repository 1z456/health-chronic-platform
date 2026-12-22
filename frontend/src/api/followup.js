import request from '@/utils/request'

export const pagePlans = (params) => request.get('/followup-plans/page', { params })
export const duePlans = (days = 7) => request.get('/followup-plans/due', { params: { days } })
export const planSummary = () => request.get('/followup-plans/summary')
export const createPlan = (data) => request.post('/followup-plans', data)
export const updatePlan = (id, data) => request.put(`/followup-plans/${id}`, data)
export const abortPlan = (id) => request.put(`/followup-plans/${id}/abort`)
export const deletePlan = (id) => request.delete(`/followup-plans/${id}`)

export const pageRecords = (params) => request.get('/followup-records/page', { params })
export const recordsByPlan = (planId) => request.get(`/followup-records/by-plan/${planId}`)
export const createRecord = (data) => request.post('/followup-records', data)
export const updateRecord = (id, data) => request.put(`/followup-records/${id}`, data)
export const deleteRecord = (id) => request.delete(`/followup-records/${id}`)

export const listInterventions = (residentId) => request.get(`/interventions/by-resident/${residentId}`)
export const listInterventionsByFollowup = (followupId) => request.get(`/interventions/by-followup/${followupId}`)
export const createIntervention = (data) => request.post('/interventions', data)
export const deleteIntervention = (id) => request.delete(`/interventions/${id}`)

export const getPlan = (id) => request.get(`/followup-plans/${id}`)
