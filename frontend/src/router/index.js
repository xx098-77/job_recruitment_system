import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/',
    name: 'PositionList',
    component: () => import('../views/PositionList.vue'),
    meta: { title: '岗位列表' }
  },
  {
    path: '/dashboard',
    name: 'Dashboard',
    component: () => import('../views/Dashboard.vue'),
    meta: { title: '统计看板' }
  },
  {
    path: '/approval',
    name: 'Approval',
    component: () => import('../views/Approval.vue'),
    meta: { title: '审批管理' }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router