import { useState } from 'react'
import type { ChangeEvent, FormEvent } from 'react'
import { createProject, updateProject } from '../api/projects'
import type { Project, ProjectRequest } from '../api/projects'
import type { ApiError } from '../api/client'
import { toDateInput } from '../utils/date'
import Modal from './Modal'

type Props = {
  project?: Project                     // 있으면 수정, 없으면 만들기
  onClose: () => void
  onSaved: (project: Project) => void   // 저장 성공 후 부모에게 알림
}

function ProjectFormModal({ project, onClose, onSaved }: Props) {
  const [form, setForm] = useState({
    name: project?.name ?? '',
    startDate: project?.startDate ?? toDateInput(new Date()),
    endDate: project?.endDate ?? '',
    description: project?.description ?? '',
    goal: project?.goal ?? '',
  })
  const [fieldErrors, setFieldErrors] = useState<Record<string, string>>({})
  const [formError, setFormError] = useState('')
  const [submitting, setSubmitting] = useState(false)

  const handleChange = (e: ChangeEvent<HTMLInputElement | HTMLTextAreaElement>) => {
    setForm({ ...form, [e.target.name]: e.target.value })
  }

  const handleSubmit = async (e: FormEvent) => {
    e.preventDefault()
    setFieldErrors({})
    setFormError('')
    setSubmitting(true)

    const body: ProjectRequest = {
      name: form.name.trim(),
      startDate: form.startDate,
      endDate: form.endDate,
      description: form.description.trim() || undefined,
      goal: form.goal.trim() || undefined,
    }

    try {
      const saved = project
        ? await updateProject(project.id, body)
        : await createProject(body)
      onSaved(saved)
    } catch (err) {
      const error = err as ApiError
      if (error.errors && error.errors.length > 0) {
        setFieldErrors(Object.fromEntries(error.errors.map((fe) => [fe.field, fe.message])))
      } else {
        setFormError(error.message)
      }
    } finally {
      setSubmitting(false)
    }
  }

  return (
    <Modal title={project ? '프로젝트 수정' : '새 프로젝트'} onClose={onClose}>
      <form className="modal-form" onSubmit={handleSubmit} noValidate>
        {formError && <div className="form-error">{formError}</div>}

        <div className={`field ${fieldErrors.name ? 'has-error' : ''}`}>
          <label htmlFor="pf-name">이름</label>
          <input id="pf-name" name="name" value={form.name} onChange={handleChange}
                 placeholder="예: 포트폴리오 웹사이트" autoFocus />
          {fieldErrors.name && <span className="field-error">{fieldErrors.name}</span>}
        </div>

        <div className="field-row">
          <div className={`field ${fieldErrors.startDate ? 'has-error' : ''}`}>
            <label htmlFor="pf-start">시작일</label>
            <input id="pf-start" name="startDate" type="date" value={form.startDate} onChange={handleChange} />
            {fieldErrors.startDate && <span className="field-error">{fieldErrors.startDate}</span>}
          </div>
          <div className={`field ${fieldErrors.endDate ? 'has-error' : ''}`}>
            <label htmlFor="pf-end">마감일</label>
            <input id="pf-end" name="endDate" type="date" value={form.endDate} onChange={handleChange}
                   min={form.startDate} />
            {fieldErrors.endDate && <span className="field-error">{fieldErrors.endDate}</span>}
          </div>
        </div>

        <div className={`field ${fieldErrors.description ? 'has-error' : ''}`}>
          <label htmlFor="pf-desc">설명 <span className="optional">(선택)</span></label>
          <textarea id="pf-desc" name="description" value={form.description} onChange={handleChange}
                    placeholder="어떤 프로젝트인지 한두 줄로" />
          {fieldErrors.description && <span className="field-error">{fieldErrors.description}</span>}
        </div>

        <div className={`field ${fieldErrors.goal ? 'has-error' : ''}`}>
          <label htmlFor="pf-goal">목표 <span className="optional">(선택)</span></label>
          <input id="pf-goal" name="goal" value={form.goal} onChange={handleChange}
                 placeholder="예: 12월까지 배포하기" />
          {fieldErrors.goal && <span className="field-error">{fieldErrors.goal}</span>}
        </div>

        <div className="modal-actions">
          <button type="button" className="btn-secondary" onClick={onClose}>취소</button>
          <button type="submit" className="btn-primary" disabled={submitting}>
            {submitting ? '저장 중...' : project ? '저장' : '만들기'}
          </button>
        </div>
      </form>
    </Modal>
  )
}

export default ProjectFormModal