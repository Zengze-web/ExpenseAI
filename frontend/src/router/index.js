import { createRouter, createWebHistory } from 'vue-router'
import { getStoredRole } from '../role'

const routes = [
  { path: '/', name: 'Login', component: () => import('../views/Login.vue') },
  { path: '/workflow', name: 'Workflow', component: () => import('../views/Workflow.vue'), meta: { requiresAuth: true, roles: ['admin'] } },
  { path: '/expense', name: 'Expense', component: () => import('../views/Expense.vue'), meta: { requiresAuth: true, roles: ['admin', 'finance', 'user'] } },
  { path: '/approval', name: 'Approval', component: () => import('../views/Approval.vue'), meta: { requiresAuth: true, roles: ['admin', 'finance'] } },
  { path: '/approval-progress', name: 'ApprovalProgress', component: () => import('../views/ApprovalProgress.vue'), meta: { requiresAuth: true, roles: ['admin', 'finance', 'user'] } },
  { path: '/chatbot', name: 'Chatbot', component: () => import('../views/Chatbot.vue'), meta: { requiresAuth: true, roles: ['admin', 'finance', 'user'] } },
  { path: '/department', name: 'Department', component: () => import('../views/Department.vue'), meta: { requiresAuth: true, roles: ['admin', 'finance', 'user'] } },
  { path: '/statistics', name: 'Statistics', component: () => import('../views/Statistics.vue'), meta: { requiresAuth: true, roles: ['admin', 'finance'] } },
  { path: '/user/profile', name: 'UserProfile', component: () => import('../views/UserProfile.vue'), meta: { requiresAuth: true, roles: ['admin', 'finance', 'user'] } }
]

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes
})

router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  const userRole = getStoredRole()

  if (!to.matched.some(record => record.meta.requiresAuth)) {
    next()
    return
  }

  if (!token) {
    next({ path: '/' })
    return
  }

  const requiresRoles = to.meta.roles || []
  if (requiresRoles.length > 0 && !requiresRoles.includes(userRole)) {
    next({ path: '/expense' })
    return
  }

  next()
})

export default router
