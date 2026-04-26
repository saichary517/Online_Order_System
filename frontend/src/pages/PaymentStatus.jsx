import React, { useEffect, useState, useCallback } from 'react'
import { useParams, Link } from 'react-router-dom'
import { toast } from 'react-toastify'
import { getOrderById, getPaymentByOrder, getNotificationsByUser } from '../api/api'
import { useAuth } from '../context/AuthContext'
import StatusBadge from '../components/StatusBadge'
import LoadingSpinner from '../components/LoadingSpinner'

export default function PaymentStatus() {
    const { orderId } = useParams()
    const { user } = useAuth()
    const [order, setOrder] = useState(null)
    const [payment, setPayment] = useState(null)
    const [notifications, setNotifications] = useState([])
    const [loading, setLoading] = useState(true)

    const fetchData = useCallback(async () => {
        try {
            setLoading(true)
            const [orderRes, paymentRes, notifRes] = await Promise.allSettled([
                getOrderById(orderId),
                getPaymentByOrder(orderId),
                getNotificationsByUser(user.id),
            ])
            if (orderRes.status === 'fulfilled') setOrder(orderRes.value.data)
            if (paymentRes.status === 'fulfilled') setPayment(paymentRes.value.data)
            if (notifRes.status === 'fulfilled') {
                // filter notifications for this order
                setNotifications(notifRes.value.data.filter(n => n.orderId === Number(orderId)))
            }
        } catch {
            toast.error('Failed to load payment details')
        } finally {
            setLoading(false)
        }
    }, [orderId, user.id])

    useEffect(() => { fetchData() }, [fetchData])

    if (loading) return <div className="max-w-2xl mx-auto px-4 py-12"><LoadingSpinner text="Loading payment details..." /></div>

    return (
        <div className="max-w-2xl mx-auto px-4 py-8 page-enter">
            {/* Breadcrumb */}
            <div className="mb-6">
                <Link to="/orders" className="text-slate-500 hover:text-slate-300 text-sm transition-colors">← Back to Orders</Link>
            </div>

            <h1 className="section-title">Payment Status</h1>
            <p className="section-subtitle">Order #{orderId} payment tracking</p>

            {/* Event Flow Timeline */}
            <div className="glass-card p-5 mb-6">
                <p className="text-xs font-semibold text-slate-500 uppercase tracking-wider mb-4">Event Flow</p>
                <div className="flex items-center gap-2 overflow-x-auto pb-1">
                    {[
                        { label: 'Order Created', icon: '📦', done: !!order, status: order?.status },
                        { label: 'Kafka Published', icon: '⚡', done: !!order },
                        { label: 'Payment', icon: '💳', done: !!payment, status: payment?.status },
                        { label: 'Notification', icon: '🔔', done: notifications.length > 0 },
                    ].map((step, i) => (
                        <React.Fragment key={i}>
                            <div className={`flex flex-col items-center gap-1 min-w-[80px] ${step.done ? 'opacity-100' : 'opacity-30'}`}>
                                <div className={`w-10 h-10 rounded-full flex items-center justify-center text-lg border-2 ${step.done ? 'border-primary-500 bg-primary-600/20' : 'border-white/20 bg-white/5'
                                    }`}>{step.icon}</div>
                                <p className="text-xs text-center text-slate-400 leading-tight">{step.label}</p>
                                {step.status && <StatusBadge status={step.status} />}
                            </div>
                            {i < 3 && (
                                <div className={`flex-1 h-0.5 min-w-[20px] ${step.done ? 'bg-primary-600/50' : 'bg-white/10'}`} />
                            )}
                        </React.Fragment>
                    ))}
                </div>
            </div>

            {/* Order Details */}
            {order && (
                <div className="glass-card p-5 mb-5">
                    <p className="text-xs font-semibold text-slate-500 uppercase tracking-wider mb-4">Order Details</p>
                    <div className="grid grid-cols-2 gap-4 text-sm">
                        {[
                            ['Order ID', `#${order.id}`],
                            ['Product', order.productName],
                            ['Qty', order.quantity],
                            ['Amount', `₹${order.amount}`],
                            ['Status', <StatusBadge status={order.status} />],
                            ['Created', new Date(order.createdAt).toLocaleString()],
                        ].map(([label, value]) => (
                            <div key={label}>
                                <p className="text-slate-500 mb-0.5">{label}</p>
                                <p className="text-white font-medium">{value}</p>
                            </div>
                        ))}
                    </div>
                </div>
            )}

            {/* Payment Details */}
            <div className="glass-card p-5 mb-5">
                <p className="text-xs font-semibold text-slate-500 uppercase tracking-wider mb-4">Payment Details</p>
                {payment ? (
                    <div className="grid grid-cols-2 gap-4 text-sm">
                        {[
                            ['Payment ID', `#${payment.id}`],
                            ['Amount', `₹${payment.amount}`],
                            ['Status', <StatusBadge status={payment.status} />],
                            ['Processed', payment.processedAt ? new Date(payment.processedAt).toLocaleString() : '—'],
                            payment.failureReason ? ['Failure Reason', payment.failureReason] : null,
                        ].filter(Boolean).map(([label, value]) => (
                            <div key={label}>
                                <p className="text-slate-500 mb-0.5">{label}</p>
                                <p className="text-white font-medium">{value}</p>
                            </div>
                        ))}
                    </div>
                ) : (
                    <div className="text-center py-6 text-slate-400">
                        <p className="text-2xl mb-2">⏳</p>
                        <p className="text-sm">Payment is being processed asynchronously...</p>
                        <button onClick={fetchData} className="mt-3 text-xs text-primary-400 hover:text-primary-300">🔄 Refresh</button>
                    </div>
                )}
            </div>

            {/* Notifications */}
            <div className="glass-card p-5">
                <p className="text-xs font-semibold text-slate-500 uppercase tracking-wider mb-4">Notifications Sent</p>
                {notifications.length > 0 ? (
                    <div className="space-y-3">
                        {notifications.map(n => (
                            <div key={n.id} className="flex items-start gap-3 p-3 rounded-lg bg-white/5 border border-white/5">
                                <span className="text-lg">{n.type === 'EMAIL' ? '📧' : '📱'}</span>
                                <div className="flex-1 min-w-0">
                                    <div className="flex items-center gap-2 mb-1">
                                        <span className="text-xs font-semibold text-slate-300">{n.type}</span>
                                        <StatusBadge status={n.status} />
                                    </div>
                                    <p className="text-xs text-slate-500 truncate">{n.message?.substring(0, 80)}...</p>
                                </div>
                            </div>
                        ))}
                    </div>
                ) : (
                    <p className="text-center text-slate-500 text-sm py-4">No notifications yet — will appear after payment processing</p>
                )}
            </div>
        </div>
    )
}
