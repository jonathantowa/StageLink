import ReservationSeat from './ReservationSeat'
import { useEffect, useRef, useState } from 'react'
import { Link, useLocation, useNavigate, useParams, useSearchParams } from 'react-router'
import { money } from '../utils/format'
import {
  seatGrid, seatPrice, sessionSeats, occupiedSeats, remaining, makeHold, discounted, expired,
} from '../api/reservationApi'
import { inPeriod } from '../utils/commonValidation'
import { restricted } from '../api/memberApi'
import Alert from '../common/Alert'

import { CalendarDays, X, ShieldCheck, RefreshCw, Armchair } from 'lucide-react'
import './ReservationInsert.css'

// 입력 흐름만 보여 주는 시연으로 실제 인증이나 선점 권한에 사용하지 않는다.
function CodeDemo() {
  const dialog = useRef(null)
  const [code, setCode] = useState('')
  const [answer, setAnswer] = useState('')
  const [message, setMessage] = useState('')
  function refresh() {
    const letters = 'ABCDEFGHJKLMNPQRSTUVWXYZ'
    setCode(Array.from({ length: 5 }, () => letters[Math.floor(Math.random() * letters.length)]).join(''))
    setAnswer('')
    setMessage('')
  }
  return <>
    <button className="rs-demo" onClick={() => { refresh(); dialog.current.showModal() }}>
      <ShieldCheck size={16}/> 보안문자 체험
    </button>
    <dialog ref={dialog} className="rs-dialog" aria-label="보안문자 체험">
      <form onSubmit={e => {
        e.preventDefault()
        setMessage(answer.trim().toUpperCase() === code ? '입력이 일치합니다.' : '문자를 다시 확인해 주세요.')
      }}>
        <div className="rs-line"><strong>보안문자 체험</strong>
          <button type="button" aria-label="닫기" onClick={() => dialog.current.close()}><X size={19}/></button>
        </div>
        <p>영문 5자를 입력해 주세요. 실제 인증에는 사용되지 않습니다.</p>
        <div className="rs-line"><code>{code}</code>
          <button type="button" aria-label="새 문자 받기" onClick={refresh}><RefreshCw size={18}/></button>
        </div>
        <input aria-label="보안문자" autoComplete="off" required maxLength={5} value={answer}
          onChange={e => { setAnswer(e.target.value); setMessage('') }}/>
        <span role="status">{message}</span>
        <button className="rs-action">입력 확인</button>
      </form>
    </dialog>
  </>
}

