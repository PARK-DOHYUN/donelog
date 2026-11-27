import { useOutletContext } from 'react-router'
import type { ProjectContext } from '../ProjectPage'
import { formatDate, parseDate } from '../../utils/date'

function OverviewTab() {
  const { project } = useOutletContext<ProjectContext>()

  const DAY = 24 * 60 * 60 * 1000
  const totalDays =
    Math.round((parseDate(project.endDate).getTime() - parseDate(project.startDate).getTime()) / DAY) + 1

  return (
    <div className="overview-grid">
      <div className="overview-card">
        <p className="overview-label">목표</p>
        <p className={`overview-text ${project.goal ? '' : 'is-empty'}`}>
          {project.goal || '아직 목표를 적지 않았어요.'}
        </p>
      </div>

      <div className="overview-card">
        <p className="overview-label">설명</p>
        <p className={`overview-text ${project.description ? '' : 'is-empty'}`}>
          {project.description || '아직 설명을 적지 않았어요.'}
        </p>
      </div>

      <div className="overview-card">
        <p className="overview-label">기간</p>
        <p className="overview-text">
          {formatDate(project.startDate)} ~ {formatDate(project.endDate)} (총 {totalDays}일)
        </p>
      </div>
    </div>
  )
}

export default OverviewTab