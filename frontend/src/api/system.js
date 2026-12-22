import request from '@/utils/request'

export const pageUsers = (params) => request.get('/system/users/page', { params })
export const createUser = (data) => request.post('/system/users', data)
export const updateUser = (id, data) => request.put(`/system/users/${id}`, data)
export const changeUserStatus = (id, status) => request.put(`/system/users/${id}/status`, null, { params: { status } })
export const resetUserPassword = (id) => request.put(`/system/users/${id}/password`)
export const deleteUser = (id) => request.delete(`/system/users/${id}`)

export const listRoles = () => request.get('/system/roles')
export const createRole = (data) => request.post('/system/roles', data)
export const updateRole = (id, data) => request.put(`/system/roles/${id}`, data)
export const deleteRole = (id) => request.delete(`/system/roles/${id}`)
export const menuTree = () => request.get('/system/menus/tree')
export const roleMenus = (id) => request.get(`/system/roles/${id}/menus`)
export const assignMenus = (id, menuIds) => request.put(`/system/roles/${id}/menus`, { menuIds })

export const listDicts = (dictType) => request.get('/system/dicts', { params: { dictType } })
export const createDict = (data) => request.post('/system/dicts', data)
export const updateDict = (id, data) => request.put(`/system/dicts/${id}`, data)
export const deleteDict = (id) => request.delete(`/system/dicts/${id}`)

export const pageLogs = (params) => request.get('/system/logs/page', { params })
