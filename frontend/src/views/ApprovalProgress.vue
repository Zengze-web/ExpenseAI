<template>
  <AppShell
    eyebrow="Progress Tracker"
    page-title="审批进度"
    page-description="查看自己提交的报销单在当前流程中的位置，快速了解负责人、状态和创建时间。"
    :username="username"
  >
    <template #hero-aside>
      <div class="hero-side">
        <span class="badge-pill">记录数 {{ records.length }}</span>
        <span class="badge-pill">处理中 {{ processingCount }}</span>
      </div>
    </template>

    <div class="page-stack">
      <section class="summary-grid">
        <article class="summary-tile">
          <div class="summary-tile__label">全部申请</div>
          <div class="summary-tile__value">{{ records.length }}</div>
          <div class="summary-tile__hint">当前账号可见的报销申请数</div>
        </article>
        <article class="summary-tile">
          <div class="summary-tile__label">处理中</div>
          <div class="summary-tile__value">{{ processingCount }}</div>
          <div class="summary-tile__hint">待审批和审批中的申请</div>
        </article>
        <article class="summary-tile">
          <div class="summary-tile__label">已完成</div>
          <div class="summary-tile__value">{{ finishedCount }}</div>
          <div class="summary-tile__hint">已通过、驳回或撤回的申请</div>
        </article>
      </section>

      <el-card class="panel-card">
        <template #header>
          <div class="panel-toolbar">
            <div class="panel-title">
              <strong>进度列表</strong>
              <span>展示当前审批人和申请状态，便于跟进流转进度。</span>
            </div>
            <div class="toolbar-actions">
              <el-button type="primary" @click="loadData">刷新</el-button>
            </div>
          </div>
        </template>

        <div class="app-data-table">
          <el-table :data="records" v-loading="loading" style="width: 100%" empty-text="暂无报销进度数据">
            <el-table-column prop="expenseNo" label="报销单号" min-width="150" />
            <el-table-column prop="reason" label="报销事由" min-width="180" show-overflow-tooltip />
            <el-table-column prop="totalAmount" label="金额" width="130" align="right">
              <template #default="scope">
                <span class="amount-text">¥{{ formatAmount(scope.row.totalAmount) }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="statusDesc" label="审批状态" width="120">
              <template #default="scope">
                <el-tag :type="getStatusType(scope.row.status)" effect="light">{{ scope.row.statusDesc }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="currentApproverName" label="当前审批人" width="140" />
            <el-table-column prop="createTime" label="创建时间" width="180" />
          </el-table>
        </div>
      </el-card>
    </div>
  </AppShell>
</template>

<script>
import AppShell from '../components/AppShell.vue'
import { expenseApi } from '../api'

export default {
  name: 'ApprovalProgress',
  components: {
    AppShell
  },
  data() {
    return {
      username: localStorage.getItem('username') || '用户',
      loading: false,
      records: []
    }
  },
  computed: {
    processingCount() {
      return this.records.filter(item => item.status === 1 || item.status === 2).length
    },
    finishedCount() {
      return this.records.filter(item => [3, 4, 5].includes(item.status)).length
    }
  },
  mounted() {
    this.loadData()
  },
  methods: {
    async loadData() {
      this.loading = true
      try {
        const resp = await expenseApi.getList(1, 100)
        this.records = resp?.data?.records || []
      } catch (e) {
        this.$message.error('加载审批进度失败')
      } finally {
        this.loading = false
      }
    },
    getStatusType(status) {
      switch (status) {
        case 1: return 'warning'
        case 2: return ''
        case 3: return 'success'
        case 4: return 'danger'
        case 5: return 'info'
        default: return 'info'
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
</style>
