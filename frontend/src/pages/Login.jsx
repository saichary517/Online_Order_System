import React, { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { Formik, Form, Field, ErrorMessage } from 'formik'
import * as Yup from 'yup'
import { toast } from 'react-toastify'
import { getUserById, getAllUsers } from '../api/api'
import { useAuth } from '../context/AuthContext'

const LoginSchema = Yup.object().shape({
    email: Yup.string().email('Invalid email').required('Email is required'),
    password: Yup.string().min(6, 'Min 6 characters').required('Password is required'),
})

export default function Login() {
    const { login } = useAuth()
    const navigate = useNavigate()
    const [authError, setAuthError] = useState('')

    const handleLogin = async (values, { setSubmitting }) => {
        setAuthError('')
        try {
            // In production: POST to /api/auth/login with JWT response.
            // Here we simulate by fetching all users and finding a match.
            const { data: users } = await getAllUsers()
            const found = users.find(
                u => u.email === values.email && values.password.length >= 6
            )
            if (!found) {
                setAuthError('Invalid email or password.')
                return
            }
            login(found)
            toast.success(`Welcome back, ${found.name}! 👋`)
            navigate('/orders')
        } catch (err) {
            const msg = err?.response?.data?.message || 'Login failed. Check your credentials.'
            setAuthError(msg)
            toast.error(msg)
        } finally {
            setSubmitting(false)
        }
    }

    return (
        <div className="min-h-screen flex items-center justify-center p-4 relative overflow-hidden">
            {/* Background gradient blobs */}
            <div className="absolute top-1/4 left-1/4 w-96 h-96 bg-primary-600/10 rounded-full blur-3xl pointer-events-none" />
            <div className="absolute bottom-1/4 right-1/4 w-80 h-80 bg-accent-600/10 rounded-full blur-3xl pointer-events-none" />

            <div className="w-full max-w-md page-enter">
                {/* Logo */}
                <div className="text-center mb-8">
                    <div className="inline-flex items-center justify-center w-16 h-16 rounded-2xl bg-gradient-brand shadow-glow-blue mb-4">
                        <span className="text-2xl font-bold text-white">OP</span>
                    </div>
                    <h1 className="text-3xl font-bold text-white">Welcome back</h1>
                    <p className="text-slate-400 mt-2">Sign in to your OrderPay account</p>
                </div>

                <div className="glass-card p-8">
                    <Formik
                        initialValues={{ email: '', password: '' }}
                        validationSchema={LoginSchema}
                        onSubmit={handleLogin}>
                        {({ isSubmitting }) => (
                            <Form className="space-y-5">
                                <div>
                                    <label className="form-label">Email address</label>
                                    <Field name="email" type="email" className="input-field" placeholder="you@example.com" />
                                    <ErrorMessage name="email" component="p" className="text-red-400 text-xs mt-1" />
                                </div>
                                <div>
                                    <label className="form-label">Password</label>
                                    <Field name="password" type="password" className="input-field" placeholder="••••••••" />
                                    <ErrorMessage name="password" component="p" className="text-red-400 text-xs mt-1" />
                                </div>

                                {authError && (
                                    <div className="p-3 rounded-lg bg-red-500/10 border border-red-500/30 text-red-400 text-sm">
                                        {authError}
                                    </div>
                                )}

                                <button type="submit" disabled={isSubmitting} className="btn-primary w-full mt-2">
                                    {isSubmitting
                                        ? <span className="flex items-center gap-2"><span className="w-4 h-4 border-2 border-white/30 border-t-white rounded-full animate-spin" />Signing in...</span>
                                        : 'Sign In →'}
                                </button>
                            </Form>
                        )}
                    </Formik>

                    <p className="text-center text-slate-500 text-sm mt-6">
                        Don't have an account?{' '}
                        <Link to="/register" className="text-primary-400 hover:text-primary-300 font-medium">
                            Create one
                        </Link>
                    </p>
                </div>

                <p className="text-center text-xs text-slate-600 mt-6">
                    OrderPay Enterprise • Secure Payment Processing
                </p>
            </div>
        </div>
    )
}
