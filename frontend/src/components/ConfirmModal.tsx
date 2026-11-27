import { useState } from 'react'
import type { ReactNode } from 'react'
import type { ApiError } from '../api/client'
import Modal from './Modal'

type Props = {
  title: string
  confirmLabel: string             // 확인 버튼 글자 (예: "삭제")
  onConfirm: () => Promise<void>   // 확인을 누르면 실행할 일
  onClose: () => void
  children: ReactNode              // 안내 문장
}

function ConfirmModal({ title, confirmLabel, onConfirm, onClose, children }: Props) {
  const [pending, setPending] = useState(false)
  const [error, setError] = useState('')

  const handleConfirm = async () => {
    setPending(true)
    setError('')
    try {
      await onConfirm()          // 성공하면 부모가 팝업을 닫아요
    } catch (err) {
      setError((err as ApiError).message)
      setPending(false)
    }
  }

  return (
    <Modal title={title} onClose={onClose}>
      <div className="modal-form">
        {error && <div className="form-error">{error}</div>}
        <p className="confirm-message">{children}</p>
        <div className="modal-actions">
          <button type="button" className="btn-secondary" onClick={onClose}>취소</button>
          <button type="button" className="btn-danger" onClick={handleConfirm} disabled={pending}>
            {pending ? '처리 중...' : confirmLabel}
          </button>
        </div>
      </div>
    </Modal>
  )
}

export default ConfirmModal