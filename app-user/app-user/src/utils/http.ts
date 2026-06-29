const BASE_URL = 'http://localhost:8080'
// const BASE_URL = 'http://10.42.113.7:8080'

class HttpClient {
  private baseURL: string

  constructor(baseURL: string) {
    this.baseURL = baseURL
  }

  private request<T>(options: UniApp.RequestOptions): Promise<T> {
    return new Promise((resolve, reject) => {
      const fullUrl = this.baseURL + options.url
      console.log(`请求URL: ${fullUrl}`)
      console.log(`请求方法: ${options.method || 'GET'}`)
      console.log(`请求数据:`, options.data)
      
      uni.request({
        url: fullUrl,
        method: options.method || 'GET',
        data: options.data,
        header: {
          'Content-Type': 'application/json',
          ...options.header
        },
        success: (res: any) => {
          console.log(`响应状态码: ${res.statusCode}`)
          console.log(`响应数据:`, res.data)
          
          if (res.statusCode === 200) {
            resolve(res.data as T)
          } else {
            const error = {
              errMsg: `请求失败，状态码：${res.statusCode}`,
              statusCode: res.statusCode,
              data: res.data
            }
            console.error('请求错误:', error)
            reject(error)
          }
        },
        fail: (err) => {
          console.error('网络请求失败:', err)
          reject(err)
        }
      })
    })
  }

  get<T>(url: string, data?: any): Promise<T> {
    return this.request<T>({ url, method: 'GET', data })
  }

  post<T>(url: string, data?: any): Promise<T> {
    return this.request<T>({ url, method: 'POST', data })
  }

  put<T>(url: string, data?: any): Promise<T> {
    return this.request<T>({ url, method: 'PUT', data })
  }

  delete<T>(url: string, data?: any): Promise<T> {
    return this.request<T>({ url, method: 'DELETE', data })
  }
}

export const http = new HttpClient(BASE_URL)