import React from 'react'

export default function LoadingSpinner({ size = 'md', text = 'Loading...' }) {
    const dim = size === 'sm' ? 'w-5 h-5' : size === 'lg' ? 'w-12 h-12' : 'w-8 h-8'
    return (
        <div className="flex flex-col items-center justify-center gap-3 py-12">
            <div className={`${dim} border-4 border-primary-600/30 border-t-primary-500 rounded-full animate-spin`} />
            {text && <p className="text-slate-400 text-sm animate-pulse">{text}</p>}
        </div>
    )
}
