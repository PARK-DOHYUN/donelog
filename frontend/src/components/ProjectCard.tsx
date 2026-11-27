import { Link } from 'react-router'
import { CalendarDays } from 'lucide-react'
import type { Project } from '../api/projects'
import { dDayLabel, daysUntil, formatDate } from '../utils/date'

type Props = {
  project: Project
}

function ProjectCard({ project }: Props) {
  const done = project.status === 'COMPLETED'
  const days = daysUntil(project.endDate)
  const dueClass = days < 0 ? 'is-late' : days <= 7 ? 'is-soon' : ''
  const progress = 0   // 5단계에서 실제 진척도로 바꿔요

  return (
    <Link to={`/projects/${project.id}`} className={`project-card ${done ? 'is-done' : ''}`}>
      <div className="card-top">
        <span className={`status-chip ${done ? 'is-done' : ''}`}>{done ? '완료' : '진행 중'}</span>
        {!done && <span className={`due-chip ${dueClass}`}>{dDayLabel(days)}</span>}
      </div>

      <h3 className="card-title">{project.name}</h3>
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
    </Link>
  )
}

export default ProjectCard