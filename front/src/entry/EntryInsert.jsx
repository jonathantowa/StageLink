import { useState } from 'react'
import { Link } from 'react-router'
import { nextId } from '../utils/demoId'
import { canManageEntry } from './entryHistory'
import { verifyEntry } from '../api/entryApi'
import Alert from '../common/Alert'
import ConfirmDialog from '../common/ConfirmDialog'
export default function EntryInsert({ user, shows, bookings, setBookings, listings }) {
  const [code, setCode] = useState(''),
    [error, setError] = useState(''),
    [message, setMessage] = useState(''),
    [pending, ask] = useState(null)
  const [selected, select] = useState('')
  const sessions = shows
    .filter((s) => canManageEntry(user, s))
    .flatMap((s) => s.sessions.map((t) => ({
      id: t.id, label: s.title + ' · ' + t.start.replace('T', ' '),
    })))
  function check(e) {
    e.preventDefault()
    setMessage('')
    if (!sessions.some((t) => t.id === selected)) return setError('담당 회차를 선택해 주세요.')
    const r = verifyEntry(code, selected, bookings, listings)
    setError(r.error || '')
    if (r.updated) ask({ ...r, code, sessionId: selected })
  }
  function accept() {
    ask(null)
    if (!sessions.some((t) => t.id === pending.sessionId)) return setError('담당 회차를 확인해 주세요.')
    const r = verifyEntry(pending.code, pending.sessionId, bookings, listings)
    if (r.error) return setError(r.error)
    const entry = {
      entryId: nextId(),
      seat: r.seat,
      usedAt: new Date().toISOString(),
    }
    const updated = {
      ...r.updated,
      entries: [...(r.updated.entries || []), entry],
    }
    setBookings(bookings.map((b) => (b.id === updated.id ? updated : b)))
    setMessage(r.seat + ' 입장 완료')
    setCode('')
  }
  async function scan(e) {
    const file = e.target.files?.[0]
    if (!file) return
    setMessage('')
    setError('')
    setCode('')
    try {
      if (!window.BarcodeDetector) throw Error()
      const image = await createImageBitmap(file)
      try {
        const results = await new window.BarcodeDetector({
          formats: ['qr_code'],
        }).detect(image)
        if (results.length !== 1) throw Error()
        setCode(results[0].rawValue)
      } finally {
        image.close()
      }
    } catch {
      setError(
        '이 브라우저에서 QR을 읽지 못했습니다. 입장 코드를 직접 입력해 주세요.',
      )
    }
    e.target.value = ''
  }
  return (
    <div className="page sl-narrow">
      <h1>입장 확인</h1>
      <Link className="secondary" to="/entry/history">입장 내역</Link>
      <form className="panel sl-form" onSubmit={check}>
        <label>
          입장 회차
          <select required value={selected} onChange={(e) => {
            select(e.target.value)
            setCode('')
            setMessage('')
            setError('')
          }}>
            <option value="">담당 공연과 회차를 선택하세요</option>
            {sessions.map((t) => <option key={t.id} value={t.id}>{t.label}</option>)}
          </select>
        </label>
        <label>
          모바일 티켓 입장 코드
          <input
            required
            value={code}
            onChange={(e) => setCode(e.target.value)}
            placeholder="SL-…"
          />
        </label>
        <label>
          QR 이미지 촬영 또는 선택
          <input
            type="file"
            accept="image/*"
            capture="environment"
            onChange={scan}
          />
        </label>
        <p>
          QR 판독은 지원 브라우저에서 가능합니다. 시연 티켓은 문자 코드를
          사용합니다.
        </p>
        <Alert>{error}</Alert>
        <Alert success>{message}</Alert>
        <button className="primary">유효성 확인</button>
      </form>
      {pending && (
        <ConfirmDialog
          label="입장 처리"
          onClose={() => ask(null)}
          onConfirm={accept}
        >
          {shows.find((s) => s.id === pending.updated.showId)?.title} ·{' '}
          {pending.updated.date} {pending.updated.time} · {pending.seat}
        </ConfirmDialog>
      )}
    </div>
  )
}
