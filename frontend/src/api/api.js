import axios from 'axios'

const BASE = {
    user: 'http://localhost:8081/api',
    order: 'http://localhost:8082/api',
    payment: 'http://localhost:8083/api',
    notification: 'http://localhost:8084/api',
}

const createInstance = (base) => {
    const inst = axios.create({ baseURL: base, timeout: 10000 })
    inst.interceptors.response.use(
        res => res,
        err => {
            console.error('API Error:', err?.response?.data || err.message)
            return Promise.reject(err)
        }
    )
    return inst
}

export const userApi = createInstance(BASE.user)
export const orderApi = createInstance(BASE.order)
export const paymentApi = createInstance(BASE.payment)
export const notificationApi = createInstance(BASE.notification)

// ─── User endpoints ───────────────────────────────────────────────
export const registerUser = (data) => userApi.post('/users/register', data)
export const getUserById = (id) => userApi.get(`/users/${id}`)
export const getAllUsers = () => userApi.get('/users')

// ─── Order endpoints ──────────────────────────────────────────────
export const createOrder = (data) => orderApi.post('/orders', data)
export const getOrderById = (id) => orderApi.get(`/orders/${id}`)
export const getAllOrders = () => orderApi.get('/orders')
export const getOrdersByUser = (userId) => orderApi.get(`/orders/user/${userId}`)

// ─── Payment endpoints ────────────────────────────────────────────
export const getPaymentByOrder = (orderId) => paymentApi.get(`/payments/order/${orderId}`)
export const getAllPayments = () => paymentApi.get('/payments')
export const getPaymentsByUser = (userId) => paymentApi.get(`/payments/user/${userId}`)

// ─── Notification endpoints ───────────────────────────────────────
export const getNotificationsByUser = (userId) => notificationApi.get(`/notifications/user/${userId}`)
