/** 管理员登录请求 */
export interface AdminLoginRequest {
  account: string
  password: string
}

/** 修改密码请求 */
export interface ChangePasswordRequest {
  oldPassword: string
  newPassword: string
  confirmPassword: string
}

/** 管理员基本信息 */
export interface AdminInfo {
  userId: number
  account: string
  nickname: string
  role: string
}

/** 管理员登录响应 */
export interface AdminLoginVO {
  token: string
  adminInfo: AdminInfo
  expireAt: string
}

/** 锁定信息（登录失败5次后返回） */
export interface LockedData {
  lockedUntil: string
}

/** 统一 API 响应 */
export interface ApiResponse<T> {
  code: number
  message: string
  data: T
  count: number | null
}
