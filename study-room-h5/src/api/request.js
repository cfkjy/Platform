import axios from 'axios'
import { showToast } from 'vant'

const request = axios.create({
  baseURL: '/api',
  timeout: 10000
})

request.interceptors.request.use(config => {
  const token = localStorage.getItem('h5_token')
  if (token) {
    config.headers.authentication = token
  }
  return config
})

request.interceptors.response.use(
  response => {
    const res = response.data
    if (res.code === 1) {
      return res
    }
    showToast(res.msg || '请求失败')
    return Promise.reject(new Error(res.msg || '请求失败'))
  },
  error => {
    if (error.response && error.response.status === 401) {
      localStorage.removeItem('h5_token')
      localStorage.removeItem('h5_name')
      showToast('请先登录')
      window.location.hash = '/login'
    } else {
      showToast(error.message || '网络异常')
    }
    return Promise.reject(error)
  }
)

export default request
