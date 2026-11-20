import { api } from './client'

export type Member = { id: number; email: string; name: string }
export type SignupRequest = { email: string; password: string; name: string }
export type LoginRequest = { email: string; password: string; rememberMe: boolean }

export const signup = (body: SignupRequest) =>
  api<Member>('/auth/signup', { method: 'POST', body: JSON.stringify(body) })

export const login = (body: LoginRequest) =>
  api<Member>('/auth/login', { method: 'POST', body: JSON.stringify(body) })

export const logout = () => api<void>('/auth/logout', { method: 'POST' })

export const getMe = () => api<Member>('/members/me')