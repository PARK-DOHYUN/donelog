import { useEffect, useState } from 'react'
import { Link, NavLink, Outlet, useOutletContext, useParams } from 'react-router'
import { CalendarDays, CheckCircle2, Lock, RotateCcw, SearchX } from 'lucide-react'
import { changeProjectStatus, getProject } from '../api/projects'
import type { Project, ProjectStatus } from '../api/projects'
import type { ApiError } from '../api/client'
import type { LayoutContext } from '../layouts/AppLayout'
import { dDayLabel, daysUntil, formatDate } from '../utils/date'
import './ProjectPage.css'

const TABS = [
  { path: 'overview', label: '개요' },
  { path: 'board', label: '보드' },
  { path: 'tasks', label: '작업' },
  { path: 'schedule', label: '일정' },
  { path: 'planning', label: '기획' },
  { path: 'history', label: '변경 기록' },
  { path: 'retro', label: '회고' },
]

// 탭들에게 넘겨주는 값
export type ProjectContext = { project: Project }

// "어느 주소(id)의 결과인지"를 같이 저장
type Loaded = { id: string; project?: Project; error?: ApiError }

function ProjectPage() {
  const { projectId = '' } = useParams()
  const { reloadProjects } = useOutletContext<LayoutContext>()

  const [loaded, setLoaded] = useState<Loaded | null>(null)
  const [changing, setChanging] = useState(false)
  const [actionError, setActionError] = useState('')

  // 주소의 id가 바뀔 때마다 다시 불러오기
  useEffect(() => {
    let ignore = false
    getProject(Number(projectId))
      .then((project) => {
        if (!ignore) setLoaded({ id: projectId, project })
      })
      .catch((err) => {
        if (!ignore) setLoaded({ id: projectId, error: err as ApiError })
      })
    return () => {
      ignore = true   // 다른 프로젝트로 넘어가면 늦게 온 예전 응답은 무시
    }
  }, [projectId])

  // 저장된 결과가 지금 주소의 것이 아니면 → 아직 불러오는 중
  const current = loaded?.id === projectId ? loaded : null

  if (!current) {
    return (
      <div className="project-page">
        <p className="project-loading">불러오는 중...</p>
      </div>
    )
  }

  // 남의 프로젝트(403) 또는 없는 프로젝트(404)
  if (current.error || !current.project) {
    const forbidden = current.error?.code === 'COMMON_003'
    return (
      <div className="project-page">
        <div className="project-notice">
          {forbidden ? <Lock size={40} /> : <SearchX size={40} />}
          <p className="project-notice-title">
            {forbidden ? '접근할 수 없는 프로젝트예요' : '프로젝트를 찾을 수 없어요'}
          </p>
          <p className="project-notice-sub">
            {forbidden ? '이 프로젝트의 멤버만 볼 수 있어요.' : '삭제되었거나 주소가 잘못되었어요.'}
          </p>
          <Link to="/" className="btn-secondary">홈으로</Link>
        </div>
      </div>
    )
  }

  const project = current.project
  const done = project.status === 'COMPLETED'
  const days = daysUntil(project.endDate)
  const dueClass = days < 0 ? 'is-late' : days <= 7 ? 'is-soon' : ''

  const handleToggleStatus = async () => {
    const next: ProjectStatus = done ? 'IN_PROGRESS' : 'COMPLETED'
    setChanging(true)
    setActionError('')
    try {
      await changeProjectStatus(project.id, next)
      const updated = await getProject(project.id)
      setLoaded({ id: projectId, project: updated })
      reloadProjects()   // 사이드바·홈 목록도 최신으로
    } catch (err) {
      setActionError((err as ApiError).message)
    } finally {
      setChanging(false)
    }
  }

  return (
    <div className="project-page">
      <header className="project-header">
        <div>
          <div className="project-chips">
            <span className={`status-chip ${done ? 'is-done' : ''}`}>{done ? '완료' : '진행 중'}</span>
            {!done && <span className={`due-chip ${dueClass}`}>{dDayLabel(days)}</span>}
          </div>
          <h1 className="project-title">{project.name}</h1>
          <div className="project-period">
            <CalendarDays size={14} />
            {formatDate(project.startDate)} ~ {formatDate(project.endDate)}
          </div>
        </div>

        <div className="project-actions">
          <button type="button" className="btn-secondary" onClick={handleToggleStatus} disabled={changing}>
            {done ? <RotateCcw size={16} /> : <CheckCircle2 size={16} />}
            {changing ? '처리 중...' : done ? '다시 진행' : '완료 처리'}
          </button>
          {actionError && <span className="project-action-error">{actionError}</span>}
        </div>
      </header>

      <nav className="project-tabs" aria-label="프로젝트 메뉴">
        {TABS.map((tab) => (
          <NavLink key={tab.path} to={tab.path} className="project-tab">
            {tab.label}
          </NavLink>
        ))}
      </nav>

      <section className="project-content">
        <Outlet context={{ project } satisfies ProjectContext} />
      </section>
    </div>
  )
}

export default ProjectPage