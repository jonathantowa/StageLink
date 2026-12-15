import { Link } from 'react-router'
import { money } from '../utils/format'

export default function CancellationList({ shows, bookings }) {
  const cancelled = bookings
    .filter((b) => b.status === '취소완료')
    .sort((a, b) => (b.cancelledAt || '').localeCompare(a.cancelledAt || ''))
  return (
    <div className="page">
      <h1>취소·환불 내역</h1>
      {!cancelled.length && <p className="panel">취소한 예매가 없습니다.</p>}
      {cancelled.map((b) => (
        <section className="panel" key={b.id}>
          <p>{b.status} · 예매 번호 {b.id}</p>
          <h2>{shows.find((s) => s.id === b.showId)?.title}</h2>
          <p>{b.date} {b.time} · {b.seat}</p>
          <div className="sl-line">
            <strong>{b.refund ? '환불액 ' + money(b.refund) : '환불 없음'}</strong>
            <Link className="secondary" to={'/cancellations/' + b.id}>취소 상세</Link>
          </div>
        </section>
      ))}
      <Link to="/reservations">내 예매</Link>
    </div>
  )
}
