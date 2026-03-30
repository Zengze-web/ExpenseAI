<template>
  <AppShell
    eyebrow="Knowledge Assistant"
    page-title="智能问答"
    page-description="围绕制度、流程和报销规范进行问答。管理员还可以上传制度文档，持续扩充知识库。"
    :username="username"
  >
    <template #hero-aside>
      <div class="hero-side">
        <span class="badge-pill">RAG {{ healthOk ? '在线' : '离线' }}</span>
        <span class="badge-pill">消息 {{ messages.length }} 条</span>
      </div>
    </template>

    <div class="chat-layout">
      <el-card class="panel-card chat-card">
        <template #header>
          <div class="panel-toolbar">
            <div class="panel-title">
              <strong>对话窗口</strong>
              <span>输入制度类问题，系统会返回答案及引用来源。</span>
            </div>
            <el-tag size="small" :type="healthOk ? 'success' : 'danger'" effect="light">
              {{ healthOk ? 'RAG 服务正常' : 'RAG 服务异常' }}
            </el-tag>
          </div>
        </template>

        <div class="chat-window">
          <div v-for="(message, index) in messages" :key="index" :class="['msg', message.role]">
            <div class="bubble">
              <div>{{ message.content }}</div>
              <div v-if="message.sources && message.sources.length" class="sources">
                <div class="sources-title">参考来源</div>
                <div v-for="(source, sourceIndex) in message.sources" :key="sourceIndex" class="source-item">
                  {{ sourceIndex + 1 }}. {{ source.title || source.doc_id || '未命名文档' }}
                  （score: {{ formatScore(source.score) }}）
                </div>
              </div>
            </div>
          </div>
        </div>

        <div class="chat-input">
          <el-input
            v-model="question"
            placeholder="例如：餐饮报销上限是多少？"
            :disabled="asking"
            @keyup.enter="ask"
          />
          <el-button type="primary" :loading="asking" @click="ask">提问</el-button>
        </div>
      </el-card>

      <el-card v-if="isAdmin" class="panel-card upload-card">
        <template #header>
          <div class="panel-title">
            <strong>文档入库</strong>
            <span>仅管理员可上传制度文档，扩充知识库检索范围。</span>
          </div>
        </template>

        <el-form label-width="92px">
          <el-form-item label="选择文档">
            <input type="file" accept=".txt,.md,.pdf,.docx" @change="onFileChange" />
          </el-form-item>
          <el-form-item label="文档 ID">
            <el-input v-model.trim="uploadForm.docId" placeholder="可选，不填则自动生成" />
          </el-form-item>
          <el-form-item label="文档标题">
            <el-input v-model.trim="uploadForm.title" placeholder="可选" />
          </el-form-item>
          <el-form-item label="可见角色">
            <el-select
              v-model="uploadForm.roles"
              multiple
              clearable
              collapse-tags
              collapse-tags-tooltip
              placeholder="不选择则默认全角色可见"
              style="width: 100%"
            >
              <el-option
                v-for="roleOption in roleOptions"
                :key="roleOption.value"
                :label="roleOption.label"
                :value="roleOption.value"
              />
            </el-select>
          </el-form-item>
          <el-form-item label="可见部门">
            <el-select
              v-model="uploadForm.departments"
              multiple
              clearable
              collapse-tags
              collapse-tags-tooltip
              filterable
              placeholder="不选择则默认全部门可见"
              style="width: 100%"
            >
              <el-option
                v-for="department in departmentOptions"
                :key="department.value"
                :label="department.label"
                :value="department.value"
              />
            </el-select>
          </el-form-item>
          <el-form-item>
            <div class="upload-tip">
              留空表示不做权限限制；部门保存的是部门 ID，和系统查询口径保持一致。
            </div>
          </el-form-item>
          <el-form-item>
            <el-checkbox v-model="uploadForm.overwrite">存在相同 ID 时覆盖旧文档</el-checkbox>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" :loading="uploading" @click="ingestDoc">上传并入库</el-button>
          </el-form-item>
        </el-form>
      </el-card>
    </div>
  </AppShell>
</template>

<script>
import AppShell from '../components/AppShell.vue'
import { departmentApi, ragApi } from '../api'
import { getStoredRole } from '../role'

