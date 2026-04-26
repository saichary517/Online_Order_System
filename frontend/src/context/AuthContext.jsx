import React, { createContext, useContext, useState, useCallback } from 'react'

const AuthContext = createContext(null)

/**
 * AuthProvider — global authentication state.
 * Stores current user (id, name, email, role) in memory.
 * In production, persist to localStorage and validate with JWT.
 */
export function AuthProvider({ children }) {
    const [user, setUser] = useState(() => {
        // Persist login across page refreshes
        const stored = localStorage.getItem('auth_user')
        return stored ? JSON.parse(stored) : null
    })

    const login = useCallback((userData) => {
        setUser(userData)
        localStorage.setItem('auth_user', JSON.stringify(userData))
    }, [])

    const logout = useCallback(() => {
        setUser(null)
        localStorage.removeItem('auth_user')
    }, [])

    return (
        <AuthContext.Provider value={{ user, login, logout }}>
            {children}
        </AuthContext.Provider>
    )
}

export const useAuth = () => {
    const ctx = useContext(AuthContext)
    if (!ctx) throw new Error('useAuth must be used within AuthProvider')
    return ctx
}
