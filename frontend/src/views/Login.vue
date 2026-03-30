<template>
  <div class="login-page">
    <div class="login-page__panel">
      <section class="login-page__intro">
        <div class="login-page__badge">Intelligent Expense Flow</div>
        <h1>让报销审批更快，也更清楚。</h1>
        <p>
          统一处理费用申请、流程审批、财务分析与制度问答。
          把原本分散的提交、流转、追踪和答疑放到同一个工作台里。
        </p>

        <div class="login-page__stats">
          <div class="intro-tile">
            <span>审批状态</span>
            <strong>全链路可追踪</strong>
          </div>
          <div class="intro-tile">
            <span>权限模型</span>
            <strong>角色分层访问</strong>
          </div>
          <div class="intro-tile">
            <span>智能服务</span>
            <strong>RAG 制度问答</strong>
          </div>
        </div>
      </section>

      <section class="login-card">
        <div class="login-card__head">
          <span class="login-card__eyebrow">Sign In</span>
          <h2>进入企业智能审核平台</h2>
          <p>输入账号密码后进入对应角色工作台。</p>
        </div>

        <el-form ref="loginFormRef" :model="loginForm" :rules="rules" label-position="top">
          <el-form-item label="用户名" prop="username">
            <el-input v-model="loginForm.username" placeholder="请输入用户名" />
          </el-form-item>
          <el-form-item label="密码" prop="password">
            <el-input v-model="loginForm.password" type="password" show-password placeholder="请输入密码" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" class="login-button" @click="handleLogin">登录系统</el-button>
          </el-form-item>
        </el-form>

        <div class="login-card__accounts">
          <span>快速体验</span>
          <div class="account-list">
            <button class="account-chip" type="button" @click="fillDemo('admin')">管理员</button>
            <button class="account-chip" type="button" @click="fillDemo('finance')">财务</button>
            <button class="account-chip" type="button" @click="fillDemo('user')">员工</button>
          </div>
        </div>
      </section>
    </div>
  </div>
</template>

<script>
import { authApi } from '../api/index.js'
import { normalizeRole } from '../role'

const DEMO_ACCOUNTS = {
  admin: {
    username: 'admin',
    password: '123456'
  },
  finance: {
    username: 'lisi',
    password: '123456'
  },
  user: {
    username: 'zhangsan',
    password: '123456'
  }
}

export default {
  name: 'Login',
  data() {
    return {
      loginForm: {
        username: 'admin',
        password: '123456'
      },
      rules: {
        username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
        password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
      }
    }
  },
  methods: {
    fillDemo(type) {
      this.loginForm = { ...DEMO_ACCOUNTS[type] }
    },
    handleLogin() {
      this.$refs.loginFormRef.validate(valid => {
        if (!valid) {
          this.$message.error('请输入正确的用户名和密码')
          return
        }

        authApi.login(this.loginForm)
          .then(response => {
            if (response.code !== 200) {
              this.$message.error(response.message || '登录失败')
              return
            }

            const normalizedRole = normalizeRole(response.data.role)

            localStorage.setItem('token', response.data.token)
            localStorage.setItem('username', response.data.username)
            localStorage.setItem('userRole', normalizedRole)
            localStorage.setItem('userId', response.data.userId)

            if (normalizedRole === 'admin') {
              this.$router.push('/workflow')
            } else if (normalizedRole === 'finance') {
              this.$router.push('/approval')
            } else {
              this.$router.push('/expense')
            }
          })
          .catch(error => {
            this.$message.error('登录失败，请检查网络连接')
            console.error('Login error:', error)
          })
      })
    }
  }
}
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  display: grid;
  place-items: center;
  padding: 28px;
}

.login-page__panel {
  width: min(1120px, 100%);
  display: grid;
  grid-template-columns: 1.15fr 0.85fr;
  gap: 24px;
  align-items: stretch;
}

.login-page__intro,
.login-card {
  border: 1px solid rgba(255, 255, 255, 0.76);
  border-radius: 32px;
  box-shadow: var(--app-shadow);
  backdrop-filter: blur(18px);
}

.login-page__intro {
  padding: 40px;
  background:
    radial-gradient(circle at top right, rgba(201, 107, 49, 0.24), transparent 28%),
    linear-gradient(140deg, rgba(13, 30, 42, 0.92), rgba(22, 93, 115, 0.85));
  color: #fff;
}

.login-page__badge {
  display: inline-flex;
  align-items: center;
  padding: 8px 12px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.12);
  font-size: 12px;
  letter-spacing: 0.12em;
  text-transform: uppercase;
}

.login-page__intro h1 {
  margin: 20px 0 12px;
  max-width: 540px;
  font-size: clamp(38px, 5vw, 58px);
  line-height: 0.98;
  letter-spacing: -0.06em;
}

.login-page__intro p {
  max-width: 560px;
  color: rgba(240, 245, 248, 0.78);
  font-size: 16px;
  line-height: 1.8;
}

.login-page__stats {
  display: grid;
  gap: 14px;
  margin-top: 34px;
}

.intro-tile {
  padding: 18px 20px;
  border-radius: 20px;
  background: rgba(255, 255, 255, 0.1);
  border: 1px solid rgba(255, 255, 255, 0.14);
}

.intro-tile span {
  display: block;
  color: rgba(240, 245, 248, 0.7);
  font-size: 12px;
}

.intro-tile strong {
  display: block;
  margin-top: 8px;
  font-size: 20px;
}

.login-card {
  padding: 32px 28px;
  background: rgba(255, 255, 255, 0.88);
}

.login-card__head h2 {
  margin: 10px 0 8px;
  font-size: 30px;
  line-height: 1.1;
}

.login-card__head p,
.login-card__accounts span {
  color: var(--app-muted);
}

.login-card__eyebrow {
  color: var(--app-primary);
  font-size: 12px;
  font-weight: 700;
  letter-spacing: 0.14em;
  text-transform: uppercase;
}

.login-button {
  width: 100%;
  min-height: 48px;
}

.login-card__accounts {
  margin-top: 18px;
  padding-top: 18px;
  border-top: 1px solid rgba(33, 53, 71, 0.08);
}

.account-list {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
  margin-top: 12px;
}

.account-chip {
  padding: 10px 14px;
  border: 1px solid rgba(22, 93, 115, 0.12);
  border-radius: 999px;
  background: rgba(22, 93, 115, 0.06);
  color: var(--app-primary);
  cursor: pointer;
  transition: transform 0.2s ease, background-color 0.2s ease;
}

.account-chip:hover {
  transform: translateY(-1px);
  background: rgba(22, 93, 115, 0.1);
}

@media (max-width: 960px) {
  .login-page__panel {
    grid-template-columns: 1fr;
  }

  .login-page__intro,
  .login-card {
    padding: 28px 22px;
  }
}
</style>
