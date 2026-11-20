import { createContext, useContext } from 'react'
import type { Member } from '../api/auth'

export type AuthState = {
  member: Member | null      // 로그인한 사람 (없으면 null)
  loading: boolean           // 아직 /me 확인 중인지
  setMember: (member: Member | null) => void
  logout: () => Promise<void>
}

export const AuthContext = createContext<AuthState | null>(null)

// 어느 화면에서든 useAuth()로 게시판을 꺼내 봄
export function useAuth() {
  const ctx = useContext(AuthContext)
  if (!ctx) throw new Error('useAuth는 AuthProvider 안에서만 쓸 수 있어요.')
  return ctx
}