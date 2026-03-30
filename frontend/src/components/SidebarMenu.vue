<template>
  <div class="sidebar-shell">
    <div class="sidebar-shell__header">
      <span class="sidebar-shell__label">Navigation</span>
      <strong>{{ roleTitle }}</strong>
      <p>{{ roleDescription }}</p>
    </div>

    <el-menu :default-active="activeMenu" class="sidebar-menu" router>
      <el-menu-item v-for="item in menus" :key="item.path" :index="item.path">
        <el-icon><component :is="item.icon" /></el-icon>
        <span>{{ item.title }}</span>
      </el-menu-item>
    </el-menu>
  </div>
</template>

<script>
import {
  Check,
  ChatDotRound,
  DataAnalysis,
  Document,
  List,
  Money,
  OfficeBuilding,
  Operation,
  User
} from '@element-plus/icons-vue'
import { getStoredRole } from '../role'

const MENU_CONFIG = {
  user: [
    { path: '/expense', title: '费用中心', icon: Money },
    { path: '/department', title: '部门组织', icon: OfficeBuilding },
    { path: '/approval-progress', title: '审批进度', icon: List },
    { path: '/chatbot', title: '智能问答', icon: ChatDotRound },
    { path: '/user/profile', title: '个人中心', icon: User }
  ],
  finance: [
    { path: '/expense', title: '费用中心', icon: Money },
    { path: '/department', title: '部门组织', icon: OfficeBuilding },
    { path: '/approval', title: '审批处理', icon: Check },
    { path: '/statistics', title: '数据看板', icon: DataAnalysis },
    { path: '/chatbot', title: '智能问答', icon: ChatDotRound },
    { path: '/user/profile', title: '个人中心', icon: User }
  ],
  admin: [
    { path: '/workflow', title: '流程设计', icon: Operation },
    { path: '/expense', title: '费用中心', icon: Money },
    { path: '/approval', title: '审批处理', icon: Check },
    { path: '/department', title: '部门组织', icon: OfficeBuilding },
    { path: '/statistics', title: '数据看板', icon: DataAnalysis },
    { path: '/chatbot', title: '智能问答', icon: ChatDotRound },
    { path: '/user/profile', title: '个人中心', icon: Document }
  ]
}

const ROLE_META = {
  admin: {
    title: '管理员工作台',
    description: '管理流程、组织结构与关键运营指标。'
  },
  finance: {
    title: '财务工作台',
    description: '集中处理审批任务与财务分析。'
  },
  user: {
    title: '员工工作台',
    description: '提交报销、跟进审批并查询制度。'
  }
}

export default {
  name: 'SidebarMenu',
  computed: {
    activeMenu() {
      return this.$route.path
    },
    role() {
      return getStoredRole()
    },
    menus() {
      return MENU_CONFIG[this.role] || MENU_CONFIG.user
    },
    roleTitle() {
      return (ROLE_META[this.role] || ROLE_META.user).title
    },
    roleDescription() {
      return (ROLE_META[this.role] || ROLE_META.user).description
    }
  }
}
</script>

<style scoped>
.sidebar-shell {
  height: 100%;
  padding: 16px;
  border: 1px solid rgba(255, 255, 255, 0.72);
  border-radius: 28px;
  background: rgba(255, 255, 255, 0.78);
  box-shadow: var(--app-shadow);
  backdrop-filter: blur(18px);
}

.sidebar-shell__header {
  margin-bottom: 16px;
  padding: 14px 14px 12px;
  border-radius: 18px;
  background: linear-gradient(140deg, rgba(22, 93, 115, 0.1), rgba(201, 107, 49, 0.08));
}

.sidebar-shell__label {
  display: inline-block;
  margin-bottom: 6px;
  color: var(--app-primary);
  font-size: 11px;
  font-weight: 700;
  letter-spacing: 0.14em;
  text-transform: uppercase;
}

.sidebar-shell__header strong {
  display: block;
  font-size: 18px;
}

.sidebar-shell__header p {
  margin: 8px 0 0;
  color: var(--app-muted);
  font-size: 13px;
  line-height: 1.6;
}

.sidebar-menu {
  border-right: none;
  background: transparent;
}

.sidebar-menu :deep(.el-menu-item) {
  height: 48px;
  margin-bottom: 6px;
  border-radius: 14px;
  color: #31424f;
}

.sidebar-menu :deep(.el-menu-item:hover) {
  background: rgba(22, 93, 115, 0.08);
}

.sidebar-menu :deep(.el-menu-item.is-active) {
  background: linear-gradient(135deg, rgba(22, 93, 115, 0.16), rgba(201, 107, 49, 0.15));
  color: #183847;
  font-weight: 700;
}

.sidebar-menu :deep(.el-icon) {
  margin-right: 10px;
}
</style>
