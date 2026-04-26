import React from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { Formik, Form, Field, ErrorMessage } from 'formik'
import * as Yup from 'yup'
import { toast } from 'react-toastify'
import { createOrder } from '../api/api'
import { useAuth } from '../context/AuthContext'

const OrderSchema = Yup.object().shape({
    productName: Yup.string().min(2, 'Min 2 characters').required('Product name is required'),
    quantity: Yup.number().min(1, 'Min quantity is 1').required('Quantity is required'),
    amount: Yup.number().min(0.01, 'Amount must be > 0').required('Amount is required'),
})

const PRODUCT_SUGGESTIONS = [
    { name: 'Laptop Pro', price: 1299.99 },
    { name: 'Wireless Mouse', price: 49.99 },
    { name: 'Mechanical Keyboard', price: 149.99 },
    { name: 'Monitor 4K', price: 599.99 },
    { name: 'USB-C Hub', price: 79.99 },
]

export default function CreateOrder() {
    const { user } = useAuth()
    const navigate = useNavigate()

    const handleSubmit = async (values, { setSubmitting, resetForm }) => {
        try {
            const payload = {
                userId: user.id,
                productName: values.productName,
                quantity: Number(values.quantity),
                amount: Number(values.amount),
            }
            const { data } = await createOrder(payload)
            toast.success(`Order #${data.id} placed! Payment processing started ⚡`)
            resetForm()
            navigate('/orders')
        } catch (err) {
            const msg = err?.response?.data?.message || 'Failed to create order. Try again.'
            toast.error(msg)
        } finally {
            setSubmitting(false)
        }
    }

    return (
        <div className="max-w-2xl mx-auto px-4 py-8 page-enter">
            {/* Header */}
            <div className="mb-8">
                <div className="flex items-center gap-3 mb-1">
                    <Link to="/orders" className="text-slate-500 hover:text-slate-300 text-sm transition-colors">← Orders</Link>
                </div>
                <h1 className="section-title">Create New Order</h1>
                <p className="section-subtitle">Order will be instantly queued for payment processing via Kafka</p>
            </div>

            {/* Quick pick products */}
            <div className="glass-card p-5 mb-6">
                <p className="text-xs font-semibold text-slate-500 uppercase tracking-wider mb-3">Quick Pick Products</p>
                <Formik initialValues={{ productName: '', quantity: 1, amount: '' }} validationSchema={OrderSchema} onSubmit={handleSubmit}>
                    {({ isSubmitting, setFieldValue, values }) => (
                        <Form className="space-y-5">
                            <div className="flex flex-wrap gap-2 mb-4">
                                {PRODUCT_SUGGESTIONS.map(p => (
                                    <button key={p.name} type="button"
                                        onClick={() => { setFieldValue('productName', p.name); setFieldValue('amount', p.price) }}
                                        className={`px-3 py-1.5 rounded-lg text-xs font-medium border transition-all cursor-pointer ${values.productName === p.name
                                                ? 'bg-primary-600/30 text-primary-300 border-primary-500/50'
                                                : 'bg-white/5 text-slate-400 border-white/10 hover:border-white/20 hover:text-white'
                                            }`}>
                                        {p.name} — ₹{p.price}
                                    </button>
                                ))}
                            </div>

                            <div>
                                <label className="form-label">Product Name *</label>
                                <Field name="productName" type="text" className="input-field" placeholder="e.g. Laptop Pro" />
                                <ErrorMessage name="productName" component="p" className="text-red-400 text-xs mt-1" />
                            </div>

                            <div className="grid grid-cols-2 gap-4">
                                <div>
                                    <label className="form-label">Quantity *</label>
                                    <Field name="quantity" type="number" min="1" className="input-field" placeholder="1" />
                                    <ErrorMessage name="quantity" component="p" className="text-red-400 text-xs mt-1" />
                                </div>
                                <div>
                                    <label className="form-label">Amount (₹) *</label>
                                    <Field name="amount" type="number" step="0.01" className="input-field" placeholder="0.00" />
                                    <ErrorMessage name="amount" component="p" className="text-red-400 text-xs mt-1" />
                                </div>
                            </div>

                            {/* Order summary preview */}
                            {values.productName && values.amount && (
                                <div className="p-4 rounded-xl bg-primary-600/10 border border-primary-600/20">
                                    <p className="text-xs text-primary-400 font-semibold mb-2">Order Summary</p>
                                    <div className="flex justify-between text-sm">
                                        <span className="text-slate-300">{values.productName} × {values.quantity}</span>
                                        <span className="text-white font-semibold">₹{(values.amount * values.quantity).toFixed(2)}</span>
                                    </div>
                                </div>
                            )}

                            <div className="flex gap-3 pt-2">
                                <Link to="/orders" className="btn-secondary flex-1 text-center">Cancel</Link>
                                <button type="submit" disabled={isSubmitting} className="btn-primary flex-1">
                                    {isSubmitting
                                        ? <span className="flex items-center gap-2"><span className="w-4 h-4 border-2 border-white/30 border-t-white rounded-full animate-spin" />Placing Order...</span>
                                        : '⚡ Place Order'}
                                </button>
                            </div>
                        </Form>
                    )}
                </Formik>
            </div>

            {/* Info banner */}
            <div className="p-4 rounded-xl bg-surface-700 border border-white/10 text-sm text-slate-400">
                <p className="font-medium text-slate-300 mb-1">🔁 How it works</p>
                <p>Order → Kafka <code className="text-primary-400">order-created</code> → Payment Service → <code className="text-emerald-400">payment-success</code> / <code className="text-red-400">payment-failure</code> → Notification Service</p>
            </div>
        </div>
    )
}
