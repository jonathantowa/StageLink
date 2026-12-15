import PaymentMethod from '../common/PaymentMethod'
import { useNavigate, useParams, Link } from 'react-router'
import { isOpen } from '../api/transferApi'
import { money } from '../utils/format'
import { restricted } from '../api/memberApi'

export default function TransferPayment({ user, listings, setListings, shows }) {
  const { id } = useParams()
  const go = useNavigate()
  const l = listings.find((x) => x.id === id)
  if (
    !user || !isOpen(l) || l.buyerId !== user.id ||
    l.orderStatus !== 'PENDING_PAYMENT' || !(l.total > 0) ||
    restricted(user, '양도')
  )
    return <Link to="/transfer/history">내 양도 내역 보기</Link>

  function pay(e) {
    e.preventDefault()
    if (!isOpen(l)) return go('/transfer/history')
    const done = {
      ...l,
      status: '거래완료',
      orderStatus: 'COMPLETED',
      method: new FormData(e.currentTarget).get('method'),
    }
    setListings(listings.map((x) => (x.id === id ? done : x)))
    go('/tickets/' + l.ticketId, { replace: true })
  }

  return (
    <div className="page">
      <h1>양도 결제</h1>
      <form className="panel sl-form" onSubmit={pay}>
        <h2>{shows.find((s) => s.id === l.showId)?.title}</h2>
        <p>{l.date} {l.time} · {l.seat}</p>
        <p>양도 주문 번호 {l.transferOrderId} · 결제 대기</p>
        <p>마감 {(l.end || l.date + 'T' + l.time).replace('T', ' ')}</p>
        <p>등록가 {money(l.price)} · 수수료 및 재발급비 {money(l.total - l.price)}</p>
        <PaymentMethod />
        <button className="primary mt-3">{money(l.total)} 모의 결제</button>
      </form>
    </div>
  )
}
