<template>
  <AppShell
    eyebrow="Profile"
    page-title="个人中心"
    page-description="维护姓名、部门、岗位与联系方式。保存后会影响审批展示和组织归属。"
    :username="userForm.username || username"
  >
    <template #hero-aside>
      <div class="hero-side">
        <span class="badge-pill">账号 {{ userForm.username || '-' }}</span>
        <span class="badge-pill">部门 {{ currentDepartmentName }}</span>
      </div>
    </template>

    <div class="page-stack">
      <section class="summary-grid">
        <article class="summary-tile">
          <div class="summary-tile__label">用户名</div>
          <div class="summary-tile__value summary-tile__value--text">{{ userForm.username || '-' }}</div>
          <div class="summary-tile__hint">登录使用的唯一账号标识</div>
        </article>
        <article class="summary-tile">
          <div class="summary-tile__label">当前部门</div>
          <div class="summary-tile__value summary-tile__value--text">{{ currentDepartmentName }}</div>
          <div class="summary-tile__hint">用于流程归属与组织展示</div>
        </article>
        <article class="summary-tile">
          <div class="summary-tile__label">岗位</div>
          <div class="summary-tile__value summary-tile__value--text">{{ userForm.position || '未填写' }}</div>
          <div class="summary-tile__hint">会影响部分审批角色判断</div>
        </article>
      </section>

      <el-card class="panel-card">
        <template #header>
          <div class="panel-toolbar">
            <div class="panel-title">
              <strong>个人资料</strong>
              <span>建议保持手机号、邮箱和部门信息为最新状态。</span>
            </div>
            <div class="toolbar-actions">
              <el-button @click="$router.push('/expense')">返回业务页</el-button>
            </div>
          </div>
        </template>

        <el-form :model="userForm" label-width="100px" class="profile-form">
          <el-form-item label="用户名">
            <el-input v-model="userForm.username" disabled />
          </el-form-item>
          <el-form-item label="姓名">
            <el-input v-model="userForm.name" />
          </el-form-item>
          <el-form-item label="部门">
            <el-select v-model="userForm.departmentId" placeholder="请选择部门" filterable style="width: 100%">
              <el-option v-for="d in departments" :key="d.id" :label="d.name" :value="d.id" />
            </el-select>
          </el-form-item>
          <el-form-item label="岗位">
            <el-input v-model="userForm.position" />
          </el-form-item>
          <el-form-item label="手机号">
            <el-input v-model="userForm.phone" />
          </el-form-item>
          <el-form-item label="邮箱">
            <el-input v-model="userForm.email" />
          </el-form-item>
          <el-form-item>
            <div class="toolbar-actions">
              <el-button type="primary" @click="updateProfile">保存</el-button>
              <el-button @click="cancel">取消</el-button>
            </div>
          </el-form-item>
        </el-form>
      </el-card>
    </div>
  </AppShell>
</template>

<script>
import AppShell from '../components/AppShell.vue'
import { userApi, departmentApi } from '../api'

export default {
  name: 'UserProfile',
  components: {
    AppShell
  },
  data() {
    return {
      username: localStorage.getItem('username') || '用户',
      departments: [],
      userForm: {
        id: null,
        username: '',
        name: '',
        departmentId: null,
        position: '',
        phone: '',
        email: ''
      }
    }
  },
  computed: {
    currentDepartmentName() {
      const department = this.departments.find(item => item.id === this.userForm.departmentId)
      return department?.name || '未设置'
    }
  },
  async created() {
    await Promise.all([this.loadDepartments(), this.loadUserProfile()])
  },
  methods: {
    async loadDepartments() {
      try {
        const response = await departmentApi.getList()
        this.departments = response?.data || []
      } catch (error) {
        this.$message.error('获取部门列表失败')
      }
    },
    async loadUserProfile() {
      try {
        const response = await userApi.getCurrent()
        if (response.code === 200) {
          this.userForm = {
            ...this.userForm,
            ...response.data,
            departmentId: response.data.departmentId || null
          }
        }
      } catch (error) {
        this.$message.error('获取用户信息失败')
      }
    },
    async updateProfile() {
      try {
        const response = await userApi.update(this.userForm.id, {
          name: this.userForm.name,
          position: this.userForm.position,
          phone: this.userForm.phone,
          email: this.userForm.email,
          departmentId: this.userForm.departmentId
        })
        if (response.code === 200) {
          this.$message.success('保存成功')
          this.loadUserProfile()
        } else {
          this.$message.error(response.message || '保存失败')
        }
      } catch (error) {
        this.$message.error('保存失败')
      }
    },
    cancel() {
      this.$router.push('/expense')
    }
  }
}
</script>

<style scoped>
.hero-side {
  display: flex;
  flex-direction: column;
  justify-content: center;
  gap: 10px;
}

.summary-tile__value--text {
  font-size: clamp(20px, 2vw, 28px);
}

.profile-form {
  max-width: 760px;
}
</style>
