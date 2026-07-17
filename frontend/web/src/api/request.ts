import axios from 'axios'
import { showToast } from 'vant'
import { clearAuth } from '../stores/auth'

const request = axios.create({
  baseURL: '/api',
  timeout: 10000,
})

request.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('linxian_token')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  (error) => Promise.reject(error)
)

request.interceptors.response.use(
  (response) => {
    const res = response.data
    if (res.code !== 200 && res.code !== 0) {
      showToast(res.message || '请求失败')
      return Promise.reject(new Error(res.message))
    }
    return res
  },
  (error) => {
    if (error.response?.status === 401) {
      clearAuth()
      showToast('登录已过期，请重新登录')
      setTimeout(() => {
        window.location.hash = '#/login'
      }, 100)
    } else if (error.message?.includes('timeout')) {
      showToast('网络超时，请重试')
    } else if (error.message?.includes('Network Error')) {
      showToast('网络异常，请稍后重试')
    } else {
      showToast(error.message || '请求失败')
    }
    return Promise.reject(error)
  }
)

export default request
