import axios from 'axios'
import { adminAuthState, clearLogin } from '@/stores/adminAuth'
import router from '@/router'

const request = axios.create({
  baseURL: '/api',
  timeout: 15000,
})

// 请求拦截器：自动携带 token
request.interceptors.request.use(
  (config) => {
    if (adminAuthState.token) {
      config.headers.Authorization = `Bearer ${adminAuthState.token}`
    }
    return config
  },
  (error) => Promise.reject(error)
)

// 响应拦截器：统一处理业务码 + 401 跳转
request.interceptors.response.use(
  (response) => {
    const { data } = response
    if (data.code && data.code !== 200) {
      // 保留 response 供上层读取 data.lockedUntil 等
      const err: any = new Error(data.message || '请求失败')
      err.response = response
      return Promise.reject(err)
    }
    return data
  },
  (error) => {
    let message = '网络异常，请稍后重试'
    if (error.response) {
      const status = error.response.status
      switch (status) {
        case 401:
          message = '登录已过期，请重新登录'
          // 清除登录态并跳转（避免在登录页重复跳转）
          clearLogin()
          if (router.currentRoute.value.path !== '/login') {
            router.replace('/login').catch(() => {})
          }
          break
        case 403:
          message = '权限不足'
          break
        case 404:
          message = '资源不存在'
          break
        case 500:
          message = '服务器错误，请稍后重试'
          break
      }
    } else if (error.code === 'ECONNABORTED') {
      message = '请求超时，请重试'
    }
    // 保留 response 以便上层获取 data.lockedUntil
    const enrichedError = new Error(message) as any
    enrichedError.response = error.response
    return Promise.reject(enrichedError)
  }
)

export default request
