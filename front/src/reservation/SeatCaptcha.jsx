import { useEffect, useRef, useState } from 'react'
import { RefreshCw, X } from 'lucide-react'
import { captchaImage, captchaStatus, verifyCaptcha, venueSeats } from '../api/reservationApi'
import { layoutSeats } from './venueLayout'

// 인증 전에는 공개된 물리적 좌석만 그린다. 판매 가능 여부는 표시하지 않는다.
export function VenuePreview({ show }) {
  const [seats, setSeats] = useState([])
  useEffect(() => {
    const controller = new AbortController()
    venueSeats(show.id, controller.signal).then(rows => {
      const first = layoutSeats(rows, show.venue)[0]
      if (first && !controller.signal.aborted) setSeats(first[1])
    }).catch(() => {}) // 도면을 불러오지 못해도 인증은 진행한다.
    return () => controller.abort()
  }, [show])
  if (seats[0]?.sectionName === '자유입장') return <p className="text-center">자유입장</p>
  const width = Math.max(4, ...seats.map(a => Math.abs(a.x))) + 1
  const top = Math.min(0, ...seats.map(a => a.y)) - 1
  const height = Math.max(1, ...seats.map(a => a.y)) - top + 1
  return <>
    <div className="rs-stage">STAGE</div>
    <svg aria-label="공연장 기본 배치도" width="100%" height="360" viewBox={[-width, top, width * 2, height].join(' ')}>
      {seats.map(a => <circle key={a.seatId} cx={a.x} cy={a.y} r=".37" fill="#a6aec2"/>)}
    </svg>
  </>
}

export default function SeatCaptcha({ id, onVerified, onCancel }) {
  const dialog = useRef(null)
  const input = useRef(null)
  const controller = useRef(null)
  const [image, setImage] = useState(null)
  const [answer, setAnswer] = useState('')
  const [busy, setBusy] = useState(true)
  const [message, setMessage] = useState('')
  const [wait, setWait] = useState(0)

  useEffect(() => {
    if (!wait) return
    const timer = setTimeout(() => setWait(wait - 1), 1000)
    return () => clearTimeout(timer)
  }, [wait])

  useEffect(() => () => {
    if (image) URL.revokeObjectURL(image.url)
  }, [image])

  async function run(action, signal) {
    setBusy(true)
    setMessage('')
    try {
      if (action === 'verify') {
        const result = await verifyCaptcha(id, image.challengeId, answer, signal)
        if (result.verified) onVerified(true)
        else setMessage('보안문자를 다시 확인해 주세요.')
        return
      }
      if (action === 'init') {
        const status = await captchaStatus(id, signal)
        if (status.verified) return onVerified(true)
        if (status.blocked) {
          setWait(status.retryAfterSeconds)
          return setMessage('입력 횟수를 초과했습니다. 잠시 후 새 문자를 받아 주세요.')
        }
      }
      const next = await captchaImage(id, action === 'refresh', signal)
      if (signal.aborted) return URL.revokeObjectURL(next.url)
      setImage(next)
      setWait(2)
    } catch (e) {
      if (signal.aborted) return
      const code = e.response?.status
      if (action === 'verify' && code === 400) {
        setMessage('문자가 일치하지 않습니다. 다시 입력해 주세요.')
      } else {
        setImage(null)
        setMessage('인증을 완료하지 못했습니다. 새 문자를 받아 주세요.')
        if (code === 409 || code === 429) {
          const status = await captchaStatus(id, signal).catch(() => null)
          if (status?.verified) return onVerified(true)
          setWait(status?.retryAfterSeconds || 2)
          setMessage(status?.blocked ? '입력 횟수를 초과했습니다. 잠시 후 다시 시도해 주세요.' :
            code === 409 ? '인증이 만료되었거나 문자가 변경되었습니다.' : '잠시 후 다시 시도해 주세요.')
        }
      }
    } finally {
      if (!signal.aborted) {
        setBusy(false)
        setAnswer('')
        requestAnimationFrame(() => input.current?.focus())
      }
    }
  }

  useEffect(() => {
    const modal = dialog.current
    modal.showModal()
    const current = new AbortController()
    controller.current = current
    run('init', current.signal)
    return () => { current.abort(); modal.close() }
  }, [id])

  return <dialog ref={dialog} className="rs-dialog" aria-labelledby="captcha-title"
    onCancel={e => { e.preventDefault(); onCancel() }}>
    <form onSubmit={e => {
      e.preventDefault()
      if (!busy && image && answer.length === 5) run('verify', controller.current.signal)
    }}>
      <div className="rs-line">
        <h2 id="captcha-title">화면의 문자를 입력해 주세요</h2>
        <button type="button" aria-label="일정 선택으로 돌아가기" onClick={onCancel}><X size={21}/></button>
      </div>
      <p>인증을 마치면 좌석을 선택할 수 있습니다.</p>
      <div className="rs-challenge">
        {image ? <img src={image.url} alt="입력할 보안문자" /> : busy ? '인증 확인 중…' : '새 문자를 받아 주세요'}
        <button type="button" aria-label="보안문자 새로고침" disabled={busy || wait > 0}
          onClick={() => run('refresh', controller.current.signal)}><RefreshCw size={18}/></button>
      </div>
      <input ref={input} aria-label="보안문자" autoComplete="off" spellCheck={false} maxLength={5}
        placeholder="영문 5자 입력 (대소문자 구분 없음)" value={answer} disabled={busy || !image}
        onChange={e => setAnswer(e.target.value.replace(/[^a-z]/gi, '').toUpperCase())}/>
      <small role="status">{message}{!image && wait > 0 ? ' (' + wait + '초)' : ''}</small>
      <button className="rs-action" disabled={busy || !image || answer.length !== 5}>입력 완료</button>
    </form>
  </dialog>
}
