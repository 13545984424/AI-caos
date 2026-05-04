import axios from 'axios'
import { ElMessage } from 'element-plus'

const request = axios.create({
  baseURL: '/api',
  timeout: 10000
})

request.interceptors.request.use(
  config => {
    const token = localStorage.getItem('token')
    if (token) {
      config.headers['Authorization'] = 'Bearer ' + token
    }
    return config
  },
  error => {
    console.error('请求错误:', error)
    return Promise.reject(error)
  }
)

request.interceptors.response.use(
  response => {
    const res = response.data
    if (res.code !== 200 && res.code !== 0) {
      ElMessage.error(res.message || '请求失败')
      if (res.code === 401) {
        localStorage.removeItem('token')
        localStorage.removeItem('userInfo')
        window.location.href = '/login'
      }
      return Promise.reject(new Error(res.message || '请求失败'))
    }
    return res
  },
  error => {
    console.error('响应错误:', error)
    ElMessage.error(error.message || '网络错误')
    return Promise.reject(error)
  }
)

export default request

export const userAPI = {
  login: (data) => request.post('/user/login', data),
  logout: () => request.post('/user/logout'),
  getUserInfo: () => request.get('/user/info'),
  updatePassword: (data) => request.put('/user/password', data),
  register: (data) => request.post('/user/register', data),
  getRoles: () => request.get('/user/roles')
}

