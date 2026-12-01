import axios from 'axios'

const api = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api',
  timeout: 70000,
})

export async function generateCampaign(request) {
  const response = await api.post('/campaigns/generate', request)
  return response.data
}
