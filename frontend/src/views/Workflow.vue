<template>
  <AppShell
    eyebrow="Workflow Studio"
    page-title="流程设计"
    page-description="维护审批流定义、启停状态与流程描述。这里决定了报销单从提交到结束的流转方式。"
    :username="username"
  >
    <template #hero-aside>
      <div class="hero-side">
        <span class="badge-pill">启用 {{ enabledCount }} 个</span>
        <span class="badge-pill">停用 {{ disabledCount }} 个</span>
      </div>
    </template>

    <div class="page-stack">
      <section class="summary-grid">
        <article class="summary-tile">
          <div class="summary-tile__label">流程总数</div>
          <div class="summary-tile__value">{{ pagination.total }}</div>
          <div class="summary-tile__hint">包含已启用与停用流程</div>
        </article>
        <article class="summary-tile">
          <div class="summary-tile__label">启用流程</div>
          <div class="summary-tile__value">{{ enabledCount }}</div>
          <div class="summary-tile__hint">可用于业务提交时选择</div>
        </article>
        <article class="summary-tile">
          <div class="summary-tile__label">当前筛选</div>
          <div class="summary-tile__value">{{ activeFilterLabel }}</div>
          <div class="summary-tile__hint">按类型与状态组合检索</div>
        </article>
      </section>

      <el-card class="panel-card soft">
        <el-form :inline="true" :model="filters">
          <el-form-item label="流程类型">
            <el-input
              v-model.trim="filters.type"
              placeholder="例如 expense"
              clearable
              @keyup.enter="handleSearch"
            />
          </el-form-item>
          <el-form-item label="状态">
            <el-select v-model="filters.status" placeholder="全部" clearable style="width: 140px">
              <el-option label="启用" :value="1" />
              <el-option label="停用" :value="0" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <div class="toolbar-actions">
              <el-button type="primary" @click="handleSearch">查询</el-button>
              <el-button @click="handleReset">重置</el-button>
            </div>
          </el-form-item>
        </el-form>
      </el-card>

      <el-card class="panel-card">
        <template #header>
          <div class="panel-toolbar">
            <div class="panel-title">
              <strong>流程列表</strong>
              <span>支持查看详情、编辑配置、启停流程和删除无效流程。</span>
            </div>
            <div class="toolbar-actions">
              <el-button type="primary" @click="openCreateDialog">新建流程</el-button>
              <el-button @click="loadWorkflows">刷新</el-button>
            </div>
          </div>
        </template>

        <div class="app-data-table">
          <el-table :data="workflowList" v-loading="loading" style="width: 100%" empty-text="暂无流程数据">
            <el-table-column prop="id" label="ID" width="80" />
            <el-table-column prop="name" label="流程名称" min-width="180" />
            <el-table-column prop="type" label="类型" width="120" />
            <el-table-column label="状态" width="100">
              <template #default="scope">
                <el-tag :type="scope.row.status === 1 ? 'success' : 'info'" effect="light">
                  {{ scope.row.status === 1 ? '启用' : '停用' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="description" label="描述" min-width="220" show-overflow-tooltip />
            <el-table-column label="创建时间" width="170">
              <template #default="scope">
                {{ formatDateTime(scope.row.createTime) }}
              </template>
            </el-table-column>
            <el-table-column label="操作" width="340" fixed="right">
              <template #default="scope">
                <div class="row-actions">
                  <el-button size="small" @click="viewWorkflow(scope.row)">详情</el-button>
                  <el-button size="small" type="primary" @click="openEditDialog(scope.row)">编辑</el-button>
                  <el-button size="small" type="warning" plain @click="toggleStatus(scope.row)">
                    {{ scope.row.status === 1 ? '停用' : '启用' }}
                  </el-button>
                  <el-button size="small" type="danger" plain @click="deleteWorkflow(scope.row)">删除</el-button>
                </div>
              </template>
            </el-table-column>
          </el-table>
        </div>

        <div class="pagination">
          <el-pagination
            v-model:current-page="pagination.currentPage"
            v-model:page-size="pagination.pageSize"
            :page-sizes="[10, 20, 50]"
            :total="pagination.total"
            layout="total, sizes, prev, pager, next, jumper"
            @size-change="handlePageSizeChange"
            @current-change="handlePageChange"
          />
        </div>
      </el-card>
    </div>

    <el-dialog
      v-model="editDialogVisible"
      :title="dialogMode === 'create' ? '新建流程' : '编辑流程'"
      width="640px"
      :close-on-click-modal="false"
    >
      <el-form ref="workflowFormRef" :model="workflowForm" :rules="workflowRules" label-width="90px">
        <el-form-item label="流程名称" prop="name">
          <el-input v-model.trim="workflowForm.name" maxlength="100" />
        </el-form-item>
        <el-form-item label="流程类型" prop="type">
          <el-input v-model.trim="workflowForm.type" placeholder="expense" maxlength="50" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="workflowForm.status">
            <el-radio :label="1">启用</el-radio>
            <el-radio :label="0">停用</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model.trim="workflowForm.description" type="textarea" :rows="3" maxlength="200" show-word-limit />
        </el-form-item>
        <el-form-item label="配置 JSON">
          <el-input v-model="workflowForm.config" type="textarea" :rows="4" placeholder='可选，例如 {"nodes":[...]}' />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitWorkflow">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="detailDialogVisible" title="流程详情" width="640px">
      <el-descriptions v-if="currentWorkflow" :column="2" border>
        <el-descriptions-item label="ID">{{ currentWorkflow.id }}</el-descriptions-item>
        <el-descriptions-item label="名称">{{ currentWorkflow.name }}</el-descriptions-item>
        <el-descriptions-item label="类型">{{ currentWorkflow.type }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="currentWorkflow.status === 1 ? 'success' : 'info'" effect="light">
            {{ currentWorkflow.status === 1 ? '启用' : '停用' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ formatDateTime(currentWorkflow.createTime) }}</el-descriptions-item>
        <el-descriptions-item label="更新时间">{{ formatDateTime(currentWorkflow.updateTime) }}</el-descriptions-item>
        <el-descriptions-item label="描述" :span="2">{{ currentWorkflow.description || '-' }}</el-descriptions-item>
        <el-descriptions-item label="配置 JSON" :span="2">
          <pre class="config-text">{{ currentWorkflow.config || '-' }}</pre>
        </el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </AppShell>
</template>

<script>
import { workflowApi } from '../api'
import AppShell from '../components/AppShell.vue'

export default {
  name: 'Workflow',
  components: {
    AppShell
  },
  data() {
    return {
      username: localStorage.getItem('username') || '用户',
      loading: false,
      workflowList: [],
      filters: {
        type: '',
        status: null
      },
      pagination: {
        currentPage: 1,
        pageSize: 10,
        total: 0
      },
      editDialogVisible: false,
      detailDialogVisible: false,
      dialogMode: 'create',
      currentWorkflow: null,
      workflowForm: {
        id: null,
        name: '',
        type: 'expense',
        status: 1,
        description: '',
        config: ''
      },
      workflowRules: {
        name: [{ required: true, message: '请输入流程名称', trigger: 'blur' }],
        type: [{ required: true, message: '请输入流程类型', trigger: 'blur' }]
      }
    }
  },
  computed: {
    enabledCount() {
      return this.workflowList.filter(item => item.status === 1).length
    },
    disabledCount() {
      return this.workflowList.filter(item => item.status === 0).length
    },
    activeFilterLabel() {
      if (!this.filters.type && this.filters.status == null) {
        return '全部'
      }
      const statusLabel = this.filters.status == null ? '全部状态' : this.filters.status === 1 ? '启用' : '停用'
      return this.filters.type ? `${this.filters.type} / ${statusLabel}` : statusLabel
    }
  },
  mounted() {
    this.loadWorkflows()
  },
  methods: {
    async loadWorkflows() {
      this.loading = true
      try {
        const resp = await workflowApi.getList(
          this.pagination.currentPage,
          this.pagination.pageSize,
          this.filters.type || undefined,
          this.filters.status
        )
        const data = resp?.data || {}
        this.workflowList = data.records || []
        this.pagination.total = data.total || 0
      } catch (error) {
        this.$message.error(error?.response?.data?.message || '加载工作流失败')
      } finally {
        this.loading = false
      }
    },
    handleSearch() {
      this.pagination.currentPage = 1
      this.loadWorkflows()
    },
    handleReset() {
      this.filters.type = ''
      this.filters.status = null
      this.pagination.currentPage = 1
      this.loadWorkflows()
    },
    handlePageChange(page) {
      this.pagination.currentPage = page
      this.loadWorkflows()
    },
    handlePageSizeChange(size) {
      this.pagination.pageSize = size
      this.pagination.currentPage = 1
      this.loadWorkflows()
    },
    openCreateDialog() {
      this.dialogMode = 'create'
      this.workflowForm = {
        id: null,
        name: '',
        type: 'expense',
        status: 1,
        description: '',
        config: ''
      }
      this.editDialogVisible = true
      this.$nextTick(() => this.$refs.workflowFormRef?.clearValidate())
    },
    openEditDialog(row) {
      this.dialogMode = 'edit'
      this.workflowForm = {
        id: row.id,
        name: row.name || '',
        type: row.type || '',
        status: row.status ?? 1,
        description: row.description || '',
        config: row.config || ''
      }
      this.editDialogVisible = true
      this.$nextTick(() => this.$refs.workflowFormRef?.clearValidate())
    },
    async submitWorkflow() {
      this.$refs.workflowFormRef.validate(async valid => {
        if (!valid) return
        try {
          if (this.dialogMode === 'create') {
            await workflowApi.create(this.workflowForm)
            this.$message.success('创建成功')
          } else {
            await workflowApi.update(this.workflowForm.id, this.workflowForm)
            this.$message.success('更新成功')
          }
          this.editDialogVisible = false
          this.loadWorkflows()
        } catch (error) {
          this.$message.error(error?.response?.data?.message || '保存失败')
        }
      })
    },
    async viewWorkflow(row) {
      try {
        const resp = await workflowApi.getDetail(row.id)
        this.currentWorkflow = resp?.data || row
        this.detailDialogVisible = true
      } catch (error) {
        this.$message.error(error?.response?.data?.message || '获取详情失败')
      }
    },
    async toggleStatus(row) {
      const targetStatus = row.status === 1 ? 0 : 1
      try {
        await workflowApi.updateStatus(row.id, targetStatus)
        row.status = targetStatus
        this.$message.success(targetStatus === 1 ? '已启用' : '已停用')
      } catch (error) {
        this.$message.error(error?.response?.data?.message || '状态更新失败')
      }
    },
    async deleteWorkflow(row) {
      if (!row || !row.id) {
        this.$message.error('无效的流程 ID')
        return
      }
      try {
        await this.$confirm(`确定删除流程“${row.name}”吗？`, '删除确认', {
          type: 'warning',
          confirmButtonText: '确定',
          cancelButtonText: '取消'
        })
        const response = await workflowApi.delete(row.id)
        if (response?.code !== 200) {
          this.$message.error(response?.message || '删除失败')
          return
        }
        this.workflowList = this.workflowList.filter(item => item.id !== row.id)
        this.pagination.total = Math.max(0, this.pagination.total - 1)
        this.$message.success(response?.message || '删除成功')
        this.loadWorkflows()
      } catch (error) {
        if (error === 'cancel' || error === 'close') {
          return
        }
        this.$message.error(error?.response?.data?.message || '删除失败')
      }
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

.pagination {
  margin-top: 18px;
  display: flex;
  justify-content: flex-end;
}

.config-text {
  margin: 0;
  white-space: pre-wrap;
  word-break: break-all;
}
</style>
