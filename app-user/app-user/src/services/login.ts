import { http } from '@/utils/http'

export interface LoginData {
  visitorId: string
  password: string
}

export interface UserInfo {
  visitorId: string
  password: string
  name: string
  status: number
  reason: string
  createTime: string
  idType: string
  idNumber: string
  department: string
}

export interface ApiResponse<T = any> {
  code: string
  data: T
  msg: string
}

export const loginApi = (data: LoginData) => {
  return http.post<ApiResponse<UserInfo>>('/user/login', data)
}

export interface RegisterData {
  visitorId: string
  password: string
}

export const registerApi = (data: RegisterData) => {
  return http.post<ApiResponse<any>>('/user/register', data)
}

export interface FindPasswordData {
  visitorId: string
  idType: string
  idNumber: string
  password: string
}

export const findPasswordApi = (data: FindPasswordData) => {
  return http.post<ApiResponse<any>>('/user/findPassword', data)
}