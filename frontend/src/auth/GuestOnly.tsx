import { Navigate, Outlet } from 'react-router'
import { useAuth } from './AuthContext'

// 로그인 안 한 사람만 통과 (로그인·회원가입 화면용)
function GuestOnly() {
  const { member, loading } = useAuth()

  if (loading) return null
  if (member) return <Navigate to="/" replace />
  return <Outlet />
}

export default GuestOnly