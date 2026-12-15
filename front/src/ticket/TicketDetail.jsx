import { Link, useParams } from 'react-router'
import { ticketStatus, entryCode } from '../api/ticketApi'
import { transferError } from '../utils/transferValidation'

export default function TicketDetail({ shows, user, tickets, listings }) {
  const { id } = useParams()
  const t = tickets.find((x) => x.ticketId === id)
  if (!t) return <Link to="/tickets">보유 티켓으로 돌아가기</Link>
  const show = shows.find((s) => s.id === t.showId)
  const status = ticketStatus(t, t.seat, listings)
  const query = new URLSearchParams({ booking: t.id, seat: t.seat })
  const reason = transferError(t, show?.policy, user)
  return (
    <div className="page sl-narrow">
      <h1>모바일 티켓</h1>
      <section className="panel">
        <p>{t.transferred ? '양도받은 티켓' : '직접 예매'} · {status}</p>
        <h2>{show?.title}</h2>
        <p>{t.date} {t.time} · {show?.venue}</p>
        <strong>{t.seat}</strong>
        {status === '입장 가능' && (
          <div className="sl-line">
            시연용 입장 코드 <b>{entryCode(t)}</b>
          </div>
        )}
        {status === '양도 진행 중' && <p>양도 중에는 입장 코드를 사용할 수 없습니다.</p>}
        <div className="row-actions">
          {status === '입장 가능' && !reason && (
            <Link className="primary" to={'/transfer/new?' + query}>이 좌석 양도</Link>
          )}
          {status === '양도 진행 중' && <Link to="/transfer/history">양도 내역</Link>}
          {!t.transferred && <Link className="secondary" to={'/reservations/' + t.id}>예매 상세</Link>}
          <Link to="/tickets">내 티켓</Link>
        </div>
        {status === '입장 가능' && reason && <p>{reason}</p>}
      </section>
    </div>
  )
}
