import { useOutletContext } from 'react-router'
import { FolderPlus } from 'lucide-react'
import { useAuth } from '../auth/AuthContext'
import type { LayoutContext } from '../layouts/AppLayout'
import ProjectCard from '../components/ProjectCard'
import './HomePage.css'

function HomePage() {
  const { member } = useAuth()
  const { projects, projectsLoaded } = useOutletContext<LayoutContext>()   // 틀이 나눠준 값 받기
  const inProgressCount = projects.filter((p) => p.status === 'IN_PROGRESS').length

  return (
    <div className="home">
      <header className="home-header">
        <div>
          <h1 className="home-title">{member?.name}님, 안녕하세요</h1>
          <p className="home-sub">진행 중인 프로젝트 {inProgressCount}개</p>
        </div>
        {/* ②-7b에서 "새 프로젝트" 버튼을 넣어요 */}
      </header>

      {projectsLoaded && projects.length === 0 && (
        <div className="empty">
          <FolderPlus size={40} />
          <p className="empty-title">아직 프로젝트가 없어요</p>
          <p className="empty-sub">첫 프로젝트를 만들고 기록을 시작해 보세요.</p>
        </div>
      )}

      {projects.length > 0 && (
        <div className="card-grid">
          {projects.map((p) => (
            <ProjectCard key={p.id} project={p} />
          ))}
        </div>
      )}
    </div>
  )
}

export default HomePage