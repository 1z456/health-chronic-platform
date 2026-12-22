import request from '@/utils/request'

export const getDashboard = (params) => request.get('/stats/dashboard', { params })
