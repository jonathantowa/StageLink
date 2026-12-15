import { Link, useParams } from 'react-router'
import { isOpen, listingStatus } from '../api/transferApi'
import { money } from '../utils/format'

export default function TransferOrderDetail({ listings, shows, user }) {
  const { id } = useParams()
  const order = listings.find((l) => l.transferOrderId === id)
  const show = shows.find((s) => s.id === order?.showId)
  const seller = user && order?.sellerId === user.id
  const recipient = user && order?.recipientId === user.id
  const buyer = user && order?.buyerId === user.id
  const staff = user?.role === '관리자' ||
    (user?.role === '주최자' && show?.organizer === user.id)

  if (!order || !(seller || recipient || buyer || staff))
    return <Link to="/transfer/history">확인 가능한 양도 내역 보기</Link>

  const total = order.total ?? order.price
  const open = isOpen(order)
  return (
    <div className="page">
      <h1>양도 주문 상세</h1>
      <section className="panel">
        <p>주문 번호 {id} · {listingStatus(order)}</p>
        <h2>{show?.title}</h2>
        <p>{order.date} {order.time} · {order.seat}</p>
        <p>
          {order.recipientId ? '지정 양도' : '공개 양도'} ·{' '}
          {seller ? '양도인' : buyer || recipient ? '양수인' : '운영 조회'}
        </p>
        <p>마감 {(order.end || order.date + 'T' + order.time).replace('T', ' ')}</p>
        <p>등록가 {money(order.price)} · 수수료 및 재발급비 {money(total - order.price)}</p>
        <strong>인수 총액 {money(total)}</strong>
        <div className="row-actions">
          {open && recipient && order.orderStatus === 'PENDING_ACCEPTANCE' && (
            <Link className="primary" to={'/transfer/' + order.id}>수락 조건 확인</Link>
          )}
          {open && buyer && order.orderStatus === 'PENDING_PAYMENT' && (
            <Link className="primary" to={'/transfer/' + order.id + '/payment'}>
              결제 계속하기
            </Link>
          )}
          {(seller || recipient || buyer) && (
            <Link className="secondary" to="/transfer/history">내 양도 내역</Link>
          )}
          {staff && <Link className="secondary" to="/admin/transfers">양도·정산 목록</Link>}
        </div>
      </section>
    </div>
  )
}
