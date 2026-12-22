import Layout from '@/layout/index.vue'

// 静态路由表：页面组件在此注册，菜单可见性由后端角色菜单控制
export const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue'),
    meta: { title: '登录', public: true }
  },
  {
    path: '/',
    component: Layout,
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/index.vue'),
        meta: { title: '统计分析看板', icon: 'DataLine' }
      },
      {
        path: 'residents',
        name: 'ResidentList',
        component: () => import('@/views/resident/index.vue'),
        meta: { title: '居民档案', icon: 'User' }
      },
      {
        path: 'residents/:id',
        name: 'ResidentDetail',
        component: () => import('@/views/resident/detail.vue'),
        meta: { title: '档案详情', activeMenu: '/residents' }
      },
      {
        path: 'exams',
        name: 'ExamList',
        component: () => import('@/views/exam/index.vue'),
        meta: { title: '体检数据', icon: 'Document' }
      },
      {
        path: 'chronics',
        name: 'ChronicList',
        component: () => import('@/views/chronic/index.vue'),
        meta: { title: '慢病管理', icon: 'FirstAidKit' }
      },
      {
        path: 'followups/plans',
        name: 'FollowupPlans',
        component: () => import('@/views/followup/plan.vue'),
        meta: { title: '随访计划', icon: 'AlarmClock' }
      },
      {
        path: 'followups/records',
        name: 'FollowupRecords',
        component: () => import('@/views/followup/record.vue'),
        meta: { title: '随访记录', icon: 'Notebook' }
      },
      {
        path: 'alerts',
        name: 'AlertList',
        component: () => import('@/views/alert/index.vue'),
        meta: { title: '健康预警', icon: 'Warning' }
      },
      {
        path: 'system/users',
        name: 'SysUser',
        component: () => import('@/views/system/user.vue'),
        meta: { title: '用户管理', icon: 'UserFilled' }
      },
      {
        path: 'system/roles',
        name: 'SysRole',
        component: () => import('@/views/system/role.vue'),
        meta: { title: '角色管理', icon: 'Avatar' }
      },
      {
        path: 'system/dicts',
        name: 'SysDict',
        component: () => import('@/views/system/dict.vue'),
        meta: { title: '字典管理', icon: 'Collection' }
      },
      {
        path: 'system/logs',
        name: 'SysLog',
        component: () => import('@/views/system/log.vue'),
        meta: { title: '操作日志', icon: 'Tickets' }
      }
    ]
  },
  {
    path: '/403',
    name: 'Forbidden',
    component: () => import('@/views/error/403.vue'),
    meta: { title: '无权访问', public: true }
  },
  {
    path: '/404',
    name: 'NotFound',
    component: () => import('@/views/error/404.vue'),
    meta: { title: '页面不存在', public: true }
  },
  {
    path: '/:pathMatch(.*)*',
    redirect: '/404'
  }
]