export default function ReservationInsert({
  shows, venues, allBookings, user, bookings, setBookings,
}) {
  const go = useNavigate(),
    location = useLocation(),
    { id } = useParams(),
    [p] = useSearchParams(),
    [picked, pick] = useState([]),
    [index, choose] = useState(''),
    [error, setError] = useState('')
  const s = shows.find((x) => x.id === id),
    session = s?.sessions.find((x) => x.id === p.get('session'))
  const source = session?.id.startsWith('preview-') ? session.id.slice(8) : ''
  const [data, setData] = useState(null)
  const [retry, reload] = useState(0)
  useEffect(() => {
    if (!source) return
    const controller = new AbortController()
    sessionSeats(source, controller.signal).then(setData)
      .catch(() => { if (!controller.signal.aborted) setData(false) })
    return () => controller.abort()
  }, [source, retry])
  if (!session || session.status !== '판매중' || !inPeriod(session.open, session.close))
    return <Link to="/performances">판매 중인 회차 다시 선택</Link>
  if (source && !data?.length) return <section className="page panel">
    <p role="status">{data === null ? '좌석을 확인하고 있습니다.' : data === false ? '좌석을 불러오지 못했습니다.' : '등록된 좌석이 없습니다.'}</p>
    {data === false && <button onClick={() => { setData(null); reload(retry + 1) }}>다시 시도</button>}
    <Link to={'/performances/' + id}>일정 변경</Link>
  </section>

  const inventory = data && new Map(data.map(a => [a.label, a]))
  const t = { ...session, inventory }
  const v = venues.find((x) => x.id === s.venueId),
    [date, time] = t.start.split('T')
  const taken = occupiedSeats(allBookings, id, t),
    limit = remaining(t, id, allBookings, user?.id),
    grid = inventory ? [...inventory.keys()] : seatGrid(v),
    rules = s.policy?.discounts || [],
    rule = rules[index],
    total = picked.reduce((sum, a) => sum + discounted(seatPrice(t, a), rule), 0),
    blocked = (a) => inventory ? !inventory.get(a)?.bookable : v.blocked.includes(a) || t.blocked.includes(a),
    allowed = user?.role === '회원' && !restricted(user, '예매'),
    pending = bookings.find((b) =>
      b.sessionId === t.id && b.showId === id && b.status === '결제대기' && !expired(b),
    )

  function hold() {
    if (!allowed) return
    if (
      !inPeriod(t.open, t.close) ||
      !picked.length || picked.length > limit ||
      new Set(picked).size !== picked.length ||
      picked.some((a) => !grid.includes(a) || blocked(a) || taken.has(a)) ||
      (index !== '' && (!rule || !inPeriod(rule.start, rule.end)))
    ) return setError('좌석 또는 할인 상태가 변경되었습니다. 다시 선택하세요.')
    const b = makeHold(s, t, user.id, picked, rule)
    setBookings([b, ...bookings])
    go('/payment?reservation=' + b.id)
  }

  function updateSeats(next) {
    setError('')
    pick(next)
  }

  return (
    <div className="rs">
      <header className="rs-head">
        <div>
          <h1>{s.title}</h1>
          <div className="rs-meta">
            <span><CalendarDays size={16}/> {date.replaceAll('-', '.')} {time}</span>
            <span>{s.venue}</span>
            <Link to={'/performances/' + id}>일정 변경</Link>
          </div>
        </div>
        <CodeDemo />
      </header>
      <section className="rs-plan" aria-label="좌석 배치도">
        {!inventory && <div className="rs-key">
          <span><i className="rs-vip"/>{t.premium} {money(t.topPrice)}</span>
          <span><i/>{t.grade} {money(t.price)}</span>
          <span><i className="rs-unavailable"/>선택 불가</span>
        </div>}
        <ReservationSeat grid={grid} cols={v?.cols} session={t} venue={s.venue} taken={taken} blocked={blocked}
          picked={picked} limit={limit} onPick={updateSeats} />
      </section>
      <aside className="rs-summary">
        <div className="rs-line">
          <h2>선택 좌석 <b>{picked.length}</b> <small>/ {limit}석</small></h2>
          <button disabled={!picked.length} onClick={() => updateSeats([])}>전체 삭제</button>
        </div>
        {!picked.length && <div className="rs-empty"><Armchair size={22}/>
          {limit ? '좌석도에서 원하는 자리를 선택해 주세요.' : '추가로 선택할 수 있는 좌석이 없습니다.'}
        </div>}
        {picked.map(a => <div key={a} className="rs-item">
          <div><strong>{a}</strong><small>{inventory?.get(a).gradeName ?? (a.charCodeAt(0) - 65 < t.topRows ? t.premium : t.grade)}</small></div>
          <strong>{money(discounted(seatPrice(t, a), rule))}</strong>
          <button aria-label={a + ' 삭제'} onClick={() => updateSeats(picked.filter(x => x !== a))}><X size={17}/></button>
        </div>)}
        {pending && <Link to={'/payment?reservation=' + pending.id}>{pending.seat} 결제 이어가기</Link>}
        {allowed && <label className="rs-line">할인
          <select value={index} onChange={e => choose(e.target.value)}>
            <option value="">할인 없음</option>
            {rules.map((r, i) => inPeriod(r.start, r.end) && (
              <option key={i} value={i}>{r.name} · {r.value}{r.type === 'RATE' ? '%' : '원'}</option>
            ))}
          </select>
        </label>}
        <div className="rs-line rs-total" aria-live="polite">합계 <strong>{money(total)}</strong></div>
        <Alert>{error}</Alert>
        {!user ? (
          <Link className="rs-action" to={'/login?next=' + encodeURIComponent(location.pathname + location.search)}>
            로그인 후 예매
          </Link>
        ) : !allowed ? <p>예매 가능한 회원만 선점할 수 있습니다.</p> : (
          <button className="rs-action" disabled={!picked.length} onClick={hold}>선택 완료 · 좌석 선점</button>
        )}
      </aside>
    </div>
  )
}
