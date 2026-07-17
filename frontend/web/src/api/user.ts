import request from './request'

export interface LoginParams {
  account: string
  password: string
}

export interface RegisterParams {
  account: string
  password: string
  confirmPassword: string
}

export interface UpdateProfileParams {
  nickname?: string
  gender?: number
}

export interface BindParams {
  type: 'realName' | 'phone'
  value: string
}

export interface UserInfo {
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
}

export const userApi = {
  register(params: RegisterParams) {
    return request.post<any, { code: number; message: string; data: UserInfo }>('/user/register', params)
  },
  login(params: LoginParams) {
    return request.post<any, { code: number; message: string; data: UserInfo }>('/user/login', params)
  },
  getProfile() {
    return request.get<any, { code: number; message: string; data: UserInfo }>('/user/profile')
  },
  updateProfile(params: UpdateProfileParams) {
    return request.put<any, { code: number; message: string; data: UserInfo }>('/user/profile', params)
  },
  bind(params: BindParams) {
    return request.put<any, { code: number; message: string; data: UserInfo }>('/user/bind', params)
  },
  check() {
    return request.get<any, { code: number; message: string; data: { valid: boolean; userId: number } }>('/user/check')
  }
}
