import { reactive } from 'vue'

export interface AuthState {
  isLoggedIn: boolean
  userId: number | null
  account: string
  nickname: string
  avatar: string
  gender: number
  realName: string
  phoneBound: boolean
  phoneMask: string
  balance: number
  token: string
  expireAt: string
}

export const authState = reactive<AuthState>({
  isLoggedIn: false,
  userId: null,
  account: '',
  nickname: '邻鲜用户',
  avatar: '',
  gender: 0,
  realName: '',
  phoneBound: false,
  phoneMask: '',
  balance: 0,
  token: '',
  expireAt: '',
})

export function saveAuth(user: {
  userId: number
  account: string
  nickname: string
  avatar: string
  gender: number
  realName: string
  phoneBound: boolean
  phoneMask: string
  balance: number
  token?: string
  expireAt?: string
}) {
  authState.isLoggedIn = true
  authState.userId = user.userId
  authState.account = user.account
  authState.nickname = user.nickname
  authState.avatar = user.avatar
  authState.gender = user.gender
  authState.realName = user.realName
  authState.phoneBound = user.phoneBound
  authState.phoneMask = user.phoneMask
  authState.balance = user.balance

  if (user.token) {
    authState.token = user.token
    localStorage.setItem('linxian_token', user.token)
  }
  if (user.expireAt) {
    authState.expireAt = user.expireAt
    localStorage.setItem('linxian_token_expire', user.expireAt)
  }
}

export function updateAuthInfo(info: Partial<AuthState>) {
  Object.assign(authState, info)
}

export function clearAuth() {
  authState.isLoggedIn = false
  authState.userId = null
  authState.account = ''
  authState.nickname = '邻鲜用户'
  authState.avatar = ''
  authState.gender = 0
  authState.realName = ''
  authState.phoneBound = false
  authState.phoneMask = ''
  authState.balance = 0
  authState.token = ''
  authState.expireAt = ''
  localStorage.removeItem('linxian_token')
  localStorage.removeItem('linxian_token_expire')
}

export function restoreAuth(): boolean {
  const token = localStorage.getItem('linxian_token')
  const expireAt = localStorage.getItem('linxian_token_expire')
  if (!token || !expireAt) return false
  if (new Date(expireAt) < new Date()) {
    clearAuth()
    return false
  }
  authState.token = token
  authState.expireAt = expireAt
  authState.isLoggedIn = true
  return true
}
