import axios from 'axios'

const apiBaseURL = import.meta.env.DEV ? '/api' : '/intelligentaudi/api'

const api = axios.create({
  baseURL: apiBaseURL,
  timeout: 10000,
  headers: {
    'Content-Type': 'application/json'
  }
})

api.interceptors.request.use(
  config => {
    const token = localStorage.getItem('token')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  error => Promise.reject(error)
)

api.interceptors.response.use(
  response => response.data,
  error => {
    if (error.response) {
      switch (error.response.status) {
        case 401:
          localStorage.removeItem('token')
          window.location.href = '/'
          break
        case 403:
          alert('没有权限访问此资源')
          break
        case 500:
          alert('服务器内部错误')
          break
        default:
          alert('请求失败，请稍后重试')
      }
    } else {
      alert('网络错误，请检查网络连接')
    }
    return Promise.reject(error)
  }
)

export const workflowApi = {
  getList(page = 1, size = 10, type, status) {
    return api.get('/workflow/list', { params: { page, size, type, status } })
  },
  create(data) {
    return api.post('/workflow', data)
  },
  update(id, data) {
    return api.put(`/workflow/${id}`, data)
  },
  delete(id) {
    return api.delete(`/workflow/${id}`)
  },
  getDetail(id) {
    return api.get(`/workflow/${id}`)
  },
  updateStatus(id, status) {
    return api.put(`/workflow/${id}/status`, null, { params: { status } })
  },
  getEnabled(type) {
    return api.get('/workflow/enabled', { params: { type } })
  },
  getEnabledList(type) {
    return api.get('/workflow/enabled', { params: { type } })
  }
}

export const expenseApi = {
  getList(page = 1, size = 10, status, startDate, endDate, expenseType, departmentId) {
    return api.get('/expense/list', {
      params: { page, size, status, startDate, endDate, expenseType, departmentId }
    })
  },
  create(data) {
    return api.post('/expense/create', {
      categoryCode: data.categoryCode,
      categoryName: data.categoryName,
      reason: data.reason,
      totalAmount: data.totalAmount,
      details: data.details,
      status: data.status ?? 0
    })
  },
  getDetail(id) {
    return api.get(`/expense/detail/${id}`)
  },
  update(id, data) {
    return api.put(`/expense/update/${id}`, {
      categoryCode: data.categoryCode,
      categoryName: data.categoryName,
      reason: data.reason,
      totalAmount: data.totalAmount,
      details: data.details,
      status: data.status ?? 0
    })
  },
  delete(id) {
    return api.delete(`/expense/delete/${id}`)
  },
  withdraw(id) {
    return api.put(`/expense/withdraw/${id}`)
  }
}

export const auditApi = {
  getLatest(expenseId) {
    return api.get(`/audit/expense/${expenseId}/latest`)
  }
}

export const userApi = {
  login(data) {
    return api.post('/user/login', data)
  },
  register(data) {
    return api.post('/user/register', data)
  },
  logout() {
    return api.post('/user/logout')
  },
  update(id, data) {
    return api.put(`/user/${id}`, data)
  },
  getDetail(id) {
    return api.get(`/user/${id}`)
  },
  getCurrent() {
    return api.get('/user/me')
  },
  delete(id) {
    return api.delete(`/user/${id}`)
  },
  updateStatus(id, status) {
    return api.put(`/user/${id}/status`, null, { params: { status } })
  }
}

export const authApi = {
  login(data) {
    return userApi.login(data)
  },
  logout() {
    return userApi.logout()
  }
}

export const statisticsApi = {
  getExpenseStats() {
    return api.get('/statistics/expense')
  },
  getApprovalStats() {
    return api.get('/statistics/approval')
  },
  getExpenseTrend(startDate, endDate) {
    return api.get('/statistics/expense/trend', { params: { startDate, endDate } })
  },
  getApprovalEfficiency() {
    return api.get('/statistics/approval/efficiency')
  }
}

export const departmentApi = {
  getList() {
    return api.get('/department')
  },
  create(data) {
    return api.post('/department', data)
  },
  update(id, data) {
    return api.put(`/department/${id}`, data)
  },
  delete(id) {
    return api.delete(`/department/${id}`)
  },
  getDetail(id) {
    return api.get(`/department/${id}`)
  },
  getChildren(parentId) {
    return api.get(`/department/parent/${parentId}`)
  }
}

export const approvalApi = {
  process(data) {
    return api.post('/approval/process', data)
  },
  getPending(page = 1, size = 10) {
    return api.get('/approval/pending', { params: { page, size } })
  },
  getHistory(expenseId, page = 1, size = 10) {
    return api.get(`/approval/history/${expenseId}`, { params: { page, size } })
  },
  getMyApprovals(page = 1, size = 10) {
    return api.get('/approval/my', { params: { page, size } })
  }
}

export const ragApi = {
  query(question, topK = 5) {
    return api.post('/rag/query', { question, topK }, {
      timeout: 60000
    })
  },
  ingest(formData) {
    return api.post('/rag/ingest', formData, {
      timeout: 120000
    })
  },
  deleteDoc(docId) {
    return api.delete(`/rag/doc/${docId}`)
  },
  health() {
    return api.get('/rag/health')
  }
}

export default api