export default {
  name: 'Chatbot',
  components: {
    AppShell
  },
  data() {
    return {
      username: localStorage.getItem('username') || '用户',
      role: getStoredRole(),
      question: '',
      asking: false,
      uploading: false,
      healthOk: false,
      selectedFile: null,
      roleOptions: [
        { label: '管理员', value: 'admin' },
        { label: '财务人员', value: 'finance' },
        { label: '普通用户', value: 'user' }
      ],
      departmentOptions: [],
      uploadForm: {
        docId: '',
        title: '',
        roles: [],
        departments: [],
        overwrite: true
      },
      messages: [
        {
          role: 'bot',
          content: '你好，我是报销制度问答助手。你可以直接询问我报销规则、流程说明或审批要求。'
        }
      ]
    }
  },
  computed: {
    isAdmin() {
      return this.role === 'admin'
    }
  },
  mounted() {
    this.checkHealth()
    if (this.isAdmin) {
      this.loadDepartments()
    }
  },
  methods: {
    isSupportedDoc(fileName) {
      const lowerName = (fileName || '').toLowerCase()
      return ['.txt', '.md', '.pdf', '.docx'].some(ext => lowerName.endsWith(ext))
    },
    formatScore(score) {
      if (score == null || Number.isNaN(Number(score))) return '-'
      return Number(score).toFixed(3)
    },
    async loadDepartments() {
      try {
        const res = await departmentApi.getList()
        const departments = Array.isArray(res?.data) ? res.data : []
        this.departmentOptions = departments
          .filter(item => item && item.id != null)
          .map(item => ({
            label: item.name,
            value: String(item.id)
          }))
      } catch (error) {
        this.departmentOptions = []
      }
    },
    async checkHealth() {
      try {
        const res = await ragApi.health()
        this.healthOk = res?.code === 200
      } catch (error) {
        this.healthOk = false
      }
    },
    async ask() {
      const q = (this.question || '').trim()
      if (!q) return

      this.messages.push({ role: 'user', content: q })
      this.question = ''
      this.asking = true
      try {
        const res = await ragApi.query(q, 5)
        if (res?.code !== 200) {
          this.messages.push({ role: 'bot', content: res?.message || '问答失败，请稍后重试。' })
          return
        }
        const rag = res?.data || {}
        const answer = rag.answer || '未检索到可用制度依据，请联系管理员补充文档。'
        this.messages.push({
          role: 'bot',
          content: answer,
          sources: rag.sources || []
        })
      } catch (error) {
        const timeoutMessage = error?.code === 'ECONNABORTED'
          ? '问答请求超时，请检查 RAG 服务或稍后重试。'
          : null
        this.messages.push({
          role: 'bot',
          content: timeoutMessage || error?.response?.data?.message || '问答失败，请检查后端与 RAG 服务是否已启动。'
        })
      } finally {
        this.asking = false
      }
    },
    onFileChange(event) {
      const file = event?.target?.files?.[0]
      if (file && !this.isSupportedDoc(file.name)) {
        this.selectedFile = null
        event.target.value = ''
        this.$message.error('仅支持上传 .txt、.md、.pdf、.docx 格式的文档')
        return
      }
      this.selectedFile = file || null
    },
    async ingestDoc() {
      if (!this.selectedFile) {
        this.$message.error('请先选择文档')
        return
      }
      if (!this.isSupportedDoc(this.selectedFile.name)) {
        this.$message.error('仅支持上传 .txt、.md、.pdf、.docx 格式的文档')
        return
      }

      const formData = new FormData()
      formData.append('file', this.selectedFile)
      if (this.uploadForm.title) formData.append('title', this.uploadForm.title)
      if (this.uploadForm.docId) formData.append('docId', this.uploadForm.docId)
      if (this.uploadForm.roles.length) formData.append('roles', this.uploadForm.roles.join(','))
      if (this.uploadForm.departments.length) formData.append('departments', this.uploadForm.departments.join(','))
      formData.append('overwrite', String(this.uploadForm.overwrite))

      this.uploading = true
      try {
        const res = await ragApi.ingest(formData)
        if (res?.code === 200) {
          this.$message.success('文档入库成功')
          this.selectedFile = null
        } else {
          this.$message.error(res?.message || '文档入库失败')
        }
      } catch (error) {
        if (error?.code === 'ECONNABORTED') {
          this.$message.error('文档入库超时，请检查 RAG 服务是否运行正常，或稍后重试')
        } else {
          this.$message.error(error?.response?.data?.message || '文档入库失败')
        }
      } finally {
        this.uploading = false
      }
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

.chat-layout {
  display: grid;
  grid-template-columns: minmax(0, 1.2fr) minmax(320px, 0.8fr);
  gap: 18px;
}

.chat-window {
  min-height: 420px;
  max-height: 560px;
  overflow: auto;
  border: 1px solid rgba(33, 53, 71, 0.08);
  border-radius: 20px;
  padding: 14px;
  background: linear-gradient(180deg, rgba(249, 247, 242, 0.9), rgba(255, 255, 255, 0.96));
}

.msg {
  margin-bottom: 12px;
  display: flex;
}

.msg.user {
  justify-content: flex-end;
}

.bubble {
  max-width: 78%;
  padding: 12px 14px;
  border-radius: 18px;
  background: #fff;
  line-height: 1.7;
  box-shadow: 0 8px 20px rgba(24, 39, 56, 0.08);
}

.msg.user .bubble {
  background: rgba(22, 93, 115, 0.09);
}

.sources {
  margin-top: 8px;
  border-top: 1px solid rgba(33, 53, 71, 0.08);
  padding-top: 8px;
  font-size: 12px;
  color: var(--app-muted);
}

.sources-title {
  margin-bottom: 4px;
  font-weight: 700;
}

.source-item {
  margin-bottom: 2px;
}

.chat-input {
  display: grid;
  grid-template-columns: 1fr auto;
  gap: 10px;
  margin-top: 14px;
}

.upload-tip {
  font-size: 12px;
  color: var(--app-muted);
  line-height: 1.6;
}

@media (max-width: 1100px) {
  .chat-layout {
    grid-template-columns: 1fr;
  }
}
</style>
