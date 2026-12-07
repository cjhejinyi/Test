/** 路由配置：列表 → 创建 → 详情 */
import { createRouter, createWebHistory, type RouteRecordRaw } from 'vue-router'

const routes: RouteRecordRaw[] = [
  {
    path: '/',
    redirect: { name: 'fault-list' },
  },
  {
    path: '/faults',
    name: 'fault-list',
    component: () => import('@/views/FaultList.vue'),
  },
  {
    path: '/faults/new',
    name: 'fault-create',
    component: () => import('@/views/FaultCreate.vue'),
  },
  {
    path: '/faults/:id',
    name: 'fault-detail',
    component: () => import('@/views/FaultDetail.vue'),
    props: true,
  },
]

export const router = createRouter({
  history: createWebHistory(),
  routes,
})
