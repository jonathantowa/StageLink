import { Link } from 'react-router'
import { ticketStatus } from '../api/ticketApi'

export default function TicketList({ shows, tickets, listings }) {
  return (
    <div className="page">
      <h1>보유 티켓</h1>
      {!tickets.length && (
        <p className="panel">
          보유 중인 티켓이 없습니다. <Link to="/performances">공연 찾기</Link>
        </p>
      )}
      {tickets.map((t) => (
        <section className="panel" key={t.ticketId}>
          <h2>{shows.find((s) => s.id === t.showId)?.title}</h2>
          <p>{t.date} {t.time} · {t.seat} · {ticketStatus(t, t.seat, listings)}</p>
          <div className="bk-liner">
            <span>{t.transferred ? '양도받은 티켓' : '직접 예매'}</span>
            <Link className="primary" to={'/tickets/' + t.ticketId}>티켓 상세</Link>
          </div>
        </section>
      ))}
    </div>
  )
}
