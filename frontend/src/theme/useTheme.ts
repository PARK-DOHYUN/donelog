import { useState } from 'react'

export type Theme = 'light' | 'dark'

// 저장된 값이 있으면 그걸, 없으면 윈도우 설정을 따름
function readTheme(): Theme {
  try {
    const saved = localStorage.getItem('theme')
    if (saved === 'light' || saved === 'dark') return saved
  } catch {
    // 저장소를 못 읽으면 윈도우 설정으로
  }
  return window.matchMedia('(prefers-color-scheme: dark)').matches ? 'dark' : 'light'
}

export function useTheme() {
  const [theme, setTheme] = useState<Theme>(readTheme)

  const toggleTheme = () => {
    const next: Theme = theme === 'dark' ? 'light' : 'dark'
    setTheme(next)
    document.documentElement.dataset.theme = next   // CSS가 이걸 보고 색을 바꿈
    try {
      localStorage.setItem('theme', next)
    } catch {
      // 저장 못 해도 지금 화면에는 적용됨
    }
  }

  return { theme, toggleTheme }
}