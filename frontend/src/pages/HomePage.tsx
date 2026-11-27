import { useState } from 'react'
import { useOutletContext } from 'react-router'
import { FolderPlus, Plus } from 'lucide-react'
import { useAuth } from '../auth/AuthContext'
import { deleteProject } from '../api/projects'
import type { Project } from '../api/projects'
import type { LayoutContext } from '../layouts/AppLayout'
import ProjectCard from '../components/ProjectCard'
import ProjectFormModal from '../components/ProjectFormModal'
import ConfirmModal from '../components/ConfirmModal'
import './HomePage.css'

function HomePage() {
  const { member } = useAuth()
  const { projects, projectsLoaded, reloadProjects } = useOutletContext<LayoutContext>()

  const [creating, setCreating] = useState(false)                  // 만들기 팝업
  const [editing, setEditing] = useState<Project | null>(null)     // 수정할 프로젝트
  const [deleting, setDeleting] = useState<Project | null>(null)   // 삭제할 프로젝트

  const inProgressCount = projects.filter((p) => p.status === 'IN_PROGRESS').length

  return (
    <div className="home">
      <header className="home-header">
        <div>
          <h1 className="home-title">{member?.name}님, 안녕하세요</h1>
          <p className="home-sub">진행 중인 프로젝트 {inProgressCount}개</p>
        </div>
        <button className="btn-primary" onClick={() => setCreating(true)}>
          <Plus size={16} />
          새 프로젝트
        </button>
      </header>

      {projectsLoaded && projects.length === 0 && (
        <div className="empty">
          <FolderPlus size={40} />
          <p className="empty-title">아직 프로젝트가 없어요</p>
          <p className="empty-sub">첫 프로젝트를 만들고 기록을 시작해 보세요.</p>
          <button className="btn-primary" style={{ marginTop: 12 }} onClick={() => setCreating(true)}>
            <Plus size={16} />
            첫 프로젝트 만들기
          </button>
        </div>
      )}

      {projects.length > 0 && (
        <div className="card-grid">
          {projects.map((p) => (
            <ProjectCard key={p.id} project={p} onEdit={setEditing} onDelete={setDeleting} />
          ))}
        </div>
      )}

      {/* 만들기 */}
      {creating && (
        <ProjectFormModal
          onClose={() => setCreating(false)}
          onSaved={() => {
            setCreating(false)
            reloadProjects()
          }}
        />
      )}

      {/* 수정: 같은 팝업에 project를 넘기면 수정 모드 */}
      {editing && (
        <ProjectFormModal
          project={editing}
          onClose={() => setEditing(null)}
          onSaved={() => {
            setEditing(null)
            reloadProjects()
          }}
        />
      )}

      {/* 삭제 확인 */}
      {deleting && (
        <ConfirmModal
          title="프로젝트 삭제"
          confirmLabel="삭제"
          onClose={() => setDeleting(null)}
          onConfirm={async () => {
            await deleteProject(deleting.id)
            setDeleting(null)
            reloadProjects()
          }}
        >
          <strong>{deleting.name}</strong> 프로젝트를 삭제할까요? 삭제하면 되돌릴 수 없어요.
        </ConfirmModal>
      )}
    </div>
  )
}

export default HomePage