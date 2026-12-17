import SeatCaptcha, { VenuePreview } from './SeatCaptcha'
import ReservationSeat from './ReservationSeat'
import { useEffect, useRef, useState } from 'react'
import { Link, useLocation, useNavigate, useParams, useSearchParams } from 'react-router'
import { money } from '../utils/format'
import {
  seatGrid, seatPrice, sessionSeats, occupiedSeats, remaining, holdSeats, makeHold, discounted, expired,
} from '../api/reservationApi'
import { inPeriod } from '../utils/commonValidation'
import { restricted } from '../api/memberApi'
import Alert from '../common/Alert'

import { CalendarDays, X, Armchair } from 'lucide-react'
import './ReservationInsert.css'

function HoldResult({ order, picked, onExpire }) {
  // 서버의 LocalDateTime은 UTC 기준이다.
  const end = Date.parse(order.holdExpiresAt.replace(/Z?$/, 'Z'))
  const [now, setNow] = useState(Date.now)
  const seconds = order.status === 'PENDING' ? Math.max(0, Math.ceil((end - now) / 1000)) : 0
  useEffect(() => {
    if (!seconds) return
    const timer = setTimeout(() => setNow(Date.now()), 1000)
    return () => clearTimeout(timer)
  }, [now, seconds])
  const total = order.items.reduce((sum, item) =>
    sum + item.faceAmount - item.discountAmount + item.bookingFeeAmount, 0)
  return <aside className="rs-summary">
    <h2>{seconds ? '좌석 선점 완료' : '선점이 종료되었습니다'}</h2>
    <small>주문번호 {order.reservationNo}</small>
    {picked.map(label => <strong key={label}>{label}</strong>)}
    <div className="rs-line rs-total">주문 금액 <strong>{money(total)}</strong></div>
    {seconds ? <>
      <div className="rs-line">선점 남은 시간 <b>{Math.floor(seconds / 60)}:{String(seconds % 60).padStart(2, '0')}</b></div>
      <small>결제 대기 중입니다. 결제 기능은 아직 연결되지 않았으며 시간이 지나면 선점이 해제됩니다.</small>
    </> : <button className="rs-action" onClick={onExpire}>좌석 다시 조회</button>}
  </aside>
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
  const [verified, setVerified] = useState(false)
  const [order, setOrder] = useState(null)
  const [sending, setSending] = useState(false)
  const request = useRef(null)
  const submitting = useRef(false)
  const [data, setData] = useState(null)
  const [retry, reload] = useState(0)
  useEffect(() => {
    if (!source || !verified) return
    const controller = new AbortController()
    sessionSeats(source, controller.signal).then(setData)
      .catch(e => {
        if (controller.signal.aborted) return
        if (e.response?.status === 403 && retry > 0) {
          setVerified(false)
          reload(0)
        } else setData(false)
      })
    return () => controller.abort()
  }, [source, verified, retry])
  if (!session || (!order && (session.status !== '판매중' || !inPeriod(session.open, session.close))))
    return <Link to="/performances">판매 중인 회차 다시 선택</Link>
  if (source && !verified) return <div className="rs">
    <header className="rs-head"><h1>{s.title}</h1><span>{s.venue}</span></header>
    <section className="rs-plan"><VenuePreview show={s}/></section>
    <aside className="rs-summary"><h2>선택 좌석</h2><div className="rs-empty">인증 후 좌석을 선택해 주세요.</div></aside>
    <SeatCaptcha id={source} onVerified={setVerified} onCancel={() => go('/performances/' + id, { replace: true })}/>
  </div>
  if (source && !data?.length) return <section className="page panel">
    <p role="status">{data === null ? '좌석을 확인하고 있습니다.' : data === false ? '좌석을 불러오지 못했습니다.' : '등록된 좌석이 없습니다.'}</p>
    {data === false && <button onClick={() => { setData(null); reload(retry + 1) }}>다시 시도</button>}
    <Link to={'/performances/' + id}>일정 변경</Link>
  </section>

  const inventory = data && new Map(data.map(a => [a.label, a]))
  const t = { ...session, inventory }
  const v = venues.find((x) => x.id === s.venueId),
    [date, time] = t.start.split('T')
  const taken = source ? new Map() : occupiedSeats(allBookings, id, t),
    limit = source ? Math.min(2, t.limit) : remaining(t, id, allBookings, user?.id),
    grid = inventory ? [...inventory.keys()] : seatGrid(v),
    rules = s.policy?.discounts || [],
    rule = rules[index],
    total = picked.reduce((sum, a) => sum + discounted(seatPrice(t, a), rule), 0),
    blocked = (a) => inventory ? !inventory.get(a)?.bookable : v.blocked.includes(a) || t.blocked.includes(a),
    allowed = user?.role === '회원' && !restricted(user, '예매'),
    pending = !source && bookings.find((b) =>
      b.sessionId === t.id && b.showId === id && b.status === '결제대기' && !expired(b),
    )

  function refreshSeats(message = '') {
    setError(message)
    pick([])
    setOrder(null)
    setData(null)
    reload(n => n + 1)
  }

  async function hold() {
    if (submitting.current) return
    if (!allowed) return
    if (
      !inPeriod(t.open, t.close) ||
      !picked.length || picked.length > limit ||
      new Set(picked).size !== picked.length ||
      picked.some((a) => !grid.includes(a) || blocked(a) || taken.has(a)) ||
      (index !== '' && (!rule || !inPeriod(rule.start, rule.end)))
    ) return setError('좌석 또는 할인 상태가 변경되었습니다. 다시 선택하세요.')
    if (source) {
      submitting.current = true
      setSending(true)
      setError('')
      try {
        // 응답 유실 시 같은 선택의 재시도에만 기존 키를 사용한다.
        request.current ??= {
          sessionSeatIds: picked.map(label => inventory.get(label).sessionSeatId),
          idempotencyKey: Array.from(crypto.getRandomValues(new Uint8Array(16)),
            byte => byte.toString(16).padStart(2, '0')).join(''),
        }
        const result = await holdSeats(source, request.current)
        setOrder(result)
        request.current = null
      } catch (e) {
        const status = e.response?.status
        if (status === 409) {
          request.current = null
          refreshSeats('선점할 수 없습니다. 갱신된 좌석과 회차별 예매 한도를 확인해 주세요.')
        } else if (status === 403) {
          setVerified(false)
          refreshSeats('인증 상태와 예매 권한을 확인하고 다시 선택해 주세요.')
        } else if (!status || status >= 500) {
          setError('선점 결과를 확인하지 못했습니다. 같은 좌석으로 다시 시도해 주세요.')
        } else setError('좌석을 선점하지 못했습니다. 일정을 다시 확인해 주세요.')
      } finally {
        submitting.current = false
        setSending(false)
      }
      return
    }
    const b = makeHold(s, t, user.id, picked, rule)
    setBookings([b, ...bookings])
    go('/payment?reservation=' + b.id)
  }

  function updateSeats(next) {
    if (submitting.current || order) return
    request.current = null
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
        {source && !order && <button className="rs-demo" disabled={sending}
          onClick={() => refreshSeats()}>좌석 새로고침</button>}
      </header>
      <section className="rs-plan" inert={sending || !!order} aria-label="좌석 배치도">
        {!inventory && <div className="rs-key">
          <span><i className="rs-vip"/>{t.premium} {money(t.topPrice)}</span>
          <span><i/>{t.grade} {money(t.price)}</span>
          <span><i className="rs-unavailable"/>선택 불가</span>
        </div>}
        <ReservationSeat grid={grid} cols={v?.cols} session={t} venue={s.venue} taken={taken} blocked={blocked}
          picked={picked} limit={limit} onPick={updateSeats} />
      </section>
      {order ? <HoldResult order={order} picked={picked} onExpire={() => refreshSeats()}/> :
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
        {allowed && !source && <label className="rs-line">할인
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
          <button className="rs-action" disabled={sending || !picked.length} onClick={hold}>{sending ? '선점 중…' : '선택 완료 · 좌석 선점'}</button>
        )}
      </aside>}
    </div>
  )
}
