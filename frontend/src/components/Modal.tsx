import { useEffect, useRef } from 'react'
import type { MouseEvent, ReactNode } from 'react'
import { X } from 'lucide-react'
import './Modal.css'

type Props = {
  title: string
  onClose: () => void
  children: ReactNode   // 팝업 안에 들어갈 내용
}

// 화면에 그려지는 순간 열리고, 사라지면 닫히는 팝업
function Modal({ title, onClose, children }: Props) {
  const dialogRef = useRef<HTMLDialogElement>(null)

    useEffect(() => {
    const dialog = dialogRef.current
    if (dialog && !dialog.open) {
      dialog.showModal()
      // 열린 뒤 첫 입력칸으로 커서 이동 (없으면 브라우저 기본대로)
      dialog.querySelector<HTMLElement>('input, textarea, select')?.focus()
    }
  }, [])

  // 바깥(어두운 부분)을 누르면 닫기
  const handleClick = (e: MouseEvent<HTMLDialogElement>) => {
    if (e.target === e.currentTarget) onClose()
  }

  return (
    <dialog
      ref={dialogRef}
      className="modal"
      onClose={onClose}
      onClick={handleClick}
      aria-labelledby="modal-title"
    >
      <div className="modal-box">
        <header className="modal-header">
          <h2 id="modal-title" className="modal-title">{title}</h2>
          <button type="button" className="modal-close" onClick={onClose} aria-label="닫기">
            <X size={18} />
          </button>
        </header>
        {children}
      </div>
    </dialog>
  )
}

export default Modal