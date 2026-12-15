import { Link } from 'react-router'
import { money } from '../utils/format'
import { expired } from '../api/reservationApi'

export default function ReservationList({ shows, bookings }) {
  return (
    <div className="page">
      <h1>내 예매</h1>
      <Link className="secondary" to="/cancellations">취소·환불 내역</Link>
      {!bookings.length && <p>예매 내역이 없습니다.</p>}
      {bookings.map((b) => (
        <div className="panel" key={b.id}>
          <p>{b.date} {b.time} · {expired(b) ? '선점만료' : b.status}</p>
          <h2>{shows.find((s) => s.id === b.showId)?.title}</h2>
          {b.seat} · {money(b.amount)}
          <div className="row-actions">
            <Link className="secondary" to={'/reservations/' + b.id}>
              예매 상세
            </Link>
            {b.status === '결제대기' && !expired(b) && (
              <Link className="primary" to={'/payment?reservation=' + b.id}>
                결제 이어가기
              </Link>
            )}
          </div>
        </div>
      ))}
    </div>
  )
}
