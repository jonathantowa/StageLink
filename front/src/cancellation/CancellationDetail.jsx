import { Link, useParams } from 'react-router'
import { money } from '../utils/format'

export default function CancellationDetail({ bookings, shows }) {
  const { id } = useParams()
  const b = bookings.find((x) => x.id === id && x.status === '취소완료')
  if (!b) return <Link to="/cancellations">취소·환불 내역</Link>
  return (
    <div className="page">
      <h1>취소·환불 상세</h1>
      <section className="panel">
        <p>전체 취소 완료 · 예매 번호 {b.id}</p>
        <h2>{shows.find((s) => s.id === b.showId)?.title}</h2>
        <p>{b.date} {b.time} · {b.seat}</p>
        <p>취소 사유 · {b.reason}</p>
        {b.cancelledAt && (
          <p>취소 일시 · {new Date(b.cancelledAt).toLocaleString('ko-KR', { timeZone: 'Asia/Seoul' })}</p>
        )}
        <div className="sl-line">결제 금액 <b>{money(b.amount)}</b></div>
        <div className="sl-line">취소 수수료 <b>{money(b.amount - b.refund)}</b></div>
        <div className="sl-line">환불액 <b>{money(b.refund)}</b></div>
        <p>{b.refund ? '모의 환불이 완료되었습니다.' : '별도 환불이 없습니다.'}</p>
        <div className="row-actions">
          <Link className="primary" to="/cancellations">취소·환불 내역</Link>
          <Link className="secondary" to={'/reservations/' + id}>예매 상세</Link>
        </div>
      </section>
    </div>
  )
}