export const goodsAPI = {
  getCategoryList: (params) => request.get('/goods/category/list', { params }),
  addCategory: (data) => request.post('/goods/category', data),
  updateCategory: (data) => request.put('/goods/category', data),
  deleteCategory: (id) => request.delete('/goods/category/' + id),
  getList: (params) => request.get('/goods/list', { params }),
  add: (data) => request.post('/goods', data),
  update: (data) => request.put('/goods', data),
  delete: (id) => request.delete('/goods/' + id),
  updateStatus: (id, status) => request.put('/goods/' + id + '/status', { status }),
  getPriceHistory: (goodsId) => request.get('/goods/' + goodsId + '/price-history'),
  adjustPrice: (data) => request.post('/goods/adjust-price', data),
  getBarcodeList: (params) => request.get('/goods/barcode/list', { params }),
  generateBarcode: (data) => request.post('/goods/barcode/generate', data),
  regenerateBarcode: (goodsId) => request.post('/goods/' + goodsId + '/barcode/regenerate'),
  search: (keyword) => request.get('/goods/search', { params: { keyword } }),
  getByBarcode: (barcode) => request.get('/goods/barcode/' + barcode),
  getCashierList: () => request.get('/goods/cashier/list'),
  uploadImage: (file, goodsId) => {
    const formData = new FormData()
    formData.append('file', file)
    formData.append('goodsId', goodsId)
    return request.post('/goods/upload', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
  }
}

export const stockAPI = {
  getList: (params) => request.get('/stock/list', { params }),
  getAlertList: () => request.get('/stock/alert'),
  adjustStock: (data) => request.put('/stock/adjust', data),
  getTurnoverAnalysis: (params) => request.get('/stock/turnover', { params })
}

export const orderAPI = {
  getPurchaseOrderList: (params) => request.get('/purchase/list', { params }),
  getPurchaseOrderDetail: (id) => request.get('/purchase/' + id),
  createPurchaseOrder: (data) => request.post('/purchase/create', data),
  updatePurchaseOrder: (data) => request.put('/purchase/update', data),
  approvePurchaseOrder: (id) => request.put('/purchase/' + id + '/approve'),
  cancelPurchaseOrder: (id) => request.put('/purchase/' + id + '/cancel'),
  completePurchaseOrder: (id) => request.put('/purchase/' + id + '/complete'),
  getSupplierList: (params) => request.get('/supplier/list', { params }),
  getInboundOrderList: (params) => request.get('/inbound/list', { params }),
  createInboundOrder: (data) => request.post('/inbound/create', data),
  approveInboundOrder: (id) => request.put('/inbound/' + id + '/approve'),
  getOutboundOrderList: (params) => request.get('/outbound/list', { params }),
  createOutboundOrder: (data) => request.post('/outbound/create', data),
  approveOutboundOrder: (id) => request.put('/outbound/' + id + '/approve')
}

export const reportAPI = {
  getSalesList: (params) => request.get('/report/sales/list', { params }),
  getSalesTrend: (params) => request.get('/report/sales/trend', { params }),
  getProfitAnalysis: (params) => request.get('/report/profit/analysis', { params }),
  getTurnoverRate: (params) => request.get('/report/turnover/rate', { params })
}

export const inboundAPI = {
  create: (data) => request.post('/inbound/create', data),
  getList: (params) => request.get('/inbound/list', { params }),
  getDetail: (id) => request.get('/inbound/' + id)
}

export const outboundAPI = {
  create: (data) => request.post('/outbound/create', data),
  getList: (params) => request.get('/outbound/list', { params }),
  getDetail: (id) => request.get('/outbound/' + id)
}

export const saleAPI = {
  create: (data) => request.post('/sale/create', data),
  getList: (params) => request.get('/sale/list', { params }),
  getDetail: (id) => request.get('/sale/' + id),
  getStatistics: (params) => request.get('/sale/statistics', { params }),
  getProfitAnalysis: (params) => request.get('/sale/profit', { params }),
  getSaleOrderList: () => request.get('/sale/order/list'),
  getSaleOrderDetail: (id) => request.get('/sale/order/' + id),
  refund: (id) => request.post('/sale/refund/' + id),
  getReturnList: () => request.get('/sale/return/list'),
  getReturnDetail: (id) => request.get('/sale/return/' + id),
  approveReturn: (id, data) => request.post('/sale/return/' + id + '/approve', data)
}

export const memberAPI = {
  getList: (params) => request.get('/member/list', { params }),
  getById: (id) => request.get('/member/' + id),
  getByPhone: (phone) => request.get('/member/phone/' + phone),
  getByCard: (card) => request.get('/member/card/' + card),
  add: (data) => request.post('/member', data),
  update: (data) => request.put('/member', data),
  delete: (id) => request.delete('/member/' + id),
  register: (data) => request.post('/member/register', data)
}

export const roleAPI = {
  getList: () => request.get('/role/list'),
  getById: (id) => request.get('/role/' + id),
  add: (data) => request.post('/role', data),
  update: (data) => request.put('/role', data),
  delete: (id) => request.delete('/role/' + id),
  getPermissions: (id) => request.get('/role/' + id + '/permissions'),
  getAllPermissions: () => request.get('/role/permissions'),
  assignPermissions: (id, permissionIds) => request.post('/role/' + id + '/permissions', { permissionIds })
}

export const permissionAPI = {
  getList: () => request.get('/role/permissions')
}

export const systemAPI = {
  getUserList: (params) => request.get('/system/user/list', { params }),
  addUser: (data) => request.post('/system/user', data),
  updateUser: (data) => request.put('/system/user', data),
  deleteUser: (id) => request.delete('/system/user/' + id),
  resetPassword: (id) => request.post('/system/user/' + id + '/reset-password'),
  getRoleList: (params) => request.get('/system/role/list', { params }),
  addRole: (data) => request.post('/system/role', data),
  updateRole: (data) => request.put('/system/role', data),
  deleteRole: (id) => request.delete('/system/role/' + id),
  getLogList: (params) => request.get('/system/log/list', { params })
}

export const activityAPI = {
  getList: (params) => request.get('/activity/list', { params }),
  getById: (id) => request.get('/activity/' + id),
  getActive: () => request.get('/activity/active'),
  add: (data) => request.post('/activity', data),
  update: (data) => request.put('/activity', data),
  delete: (id) => request.delete('/activity/' + id),
  updateStatus: (id, status) => request.put('/activity/' + id + '/status', { status })
}