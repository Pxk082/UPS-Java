import axios from 'axios'

const client = axios.create({
  baseURL: import.meta.env.VITE_API_URL || 'http://localhost:8080',
  timeout: 15000,
})

/** Turns any Axios failure into { message, fieldErrors } the UI can show. */
export function toApiError(err) {
  if (err.response?.data) {
    const { message, fieldErrors } = err.response.data
    return { message: message || 'Request failed.', fieldErrors: fieldErrors || {} }
  }
  if (err.code === 'ECONNABORTED') {
    return { message: 'The server took too long to respond. Try again.', fieldErrors: {} }
  }
  return {
    message: 'Cannot reach the server. Check that the backend is running on port 8080.',
    fieldErrors: {},
  }
}

export const analyzeResume = (payload) =>
  client.post('/api/analysis/analyze', payload).then((r) => r.data)
export const fetchHistory = () => client.get('/api/analysis/history').then((r) => r.data)
export const fetchAnalysis = (id) => client.get(`/api/analysis/${id}`).then((r) => r.data)
export const fetchDashboard = () => client.get('/api/analysis/dashboard').then((r) => r.data)
