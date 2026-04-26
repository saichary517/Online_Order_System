import React, { useState } from 'react'
import { Link, useNavigate, useLocation } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'

const NAV_LINKS = [
    { to: '/orders', label: 'Orders', icon: '📦' },
    { to: '/create-order', label: 'New Order', icon: '➕' },
]
const ADMIN_LINKS = [
    { to: '/admin', label: 'Admin', icon: '🛡️' },
]

export default function Navbar() {
    const { user, logout } = useAuth()
    const navigate = useNavigate()
    const location = useLocation()
    const [menuOpen, setMenuOpen] = useState(false)

    const handleLogout = () => { logout(); navigate('/login') }
    const isActive = (path) => location.pathname === path

    const links = user?.role === 'ADMIN' ? [...NAV_LINKS, ...ADMIN_LINKS] : NAV_LINKS

    return (
        <nav className="fixed top-0 left-0 right-0 z-50 bg-surface-800/90 backdrop-blur-md border-b border-white/10">
            <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
                <div className="flex items-center justify-between h-16">

                    {/* Logo */}
                    <Link to="/orders" className="flex items-center gap-2 group">
                        <div className="w-8 h-8 rounded-lg bg-gradient-to-br from-primary-500 to-accent-500 flex items-center justify-center text-white font-bold text-sm shadow-glow-blue group-hover:shadow-glow-purple transition-all">
                            OP
                        </div>
                        <span className="font-bold text-white text-lg tracking-tight">
                            Order<span className="text-primary-400">Pay</span>
                        </span>
                    </Link>

                    {/* Desktop Nav Links */}
                    <div className="hidden md:flex items-center gap-1">
                        {links.map(({ to, label, icon }) => (
                            <Link key={to} to={to}
                                className={`flex items-center gap-1.5 px-4 py-2 rounded-lg text-sm font-medium transition-all duration-200 ${isActive(to)
                                        ? 'bg-primary-600/20 text-primary-400 border border-primary-600/30'
                                        : 'text-slate-400 hover:text-white hover:bg-white/5'
                                    }`}>
                                <span>{icon}</span>{label}
                            </Link>
                        ))}
                    </div>

                    {/* User info + logout */}
                    <div className="hidden md:flex items-center gap-3">
                        <div className="text-right">
                            <p className="text-sm font-medium text-white leading-none">{user?.name}</p>
                            <p className="text-xs text-slate-500 mt-0.5">
                                <span className={`inline-block px-1.5 py-0.5 rounded text-xs font-semibold ${user?.role === 'ADMIN' ? 'bg-accent-600/20 text-accent-400' : 'bg-primary-600/20 text-primary-400'
                                    }`}>{user?.role}</span>
                            </p>
                        </div>
                        <div className="w-8 h-8 rounded-full bg-gradient-brand flex items-center justify-center text-white font-bold text-sm">
                            {user?.name?.charAt(0).toUpperCase()}
                        </div>
                        <button onClick={handleLogout}
                            className="px-3 py-1.5 rounded-lg text-sm text-slate-400 hover:text-white hover:bg-red-600/20 border border-white/5 hover:border-red-600/30 transition-all">
                            Logout
                        </button>
                    </div>

                    {/* Mobile hamburger */}
                    <button onClick={() => setMenuOpen(!menuOpen)}
                        className="md:hidden p-2 rounded-lg text-slate-400 hover:text-white hover:bg-white/5 transition-all">
                        {menuOpen ? '✕' : '☰'}
                    </button>
                </div>

                {/* Mobile menu */}
                {menuOpen && (
                    <div className="md:hidden pb-4 border-t border-white/10 pt-3 mt-1 animate-fade-in">
                        <div className="flex flex-col gap-1">
                            {links.map(({ to, label, icon }) => (
                                <Link key={to} to={to} onClick={() => setMenuOpen(false)}
                                    className={`flex items-center gap-2 px-4 py-2.5 rounded-lg text-sm font-medium transition-all ${isActive(to) ? 'bg-primary-600/20 text-primary-400' : 'text-slate-400 hover:text-white hover:bg-white/5'
                                        }`}>
                                    <span>{icon}</span>{label}
                                </Link>
                            ))}
                            <button onClick={handleLogout}
                                className="text-left flex items-center gap-2 px-4 py-2.5 rounded-lg text-sm text-red-400 hover:bg-red-600/10 transition-all">
                                🚪 Logout ({user?.name})
                            </button>
                        </div>
                    </div>
                )}
            </div>
        </nav>
    )
}
