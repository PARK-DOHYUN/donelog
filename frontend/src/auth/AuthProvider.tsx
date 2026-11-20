import { useEffect, useState } from 'react'
import type { ReactNode } from 'react'
import { getMe, logout as logoutApi } from '../api/auth'
import type { Member } from '../api/auth'
import { AuthContext } from './AuthContext'

function AuthProvider({ children }: { children: ReactNode }) {
  const [member, setMember] = useState<Member | null>(null)
  const [loading, setLoading] = useState(true)

  // 앱이 처음 켜질 때 한 번: "나 로그인 중이야?"
  useEffect(() => {
    getMe()
      .then(setMember)
      .catch(() => setMember(null))
      .finally(() => setLoading(false))
  }, [])

  const logout = async () => {
    await logoutApi().catch(() => {}) // 실패해도 화면에서는 로그아웃 처리
    setMember(null)
  }

  return (
    <AuthContext.Provider value={{ member, loading, setMember, logout }}>
      {children}
    </AuthContext.Provider>
  )
}

export default AuthProvider