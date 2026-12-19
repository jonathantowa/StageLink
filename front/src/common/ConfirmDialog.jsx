import { createContext, useContext, useEffect, useId, useRef, useState } from 'react'
import { createPortal } from 'react-dom'
import { useLocation } from 'react-router'
import { CircleHelp, Info } from 'lucide-react'

const MessageContext = createContext(null)

export function useMessage() {
  return useContext(MessageContext)
}

export function MessageProvider({ children }) {
  const [message, setMessage] = useState(null)
  const location = useLocation()

  // 화면 이동으로 닫힌 확인창은 취소로 처리한다.
  useEffect(() => {
    if (message && message.key !== location.key) finish(false)
  }, [location.key, message])

  function show(text, label, title = '안내') {
    return new Promise(resolve => {
      setMessage({ text, label, title, resolve, key: location.key })
    })
  }

  function finish(confirmed) {
    setMessage(null)
    message.resolve(confirmed)
  }

  return <MessageContext.Provider value={show}>
    {children}
    {message && <ConfirmDialog title={message.title} label={message.label}
      onClose={() => finish(false)} onConfirm={message.label ? () => finish(true) : undefined}>
      {message.text}
    </ConfirmDialog>}
  </MessageContext.Provider>
}

export default function ConfirmDialog({ children, onClose, onConfirm, label = '확인', title = label }) {
  const dialog = useRef(null)
  const id = useId()
  const Icon = onConfirm ? CircleHelp : Info
  useEffect(() => {
    const el = dialog.current
    el.showModal()
    return () => el.close()
  }, [])
  return createPortal(
    <dialog className="sl-confirm" ref={dialog} onCancel={onClose}
      aria-labelledby={id} aria-describedby={id + '-text'}>
      <Icon size={32} aria-hidden/>
      <h2 id={id}>{title}</h2>
      <p id={id + '-text'}>{children}</p>
      <div className="sl-confirm-actions">
        {onConfirm && <button type="button" className="secondary" onClick={onClose}>취소</button>}
        <button type="button" className="primary" onClick={onConfirm || onClose}>{label}</button>
      </div>
    </dialog>, document.body
  )
}
