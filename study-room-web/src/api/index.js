import request from './request'

export const login = data => request.post('/admin/employee/login', data)

export const getStores = params => request.get('/admin/store/list', { params })
export const saveStore = data => request.post('/admin/store', data)
export const updateStore = data => request.put('/admin/store', data)
export const updateStoreStatus = (id, status) =>
  request.put(`/admin/store/status/${status}?id=${id}`)

export const getAreas = storeId => request.get('/admin/area/list', { params: { storeId } })
export const saveArea = data => request.post('/admin/area', data)
export const updateArea = data => request.put('/admin/area', data)
export const deleteArea = id => request.delete(`/admin/area/${id}`)

export const getSeats = params => request.get('/admin/seat/list', { params })
export const batchCreateSeats = data => request.post('/admin/seat/batch', data)
export const updateSeatStatus = (id, status) =>
  request.put(`/admin/seat/status/${status}?id=${id}`)
export const deleteSeat = id => request.delete(`/admin/seat/${id}`)
export const getSeatMap = params => request.get('/user/seat/map', { params })

export const getReservations = params => request.get('/admin/reservation/page', { params })
export const verifyReservation = data => request.post('/admin/reservation/verify', data)

export const getReportTrend = params => request.get('/admin/report/trend', { params })
export const getReportSummary = params => request.get('/admin/report/summary', { params })
