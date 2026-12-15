import axios from 'axios'
import { mock } from './mock'

export const USE_MOCK = import.meta.env.VITE_USE_MOCK !== 'false'
const http = axios.create({ baseURL: import.meta.env.VITE_API_URL || 'http://localhost:8080/api' })

// Attach JWT to every request (SRS 5.3)
http.interceptors.request.use(cfg => {
  const t = sessionStorage.getItem('token')
  if (t) cfg.headers.Authorization = `Bearer ${t}`
  return cfg
})
// 401 -> back to login
http.interceptors.response.use(r => r, e => {
  if (e.response?.status === 401 && !e.config.url.includes('/auth/')) { sessionStorage.clear(); window.location.href = '/login' }
  return Promise.reject(e)
})

const d = r => r.data
// Each call: mock in demo mode, real REST endpoint (from the SRS) otherwise.
export const api = {
  login: (email, password) => USE_MOCK ? mock.login(email) : http.post('/auth/login', { email, password }).then(d),
  register: p => USE_MOCK ? mock.register() : http.post('/auth/register', p).then(d),
  myComplaints: () => USE_MOCK ? mock.myComplaints() : http.get('/complaints/my').then(d),
  complaint: id => USE_MOCK ? mock.complaint(id) : http.get(`/complaints/${id}`).then(d),
  track: t => USE_MOCK ? mock.track(t) : http.get(`/complaints/track/${t}`).then(d),
  submit: p => USE_MOCK ? mock.submit(p) : http.post('/complaints', p).then(d),
  worklist: () => USE_MOCK ? mock.myComplaints() : http.get('/complaints').then(d),
  setStatus: (id, status, remark) => USE_MOCK ? mock.update(id, { status }) : http.put(`/complaints/${id}/status`, { status, remark }).then(d),
  setPriority: (id, priority, reason) => USE_MOCK ? mock.update(id, { priority }) : http.put(`/complaints/${id}/priority`, { priority, reason }).then(d),
  reply: (id, message, internal) => USE_MOCK ? mock.reply(id, message, internal) : http.post(`/complaints/${id}/comments`, { message, internal }).then(d),
  escalate: (id, reason) => USE_MOCK ? mock.update(id, { status: 'ESCALATED' }) : http.post(`/complaints/${id}/escalate`, { reason }).then(d),
  resolve: (id, note) => USE_MOCK ? mock.update(id, { status: 'RESOLVED' }) : http.post(`/complaints/${id}/resolve`, { note }).then(d),
  aiSuggestion: id => USE_MOCK ? mock.aiSuggestion(id) : http.post(`/complaints/${id}/ai-suggestion`).then(d),
  chat: message => USE_MOCK ? mock.chat(message) : http.post('/chat/messages', { message }).then(d),
  adminDashboard: () => USE_MOCK ? mock.adminDashboard() : http.get('/admin/dashboard').then(d),
  analytics: () => USE_MOCK ? mock.analytics() : http.get('/admin/analytics/summary').then(d),
}
export const errMsg = e => e?.response?.data?.message || 'Something went wrong. Please try again.'
