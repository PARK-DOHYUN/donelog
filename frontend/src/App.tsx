import logo from './assets/donelog-logo.svg'
import logoDark from './assets/donelog-logo-dark.svg'

function App() {
  const toggleTheme = () => {
    const root = document.documentElement
    root.dataset.theme = root.dataset.theme === 'dark' ? 'light' : 'dark'
  }

  return (
    <main style={{ padding: 40, display: 'grid', gap: 20, maxWidth: 520 }}>
      <div>
        <img src={logo} alt="DoneLog" height={36} className="logo-light" />
        <img src={logoDark} alt="DoneLog" height={36} className="logo-dark" />
      </div>

      <div style={{
        background: 'var(--surface)', border: '1px solid var(--line)',
        borderRadius: 12, padding: 20, boxShadow: 'var(--shadow)',
      }}>
        <h2 style={{ margin: '0 0 6px' }}>색상 확인</h2>
        <p style={{ margin: 0, color: 'var(--ink-2)' }}>테마 버튼을 눌러보세요.</p>
      </div>

      <button
        onClick={toggleTheme}
        style={{
          background: 'var(--accent)', color: 'var(--on-accent)', border: 0,
          padding: '10px 16px', borderRadius: 8, fontWeight: 600, cursor: 'pointer',
        }}
      >
        라이트 ↔ 다크 바꾸기
      </button>
    </main>
  )
}

export default App