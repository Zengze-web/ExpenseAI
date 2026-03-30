<template>
  <AppShell
    eyebrow="Analytics"
    page-title="数据看板"
    page-description="从费用趋势、审批效率和任务量角度观察业务运行状态，便于财务和管理角色快速定位波动与瓶颈。"
    :username="username"
  >
    <template #hero-aside>
      <div class="hero-side">
        <span class="badge-pill">统计区间 {{ dateRange[0] }} 至 {{ dateRange[1] }}</span>
        <span class="badge-pill">图表 {{ activeTab === 'expense' ? '费用视角' : '审批视角' }}</span>
      </div>
    </template>

    <div class="page-stack">
      <el-tabs v-model="activeTab" @tab-click="handleTabClick">
        <el-tab-pane label="费用统计" name="expense">
          <section class="summary-grid">
            <article class="summary-tile">
              <div class="summary-tile__label">总费用</div>
              <div class="summary-tile__value">¥{{ formatNumber(expenseStats.totalAmount) }}</div>
              <div class="summary-tile__hint">当前统计范围内的费用总额</div>
            </article>
            <article class="summary-tile">
              <div class="summary-tile__label">已审批费用</div>
              <div class="summary-tile__value">¥{{ formatNumber(expenseStats.approvedAmount) }}</div>
              <div class="summary-tile__hint">已完成审批流转的报销金额</div>
            </article>
            <article class="summary-tile">
              <div class="summary-tile__label">待审批费用</div>
              <div class="summary-tile__value">¥{{ formatNumber(expenseStats.pendingAmount) }}</div>
              <div class="summary-tile__hint">仍在流程中的费用金额</div>
            </article>
          </section>

          <el-card class="panel-card">
            <template #header>
              <div class="panel-toolbar">
                <div class="panel-title">
                  <strong>费用趋势</strong>
                  <span>按月份展示费用金额与单据量的变化趋势。</span>
                </div>
                <el-date-picker
                  v-model="dateRange"
                  type="daterange"
                  range-separator="至"
                  start-placeholder="开始日期"
                  end-placeholder="结束日期"
                  value-format="YYYY-MM-DD"
                  @change="handleDateRangeChange"
                />
              </div>
            </template>
            <el-skeleton :loading="expenseLoading" animated :rows="6">
              <div ref="expenseTrendChart" class="chart"></div>
            </el-skeleton>
          </el-card>
        </el-tab-pane>

        <el-tab-pane label="审批统计" name="approval">
          <section class="summary-grid">
            <article class="summary-tile">
              <div class="summary-tile__label">总审批任务</div>
              <div class="summary-tile__value">{{ approvalStats.totalTasks || 0 }}</div>
              <div class="summary-tile__hint">统计周期内的全部审批任务数</div>
            </article>
            <article class="summary-tile">
              <div class="summary-tile__label">通过任务</div>
              <div class="summary-tile__value">{{ approvalStats.approvedTasks || 0 }}</div>
              <div class="summary-tile__hint">已顺利流转完成的审批任务</div>
            </article>
            <article class="summary-tile">
              <div class="summary-tile__label">驳回任务</div>
              <div class="summary-tile__value">{{ approvalStats.rejectedTasks || 0 }}</div>
              <div class="summary-tile__hint">需要重新提交或修正的任务</div>
            </article>
          </section>

          <el-card class="panel-card">
            <template #header>
              <div class="panel-title">
                <strong>审批效率</strong>
                <span>按月份观察平均审批耗时和完成单据数的变化。</span>
              </div>
            </template>
            <el-skeleton :loading="approvalLoading" animated :rows="6">
              <div ref="approvalEfficiencyChart" class="chart"></div>
            </el-skeleton>
          </el-card>
        </el-tab-pane>
      </el-tabs>
    </div>
  </AppShell>
</template>

<script>
import * as echarts from 'echarts'
import AppShell from '../components/AppShell.vue'
import { statisticsApi } from '../api/index'

