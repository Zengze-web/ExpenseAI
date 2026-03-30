<template>
  <AppShell
    eyebrow="Approval Queue"
    page-title="审批处理"
    page-description="集中处理待审批任务，并结合智能审核结果快速识别高风险报销。"
    :username="username"
  >
    <template #hero-aside>
      <div class="hero-side">
        <span class="badge-pill">待处理 {{ approvalTasks.length }} 条</span>
        <span class="badge-pill">总金额 ¥{{ formatAmount(totalAmount) }}</span>
      </div>
    </template>

    <div class="page-stack">
      <section class="summary-grid">
        <article class="summary-tile">
          <div class="summary-tile__label">待审批任务</div>
          <div class="summary-tile__value">{{ approvalTasks.length }}</div>
          <div class="summary-tile__hint">当前账号需要处理的报销单</div>
        </article>
        <article class="summary-tile">
          <div class="summary-tile__label">任务总金额</div>
          <div class="summary-tile__value">¥{{ formatAmount(totalAmount) }}</div>
          <div class="summary-tile__hint">用于快速判断审批队列规模</div>
        </article>
        <article class="summary-tile">
          <div class="summary-tile__label">高风险单据</div>
          <div class="summary-tile__value">{{ highRiskCount }}</div>
          <div class="summary-tile__hint">优先核查 HIGH 风险等级报销单</div>
        </article>
      </section>

      <el-card class="panel-card">
        <template #header>
          <div class="panel-toolbar">
            <div class="panel-title">
              <strong>待审批列表</strong>
              <span>审批结论仍由人工作出，系统只提供风险标签、命中原因和流程信息辅助判断。</span>
            </div>
            <div class="toolbar-actions">
              <el-button type="primary" @click="loadPending">刷新</el-button>
            </div>
          </div>
        </template>

        <div class="app-data-table">
          <el-table :data="approvalTasks" v-loading="loading" style="width: 100%" empty-text="当前没有待审批任务">
            <el-table-column prop="expenseNo" label="报销单号" min-width="160" />
            <el-table-column prop="categoryName" label="报销种类" width="150" />
            <el-table-column prop="applicantName" label="申请人" width="120" />
            <el-table-column prop="departmentName" label="部门" width="140" />
            <el-table-column prop="totalAmount" label="金额" width="130" align="right">
              <template #default="scope">
                <span class="amount-text">¥{{ formatAmount(scope.row.totalAmount) }}</span>
              </template>
            </el-table-column>
            <el-table-column label="风险等级" width="120">
              <template #default="scope">
                <el-tag :type="getRiskType(scope.row.riskLevel)" effect="light">
                  {{ scope.row.riskLevel || 'LOW' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="审核建议" width="120">
              <template #default="scope">
                <el-tag :type="getSuggestionType(scope.row.auditSuggestion)" effect="light">
                  {{ scope.row.auditSuggestion || 'PASS' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="reasonsSummary" label="命中原因" min-width="260" show-overflow-tooltip />
            <el-table-column prop="workflowName" label="审批流程" width="180" show-overflow-tooltip />
            <el-table-column prop="statusDesc" label="状态" width="110">
              <template #default="scope">
                <el-tag type="warning" effect="light">{{ scope.row.statusDesc }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="220" fixed="right">
              <template #default="scope">
                <div class="row-actions">
                  <el-button size="small" type="success" @click="handleProcess(scope.row, 1)">通过</el-button>
                  <el-button size="small" type="danger" plain @click="handleProcess(scope.row, 2)">驳回</el-button>
                </div>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </el-card>
    </div>
  </AppShell>
</template>

<script>
import { approvalApi } from '../api'
import AppShell from '../components/AppShell.vue'

export default {
  name: 'Approval',
  components: {
    AppShell
  },
  data() {
    return {
      username: localStorage.getItem('username') || '用户',
      loading: false,
      approvalTasks: []
    }
  },
  computed: {
    totalAmount() {
      return this.approvalTasks.reduce((sum, item) => sum + Number(item.totalAmount || 0), 0)
    },
    highRiskCount() {
      return this.approvalTasks.filter(item => (item.riskLevel || '').toUpperCase() === 'HIGH').length
    }
  },
  mounted() {
    this.loadPending()
  },
  methods: {
    async loadPending() {
      this.loading = true
      try {
        const resp = await approvalApi.getPending(1, 100)
        this.approvalTasks = resp?.data?.records || []
      } catch (e) {
        this.$message.error('获取待审批任务失败')
      } finally {
        this.loading = false
      }
    },
    async handleProcess(row, result) {
      try {
        await approvalApi.process({
          expenseId: row.id,
          result,
          opinion: result === 1 ? '审批通过' : '审批驳回'
        })
        this.$message.success('审批完成')
        this.loadPending()
      } catch (e) {
        this.$message.error('审批失败')
      }
    },
    getRiskType(level) {
      switch ((level || '').toUpperCase()) {
        case 'HIGH': return 'danger'
        case 'MEDIUM': return 'warning'
        default: return 'success'
      }
    },
    getSuggestionType(value) {
      switch ((value || '').toUpperCase()) {
        case 'REJECT': return 'danger'
        case 'REVIEW': return 'warning'
        default: return 'success'
      }
    },
    formatAmount(value) {
      return Number(value || 0).toFixed(2)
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
}
</style>
