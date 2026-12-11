import { createContext, useCallback, useContext, useEffect, useState } from 'react'
import { api } from '../api/client.js'

// 로그인한 사람 정보를 앱 전체에서 같이 씀 (F1)
// user: undefined = 아직 확인 중, null = 로그인 안 함, 객체 = 로그인함
const AuthContext = createContext(null)

export function AuthProvider({ children }) {
  const [user, setUser] = useState(undefined)

  useEffect(() => {
    api('/auth/me')
      .then(setUser)
      .catch(() => setUser(null))
  }, [])

  const login = useCallback(async (loginId, password) => {
    setUser(await api('/auth/login', { body: { loginId, password } }))
  }, [])

  const signup = useCallback(async (loginId, password, nickname) => {
    setUser(await api('/auth/signup', { body: { loginId, password, nickname } }))
  }, [])

  const logout = useCallback(async () => {
    await api('/auth/logout', { method: 'POST' }).catch(() => {})
    setUser(null)
  }, [])

  return <AuthContext.Provider value={{ user, login, signup, logout }}>{children}</AuthContext.Provider>
}

// eslint-disable-next-line react-refresh/only-export-components
export function useAuth() {
  return useContext(AuthContext)
}
