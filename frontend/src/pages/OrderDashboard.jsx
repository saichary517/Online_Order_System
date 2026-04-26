import React, { useEffect, useState, useCallback } from 'react'
import { Link } from 'react-router-dom'
import { toast } from 'react-toastify'
import { useAuth } from '../context/AuthContext'
import { getOrdersByUser } from '../api/api'
import StatusBadge from '../components/StatusBadge'
import LoadingSpinner from '../components/LoadingSpinner'

export default function OrderDashboard() {
    const { user } = useAuth()
    const [orders, setOrders] = useState([])
    const [loading, setLoading] = useState(true)
    const [filter, setFilter] = useState('ALL')

    const fetchOrders = useCallback(async () => {
        try {
            setLoading(true)
            const { data } = await getOrdersByUser(user.id)
            setOrders(data)
        } catch {
            toast.error('Failed to load orders')
        } finally {
            setLoading(false)
        }
    }, [user.id])

    useEffect(() => { fetchOrders() }, [fetchOrders])

    const filtered = filter === 'ALL' ? orders : orders.filter(o => o.status === filter)

    const stats = {
        total: orders.length,
        pending: orders.filter(o => o.status === 'PENDING').length,
        confirmed: orders.filter(o => o.status === 'CONFIRMED').length,
        failed: orders.filter(o => o.status === 'FAILED').length,
        value: orders.reduce((s, o) => s + o.amount, 0).toFixed(2),
    }

    return (
        <div className="max-w-6xl mx-auto px-4 py-8 page-enter">
            {/* Header */}
            <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4 mb-8">
                <div>
                    <h1 className="section-title">My Orders</h1>
                    <p className="section-subtitle">Track and manage all your orders</p>
                </div>
                <Link to="/create-order" className="btn-primary">⚡ New Order</Link>
            </div>

            {/* Stats Cards */}
            <div className="grid grid-cols-2 md:grid-cols-5 gap-4 mb-8">
                <div className="metric-card">
                    <p className="text-xs text-slate-500 uppercase tracking-wider">Total</p>
                    <p className="text-3xl font-bold text-white">{stats.total}</p>
                    <p className="text-xs text-slate-500">orders</p>
                </div>
                <div className="metric-card">
                    <p className="text-xs text-slate-500 uppercase tracking-wider">Pending</p>
                    <p className="text-3xl font-bold text-yellow-400">{stats.pending}</p>
                    <p className="text-xs text-slate-500">processing</p>
                </div>
                <div className="metric-card">
                    <p className="text-xs text-slate-500 uppercase tracking-wider">Confirmed</p>
                    <p className="text-3xl font-bold text-emerald-400">{stats.confirmed}</p>
                    <p className="text-xs text-slate-500">paid</p>
                </div>
                <div className="metric-card">
                    <p className="text-xs text-slate-500 uppercase tracking-wider">Failed</p>
                    <p className="text-3xl font-bold text-red-400">{stats.failed}</p>
                    <p className="text-xs text-slate-500">failed</p>
                </div>
                <div className="metric-card col-span-2 md:col-span-1">
                    <p className="text-xs text-slate-500 uppercase tracking-wider">Total Value</p>
                    <p className="text-2xl font-bold text-primary-400">₹{stats.value}</p>
                    <p className="text-xs text-slate-500">lifetime</p>
                </div>
            </div>

            {/* Filter tabs + refresh */}
            <div className="flex flex-wrap items-center justify-between gap-3 mb-4">
                <div className="flex gap-2">
                    {['ALL', 'PENDING', 'CONFIRMED', 'FAILED'].map(s => (
                        <button key={s} onClick={() => setFilter(s)}
                            className={`px-4 py-1.5 rounded-lg text-xs font-semibold border transition-all ${filter === s
                                    ? 'bg-primary-600/30 text-primary-300 border-primary-600/50'
                                    : 'text-slate-500 border-white/10 hover:border-white/20 hover:text-slate-300'
                                }`}>{s}</button>
                    ))}
                </div>
                <button onClick={fetchOrders} disabled={loading}
                    className="text-xs text-slate-500 hover:text-slate-300 transition-colors flex items-center gap-1">
                    🔄 Refresh
                </button>
            </div>

            {/* Order table */}
            {loading ? (
                <LoadingSpinner text="Fetching orders..." />
            ) : filtered.length === 0 ? (
                <div className="glass-card p-16 text-center">
                    <p className="text-4xl mb-3">📦</p>
                    <p className="text-white font-semibold mb-1">{filter === 'ALL' ? 'No orders yet' : `No ${filter.toLowerCase()} orders`}</p>
                    <p className="text-slate-500 text-sm mb-6">Place your first order to get started</p>
                    <Link to="/create-order" className="btn-primary">Create Order</Link>
                </div>
            ) : (
                <div className="glass-card overflow-hidden">
                    <div className="overflow-x-auto">
                        <table className="w-full text-sm">
                            <thead>
                                <tr className="border-b border-white/10">
                                    {['Order ID', 'Product', 'Qty', 'Amount', 'Status', 'Created', 'Actions'].map(h => (
                                        <th key={h} className="text-left px-4 py-3 text-xs font-semibold text-slate-500 uppercase tracking-wider">{h}</th>
                                    ))}
                                </tr>
                            </thead>
                            <tbody className="divide-y divide-white/5">
                                {filtered.map(order => (
                                    <tr key={order.id} className="hover:bg-white/5 transition-colors group">
                                        <td className="px-4 py-3 text-primary-400 font-mono font-semibold">#{order.id}</td>
                                        <td className="px-4 py-3 text-white font-medium">{order.productName}</td>
                                        <td className="px-4 py-3 text-slate-300">{order.quantity}</td>
                                        <td className="px-4 py-3 text-white font-semibold">₹{order.amount}</td>
                                        <td className="px-4 py-3"><StatusBadge status={order.status} /></td>
                                        <td className="px-4 py-3 text-slate-500 text-xs">{new Date(order.createdAt).toLocaleDateString()}</td>
                                        <td className="px-4 py-3">
                                            <Link to={`/payment/${order.id}`}
                                                className="text-xs text-primary-400 hover:text-primary-300 font-medium border border-primary-600/30 hover:border-primary-500/50 px-2 py-1 rounded transition-all">
                                                Payment →
                                            </Link>
                                        </td>
                                    </tr>
                                ))}
                            </tbody>
                        </table>
                    </div>
                </div>
            )}
        </div>
    )
}
