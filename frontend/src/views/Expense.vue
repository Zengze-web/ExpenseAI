<template>
  <AppShell
    eyebrow="Expense Center"
    page-title="费用中心"
    page-description="提交结构化报销申请，系统会在提交时自动审核并自动匹配审批流程。"
    :username="username"
  >
    <template #hero-aside>
      <div class="hero-side">
        <span class="badge-pill">当前列表 {{ expenseList.length }} 条</span>
        <span class="badge-pill">待处理 {{ processingCount }} 条</span>
      </div>
    </template>

    <div class="page-stack">
      <section class="summary-grid">
        <article class="summary-tile">
          <div class="summary-tile__label">草稿单据</div>
          <div class="summary-tile__value">{{ draftCount }}</div>
          <div class="summary-tile__hint">可继续修改后再提交审批</div>
        </article>
        <article class="summary-tile">
          <div class="summary-tile__label">审批处理中</div>
          <div class="summary-tile__value">{{ processingCount }}</div>
          <div class="summary-tile__hint">包含待审批与审批中的报销单</div>
        </article>
        <article class="summary-tile">
          <div class="summary-tile__label">当前页金额</div>
          <div class="summary-tile__value">¥{{ formatAmount(pageAmount) }}</div>
          <div class="summary-tile__hint">当前列表记录的报销金额合计</div>
        </article>
      </section>

      <el-card class="panel-card soft">
        <el-form :inline="true" :model="filterForm" class="filter-form">
          <el-form-item label="状态">
            <el-select v-model="filterForm.status" placeholder="全部状态" clearable @change="handleFilterChange">
              <el-option label="草稿" :value="0" />
              <el-option label="待审批" :value="1" />
              <el-option label="审批中" :value="2" />
              <el-option label="已通过" :value="3" />
              <el-option label="已拒绝" :value="4" />
              <el-option label="已撤回" :value="5" />
            </el-select>
          </el-form-item>
          <el-form-item label="开始日期">
            <el-date-picker
              v-model="filterForm.startDate"
              type="date"
              placeholder="选择开始日期"
              value-format="YYYY-MM-DD"
              @change="handleFilterChange"
            />
          </el-form-item>
          <el-form-item label="结束日期">
            <el-date-picker
              v-model="filterForm.endDate"
              type="date"
              placeholder="选择结束日期"
              value-format="YYYY-MM-DD"
              @change="handleFilterChange"
            />
          </el-form-item>
          <el-form-item>
            <div class="toolbar-actions">
              <el-button type="primary" @click="handleFilterChange">查询</el-button>
              <el-button @click="handleResetFilter">重置</el-button>
            </div>
          </el-form-item>
        </el-form>
      </el-card>

      <el-card class="panel-card">
        <template #header>
          <div class="panel-toolbar">
            <div class="panel-title">
              <strong>报销申请列表</strong>
              <span>系统会在提交时自动完成智能审核和审批流程匹配，普通用户不再手动选择流程。</span>
            </div>
            <div class="toolbar-actions">
              <el-button type="primary" @click="handleCreateExpense">新增报销申请</el-button>
            </div>
          </div>
        </template>

        <div class="app-data-table">
          <el-table :data="expenseList" style="width: 100%" v-loading="loading" empty-text="暂无费用记录">
            <el-table-column prop="expenseNo" label="报销单号" width="170" />
            <el-table-column prop="categoryName" label="报销种类" width="150" />
            <el-table-column prop="reason" label="详情说明" min-width="220" show-overflow-tooltip />
            <el-table-column prop="totalAmount" label="金额" width="120" align="right">
              <template #default="scope">
                <span class="amount-text">¥{{ formatAmount(scope.row.totalAmount) }}</span>
              </template>
            </el-table-column>
            <el-table-column label="风险" width="130">
              <template #default="scope">
                <el-tag :type="getRiskType(scope.row.riskLevel)" effect="light">
                  {{ scope.row.riskLevel || 'LOW' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="statusDesc" label="状态" width="110">
              <template #default="scope">
                <el-tag :type="getStatusType(scope.row.status)" effect="light">{{ scope.row.statusDesc }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="流程匹配" min-width="190" show-overflow-tooltip>
              <template #default="scope">
                {{ scope.row.workflowName || scope.row.workflowMatchMessage || '-' }}
              </template>
            </el-table-column>
            <el-table-column prop="createTime" label="创建时间" width="170">
              <template #default="scope">
                {{ formatDateTime(scope.row.createTime) }}
              </template>
            </el-table-column>
            <el-table-column label="操作" width="220" fixed="right">
              <template #default="scope">
                <div class="row-actions">
                  <el-button size="small" @click="handleViewExpense(scope.row)">查看</el-button>
                  <el-button
                    v-if="scope.row.status === 0"
                    size="small"
                    type="primary"
                    plain
                    @click="handleEditExpense(scope.row)"
                  >
                    编辑
                  </el-button>
                  <el-button
                    v-if="scope.row.status === 0"
                    size="small"
                    type="danger"
                    plain
                    @click="handleDeleteExpense(scope.row)"
                  >
                    删除
                  </el-button>
                </div>
              </template>
            </el-table-column>
          </el-table>
        </div>

        <div class="pagination-container">
          <el-pagination
            v-model:current-page="pagination.currentPage"
            v-model:page-size="pagination.pageSize"
            :page-sizes="[10, 20, 50, 100]"
            layout="total, sizes, prev, pager, next, jumper"
            :total="pagination.total"
            @size-change="handleSizeChange"
            @current-change="handleCurrentChange"
          />
        </div>
      </el-card>
    </div>

    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="1000px"
      :close-on-click-modal="false"
    >
      <template v-if="dialogType === 'view' && currentExpense">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="报销单号">{{ currentExpense.expenseNo }}</el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="getStatusType(currentExpense.status)" effect="light">{{ currentExpense.statusDesc }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="报销种类">{{ currentExpense.categoryName || '-' }}</el-descriptions-item>
          <el-descriptions-item label="报销金额">
            <span class="amount-text">¥{{ formatAmount(currentExpense.totalAmount) }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="风险等级">
            <el-tag :type="getRiskType(currentExpense.riskLevel)" effect="light">{{ currentExpense.riskLevel || 'LOW' }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="审核建议">{{ currentExpense.auditSuggestion || 'PASS' }}</el-descriptions-item>
          <el-descriptions-item label="匹配流程">
            {{ currentExpense.workflowName || currentExpense.workflowMatchMessage || '-' }}
          </el-descriptions-item>
          <el-descriptions-item label="创建时间">{{ formatDateTime(currentExpense.createTime) }}</el-descriptions-item>
          <el-descriptions-item label="命中原因" :span="2">{{ currentExpense.reasonsSummary || '未命中风险规则' }}</el-descriptions-item>
          <el-descriptions-item label="详情说明" :span="2">{{ currentExpense.reason }}</el-descriptions-item>
        </el-descriptions>

        <div class="detail-section">
          <div class="detail-section__head">
            <strong>费用明细</strong>
            <span class="muted-text">共 {{ currentExpense.details?.length || 0 }} 条</span>
          </div>
          <div class="app-data-table">
            <el-table :data="currentExpense.details || []" empty-text="暂无费用明细">
              <el-table-column prop="expenseType" label="费用类型" min-width="140" />
              <el-table-column prop="amount" label="金额" width="120" align="right">
                <template #default="scope">¥{{ formatAmount(scope.row.amount) }}</template>
              </el-table-column>
              <el-table-column prop="expenseDate" label="发生日期" width="140">
                <template #default="scope">{{ formatDate(scope.row.expenseDate) }}</template>
              </el-table-column>
              <el-table-column prop="description" label="明细说明" min-width="220" show-overflow-tooltip />
              <el-table-column prop="attachmentPath" label="附件路径" min-width="180" show-overflow-tooltip />
            </el-table>
          </div>
        </div>

        <div class="detail-section">
          <div class="detail-section__head">
            <strong>智能审核命中</strong>
            <span class="muted-text">共 {{ currentExpense.auditHits?.length || 0 }} 条</span>
          </div>
          <div class="app-data-table">
            <el-table :data="currentExpense.auditHits || []" empty-text="未命中风险规则">
              <el-table-column prop="ruleName" label="规则" min-width="180" />
              <el-table-column prop="severity" label="级别" width="110">
                <template #default="scope">
                  <el-tag :type="scope.row.severity === 'BLOCK' ? 'danger' : 'warning'" effect="light">
                    {{ scope.row.severity }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="scoreContribution" label="分值" width="90" />
              <el-table-column prop="message" label="命中说明" min-width="260" show-overflow-tooltip />
            </el-table>
          </div>
        </div>
      </template>

      <el-form v-else ref="expenseFormRef" :model="expenseForm" :rules="rules" label-width="110px" class="expense-form">
        <el-form-item label="报销种类" prop="categoryCode">
          <el-radio-group v-model="expenseForm.categoryCode" class="category-group">
            <label
              v-for="item in expenseCategories"
              :key="item.code"
              :class="['category-card', { 'category-card--active': expenseForm.categoryCode === item.code }]"
            >
              <el-radio :label="item.code">{{ item.name }}</el-radio>
              <p>{{ item.description }}</p>
            </label>
          </el-radio-group>
        </el-form-item>

        <el-form-item label="系统匹配流程">
          <el-alert
            type="info"
            :closable="false"
            show-icon
            title="提交申请后，系统会基于报销种类、金额、部门和风险等级自动匹配审批流程。"
          />
        </el-form-item>

        <el-form-item label="报销总金额">
          <el-input :model-value="`¥${formatAmount(computedTotalAmount)}`" readonly />
        </el-form-item>

        <el-form-item label="费用明细">
          <div class="detail-editor">
            <div class="detail-editor__head">
              <span class="muted-text">请至少填写一条费用明细，系统会自动汇总总金额。</span>
              <el-button type="primary" plain @click="addDetail">新增明细</el-button>
            </div>
            <div
              v-for="(detail, index) in expenseForm.details"
              :key="index"
              class="detail-card"
            >
              <div class="detail-card__head">
                <strong>明细 {{ index + 1 }}</strong>
                <el-button
                  type="danger"
                  text
                  :disabled="expenseForm.details.length === 1"
                  @click="removeDetail(index)"
                >
                  删除
                </el-button>
              </div>
              <div class="detail-card__grid">
                <el-form-item :label="`费用类型 ${index + 1}`" label-width="96px" class="detail-card__field">
                  <el-select v-model="detail.expenseType" placeholder="选择费用类型">
                    <el-option v-for="item in detailTypeOptions" :key="item" :label="item" :value="item" />
                  </el-select>
                </el-form-item>
                <el-form-item :label="`金额 ${index + 1}`" label-width="96px" class="detail-card__field">
                  <el-input-number
                    v-model="detail.amount"
                    :min="0"
                    :precision="2"
                    :step="10"
                    controls-position="right"
                    style="width: 100%"
                  />
                </el-form-item>
                <el-form-item :label="`发生日期 ${index + 1}`" label-width="96px" class="detail-card__field">
                  <el-date-picker
                    v-model="detail.expenseDate"
                    type="date"
                    value-format="YYYY-MM-DD"
                    placeholder="选择日期"
                    style="width: 100%"
                  />
                </el-form-item>
                <el-form-item :label="`附件路径 ${index + 1}`" label-width="96px" class="detail-card__field">
                  <el-input v-model.trim="detail.attachmentPath" placeholder="可选，后续可接文件上传" />
                </el-form-item>
              </div>
              <el-form-item :label="`明细说明 ${index + 1}`" label-width="96px">
                <el-input
                  v-model.trim="detail.description"
                  type="textarea"
                  :rows="2"
                  placeholder="补充说明本条费用的场景、用途或对象"
                />
              </el-form-item>
            </div>
          </div>
        </el-form-item>

        <el-form-item label="详情事由描述" prop="reason">
          <el-input
            v-model.trim="expenseForm.reason"
            type="textarea"
            :rows="4"
            placeholder="请补充本次报销的具体背景，例如发生时间、地点、业务场景和补充说明"
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">关闭</el-button>
          <el-button v-if="dialogType !== 'view'" @click="handleSubmit(0)">保存草稿</el-button>
          <el-button v-if="dialogType !== 'view'" type="primary" @click="handleSubmit(1)">提交申请</el-button>
        </span>
      </template>
    </el-dialog>
  </AppShell>
</template>

<script>
import { expenseApi } from '../api'
import AppShell from '../components/AppShell.vue'

const EXPENSE_CATEGORIES = [
  { code: 'TRAVEL_TRANSPORT', name: '差旅与交通类', description: '机票、火车、打车、住宿及出差相关费用' },
  { code: 'BUSINESS_ENTERTAINMENT', name: '业务招待类', description: '客户接待、餐叙、会务招待等费用' },
  { code: 'OFFICE_OPERATION', name: '日常办公与运营类', description: '办公用品、日常运营支出等费用' },
  { code: 'ASSET_PROCUREMENT', name: '资产与采购类', description: '设备、资产购置与集中采购类费用' },
  { code: 'BENEFIT_ALLOWANCE', name: '福利与补贴类', description: '员工福利、补贴、内部关怀类费用' }
]

const DETAIL_TYPE_OPTIONS = [
  '交通费',
  '住宿费',
  '餐饮费',
  '办公费',
  '采购费',
  '补贴',
  '其他'
]

function createEmptyDetail() {
  return {
    expenseType: '',
    amount: null,
    expenseDate: '',
    description: '',
    attachmentPath: ''
  }
}

export default {
  name: 'Expense',
  components: {
    AppShell
  },
  data() {
    return {
      username: localStorage.getItem('username') || '用户',
      expenseList: [],
      loading: false,
      currentExpense: null,
      dialogType: 'create',
      editingExpenseId: null,
      filterForm: {
        status: null,
        startDate: '',
        endDate: ''
      },
      pagination: {
        currentPage: 1,
        pageSize: 10,
        total: 0
      },
      dialogVisible: false,
      dialogTitle: '',
      expenseCategories: EXPENSE_CATEGORIES,
      detailTypeOptions: DETAIL_TYPE_OPTIONS,
      expenseForm: {
        categoryCode: '',
        reason: '',
        details: [createEmptyDetail()]
      },
      rules: {
        categoryCode: [
          { required: true, message: '请选择报销种类', trigger: 'change' }
        ],
        reason: [
          { required: true, message: '请填写详情事由描述', trigger: 'blur' }
        ]
      }
    }
  },
  computed: {
    draftCount() {
      return this.expenseList.filter(item => item.status === 0).length
    },
    processingCount() {
      return this.expenseList.filter(item => item.status === 1 || item.status === 2).length
    },
    pageAmount() {
      return this.expenseList.reduce((sum, item) => sum + Number(item.totalAmount || 0), 0)
    },
    computedTotalAmount() {
      return this.expenseForm.details.reduce((sum, detail) => sum + Number(detail.amount || 0), 0)
    }
  },
  mounted() {
    this.getExpenseList()
  },
  methods: {
    async getExpenseList() {
      this.loading = true
      try {
        const response = await expenseApi.getList(
          this.pagination.currentPage,
          this.pagination.pageSize,
          this.filterForm.status,
          this.filterForm.startDate,
          this.filterForm.endDate
        )
        if (response.code === 200) {
          this.expenseList = response.data.records || []
          this.pagination.total = response.data.total || 0
        } else {
          this.$message.error(response.message || '获取费用列表失败')
        }
      } catch (error) {
        this.$message.error('获取费用列表失败：' + (error.response?.data?.message || error.message))
      } finally {
        this.loading = false
      }
    },
    handleFilterChange() {
      this.pagination.currentPage = 1
      this.getExpenseList()
    },
    handleResetFilter() {
      this.filterForm = {
        status: null,
        startDate: '',
        endDate: ''
      }
      this.pagination.currentPage = 1
      this.getExpenseList()
    },
    handleCreateExpense() {
      this.dialogType = 'create'
      this.dialogTitle = '新增报销申请'
      this.resetForm()
      this.dialogVisible = true
    },
    async handleEditExpense(row) {
      try {
        const response = await expenseApi.getDetail(row.id)
        if (response.code !== 200) {
          this.$message.error(response.message || '获取详情失败')
          return
        }

        const data = response.data || {}
        this.dialogType = 'edit'
        this.dialogTitle = '编辑报销申请'
        this.editingExpenseId = data.id
        this.expenseForm = {
          categoryCode: data.categoryCode || '',
          reason: data.reason || '',
          details: (data.details || []).length
            ? data.details.map(detail => ({
              expenseType: detail.expenseType || '',
              amount: detail.amount == null ? null : Number(detail.amount),
              expenseDate: this.formatDate(detail.expenseDate),
              description: detail.description || '',
              attachmentPath: detail.attachmentPath || ''
            }))
            : [createEmptyDetail()]
        }
        this.dialogVisible = true
      } catch (error) {
        this.$message.error('获取详情失败：' + (error.response?.data?.message || error.message))
      }
    },
    async handleViewExpense(row) {
      this.dialogType = 'view'
      this.dialogTitle = '报销详情'
      try {
        const response = await expenseApi.getDetail(row.id)
        if (response.code === 200) {
          this.currentExpense = response.data
          this.dialogVisible = true
        } else {
          this.$message.error(response.message || '获取详情失败')
        }
      } catch (error) {
        this.$message.error('获取详情失败：' + (error.response?.data?.message || error.message))
      }
    },
    async handleDeleteExpense(row) {
      try {
        await this.$confirm('确认删除这条报销申请吗？', '删除确认', {
          confirmButtonText: '确认',
          cancelButtonText: '取消',
          type: 'warning'
        })
        const response = await expenseApi.delete(row.id)
        if (response.code === 200) {
          this.$message.success('删除成功')
          this.getExpenseList()
        } else {
          this.$message.error(response.message || '删除失败')
        }
      } catch (error) {
        if (error !== 'cancel') {
          this.$message.error('删除失败：' + (error.response?.data?.message || error.message || '未知错误'))
        }
      }
    },
    addDetail() {
      this.expenseForm.details.push(createEmptyDetail())
    },
    removeDetail(index) {
      if (this.expenseForm.details.length === 1) {
        return
      }
      this.expenseForm.details.splice(index, 1)
    },
    validateDetails() {
      if (!this.expenseForm.details.length) {
        this.$message.error('请至少填写一条费用明细')
        return false
      }

      const invalidIndex = this.expenseForm.details.findIndex(detail => {
        return !detail.expenseType || !detail.expenseDate || !detail.amount || Number(detail.amount) <= 0
      })

      if (invalidIndex >= 0) {
        this.$message.error(`请完善第 ${invalidIndex + 1} 条费用明细`)
        return false
      }

      if (this.computedTotalAmount <= 0) {
        this.$message.error('报销总金额必须大于 0')
        return false
      }
      return true
    },
    getSelectedCategory() {
      return this.expenseCategories.find(item => item.code === this.expenseForm.categoryCode) || null
    },
    buildExpensePayload(status) {
      const category = this.getSelectedCategory()
      return {
        categoryCode: this.expenseForm.categoryCode,
        categoryName: category ? category.name : '',
        reason: this.expenseForm.reason,
        totalAmount: Number(this.computedTotalAmount.toFixed(2)),
        status,
        details: this.expenseForm.details.map(detail => ({
          expenseType: detail.expenseType,
          amount: Number(Number(detail.amount || 0).toFixed(2)),
          expenseDate: detail.expenseDate,
          description: detail.description,
          attachmentPath: detail.attachmentPath
        }))
      }
    },
    resetForm() {
      this.expenseForm = {
        categoryCode: '',
        reason: '',
        details: [createEmptyDetail()]
      }
      this.editingExpenseId = null
      this.currentExpense = null
      if (this.$refs.expenseFormRef) {
        this.$refs.expenseFormRef.resetFields()
      }
    },
    async handleSubmit(status) {
      this.$refs.expenseFormRef.validate(async valid => {
        if (!valid || !this.validateDetails()) {
          return
        }
        try {
          const payload = this.buildExpensePayload(status)
          const response = this.dialogType === 'edit'
            ? await expenseApi.update(this.editingExpenseId, payload)
            : await expenseApi.create(payload)
          if (response.code !== 200) {
            this.$message.error(response.message || '提交失败')
            return
          }

          const result = response.data || {}
          if (status === 0) {
            this.$message.success('草稿已保存')
          } else if (result.status === 1 || result.status === 2) {
            this.$message.success(result.workflowName ? `提交成功，已匹配流程：${result.workflowName}` : '提交成功')
          } else if (result.auditBlocked === 1) {
            this.$message.warning(result.workflowMatchMessage || '当前单据已被智能审核拦截，请修改后重新提交')
          } else {
            this.$message.warning(result.workflowMatchMessage || '当前单据未匹配到审批流程，请联系管理员')
          }

          this.dialogVisible = false
          this.getExpenseList()
        } catch (error) {
          this.$message.error('提交失败：' + (error.response?.data?.message || error.message))
        }
      })
    },
    getStatusType(status) {
      switch (status) {
        case 0: return 'info'
        case 1: return 'warning'
        case 2: return ''
        case 3: return 'success'
        case 4: return 'danger'
        case 5: return 'info'
        default: return 'info'
      }
    },
    getRiskType(level) {
      switch ((level || '').toUpperCase()) {
        case 'HIGH': return 'danger'
        case 'MEDIUM': return 'warning'
        default: return 'success'
      }
    },
    handleSizeChange(val) {
      this.pagination.pageSize = val
      this.getExpenseList()
    },
    handleCurrentChange(val) {
      this.pagination.currentPage = val
      this.getExpenseList()
    },
    formatAmount(amount) {
      if (amount == null) return '0.00'
      return Number(amount).toFixed(2)
    },
    formatDate(value) {
      if (!value) return '-'
      return this.formatDateTime(value).slice(0, 10)
    },
    formatDateTime(dateTime) {
      if (!dateTime) return '-'
      const date = new Date(dateTime)
      if (Number.isNaN(date.getTime())) return dateTime
      const year = date.getFullYear()
      const month = String(date.getMonth() + 1).padStart(2, '0')
      const day = String(date.getDate()).padStart(2, '0')
      const hours = String(date.getHours()).padStart(2, '0')
      const minutes = String(date.getMinutes()).padStart(2, '0')
      return `${year}-${month}-${day} ${hours}:${minutes}`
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

.filter-form {
  display: flex;
  flex-wrap: wrap;
  gap: 6px 10px;
}

.row-actions {
  display: flex;
  gap: 8px;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.expense-form {
  display: grid;
  gap: 6px;
}

.category-group {
  width: 100%;
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 12px;
}

.category-card {
  display: block;
  padding: 14px 16px;
  border: 1px solid rgba(33, 53, 71, 0.1);
  border-radius: 16px;
  background: rgba(255, 255, 255, 0.82);
  cursor: pointer;
  transition: border-color 0.2s ease, box-shadow 0.2s ease, transform 0.2s ease;
}

.category-card:hover {
  transform: translateY(-1px);
  border-color: rgba(22, 93, 115, 0.3);
}

.category-card--active {
  border-color: rgba(22, 93, 115, 0.5);
  box-shadow: 0 12px 24px rgba(24, 39, 56, 0.08);
}

.category-card p {
  margin: 10px 0 0 24px;
  color: var(--app-muted);
  font-size: 12px;
  line-height: 1.6;
}

.detail-editor {
  width: 100%;
  display: grid;
  gap: 12px;
}

.detail-editor__head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  flex-wrap: wrap;
}

.detail-card {
  padding: 16px;
  border: 1px solid rgba(33, 53, 71, 0.08);
  border-radius: 18px;
  background: rgba(248, 245, 239, 0.58);
}

.detail-card__head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 12px;
}

.detail-card__grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 12px;
}

.detail-card__field {
  margin-bottom: 0;
}

.detail-section {
  margin-top: 18px;
}

.detail-section__head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 12px;
}

@media (max-width: 900px) {
  .category-group,
  .detail-card__grid {
    grid-template-columns: 1fr;
  }
}
</style>
