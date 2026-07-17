import { reactive } from 'vue'
import type { AdminInfo } from '@/types/adminUser'

const TOKEN_KEY = 'adminToken'
const TOKEN_EXPIRE_KEY = 'adminTokenExpire'

export interface AdminAuthState {
  isLoggedIn: boolean
  token: string
  expireAt: string
  adminInfo: AdminInfo | null
}

export const adminAuthState = reactive<AdminAuthState>({
  isLoggedIn: false,
  token: '',
  expireAt: '',
  adminInfo: null,
})

/** 保存登录态 */
export function saveLogin(result: { token: string; adminInfo: AdminInfo; expireAt: string }) {
  adminAuthState.isLoggedIn = true
  adminAuthState.token = result.token
  adminAuthState.expireAt = result.expireAt
  adminAuthState.adminInfo = result.adminInfo

  localStorage.setItem(TOKEN_KEY, result.token)
  localStorage.setItem(TOKEN_EXPIRE_KEY, result.expireAt)
}

/** 清除登录态 */
export function clearLogin() {
  adminAuthState.isLoggedIn = false
  adminAuthState.token = ''
  adminAuthState.expireAt = ''
  adminAuthState.adminInfo = null

  localStorage.removeItem(TOKEN_KEY)
  localStorage.removeItem(TOKEN_EXPIRE_KEY)
}

/** 从 localStorage 恢复登录态，返回 token 是否有效 */
export function restoreLogin(): boolean {
  const token = localStorage.getItem(TOKEN_KEY)
  const expireAt = localStorage.getItem(TOKEN_EXPIRE_KEY)
  if (!token || !expireAt) return false
  if (new Date(expireAt) < new Date()) {
    clearLogin()
    return false
  }
  adminAuthState.token = token
  adminAuthState.expireAt = expireAt
  adminAuthState.isLoggedIn = true
  return true
}

/** 获取 Authorization header 值 */
export function getAuthHeader(): string {
  return `Bearer ${adminAuthState.token}`
}
