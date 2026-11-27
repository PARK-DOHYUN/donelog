import { useEffect, useRef, useState } from 'react'
import { Link } from 'react-router'
import { CalendarDays, MoreHorizontal, Pencil, Trash2 } from 'lucide-react'
import type { Project } from '../api/projects'
import { dDayLabel, daysUntil, formatDate } from '../utils/date'

type Props = {
  project: Project
  onEdit: (project: Project) => void     // 수정을 누르면 부모에게 알림
  onDelete: (project: Project) => void   // 삭제를 누르면 부모에게 알림
}

function ProjectCard({ project, onEdit, onDelete }: Props) {
  const [menuOpen, setMenuOpen] = useState(false)
  const menuRef = useRef<HTMLDivElement>(null)

  const done = project.status === 'COMPLETED'
  const days = daysUntil(project.endDate)
  const dueClass = days < 0 ? 'is-late' : days <= 7 ? 'is-soon' : ''
  const progress = 0   // 5단계에서 실제 진척도로 바꿔요

  // 메뉴가 열려 있을 때만: 바깥 클릭이나 Esc로 닫기 (프로필 메뉴와 같은 방식)
  useEffect(() => {
    if (!menuOpen) return
    const onMouseDown = (e: MouseEvent) => {
      if (!menuRef.current?.contains(e.target as Node)) setMenuOpen(false)
    }
    const onKeyDown = (e: KeyboardEvent) => {
      if (e.key === 'Escape') setMenuOpen(false)
    }
    document.addEventListener('mousedown', onMouseDown)
    document.addEventListener('keydown', onKeyDown)
    return () => {
      document.removeEventListener('mousedown', onMouseDown)
      document.removeEventListener('keydown', onKeyDown)
    }
  }, [menuOpen])

  return (
    <article className={`project-card ${done ? 'is-done' : ''}`}>
      <div className="card-top">
        <span className={`status-chip ${done ? 'is-done' : ''}`}>{done ? '완료' : '진행 중'}</span>

        <div className="card-top-right">
          {!done && <span className={`due-chip ${dueClass}`}>{dDayLabel(days)}</span>}

          <div className="card-menu" ref={menuRef}>
            <button
              type="button"
              className="card-menu-btn"
              aria-label={`${project.name} 메뉴`}
              aria-haspopup="menu"
              aria-expanded={menuOpen}
              onClick={() => setMenuOpen(!menuOpen)}
            >
              <MoreHorizontal size={16} />
            </button>

            {menuOpen && (
              <div className="card-menu-list" role="menu">
                <button
                  type="button"
                  role="menuitem"
                  className="menu-item"
                  onClick={() => {
                    setMenuOpen(false)
                    onEdit(project)
                  }}
                >
                  <Pencil size={14} />
                  수정
                </button>
                <button
                  type="button"
                  role="menuitem"
                  className="menu-item is-danger"
                  onClick={() => {
                    setMenuOpen(false)
                    onDelete(project)
                  }}
                >
                  <Trash2 size={14} />
                  삭제
                </button>
              </div>
            )}
          </div>
        </div>
      </div>

      <h3 className="card-title">
        <Link to={`/projects/${project.id}`} className="card-link">
          {project.name}
        </Link>
      </h3>
      {project.description && <p className="card-desc">{project.description}</p>}

      <div className="card-period">
        <CalendarDays size={14} />
        {formatDate(project.startDate)} ~ {formatDate(project.endDate)}
      </div>

      <div className="card-progress">
        <div className="progress-track">
          <div className="progress-bar" style={{ width: `${progress}%` }} />
        </div>
        <span>{progress}%</span>
      </div>
    </article>
  )
}

export default ProjectCard