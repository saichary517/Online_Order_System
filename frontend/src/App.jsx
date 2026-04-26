import React from 'react'
import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom'
import { AuthProvider, useAuth } from './context/AuthContext'
import Navbar from './components/Navbar'
import Login from './pages/Login'
import Register from './pages/Register'
import CreateOrder from './pages/CreateOrder'
import OrderDashboard from './pages/OrderDashboard'
import PaymentStatus from './pages/PaymentStatus'
import AdminView from './pages/AdminView'

/** Protect routes that require authentication */
const ProtectedRoute = ({ children }) => {
    const { user } = useAuth()
    return user ? children : <Navigate to="/login" replace />
}

/** Protect admin-only routes */
const AdminRoute = ({ children }) => {
    const { user } = useAuth()
    if (!user) return <Navigate to="/login" replace />
    if (user.role !== 'ADMIN') return <Navigate to="/orders" replace />
    return children
}

function AppRoutes() {
    const { user } = useAuth()
    return (
        <div className="min-h-screen bg-dark-900">
            {user && <Navbar />}
            <main className={user ? 'pt-16' : ''}>
                <Routes>
                    {/* Public routes */}
                    <Route path="/login" element={user ? <Navigate to="/orders" /> : <Login />} />
                    <Route path="/register" element={user ? <Navigate to="/orders" /> : <Register />} />

                    {/* Protected routes */}
                    <Route path="/orders" element={
                        <ProtectedRoute><OrderDashboard /></ProtectedRoute>
                    } />
                    <Route path="/create-order" element={
                        <ProtectedRoute><CreateOrder /></ProtectedRoute>
                    } />
                    <Route path="/payment/:orderId" element={
                        <ProtectedRoute><PaymentStatus /></ProtectedRoute>
                    } />
                    <Route path="/admin" element={
                        <AdminRoute><AdminView /></AdminRoute>
                    } />

                    {/* Default redirect */}
                    <Route path="*" element={<Navigate to={user ? "/orders" : "/login"} />} />
                </Routes>
            </main>
        </div>
    )
}

export default function App() {
    return (
        <BrowserRouter>
            <AuthProvider>
                <AppRoutes />
            </AuthProvider>
        </BrowserRouter>
    )
}
