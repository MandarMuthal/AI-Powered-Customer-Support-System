import { createContext, useContext, useState } from 'react'
import { api } from '../api/client'

const Ctx = createContext(null)
export const useAuth = () => useContext(Ctx)

export function AuthProvider({ children }) {
  const [user, setUser] = useState(() => JSON.parse(sessionStorage.getItem('user') || 'null'))
  const login = async (email, password) => {
    const r = await api.login(email, password)
    sessionStorage.setItem('token', r.token); sessionStorage.setItem('user', JSON.stringify({ name: r.name, role: r.role }))
    setUser({ name: r.name, role: r.role }); return r.role
  }
  const logout = () => { sessionStorage.clear(); setUser(null) }
  return <Ctx.Provider value={{ user, login, logout }}>{children}</Ctx.Provider>
}
export const homeFor = role => (role === 'CUSTOMER' ? '/dashboard' : '/admin')
