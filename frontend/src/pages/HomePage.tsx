import { useAuth } from '../auth/AuthContext'

function HomePage() {
  const { member } = useAuth()

  return (
    <div style={{ padding: 32 }}>
      <h1 style={{ margin: 0 }}>{member?.name}님, 환영해요</h1>
    </div>
  )
}

export default HomePage