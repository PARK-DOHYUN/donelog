import { useState } from 'react'
import { useOutletContext } from 'react-router'
import { FolderPlus, Plus } from 'lucide-react'
import { useAuth } from '../auth/AuthContext'
import type { LayoutContext } from '../layouts/AppLayout'
import ProjectCard from '../components/ProjectCard'
import ProjectFormModal from '../components/ProjectFormModal'
import './HomePage.css'

function HomePage() {
  const { member } = useAuth()
  const { projects, projectsLoaded, reloadProjects } = useOutletContext<LayoutContext>()
  const [formOpen, setFormOpen] = useState(false)
  const inProgressCount = projects.filter((p) => p.status === 'IN_PROGRESS').length

  return (
    <div className="home">
      <header className="home-header">
        <div>
          <h1 className="home-title">{member?.name}님, 안녕하세요</h1>
          <p className="home-sub">진행 중인 프로젝트 {inProgressCount}개</p>
        </div>
        <button className="btn-primary" onClick={() => setFormOpen(true)}>
          <Plus size={16} />
          새 프로젝트
        </button>
      </header>

      {projectsLoaded && projects.length === 0 && (
        <div className="empty">
          <FolderPlus size={40} />
          <p className="empty-title">아직 프로젝트가 없어요</p>
          <p className="empty-sub">첫 프로젝트를 만들고 기록을 시작해 보세요.</p>
          <button className="btn-primary" style={{ marginTop: 12 }} onClick={() => setFormOpen(true)}>
            <Plus size={16} />
            첫 프로젝트 만들기
          </button>
        </div>
      )}

      {projects.length > 0 && (
        <div className="card-grid">
          {projects.map((p) => (
            <ProjectCard key={p.id} project={p} />
          ))}
        </div>
      )}

      {formOpen && (
        <ProjectFormModal
          onClose={() => setFormOpen(false)}
          onSaved={() => {
            setFormOpen(false)
            reloadProjects()   // 홈 카드와 사이드바가 함께 갱신됨
          }}
        />
      )}
    </div>
  )
}

export default HomePage