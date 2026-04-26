import React from 'react'

const STATUS_CONFIG = {
    PENDING: { cls: 'badge-pending', icon: '⏳' },
    CONFIRMED: { cls: 'badge-confirmed', icon: '✅' },
    SUCCESS: { cls: 'badge-success', icon: '✅' },
    FAILED: { cls: 'badge-failed', icon: '❌' },
    SENT: { cls: 'badge-success', icon: '📨' },
}

/** Reusable status badge component. Accepts any of the order/payment/notification statuses. */
export default function StatusBadge({ status }) {
    const config = STATUS_CONFIG[status] || { cls: 'badge-pending', icon: '?' }
    return (
        <span className={config.cls}>
            {config.icon} {status}
        </span>
    )
}
