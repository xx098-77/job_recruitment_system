import axios from 'axios'

const api = axios.create({
  baseURL: '/api',
  timeout: 15000
})

// 响应拦截器
api.interceptors.response.use(
  res => res.data,
  err => {
    const msg = err.response?.data?.message || err.message || '请求失败'
    return Promise.reject(new Error(msg))
  }
)

// 分页查询
export function fetchPositions(params) {
  return api.get('/positions', { params })
}

// 查询单个
export function fetchPosition(id) {
  return api.get(`/positions/${id}`)
}

// 新增
export function createPosition(data) {
  return api.post('/positions', data)
}

// 修改
export function updatePosition(id, data) {
  return api.put(`/positions/${id}`, data)
}

// 删除（归档）
export function deletePosition(id) {
  return api.delete(`/positions/${id}`)
}

// Excel上传
export function uploadExcel(file) {
  const formData = new FormData()
  formData.append('file', file)
  return api.post('/positions/upload', formData, {
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}

// 提交审批
export function submitForApproval(id) {
  return api.post(`/positions/${id}/submit`)
}

// 审批通过
export function approvePosition(id, comments = '') {
  return api.post(`/positions/${id}/approve`, { comments })
}

// 审批驳回
export function rejectPosition(id, comments = '') {
  return api.post(`/positions/${id}/reject`, { comments })
}

// 关闭岗位
export function closePosition(id) {
  return api.post(`/positions/${id}/close`)
}

// 归档
export function archivePosition(id) {
  return api.post(`/positions/${id}/archive`)
}