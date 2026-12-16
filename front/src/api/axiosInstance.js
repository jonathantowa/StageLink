import axios from 'axios'

const api = axios.create({
  baseURL: '/api',
  withCredentials: true,
})

export async function refreshCsrf() {
  const { data } = await api.get('/members/csrf')
  return data
}

// 변경 요청에는 매번 현재 세션의 CSRF 토큰을 전달한다.
api.interceptors.request.use(async (config) => {
  if (['post', 'put', 'patch', 'delete'].includes(config.method)) {
    const csrf = await refreshCsrf()
    config.headers.set(csrf.headerName, csrf.token)
  }
  return config
})

api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401 && error.config?.url !== '/members/login') {
      window.dispatchEvent(new Event('stagelink:unauthorized'))
    }
    return Promise.reject(error)
  },
)

export default api
