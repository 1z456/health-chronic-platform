import request from '@/utils/request'

export const login = (data) => request.post('/auth/login', data)
export const logout = () => request.post('/auth/logout')
export const getProfile = () => request.get('/auth/me')
export const getMenus = () => request.get('/auth/menus')
export const changePassword = (data) => request.put('/auth/password', data)
