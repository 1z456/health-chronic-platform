import request from '@/utils/request'

export const pageExams = (params) => request.get('/exams/page', { params })
export const createExam = (data) => request.post('/exams', data)
export const updateExam = (id, data) => request.put(`/exams/${id}`, data)
export const deleteExam = (id) => request.delete(`/exams/${id}`)
export const examTrend = (residentId) => request.get('/exams/trend', { params: { residentId } })
export const importExams = (file) => {
  const form = new FormData()
  form.append('file', file)
  return request.post('/exams/import', form, { headers: { 'Content-Type': 'multipart/form-data' } })
}
export const downloadTemplate = () => request.get('/exams/template', { responseType: 'blob' })
