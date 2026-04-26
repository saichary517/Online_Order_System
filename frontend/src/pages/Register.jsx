import React from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { Formik, Form, Field, ErrorMessage } from 'formik'
import * as Yup from 'yup'
import { toast } from 'react-toastify'
import { registerUser } from '../api/api'
import { useAuth } from '../context/AuthContext'

const RegisterSchema = Yup.object().shape({
    name: Yup.string().min(2, 'Min 2 characters').required('Name is required'),
    email: Yup.string().email('Invalid email').required('Email is required'),
    password: Yup.string().min(6, 'Min 6 characters').required('Password is required'),
    confirm: Yup.string().oneOf([Yup.ref('password')], 'Passwords must match').required('Confirm password'),
    role: Yup.string().oneOf(['USER', 'ADMIN']).required(),
})

export default function Register() {
    const { login } = useAuth()
    const navigate = useNavigate()

    const handleRegister = async (values, { setSubmitting, setFieldError }) => {
        try {
            const payload = { name: values.name, email: values.email, password: values.password, role: values.role }
            const { data } = await registerUser(payload)
            login(data)
            toast.success(`Account created! Welcome, ${data.name}! 🎉`)
            navigate('/orders')
        } catch (err) {
            const msg = err?.response?.data?.message || err?.response?.data?.email || 'Registration failed.'
            toast.error(msg)
            if (err?.response?.status === 409) setFieldError('email', 'Email already registered')
        } finally {
            setSubmitting(false)
        }
    }

    return (
        <div className="min-h-screen flex items-center justify-center p-4 relative overflow-hidden">
            <div className="absolute top-1/3 right-1/4 w-96 h-96 bg-accent-600/10 rounded-full blur-3xl pointer-events-none" />
            <div className="absolute bottom-1/3 left-1/4 w-80 h-80 bg-primary-600/10 rounded-full blur-3xl pointer-events-none" />

            <div className="w-full max-w-md page-enter">
                <div className="text-center mb-8">
                    <div className="inline-flex items-center justify-center w-16 h-16 rounded-2xl bg-gradient-brand shadow-glow-purple mb-4">
                        <span className="text-2xl font-bold text-white">OP</span>
                    </div>
                    <h1 className="text-3xl font-bold text-white">Create account</h1>
                    <p className="text-slate-400 mt-2">Join OrderPay to manage your orders</p>
                </div>

                <div className="glass-card p-8">
                    <Formik
                        initialValues={{ name: '', email: '', password: '', confirm: '', role: 'USER' }}
                        validationSchema={RegisterSchema}
                        onSubmit={handleRegister}>
                        {({ isSubmitting }) => (
                            <Form className="space-y-4">
                                <div>
                                    <label className="form-label">Full name</label>
                                    <Field name="name" type="text" className="input-field" placeholder="John Doe" />
                                    <ErrorMessage name="name" component="p" className="text-red-400 text-xs mt-1" />
                                </div>
                                <div>
                                    <label className="form-label">Email address</label>
                                    <Field name="email" type="email" className="input-field" placeholder="you@example.com" />
                                    <ErrorMessage name="email" component="p" className="text-red-400 text-xs mt-1" />
                                </div>
                                <div className="grid grid-cols-2 gap-3">
                                    <div>
                                        <label className="form-label">Password</label>
                                        <Field name="password" type="password" className="input-field" placeholder="••••••••" />
                                        <ErrorMessage name="password" component="p" className="text-red-400 text-xs mt-1" />
                                    </div>
                                    <div>
                                        <label className="form-label">Confirm</label>
                                        <Field name="confirm" type="password" className="input-field" placeholder="••••••••" />
                                        <ErrorMessage name="confirm" component="p" className="text-red-400 text-xs mt-1" />
                                    </div>
                                </div>
                                <div>
                                    <label className="form-label">Account role</label>
                                    <Field as="select" name="role" className="input-field">
                                        <option value="USER">👤 User</option>
                                        <option value="ADMIN">🛡️ Admin</option>
                                    </Field>
                                </div>

                                <button type="submit" disabled={isSubmitting} className="btn-primary w-full mt-2">
                                    {isSubmitting
                                        ? <span className="flex items-center gap-2"><span className="w-4 h-4 border-2 border-white/30 border-t-white rounded-full animate-spin" />Creating account...</span>
                                        : 'Create Account →'}
                                </button>
                            </Form>
                        )}
                    </Formik>

                    <p className="text-center text-slate-500 text-sm mt-6">
                        Already have an account?{' '}
                        <Link to="/login" className="text-primary-400 hover:text-primary-300 font-medium">Sign in</Link>
                    </p>
                </div>
            </div>
        </div>
    )
}
