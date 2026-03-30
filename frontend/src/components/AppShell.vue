<template>
  <div class="app-shell">
    <div class="app-shell__glow app-shell__glow--left"></div>
    <div class="app-shell__glow app-shell__glow--right"></div>

    <header class="app-shell__topbar">
      <div class="app-shell__brand">
        <div class="brand-mark">IA</div>
        <div class="brand-copy">
          <span class="brand-kicker">Intelligent Audit</span>
          <strong>企业智能审核平台</strong>
        </div>
      </div>

      <div class="app-shell__actions">
        <slot name="topbar-actions"></slot>
        <span class="badge-pill">{{ roleLabel }}</span>
        <el-dropdown @command="handleCommand">
          <span class="app-shell__user">
            <el-icon><UserFilled /></el-icon>
            <span>{{ username || '用户' }}</span>
            <el-icon class="app-shell__arrow"><ArrowDown /></el-icon>
          </span>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="profile">个人中心</el-dropdown-item>
              <el-dropdown-item command="logout">退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>
    </header>

    <div class="app-shell__body">
      <aside class="app-shell__sidebar">
        <SidebarMenu />
      </aside>

      <main class="app-shell__main">
        <section class="app-shell__hero">
          <div class="app-shell__hero-copy">
            <div class="app-shell__eyebrow">{{ eyebrow }}</div>
            <h1>{{ pageTitle }}</h1>
            <p>{{ pageDescription }}</p>
          </div>
          <div v-if="$slots['hero-aside']" class="app-shell__hero-side">
            <slot name="hero-aside"></slot>
          </div>
        </section>

        <slot></slot>
      </main>
    </div>
  </div>
</template>

<script>
import { ArrowDown, UserFilled } from '@element-plus/icons-vue'
import SidebarMenu from './SidebarMenu.vue'
import { getStoredRole } from '../role'

const ROLE_LABEL_MAP = {
  admin: '管理员视图',
  finance: '财务视图',
  user: '员工视图'
}

export default {
  name: 'AppShell',
  components: {
    ArrowDown,
    SidebarMenu,
    UserFilled
  },
  props: {
    pageTitle: {
      type: String,
      required: true
    },
    pageDescription: {
      type: String,
      default: ''
    },
    eyebrow: {
      type: String,
      default: 'Workspace'
    },
    username: {
      type: String,
      default: ''
    }
  },
  computed: {
    roleLabel() {
      const role = getStoredRole()
      return ROLE_LABEL_MAP[role] || '业务视图'
    }
  },
  methods: {
    handleCommand(command) {
      if (command === 'profile') {
        this.$router.push('/user/profile')
        return
      }
      if (command === 'logout') {
        localStorage.clear()
        this.$router.push('/')
      }
    }
  }
}
</script>

<style scoped>
.app-shell {
  position: relative;
  min-height: 100vh;
  padding: 18px;
}

.app-shell__glow {
  position: fixed;
  width: 280px;
  height: 280px;
  border-radius: 50%;
  filter: blur(18px);
  opacity: 0.45;
  pointer-events: none;
}

.app-shell__glow--left {
  top: -80px;
  left: -40px;
  background: rgba(201, 107, 49, 0.18);
}

.app-shell__glow--right {
  top: 80px;
  right: -70px;
  background: rgba(22, 93, 115, 0.18);
}

.app-shell__topbar {
  position: sticky;
  top: 0;
  z-index: 10;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 18px;
  margin-bottom: 18px;
  padding: 14px 18px;
  border: 1px solid rgba(255, 255, 255, 0.65);
  border-radius: 24px;
  background: rgba(16, 32, 46, 0.84);
  backdrop-filter: blur(18px);
  box-shadow: 0 18px 40px rgba(24, 39, 56, 0.2);
}

.app-shell__brand,
.app-shell__actions,
.app-shell__user {
  display: flex;
  align-items: center;
}

.app-shell__brand {
  gap: 14px;
}

.brand-mark {
  width: 46px;
  height: 46px;
  border-radius: 16px;
  display: grid;
  place-items: center;
  background: linear-gradient(135deg, #d8813b, #165d73);
  color: #fff;
  font-weight: 800;
  letter-spacing: 0.08em;
}

.brand-copy {
  display: flex;
  flex-direction: column;
  color: #fff;
}

.brand-copy strong {
  font-size: 18px;
}

.brand-kicker {
  color: rgba(234, 242, 247, 0.76);
  font-size: 11px;
  letter-spacing: 0.12em;
  text-transform: uppercase;
}

.app-shell__actions {
  gap: 12px;
  color: #fff;
}

.app-shell__user {
  gap: 8px;
  padding: 9px 14px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.12);
  color: #fff;
  cursor: pointer;
  transition: background-color 0.2s ease;
}

.app-shell__user:hover {
  background: rgba(255, 255, 255, 0.18);
}

.app-shell__arrow {
  opacity: 0.75;
}

.app-shell__body {
  display: grid;
  grid-template-columns: 250px minmax(0, 1fr);
  gap: 18px;
  align-items: start;
}

.app-shell__sidebar {
  position: sticky;
  top: 92px;
  min-height: calc(100vh - 128px);
}

.app-shell__main {
  display: grid;
  gap: 18px;
}

.app-shell__hero {
  display: flex;
  align-items: stretch;
  justify-content: space-between;
  gap: 18px;
  padding: 24px 26px;
  border-radius: 28px;
  background:
    radial-gradient(circle at top right, rgba(201, 107, 49, 0.2), transparent 28%),
    linear-gradient(135deg, rgba(255, 255, 255, 0.88), rgba(247, 241, 234, 0.82));
  border: 1px solid rgba(255, 255, 255, 0.72);
  box-shadow: var(--app-shadow);
  backdrop-filter: blur(14px);
}

.app-shell__hero-copy {
  max-width: 720px;
}

.app-shell__eyebrow {
  color: var(--app-primary);
  font-size: 12px;
  font-weight: 700;
  letter-spacing: 0.16em;
  text-transform: uppercase;
}

.app-shell__hero h1 {
  margin: 10px 0 8px;
  font-size: clamp(28px, 3vw, 40px);
  line-height: 1.05;
  letter-spacing: -0.04em;
}

.app-shell__hero p {
  margin: 0;
  max-width: 720px;
  color: var(--app-muted);
  font-size: 15px;
  line-height: 1.7;
}

.app-shell__hero-side {
  min-width: 220px;
  display: flex;
  align-items: stretch;
}

@media (max-width: 1100px) {
  .app-shell__body {
    grid-template-columns: 1fr;
  }

  .app-shell__sidebar {
    position: static;
    min-height: auto;
  }

  .app-shell__hero {
    flex-direction: column;
  }
}

@media (max-width: 720px) {
  .app-shell {
    padding: 10px;
  }

  .app-shell__topbar {
    padding: 12px 14px;
    border-radius: 20px;
    flex-wrap: wrap;
  }

  .brand-copy strong {
    font-size: 16px;
  }

  .app-shell__actions {
    width: 100%;
    justify-content: space-between;
  }

  .app-shell__hero {
    padding: 20px;
    border-radius: 22px;
  }
}
</style>
