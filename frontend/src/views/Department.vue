<template>
  <AppShell
    eyebrow="Organization"
    page-title="部门组织"
    page-description="查看组织架构、维护部门信息，并快速定位当前账号所属部门。"
    :username="username"
  >
    <template #hero-aside>
      <div class="hero-side">
        <span class="badge-pill">我的部门 {{ myDepartmentName || '未关联' }}</span>
        <span class="badge-pill">部门数 {{ departmentList.length }}</span>
      </div>
    </template>

    <div class="page-stack">
      <section class="summary-grid">
        <article class="summary-tile">
          <div class="summary-tile__label">部门数量</div>
          <div class="summary-tile__value">{{ departmentList.length }}</div>
          <div class="summary-tile__hint">当前可见的组织节点总数</div>
        </article>
        <article class="summary-tile">
          <div class="summary-tile__label">当前账号部门</div>
          <div class="summary-tile__value summary-tile__value--text">{{ myDepartmentName || '未关联' }}</div>
          <div class="summary-tile__hint">用于判断审批归属与组织关系</div>
        </article>
        <article class="summary-tile">
          <div class="summary-tile__label">管理权限</div>
          <div class="summary-tile__value">{{ isAdmin ? '管理员' : '只读' }}</div>
          <div class="summary-tile__hint">管理员可创建、编辑和删除部门</div>
        </article>
      </section>

      <el-card class="panel-card soft">
        <el-form :inline="true" :model="filters">
          <el-form-item label="部门名称">
            <el-input
              v-model.trim="filters.name"
              placeholder="输入部门名称"
              clearable
              @keyup.enter="loadDepartments"
            />
          </el-form-item>
          <el-form-item>
            <div class="toolbar-actions">
              <el-button type="primary" @click="loadDepartments">查询</el-button>
              <el-button @click="resetFilters">重置</el-button>
            </div>
          </el-form-item>
        </el-form>
      </el-card>

      <el-card class="panel-card">
        <template #header>
          <div class="panel-toolbar">
            <div class="panel-title">
              <strong>部门列表</strong>
              <span>支持详情查看，管理员可维护层级关系和说明信息。</span>
            </div>
            <div class="toolbar-actions">
              <el-tag v-if="myDepartmentName" type="success" effect="light">我的部门：{{ myDepartmentName }}</el-tag>
              <el-button v-if="isAdmin" type="primary" @click="openCreateDialog">新建部门</el-button>
              <el-button @click="loadDepartments">刷新</el-button>
            </div>
          </div>
        </template>

        <div class="app-data-table">
          <el-table :data="departmentList" v-loading="loading" style="width: 100%" empty-text="暂无部门数据">
            <el-table-column prop="id" label="ID" width="80" />
            <el-table-column label="部门名称" min-width="220">
              <template #default="scope">
                <span>{{ scope.row.name }}</span>
                <el-tag v-if="scope.row.id === myDepartmentId" size="small" effect="light" style="margin-left: 8px">
                  我的部门
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="level" label="层级" width="90" />
            <el-table-column label="上级部门" min-width="140">
              <template #default="scope">
                {{ getDepartmentName(scope.row.parentId) }}
              </template>
            </el-table-column>
            <el-table-column prop="description" label="描述" min-width="220" show-overflow-tooltip />
            <el-table-column label="创建时间" width="170">
              <template #default="scope">
                {{ formatDateTime(scope.row.createTime) }}
              </template>
            </el-table-column>
            <el-table-column label="操作" width="230" fixed="right">
              <template #default="scope">
                <div class="row-actions">
                  <el-button size="small" @click="viewDepartment(scope.row)">详情</el-button>
                  <el-button v-if="isAdmin" size="small" type="primary" @click="openEditDialog(scope.row)">编辑</el-button>
                  <el-button v-if="isAdmin" size="small" type="danger" plain @click="deleteDepartment(scope.row)">删除</el-button>
                </div>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </el-card>
    </div>

    <el-dialog
      v-model="editDialogVisible"
      :title="dialogMode === 'create' ? '新建部门' : '编辑部门'"
      width="620px"
      :close-on-click-modal="false"
    >
      <el-form ref="departmentFormRef" :model="departmentForm" :rules="departmentRules" label-width="90px">
        <el-form-item label="部门名称" prop="name">
          <el-input v-model.trim="departmentForm.name" maxlength="50" />
        </el-form-item>
        <el-form-item label="上级部门">
          <el-select v-model="departmentForm.parentId" placeholder="无（一级部门）" clearable style="width: 100%">
            <el-option v-for="dep in parentCandidates" :key="dep.id" :label="dep.name" :value="dep.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model.trim="departmentForm.description" type="textarea" :rows="3" maxlength="200" show-word-limit />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitDepartment">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="detailDialogVisible" title="部门详情" width="620px">
      <el-descriptions v-if="currentDepartment" :column="2" border>
        <el-descriptions-item label="ID">{{ currentDepartment.id }}</el-descriptions-item>
        <el-descriptions-item label="部门名称">{{ currentDepartment.name }}</el-descriptions-item>
        <el-descriptions-item label="层级">{{ currentDepartment.level || '-' }}</el-descriptions-item>
        <el-descriptions-item label="上级部门">{{ getDepartmentName(currentDepartment.parentId) }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ formatDateTime(currentDepartment.createTime) }}</el-descriptions-item>
        <el-descriptions-item label="更新时间">{{ formatDateTime(currentDepartment.updateTime) }}</el-descriptions-item>
        <el-descriptions-item label="描述" :span="2">{{ currentDepartment.description || '-' }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </AppShell>
</template>

<script>
import { departmentApi, userApi } from '../api'
import AppShell from '../components/AppShell.vue'
import { getStoredRole } from '../role'

export default {
  name: 'Department',
  components: {
    AppShell
  },
  data() {
    return {
      username: localStorage.getItem('username') || '用户',
      role: getStoredRole(),
      loading: false,
      myDepartmentId: null,
      filters: {
        name: ''
      },
      departmentList: [],
      editDialogVisible: false,
      detailDialogVisible: false,
      dialogMode: 'create',
      currentDepartment: null,
      departmentForm: {
        id: null,
        name: '',
        parentId: null,
        description: ''
      },
      departmentRules: {
        name: [{ required: true, message: '请输入部门名称', trigger: 'blur' }]
      }
    }
  },
  computed: {
    isAdmin() {
      return this.role === 'admin'
    },
    parentCandidates() {
      if (this.dialogMode === 'edit' && this.departmentForm.id) {
        return this.departmentList.filter(dep => dep.id !== this.departmentForm.id)
      }
      return this.departmentList
    },
    myDepartmentName() {
      if (!this.myDepartmentId) return ''
      const found = this.departmentList.find(dep => dep.id === this.myDepartmentId)
      return found ? found.name : ''
    }
  },
  mounted() {
    this.loadCurrentUser()
    this.loadDepartments()
  },
  methods: {
    async loadCurrentUser() {
      try {
        const resp = await userApi.getCurrent()
        this.myDepartmentId = resp?.data?.departmentId || null
      } catch (error) {
        this.myDepartmentId = null
      }
    },
    async loadDepartments() {
      this.loading = true
      try {
        const resp = await departmentApi.getList()
        const all = resp?.data || []
        const keyword = (this.filters.name || '').toLowerCase()
        this.departmentList = keyword
          ? all.filter(item => (item.name || '').toLowerCase().includes(keyword))
          : all
      } catch (error) {
        this.$message.error(error?.response?.data?.message || '加载部门失败')
      } finally {
        this.loading = false
      }
    },
    resetFilters() {
      this.filters.name = ''
      this.loadDepartments()
    },
    openCreateDialog() {
      this.dialogMode = 'create'
      this.departmentForm = {
        id: null,
        name: '',
        parentId: null,
        description: ''
      }
      this.editDialogVisible = true
      this.$nextTick(() => this.$refs.departmentFormRef?.clearValidate())
    },
    openEditDialog(row) {
      this.dialogMode = 'edit'
      this.departmentForm = {
        id: row.id,
        name: row.name || '',
        parentId: row.parentId || null,
        description: row.description || ''
      }
      this.editDialogVisible = true
      this.$nextTick(() => this.$refs.departmentFormRef?.clearValidate())
    },
    async submitDepartment() {
      this.$refs.departmentFormRef.validate(async valid => {
        if (!valid) return
        try {
          if (this.dialogMode === 'create') {
            await departmentApi.create(this.departmentForm)
            this.$message.success('创建成功')
          } else {
            await departmentApi.update(this.departmentForm.id, this.departmentForm)
            this.$message.success('更新成功')
          }
          this.editDialogVisible = false
          this.loadDepartments()
        } catch (error) {
          this.$message.error(error?.response?.data?.message || '保存失败')
        }
      })
    },
    viewDepartment(row) {
      this.currentDepartment = row
      this.detailDialogVisible = true
    },
    async deleteDepartment(row) {
      if (!row || !row.id) {
        this.$message.error('无效的部门 ID')
        return
      }
      try {
        await this.$confirm(`确定删除部门“${row.name}”吗？`, '删除确认', {
          type: 'warning',
          confirmButtonText: '确定',
          cancelButtonText: '取消'
        })
        const response = await departmentApi.delete(row.id)
        if (response?.code !== 200) {
          this.$message.error(response?.message || '删除失败')
          return
        }
        this.departmentList = this.departmentList.filter(item => item.id !== row.id)
        this.$message.success(response?.message || '删除成功')
        this.loadDepartments()
      } catch (error) {
        if (error === 'cancel' || error === 'close') {
          return
        }
        this.$message.error(error?.response?.data?.message || '删除失败')
      }
    },
    getDepartmentName(id) {
      if (!id) return '-'
      const found = this.departmentList.find(dep => dep.id === id)
      return found ? found.name : `#${id}`
    },
    formatDateTime(value) {
      if (!value) return '-'
      const date = new Date(value)
      if (Number.isNaN(date.getTime())) return value
      const y = date.getFullYear()
      const m = String(date.getMonth() + 1).padStart(2, '0')
      const d = String(date.getDate()).padStart(2, '0')
      const hh = String(date.getHours()).padStart(2, '0')
      const mm = String(date.getMinutes()).padStart(2, '0')
      return `${y}-${m}-${d} ${hh}:${mm}`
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

.row-actions {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.summary-tile__value--text {
  font-size: clamp(20px, 2.1vw, 28px);
}
</style>
