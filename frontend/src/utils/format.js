// 通用格式化工具

export function formatDate(value, withTime = false) {
  if (!value) return '-'
  const text = String(value)
  if (text.length <= 10) return text
  const normalized = text.replace('T', ' ')
  return withTime ? normalized.slice(0, 16) : normalized.slice(0, 10)
}

export function formatDateTime(value) {
  return formatDate(value, true)
}

export function calcAge(birthDate) {
  if (!birthDate) return '-'
  const birth = new Date(birthDate)
  if (Number.isNaN(birth.getTime())) return '-'
  const now = new Date()
  let age = now.getFullYear() - birth.getFullYear()
  const m = now.getMonth() - birth.getMonth()
  if (m < 0 || (m === 0 && now.getDate() < birth.getDate())) {
    age -= 1
  }
  return age >= 0 ? age : '-'
}

export function genderText(gender) {
  if (gender === 1) return '男'
  if (gender === 2) return '女'
  return '-'
}

export function maskIdCard(idCard) {
  if (!idCard) return '-'
  if (idCard.length < 10) return idCard
  return `${idCard.slice(0, 6)}********${idCard.slice(-4)}`
}

export function maskPhone(phone) {
  if (!phone || phone.length !== 11) return phone || '-'
  return `${phone.slice(0, 3)}****${phone.slice(-4)}`
}

export function splitTags(tags) {
  if (!tags) return []
  return tags.split(',').map((item) => item.trim()).filter(Boolean)
}

export function formatValue(value, unit = '') {
  if (value === null || value === undefined || value === '') return '-'
  return `${value}${unit}`
}

export function downloadBlob(blob, filename) {
  const url = window.URL.createObjectURL(blob)
  const link = document.createElement('a')
  link.href = url
  link.download = filename
  document.body.appendChild(link)
  link.click()
  document.body.removeChild(link)
  window.URL.revokeObjectURL(url)
}
