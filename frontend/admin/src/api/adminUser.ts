import request from './request'
import type { ApiResponse, AdminLoginRequest, AdminLoginVO, ChangePasswordRequest, AdminInfo } from '@/types/adminUser'

/** 管理员登录 */
export function adminLogin(data: AdminLoginRequest): Promise<ApiResponse<AdminLoginVO>> {
  return request.post('/admin/user/login', data)
}

/** 修改密码 */
export function changePassword(data: ChangePasswordRequest): Promise<ApiResponse<null>> {
  return request.post('/admin/user/change-password', data)
}

/** 获取当前管理员信息 */
export function getCurrentAdmin(): Promise<ApiResponse<AdminInfo>> {
  return request.get('/admin/user/current')
}