export default {
  name: 'Statistics',
  components: {
    AppShell
  },
  data() {
    const defaultRange = this.createDefaultRange()
    return {
      username: localStorage.getItem('username') || '用户',
      activeTab: 'expense',
      expenseLoading: false,
      approvalLoading: false,
      expenseStats: {
        totalAmount: 0,
        approvedAmount: 0,
        pendingAmount: 0
      },
      approvalStats: {
        totalTasks: 0,
        approvedTasks: 0,
        rejectedTasks: 0
      },
      expenseTrend: [],
      approvalEfficiency: [],
      dateRange: defaultRange,
      expenseTrendChart: null,
      approvalEfficiencyChart: null
    }
  },
  mounted() {
    this.initCharts()
    this.loadExpenseData()
    this.loadApprovalData()
    window.addEventListener('resize', this.handleResize)
  },
  beforeUnmount() {
    window.removeEventListener('resize', this.handleResize)
    if (this.expenseTrendChart) {
      this.expenseTrendChart.dispose()
      this.expenseTrendChart = null
    }
    if (this.approvalEfficiencyChart) {
      this.approvalEfficiencyChart.dispose()
      this.approvalEfficiencyChart = null
    }
  },
  methods: {
    createDefaultRange() {
      const end = new Date()
      const start = new Date()
      start.setMonth(end.getMonth() - 5)
      start.setDate(1)
      const toYMD = d => {
        const y = d.getFullYear()
        const m = `${d.getMonth() + 1}`.padStart(2, '0')
        const day = `${d.getDate()}`.padStart(2, '0')
        return `${y}-${m}-${day}`
      }
      return [toYMD(start), toYMD(end)]
    },
    initCharts() {
      this.$nextTick(() => {
        if (this.$refs.expenseTrendChart && !this.expenseTrendChart) {
          this.expenseTrendChart = echarts.init(this.$refs.expenseTrendChart)
        }
        if (this.$refs.approvalEfficiencyChart && !this.approvalEfficiencyChart) {
          this.approvalEfficiencyChart = echarts.init(this.$refs.approvalEfficiencyChart)
        }
      })
    },
    handleResize() {
      if (this.expenseTrendChart) {
        this.expenseTrendChart.resize()
      }
      if (this.approvalEfficiencyChart) {
        this.approvalEfficiencyChart.resize()
      }
    },
    async handleTabClick(tab) {
      if (tab.props.name === 'expense' && this.expenseTrend.length === 0) {
        await this.loadExpenseData()
      }
      if (tab.props.name === 'approval' && this.approvalEfficiency.length === 0) {
        await this.loadApprovalData()
      }
    },
    async loadExpenseData() {
      this.expenseLoading = true
      try {
        const [statsResp, trendResp] = await Promise.all([
          statisticsApi.getExpenseStats(),
          statisticsApi.getExpenseTrend(this.dateRange[0], this.dateRange[1])
        ])
        this.expenseStats = statsResp?.data || this.expenseStats
        this.expenseTrend = trendResp?.data || []
        this.renderExpenseTrendChart()
      } catch (error) {
        this.expenseTrend = []
        this.renderExpenseTrendChart()
        this.$message.error(error?.response?.data?.message || '加载费用趋势失败')
      } finally {
        this.expenseLoading = false
      }
    },
    async loadApprovalData() {
      this.approvalLoading = true
      try {
        const [statsResp, efficiencyResp] = await Promise.all([
          statisticsApi.getApprovalStats(),
          statisticsApi.getApprovalEfficiency()
        ])
        this.approvalStats = statsResp?.data || this.approvalStats
        this.approvalEfficiency = efficiencyResp?.data || []
        this.renderApprovalEfficiencyChart()
      } catch (error) {
        this.approvalEfficiency = []
        this.renderApprovalEfficiencyChart()
        this.$message.error(error?.response?.data?.message || '加载审批统计失败')
      } finally {
        this.approvalLoading = false
      }
    },
    async handleDateRangeChange() {
      await this.loadExpenseData()
    },
    renderExpenseTrendChart() {
      if (!this.expenseTrendChart) {
        return
      }
      const source = this.expenseTrend.length > 0 ? this.expenseTrend : this.buildEmptyMonthSeries()
      const months = source.map(item => item.month)
      const amounts = source.map(item => Number(item.amount || 0))
      const counts = source.map(item => Number(item.count || 0))

      this.expenseTrendChart.setOption({
        color: ['#165d73', '#c96b31'],
        tooltip: { trigger: 'axis' },
        legend: { data: ['费用金额', '单据数'] },
        grid: { left: 40, right: 40, top: 40, bottom: 30, containLabel: true },
        xAxis: { type: 'category', data: months },
        yAxis: [
          { type: 'value', name: '金额（元）' },
          { type: 'value', name: '单据数' }
        ],
        series: [
          {
            name: '费用金额',
            type: 'line',
            smooth: true,
            data: amounts,
            areaStyle: { opacity: 0.18 },
            lineStyle: { width: 3 }
          },
          {
            name: '单据数',
            type: 'bar',
            yAxisIndex: 1,
            data: counts,
            barMaxWidth: 28
          }
        ]
      })
    },
    renderApprovalEfficiencyChart() {
      if (!this.approvalEfficiencyChart) {
        return
      }
      const source = this.approvalEfficiency.length > 0 ? this.approvalEfficiency : this.buildEmptyMonthSeries()
      const months = source.map(item => item.month)
      const averageTime = source.map(item => Number(item.averageTime || 0))
      const counts = source.map(item => Number(item.count || 0))

      this.approvalEfficiencyChart.setOption({
        color: ['#c96b31', '#165d73'],
        tooltip: { trigger: 'axis' },
        legend: { data: ['平均审批天数', '完结单据数'] },
        grid: { left: 40, right: 40, top: 40, bottom: 30, containLabel: true },
        xAxis: { type: 'category', data: months },
        yAxis: [
          { type: 'value', name: '天数' },
          { type: 'value', name: '数量' }
        ],
        series: [
          {
            name: '平均审批天数',
            type: 'bar',
            data: averageTime,
            barMaxWidth: 32
          },
          {
            name: '完结单据数',
            type: 'line',
            yAxisIndex: 1,
            smooth: true,
            data: counts,
            lineStyle: { width: 3 }
          }
        ]
      })
    },
    formatNumber(value) {
      return Number(value || 0).toLocaleString('zh-CN', {
        minimumFractionDigits: 2,
        maximumFractionDigits: 2
      })
    },
    buildEmptyMonthSeries() {
      const range = this.dateRange && this.dateRange.length === 2
        ? this.dateRange
        : this.createDefaultRange()
      const start = new Date(range[0])
      const end = new Date(range[1])
      const months = []
      const cursor = new Date(start.getFullYear(), start.getMonth(), 1)
      const last = new Date(end.getFullYear(), end.getMonth(), 1)
      while (cursor <= last) {
        const y = cursor.getFullYear()
        const m = `${cursor.getMonth() + 1}`.padStart(2, '0')
        months.push({ month: `${y}-${m}`, amount: 0, count: 0, averageTime: 0 })
        cursor.setMonth(cursor.getMonth() + 1)
      }
      return months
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

.chart {
  height: 360px;
  width: 100%;
}

@media (max-width: 768px) {
  .chart {
    height: 300px;
  }
}
</style>
