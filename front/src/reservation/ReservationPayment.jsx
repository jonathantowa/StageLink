import PaymentMethod from '../common/PaymentMethod'
import { useEffect, useState } from 'react'
import { Link, useNavigate, useSearchParams } from 'react-router'
import { money } from '../utils/format'
import { inPeriod } from '../utils/commonValidation'
import { expired } from '../api/reservationApi'
import { restricted } from '../api/memberApi'
import Alert from '../common/Alert'

export default function ReservationPayment({ shows, user, bookings, setBookings }) {
  const go = useNavigate(),
    [params] = useSearchParams(),
    [now, tick] = useState(Date.now),
    [error, setError] = useState('')
  const b = bookings.find((x) => x.id === params.get('reservation')),
    s = shows.find((x) => x.id === b?.showId),
    t = s?.sessions.find((x) => x.id === b?.sessionId)

  useEffect(() => {
    if (b?.status !== '결제대기') return
    const timer = setInterval(() => tick(Date.now()), 1000)
    return () => clearInterval(timer)
  }, [b?.status])

  if (!b) return <Link to="/reservations">내 예매</Link>
  if (expired(b, now))
    return (
      <div className="page">
        <h1>좌석 선점 시간이 끝났습니다</h1>
        <Link to={'/performances/' + b.showId}>회차 다시 선택</Link>
      </div>
    )
  if (!t || b.status !== '결제대기')
    return <Link to={'/reservations/' + b.id}>예매 상세</Link>
  const seconds = Math.ceil((Date.parse(b.holdExpiresAt) - now) / 1000)
  function pay(e) {
    e.preventDefault()
    if (expired(b)) return tick(Date.now())
    if (
      user?.role !== '회원' || restricted(user, '예매') ||
      t.status !== '판매중' || !inPeriod(t.open, t.close) ||
      b.seats.some((a) => t.blocked.includes(a))
    ) return setError('예매 권한 또는 좌석 상태가 변경되었습니다.')
    const method = b.amount ? new FormData(e.currentTarget).get('method') : null
    const confirmed = { ...b, status: '예약완료', method }
    setBookings(bookings.map((x) => x.id === b.id ? confirmed : x))
    go('/reservations/' + b.id, { replace: true })
  }
  return (
    <div className="page">
      <h1>예매 정보 확인</h1>
      <form className="panel sl-form" onSubmit={pay}>
        <h2>{s.title}</h2>
        <p>{s.venue} · {b.date} {b.time} · 모바일 티켓</p>
        <p>
          <strong role="timer">선점 남은 시간 {Math.floor(seconds / 60)}분 {seconds % 60}초</strong>
          {' '}· 시연용이며 시간이 지나면 좌석이 해제됩니다.
        </p>
        {b.discount && <p>적용 할인 · {b.discount}</p>}
        {b.seats.map((a) => (
          <div className="sl-line" key={a}>
            {a}<b>{money(b.seatPrices[a])}</b>
          </div>
        ))}
        {b.amount > 0 && (
          <PaymentMethod />
        )}
        <p>취소 마감 {b.cancelAt.replace('T', ' ')}</p>
        <label>
          <input type="checkbox" required />
          회차, 좌석과 결제 금액을 확인했습니다.
        </label>
        <Alert>{error}</Alert>
        <button className="primary mt-3">
          {money(b.amount)} {b.amount ? '모의 결제' : '예매 확정'}
        </button>
      </form>
    </div>
  )
}
