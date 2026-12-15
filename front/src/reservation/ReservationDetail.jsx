import { Link, useParams } from 'react-router'
import { money } from '../utils/format'
import { bookedSeats, expired } from '../api/reservationApi'
import { refundAmount, cancellationReason } from '../api/cancellationApi'
import { ticketStatus, ticketUrl } from '../api/ticketApi'

export default function ReservationDetail({ shows, bookings, listings }) {
  const { id } = useParams()
  const b = bookings.find((x) => x.id === id)
  if (!b) return <Link to="/reservations">내 예매</Link>
  const status = expired(b) ? '선점만료' : b.status
  const reason = status === '예약완료' && cancellationReason(b, listings)
  return (
    <div className="page">
      <h1>예매 상세</h1>
      <div className="panel">
        <p>{status} · {b.id}</p>
        <h2>{shows.find((s) => s.id === b.showId)?.title}</h2>
        <p>{b.date} {b.time} · {b.seat}</p>
        <p>예매 금액 {money(b.amount)}</p>
        {status === '취소완료' && <Link to={'/cancellations/' + id}>환불액 {money(refundAmount(b))} · 취소 상세</Link>}
        {status === '선점만료' && <Link to={'/performances/' + b.showId}>회차 다시 선택</Link>}
        {status === '결제대기' && (
          <Link className="primary" to={'/payment?reservation=' + id}>결제 이어가기</Link>
        )}
        {status === '예약완료' && (
          <>
            {bookedSeats(b).map((seat) => {
              const label = ticketStatus(b, seat, listings)
              return (
                <div className="sl-line" key={seat}>
                  {seat} · {label}
                  {label !== '양도완료' && (
                    <Link to={ticketUrl(b, seat)}>모바일 티켓</Link>
                  )}
                </div>
              )
            })}
            {reason ? <p>{reason}</p> : (
              <Link className="secondary" to={'/cancel/' + id}>전체 취소</Link>
            )}
          </>
        )}
      </div>
    </div>
  )
}
