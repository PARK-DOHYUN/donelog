import { useParams } from 'react-router'

function ProjectPage() {
  const { projectId } = useParams()
  return <h1>{projectId}번 프로젝트 화면</h1>
}

export default ProjectPage