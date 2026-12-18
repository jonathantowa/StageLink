import { Link, useParams } from 'react-router'
import { TicketCard, TicketView } from './TicketList'

export default function TicketDetail() {
  const { id } = useParams()
  if (!/^[1-9]\d{0,17}$/.test(id)) return <div className="page">
    <p>조회할 수 없는 티켓입니다.</p><Link to="/tickets">보유 티켓으로 돌아가기</Link>
  </div>
  return <TicketView id={id} title="모바일 티켓">{ticket =>
    <TicketCard ticket={ticket} detail />
  }</TicketView>
}
