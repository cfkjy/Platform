import request from './request'

export const login = code => request.post('/user/user/login', { code })

export const getStores = () => request.get('/user/store/list')
export const getStore = id => request.get(`/user/store/${id}`)

export const getSeatMap = params => request.get('/user/seat/map', { params })

export const createReservation = data => request.post('/user/reservation', data)
export const payReservation = (id, payMethod = 1) =>
  request.post(`/user/reservation/${id}/pay?payMethod=${payMethod}`)
export const cancelReservation = (id, reason = '用户取消') =>
  request.post(`/user/reservation/${id}/cancel?reason=${encodeURIComponent(reason)}`)
export const getMyReservations = params => request.get('/user/reservation/page', { params })

export const getMemberCard = () => request.get('/user/member-card')
