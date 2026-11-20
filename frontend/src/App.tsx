import { BrowserRouter, Routes, Route, Link } from 'react-router'
import LoginPage from './pages/LoginPage'
import HomePage from './pages/HomePage'
import ProjectPage from './pages/ProjectPage'
import SignupPage from './pages/SignupPage'

function App() {
  return (
    <BrowserRouter>
      {/* 확인용 임시 메뉴 */}
      <nav style={{ display: 'flex', gap: 12, padding: 16 }}>
        <Link to="/">홈</Link>
        <Link to="/login">로그인</Link>
        <Link to="/signup">회원가입</Link>
        <Link to="/projects/1">1번 프로젝트</Link>
      </nav>

      <Routes>
        <Route path="/" element={<HomePage />} />
        <Route path="/login" element={<LoginPage />} />
        <Route path="/signup" element={<SignupPage />} />
        <Route path="/projects/:projectId" element={<ProjectPage />} />
      </Routes>
    </BrowserRouter>
  )
}

export default App