import request from '@/utils/request'

export const pageAlerts = (params) => request.get('/alerts/page', { params })
export const pendingAlertCount = () => request.get('/alerts/pending-count')
export const handleAlert = (id, data) => request.put(`/alerts/${id}/handle`, data)
