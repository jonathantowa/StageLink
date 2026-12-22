import { Link } from 'react-router'
import { useLayoutEffect, useRef, useState } from 'react'
import { Sparkles, X } from 'lucide-react'

const agentUrl = new URL('/ai-agent', import.meta.env.VITE_AI_BASE_URL || 'http://127.0.0.1:8000')

export default function AiChatbot() {
  const [open, toggle] = useState(false)
  const [status, setStatus] = useState('loading')
  const frame = useRef(null)
  const trigger = useRef(null)

  function close() {
    toggle(false)
    setStatus('loading')
    trigger.current?.focus()
  }

  useLayoutEffect(() => {
    if (!open || status === 'error') return
    const timer = status === 'loading' ? setTimeout(() => setStatus('error'), 10000) : undefined
    function receive(event) {
      if (event.origin !== agentUrl.origin || event.source !== frame.current?.contentWindow) return
      if (event.data === 'stagelink:ready') {
        clearTimeout(timer)
        setStatus('ready')
      }
      if (event.data === 'stagelink:close') close()
    }
    window.addEventListener('message', receive)
    return () => {
      clearTimeout(timer)
      window.removeEventListener('message', receive)
    }
  }, [open, status])

  return (
    <aside className="help" onKeyDown={e => { if (e.key === 'Escape') close() }}>
      {open && (
        <section className="chat" id="agent-panel" aria-label="이용 안내">
          <div className="chat-bar">
            <Link to="/ai" onClick={close}>AI 공연 추천</Link>
            <button type="button" aria-label="이용 안내 닫기" onClick={close}><X size={20} /></button>
          </div>
          {status !== 'error' && (
            <iframe ref={frame} title="StageLink AI 에이전트" src={agentUrl.href}
              referrerPolicy="no-referrer" hidden={status !== 'ready'}
              onLoad={() => frame.current?.contentWindow.postMessage('stagelink:check', agentUrl.origin)} />
          )}
          {status !== 'ready' && (
            <div className="chat-notice" role="status">
              {status === 'loading' ? '이용 안내를 불러오고 있어요.' : <>
                <p>이용 안내에 연결할 수 없습니다.<br />잠시 후 다시 시도해 주세요.</p>
                <button type="button" className="secondary" onClick={() => setStatus('loading')}>다시 연결</button>
              </>}
            </div>
          )}
        </section>
      )}
      <button type="button" ref={trigger} aria-expanded={open} onClick={() => open ? close() : toggle(true)}>
        <Sparkles size={18} /> {open ? '닫기' : '이용 안내'}
      </button>
    </aside>
  )
}
