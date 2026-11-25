import { useEffect, useState } from 'react'
import { Link, NavLink, Outlet } from 'react-router'
import { House, PanelLeftClose, PanelLeftOpen } from 'lucide-react'
import logoDark from '../assets/donelog-logo-dark.svg'
import symbolDark from '../assets/donelog-symbol-dark.svg'
import './AppLayout.css'

// 브라우저에 저장된 접힘 상태 읽기 (실패해도 기본값으로)
function loadCollapsed() {
  try {
    return localStorage.getItem('sidebar-collapsed') === 'true'
  } catch {
    return false
  }
}

function AppLayout() {
  const [collapsed, setCollapsed] = useState(loadCollapsed)

  // 접힘 상태가 바뀔 때마다 브라우저에 저장 → 새로고침해도 유지
  useEffect(() => {
    try {
      localStorage.setItem('sidebar-collapsed', String(collapsed))
    } catch {
      // 저장 못 해도 화면은 정상 동작
    }
  }, [collapsed])

  return (
    <div className={`app ${collapsed ? 'is-collapsed' : ''}`}>
      <aside className="sidebar">
                <div className="sidebar-top">
          {collapsed ? (
            // 접힘: 심볼 하나. 마우스를 올리면 펼치기 아이콘으로 바뀜
            <button
              className="icon-btn brand-toggle"
              onClick={() => setCollapsed(false)}
              aria-label="사이드바 펼치기"
              title="사이드바 펼치기"
            >
              <img src={symbolDark} alt="" className="brand-symbol" />
              <PanelLeftOpen size={18} className="brand-open-icon" />
            </button>
          ) : (
            // 펼침: 로고 + 접기 버튼
            <>
              <Link to="/" className="sidebar-brand">
                <img src={logoDark} alt="DoneLog" />
              </Link>
              <button
                className="icon-btn"
                onClick={() => setCollapsed(true)}
                aria-label="사이드바 접기"
                title="사이드바 접기"
              >
                <PanelLeftClose size={18} />
              </button>
            </>
          )}
        </div>

        <nav className="sidebar-nav">
          <NavLink to="/" end className="nav-item">
            <House size={18} />
            <span className="label">홈</span>
          </NavLink>
        </nav>

        <div className="sidebar-section">
          <div className="sidebar-label">프로젝트</div>
          {/* ②-6b에서 프로젝트 목록을 채워요 */}
        </div>

        <div className="sidebar-bottom">
          {/* ②-6c에서 프로필 메뉴를 넣어요 */}
        </div>
      </aside>

      <main className="main">
        <Outlet />
      </main>
    </div>
  )
}

export default AppLayout