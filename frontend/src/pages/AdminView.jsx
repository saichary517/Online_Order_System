import React, { useEffect, useState } from 'react'
import { toast } from 'react-toastify'
import { getAllOrders, getAllUsers, getAllPayments } from '../api/api'
import StatusBadge from '../components/StatusBadge'
import LoadingSpinner from '../components/LoadingSpinner'

export default function AdminView() {
    const [orders, setOrders] = useState([])
    const [users, setUsers] = useState([])
    const [payments, setPayments] = useState([])
    const [loading, setLoading] = useState(true)
    const [tab, setTab] = useState('orders')

    useEffect(() => {
        const load = async () => {
            try {
                setLoading(true)
                const [o, u, p] = await Promise.allSettled([getAllOrders(), getAllUsers(), getAllPayments()])
                if (o.status === 'fulfilled') setOrders(o.value.data)
                if (u.status === 'fulfilled') setUsers(u.value.data)
                if (p.status === 'fulfilled') setPayments(p.value.data)
            } catch {
                toast.error('Failed to load admin data')
            } finally {
                setLoading(false)
            }
        }
        load()
    }, [])

    const totalRevenue = payments.filter(p => p.status === 'SUCCESS').reduce((s, p) => s + p.amount, 0)

    const TABS = [
        { id: 'orders', label: 'Orders', icon: '📦', count: orders.length },
        { id: 'payments', label: 'Payments', icon: '💳', count: payments.length },
        { id: 'users', label: 'Users', icon: '👥', count: users.length },
    ]

    return (
        <div className="max-w-7xl mx-auto px-4 py-8 page-enter">
            {/* Header */}
            <div className="mb-8">
                <div className="flex items-center gap-2 mb-1">
                    <span className="px-2 py-0.5 rounded text-xs font-bold bg-accent-600/20 text-accent-400 border border-accent-600/30">ADMIN</span>
                </div>
                <h1 className="section-title">Admin Dashboard</h1>
                <p className="section-subtitle">System-wide overview of all orders, payments, and users</p>
            </div>

            {/* Metrics */}
            <div className="grid grid-cols-2 md:grid-cols-4 gap-4 mb-8">
                {[
                    { label: 'Total Orders', value: orders.length, color: 'text-blue-400', icon: '📦' },
                    { label: 'Total Payments', value: payments.length, color: 'text-purple-400', icon: '💳' },
                    { label: 'Registered Users', value: users.length, color: 'text-cyan-400', icon: '👥' },
                    { label: 'Revenue', value: `₹${totalRevenue.toFixed(2)}`, color: 'text-emerald-400', icon: '💰' },
                ].map(m => (
                    <div key={m.label} className="metric-card">
                        <div className="flex items-center justify-between mb-2">
                            <p className="text-xs text-slate-500 uppercase tracking-wider">{m.label}</p>
                            <span className="text-xl">{m.icon}</span>
                        </div>
                        <p className={`text-3xl font-bold ${m.color}`}>{m.value}</p>
                    </div>
                ))}
            </div>

            {/* Tabs */}
            <div className="flex gap-2 mb-5 border-b border-white/10 pb-2">
                {TABS.map(t => (
                    <button key={t.id} onClick={() => setTab(t.id)}
                        className={`flex items-center gap-2 px-4 py-2 rounded-t-lg text-sm font-medium border-b-2 transition-all ${tab === t.id
                                ? 'border-primary-500 text-primary-400 bg-primary-600/10'
                                : 'border-transparent text-slate-500 hover:text-slate-300'
                            }`}>
                        {t.icon} {t.label}
                        <span className={`text-xs px-1.5 py-0.5 rounded font-bold ${tab === t.id ? 'bg-primary-600/30 text-primary-300' : 'bg-white/10 text-slate-500'
                            }`}>{t.count}</span>
                    </button>
                ))}
            </div>

            {loading ? <LoadingSpinner text="Loading data..." /> : (
                <div className="glass-card overflow-hidden">
                    <div className="overflow-x-auto">

                        {/* Orders Table */}
                        {tab === 'orders' && (
                            <table className="w-full text-sm">
                                <thead>
                                    <tr className="border-b border-white/10">
                                        {['ID', 'User ID', 'Product', 'Qty', 'Amount', 'Status', 'Created'].map(h => (
                                            <th key={h} className="text-left px-4 py-3 text-xs font-semibold text-slate-500 uppercase tracking-wider">{h}</th>
                                        ))}
                                    </tr>
                                </thead>
                                <tbody className="divide-y divide-white/5">
                                    {orders.map(o => (
                                        <tr key={o.id} className="hover:bg-white/5 transition-colors">
                                            <td className="px-4 py-3 text-primary-400 font-mono">#{o.id}</td>
                                            <td className="px-4 py-3 text-slate-300">{o.userId}</td>
                                            <td className="px-4 py-3 text-white font-medium">{o.productName}</td>
                                            <td className="px-4 py-3 text-slate-300">{o.quantity}</td>
                                            <td className="px-4 py-3 text-white font-semibold">₹{o.amount}</td>
                                            <td className="px-4 py-3"><StatusBadge status={o.status} /></td>
                                            <td className="px-4 py-3 text-slate-500 text-xs">{new Date(o.createdAt).toLocaleDateString()}</td>
                                        </tr>
                                    ))}
                                </tbody>
                            </table>
                        )}

                        {/* Payments Table */}
                        {tab === 'payments' && (
                            <table className="w-full text-sm">
                                <thead>
                                    <tr className="border-b border-white/10">
                                        {['ID', 'Order ID', 'User ID', 'Amount', 'Status', 'Processed', 'Reason'].map(h => (
                                            <th key={h} className="text-left px-4 py-3 text-xs font-semibold text-slate-500 uppercase tracking-wider">{h}</th>
                                        ))}
                                    </tr>
                                </thead>
                                <tbody className="divide-y divide-white/5">
                                    {payments.map(p => (
                                        <tr key={p.id} className="hover:bg-white/5 transition-colors">
                                            <td className="px-4 py-3 text-primary-400 font-mono">#{p.id}</td>
                                            <td className="px-4 py-3 text-slate-300">#{p.orderId}</td>
                                            <td className="px-4 py-3 text-slate-300">{p.userId}</td>
                                            <td className="px-4 py-3 text-white font-semibold">₹{p.amount}</td>
                                            <td className="px-4 py-3"><StatusBadge status={p.status} /></td>
                                            <td className="px-4 py-3 text-slate-500 text-xs">{p.processedAt ? new Date(p.processedAt).toLocaleString() : '—'}</td>
                                            <td className="px-4 py-3 text-red-400 text-xs">{p.failureReason || '—'}</td>
                                        </tr>
                                    ))}
                                </tbody>
                            </table>
                        )}

                        {/* Users Table */}
                        {tab === 'users' && (
                            <table className="w-full text-sm">
                                <thead>
                                    <tr className="border-b border-white/10">
                                        {['ID', 'Name', 'Email', 'Role', 'Registered'].map(h => (
                                            <th key={h} className="text-left px-4 py-3 text-xs font-semibold text-slate-500 uppercase tracking-wider">{h}</th>
                                        ))}
                                    </tr>
                                </thead>
                                <tbody className="divide-y divide-white/5">
                                    {users.map(u => (
                                        <tr key={u.id} className="hover:bg-white/5 transition-colors">
                                            <td className="px-4 py-3 text-primary-400 font-mono">#{u.id}</td>
                                            <td className="px-4 py-3">
                                                <div className="flex items-center gap-2">
                                                    <div className="w-7 h-7 rounded-full bg-gradient-brand flex items-center justify-center text-xs font-bold text-white">
                                                        {u.name?.charAt(0).toUpperCase()}
                                                    </div>
                                                    <span className="text-white font-medium">{u.name}</span>
                                                </div>
                                            </td>
                                            <td className="px-4 py-3 text-slate-300">{u.email}</td>
                                            <td className="px-4 py-3">
                                                <span className={`px-2 py-0.5 rounded text-xs font-bold ${u.role === 'ADMIN' ? 'bg-accent-600/20 text-accent-400 border border-accent-600/30' : 'badge-confirmed'
                                                    }`}>{u.role}</span>
                                            </td>
                                            <td className="px-4 py-3 text-slate-500 text-xs">{u.createdAt ? new Date(u.createdAt).toLocaleDateString() : '—'}</td>
                                        </tr>
                                    ))}
                                </tbody>
                            </table>
                        )}

                    </div>
                </div>
            )}
        </div>
    )
}
