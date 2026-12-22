// 页面下拉选项常量（与后端字典保持一致，字典变更后可改为接口获取）

export const GENDER_OPTIONS = [
  { label: '男', value: 1 },
  { label: '女', value: 2 }
]

export const DISEASE_OPTIONS = [
  { label: '高血压', value: '高血压' },
  { label: '糖尿病', value: '糖尿病' }
]

export const HYPERTENSION_GRADES = ['1 级（低危）', '2 级（中危）', '3 级（高危）']
export const DIABETES_GRADES = ['低危', '中危', '高危']
export const GRADE_OPTIONS = [...HYPERTENSION_GRADES, ...DIABETES_GRADES]

export const MANAGE_STATUS_OPTIONS = ['管理中', '已结案', '已转诊']
export const FOLLOWUP_TYPE_OPTIONS = ['门诊', '电话', '上门']
export const PLAN_STATUS_OPTIONS = ['待执行', '进行中', '已完成', '已中止']
export const COMPLIANCE_OPTIONS = ['规律', '间断', '未服药']
export const INTERVENTION_TYPE_OPTIONS = ['用药调整', '饮食指导', '运动指导', '转诊建议', '健康教育']
export const ALERT_LEVEL_OPTIONS = ['高', '中', '低']
export const ALERT_STATUS_OPTIONS = ['待处置', '已处置', '已忽略']

export const CYCLE_OPTIONS = [
  { label: '每月一次', value: '每月一次', days: 30 },
  { label: '每季度一次', value: '每季度一次', days: 90 },
  { label: '每半年一次', value: '每半年一次', days: 180 }
]

export const ROLE_OPTIONS = [
  { label: '系统管理员', value: 'ADMIN' },
  { label: '社区医生', value: 'DOCTOR' },
  { label: '慢病管理专员', value: 'MANAGER' },
  { label: '统计管理人员', value: 'STATISTIC' }
]
