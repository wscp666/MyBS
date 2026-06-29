// 请求工具类
import axios from 'axios'
import {ElMessage} from 'element-plus'

const request = axios.create({
    baseURL: 'http://localhost:8080',
    timeout: 3000     //后台接口超时时间
})

// 请求（request）拦截器
//可以在请求发送前做一些处理
request.interceptors.request.use(
    config => {
        //数据格式为json,编码为utf-8
        config.headers['Content-Type'] = 'application/json;charset=utf-8'
        return config;
    },
    error => {
        return Promise.reject(error);
    }
)

// 响应（response）拦截器
//可以在响应返回前做一些处理
request.interceptors.response.use(
    response => {
        let res = response.data;
        
        if(typeof res === 'string'){
            res = res ? JSON.parse(res) : res
        }
        return res
    },
    error => {
        if(error.response.status === 404){
            ElMessage.error('未找到请求接口')
        }else if(error.response.status === 500){
            ElMessage.error('服务器内部错误')
        } else{
            console.error(error.message)
        }
        return Promise.reject(error)
    }
)

export default request





