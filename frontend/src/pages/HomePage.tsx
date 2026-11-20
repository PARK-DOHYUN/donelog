import { useNavigate } from 'react-router'
import { useAuth } from '../auth/AuthContext'

function HomePage() {
  const { member, logout } = useAuth()
  const navigate = useNavigate()

  const handleLogout = async () => {
    await logout()
    navigate('/login', { replace: true })
  }

  return (
    <div style={{ padding: 40, display: 'grid', gap: 16, justifyItems: 'start' }}>
      <h1 style={{ margin: 0 }}>{member?.name}님, 환영해요</h1>
      <p style={{ margin: 0, color: 'var(--ink-2)' }}>{member?.email}</p>
      <button onClick={handleLogout}
              style={{ padding: '8px 14px', borderRadius: 8, border: '1px solid var(--line)',
                       background: 'var(--surface)', cursor: 'pointer' }}>
        로그아웃
      </button>
    </div>
  )
}

export default HomePage