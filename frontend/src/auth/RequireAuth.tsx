import { Navigate, Outlet, useLocation } from 'react-router'
import { useAuth } from './AuthContext'

// 로그인한 사람만 통과
function RequireAuth() {
  const { member, loading } = useAuth()
  const location = useLocation()

  if (loading) return <div style={{ padding: 40, color: 'var(--ink-2)' }}>불러오는 중...</div>
  if (!member) {
    // 원래 가려던 주소를 쪽지로 들고 로그인 화면으로
    return <Navigate to="/login" replace state={{ from: location.pathname }} />
  }
  return <Outlet /> // 통과 → 안쪽 화면 보여주기
}

export default RequireAuth