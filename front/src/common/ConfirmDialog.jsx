import { useEffect, useRef } from 'react'
export default function ConfirmDialog({
  children,
  onClose,
  onConfirm,
  label = '확인',
}) {
  const dialog = useRef(null)
  useEffect(() => {
    const el = dialog.current
    el.showModal()
    return () => el.close()
  }, [])
  return (
    <dialog
      className="sl-confirm"
      ref={dialog}
      onCancel={onClose}
      aria-label={label}
    >
      <h2>{label}</h2>
      <p>{children}</p>
      <div className="row-actions">
        <button type="button" className="secondary" onClick={onClose}>
          돌아가기
        </button>
        <button type="button" className="primary" onClick={onConfirm}>
          {label}
        </button>
      </div>
    </dialog>
  )
}
