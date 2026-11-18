import { useEffect, useState } from 'react'
import { api } from '../api/client'

function HomePage() {
  const [status, setStatus] = useState('확인 중...')

  useEffect(() => {
    api<{ status: string }>('/health')
      .then((data) => setStatus(`서버 연결 성공: ${data.status}`))
      .catch(() => setStatus('서버 연결 실패'))
  }, [])

  return (
    <div>
      <h1>홈 화면</h1>
      <p>{status}</p>
    </div>
  )
}

export default HomePage