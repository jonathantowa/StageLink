import ReservationSeat from './ReservationSeat'
import { useState } from 'react'
import { Link, useLocation, useNavigate, useParams, useSearchParams } from 'react-router'
import { money } from '../utils/format'
import {
  seatGrid, seatPrice, occupiedSeats, remaining, makeHold, discounted, expired,
} from '../api/reservationApi'
import { inPeriod } from '../utils/commonValidation'
import { restricted } from '../api/memberApi'
import Alert from '../common/Alert'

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
    t = s?.sessions.find((x) => x.id === p.get('session'))
  if (!t || t.status !== '판매중' || !inPeriod(t.open, t.close))
    return <Link to="/performances">판매 중인 회차 다시 선택</Link>

  const v = venues.find((x) => x.id === s.venueId),
    [date, time] = t.start.split('T')
  const taken = occupiedSeats(allBookings, id, t),
    limit = remaining(t, id, allBookings, user?.id),
    grid = seatGrid(v),
    rules = s.policy?.discounts || [],
    rule = rules[index],
    total = picked.reduce((sum, a) => sum + discounted(seatPrice(t, a), rule), 0),
    blocked = (a) => v.blocked.includes(a) || t.blocked.includes(a),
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

  return (
    <div className="page">
      <h1>{s.title} · 좌석 선택</h1>
      {date} {time} · {s.venue}
      <section className="panel text-center">
        <p>STAGE</p>
        <ReservationSeat
          grid={grid} cols={v.cols} session={t} taken={taken} blocked={blocked}
          picked={picked} limit={limit} onPick={(next) => { setError(''); pick(next) }}
        />
        <p className="mt-4">
          앞 {t.topRows}행 {t.premium} {money(t.topPrice)} / 나머지 {t.grade}{' '}
          {money(t.price)} · 이번 예매 가능 {limit}석
        </p>
        {pending && (
          <p><Link to={'/payment?reservation=' + pending.id}>{pending.seat} 결제 이어가기</Link></p>
        )}
        {!user ? (
          <Link className="primary" to={'/login?next=' + encodeURIComponent(location.pathname + location.search)}>
            로그인 후 예매
          </Link>
        ) : !allowed ? <p>예매 가능한 회원만 선점할 수 있습니다.</p> : (
          <>
            <label>
              할인 선택
              <select value={index} onChange={(e) => choose(e.target.value)}>
                <option value="">할인 없음</option>
                {rules.map((r, i) => inPeriod(r.start, r.end) && (
                  <option key={i} value={i}>
                    {r.name} · {r.value}{r.type === 'RATE' ? '%' : '원'}
                  </option>
                ))}
              </select>
            </label>
            <h2>{picked.join(' · ') || '좌석을 선택하세요'}</h2>
            <Alert>{error}</Alert>
            <button className="primary" disabled={!picked.length} onClick={hold}>
              {money(total)} · 좌석 선점
            </button>
          </>
        )}
      </section>
    </div>
  )
}
