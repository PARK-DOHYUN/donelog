import { api } from './client'

export type ProjectStatus = 'IN_PROGRESS' | 'COMPLETED'

export type Project = {
  id: number
  name: string
  description: string | null
  goal: string | null
  startDate: string
  endDate: string
  status: ProjectStatus
  createdAt: string
}

export type ProjectRequest = {
  name: string
  description?: string
  goal?: string
  startDate: string
  endDate: string
}

export const getMyProjects = () => api<Project[]>('/projects')

export const getProject = (id: number) => api<Project>(`/projects/${id}`)

export const createProject = (body: ProjectRequest) =>
  api<Project>('/projects', { method: 'POST', body: JSON.stringify(body) })

export const updateProject = (id: number, body: ProjectRequest) =>
  api<Project>(`/projects/${id}`, { method: 'PUT', body: JSON.stringify(body) })

export const changeProjectStatus = (id: number, status: ProjectStatus) =>
  api<Project>(`/projects/${id}/status`, { method: 'PATCH', body: JSON.stringify({ status }) })

export const deleteProject = (id: number) =>
  api<void>(`/projects/${id}`, { method: 'DELETE' })