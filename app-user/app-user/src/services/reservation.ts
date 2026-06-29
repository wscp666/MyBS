import { http } from '@/utils/http'

export interface VisitorInfo {
  visitorId: string
  name: string
  idType: string
  idNumber: string
  department: string
  status?: number
  reason?: string
}

export interface CarInfo {
  id?: number
  visitorId: string
  plateNumber: string
  carType: string
  status: number
  reason?: string
}

export interface Interviewee {
  sId: string
  name: string
  phone: string
  college: string
  major?: string
  campus: string
  status: number
  reason?: string
}

export interface ReservationData {
  visitorId: string
  visitorName: string
  carType: string
  plateNumber: string
  idType: string
  idNumber: string
  department: string
  date: string
  startTime: string
  endTime: string
  campus: string
  college: string
  sId: string
  name: string
  major: string
  reason: string
}

export interface ApiResponse<T = any> {
  code: string
  msg: string
  data: T
}

export const searchMyCarInfApi = (visitorId: string) => {
  return http.get<ApiResponse<CarInfo>>('/user/searchMyCarInf', { visitorId })
}

export const searchCampusApi = () => {
  return http.get<ApiResponse<string[]>>('/user/searchCampus')
}

export const searchCollegeApi = () => {
  return http.get<ApiResponse<string[]>>('/user/searchCollege')
}

export const searchIntervieweeApi = (name: string, campus: string, college: string) => {
  return http.get<ApiResponse<Interviewee[]>>('/user/searchInterviewee', { name, campus, college })
}

export const reservationApi = (data: ReservationData) => {
  return http.post<ApiResponse<any>>('/user/reservation', data)
}

export interface ReservationRecord {
  id: number
  visitorId: string
  visitorName: string
  carType: string
  plateNumber: string
  idType: string
  idNumber: string
  department: string
  date: string
  startTime: string
  endTime: string
  campus: string
  college: string
  sId: string
  name: string
  major: string
  reason: string
  finalStatus: number
  status?: number
  createTime?: string
  passTime?: string
  leftTime?: string
  money?: number
  feedback?: string
}

export const searchFinalStatus0Api = (visitorId: string) => {
  return http.get<ApiResponse<ReservationRecord[]>>('/user/searchFinalStatus0', { visitorId })
}

export const searchFinalStatus1Api = (visitorId: string) => {
  return http.get<ApiResponse<ReservationRecord[]>>('/user/searchFinalStatus1', { visitorId })
}

export const searchFinalStatus2Api = (visitorId: string) => {
  return http.get<ApiResponse<ReservationRecord[]>>('/user/searchFinalStatus2', { visitorId })
}

export const searchFinalStatus3Api = (visitorId: string) => {
  return http.get<ApiResponse<ReservationRecord[]>>('/user/searchFinalStatus3', { visitorId })
}

export const cancelFinalStatusApi = (id: number) => {
  return http.post<ApiResponse<any>>('/user/cancelFinalStatus', { id })
}

export interface Notice {
  id: number
  title: string
  content: string
  createTime: string
  status: number
  grade: number
}

export const searchNoticeApi = () => {
  return http.get<ApiResponse<Notice[]>>('/user/searchnotice')
}

export interface CarType {
  id: number
  name: string
}

export const searchCarTypeApi = () => {
  return http.get<ApiResponse<CarType[]>>('/user/searchCarType')
}

export const updateMyCarInfApi = (data: { visitorId: string; carType?: string; plateNumber?: string }) => {
  return http.post<ApiResponse<any>>('/user/updateMyCarInf', data)
}

export interface VisitorInfo {
  visitorId: string
  name: string
  idType: string
  idNumber: string
  department: string
  password: string
}

export const searchMyInfApi = (visitorId: string) => {
  return http.get<ApiResponse<VisitorInfo>>('/user/searchMyInf', { visitorId })
}

export const updateMyInfApi = (data: { visitorId: string; name?: string; idType?: string; idNumber?: string; department?: string; password?: string }) => {
  return http.post<ApiResponse<any>>('/user/updateMyInf', data)
}

export const enterCampusApi = (id: number) => {
  return http.post<ApiResponse<{ passTime: string }>>('/user/enterCampus', { id })
}

export const leaveCampusApi = (id: number) => {
  return http.post<ApiResponse<{ leftTime: string; duration: string; money: number }>>('/user/leaveCampus', { id })
}

export const payParkingFeeApi = (id: number, money: number) => {
  return http.post<ApiResponse<any>>('/user/payParkingFee', { id, money })
}