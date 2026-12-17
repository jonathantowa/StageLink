import SeatCaptcha, { VenuePreview } from './SeatCaptcha'
import ReservationSeat from './ReservationSeat'
import { useEffect, useRef, useState } from 'react'
import { Link, useLocation, useNavigate, useParams, useSearchParams } from 'react-router'
import { money } from '../utils/format'
import {
  seatGrid, seatPrice, sessionSeats, occupiedSeats, remaining, holdSeats, discounted,
} from '../api/reservationApi'
import { inPeriod } from '../utils/commonValidation'
import { restricted } from '../api/memberApi'
import Alert from '../common/Alert'

import { CalendarDays, X, Armchair } from 'lucide-react'
import './ReservationInsert.css'

export default function ReservationInsert({
  shows, venues, allBookings, user,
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
  if (!session || (session.status !== '판매중' || !inPeriod(session.open, session.close)))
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
    allowed = user?.role === '회원' && !restricted(user, '예매')

  function refreshSeats(message = '') {
    setError(message)
    pick([])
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
        // 선점으로 생성된 주문만 조회한다. 좌석명은 표시용이며 금액과 상태는 서버에서 다시 받는다.
        const seats = Object.fromEntries(picked.map(label => [inventory.get(label).sessionSeatId, label]))
        go('/?view=reservations&reservation=' + result.reservationId, {
          replace: true, state: { seats, held: true },
        })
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
  }

  function updateSeats(next) {
    if (submitting.current) return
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
        {source && <button className="rs-demo" disabled={sending}
          onClick={() => refreshSeats()}>좌석 새로고침</button>}
      </header>
      <section className="rs-plan" inert={sending} aria-label="좌석 배치도">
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
        {!source ? <p>시연 좌석은 선점할 수 없습니다.</p> : !user ? (
          <Link className="rs-action" to={'/login?next=' + encodeURIComponent(location.pathname + location.search)}>
            로그인 후 예매
          </Link>
        ) : !allowed ? <p>예매 가능한 회원만 선점할 수 있습니다.</p> : (
          <button className="rs-action" disabled={sending || !picked.length} onClick={hold}>{sending ? '선점 중…' : '선택 완료 · 좌석 선점'}</button>
        )}
      </aside>
    </div>
  )
}
