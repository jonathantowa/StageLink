import { Link, useNavigate, useParams } from 'react-router'
import { money } from '../utils/format'
import { nextId } from '../utils/demoId'
import { restricted } from '../api/memberApi'
import { canView, isOpen, listingStatus } from '../api/transferApi'

export default function TransferDetail({ shows, user, listings, setListings }) {
  const go = useNavigate()
  const { id } = useParams()
  const l = listings.find((x) => x.id === id)
  if (!canView(l, user)) return <Link to="/transfer">양도 목록으로</Link>

  const total = l.total ?? l.price
  const designated = l.orderStatus === 'PENDING_ACCEPTANCE'
  const paying = l.orderStatus === 'PENDING_PAYMENT'
  const blocked = restricted(user, '양도')
  const paymentUrl = '/transfer/' + id + '/payment'

  function order(e) {
    e.preventDefault()
    if (!user || blocked || l.mine || !isOpen(l) || l.buyerId) return
    if (designated && l.recipientId !== user.id) return
    const updated = {
      ...l,
      transferOrderId: l.transferOrderId || nextId(),
      orderStatus: total > 0 ? 'PENDING_PAYMENT' : 'COMPLETED',
      status: total > 0 ? '판매중' : '거래완료',
      total,
      buyerId: user.id,
    }
    setListings(listings.map((x) => (x.id === id ? updated : x)))
    go(total > 0 ? paymentUrl : '/tickets/' + l.ticketId, { replace: true })
  }

  return (
    <div className="page">
      <h1>{shows.find((s) => s.id === l.showId)?.title}</h1>
      <section className="panel">
        <p>{l.date} {l.time} · {l.seat} · {listingStatus(l)}</p>
        <p>등록가 {money(l.price)} · 수수료 및 재발급비 {money(total - l.price)}</p>
        <h2>인수 총액 {money(total)}</h2>
        {l.transferOrderId && <p>양도 주문 번호 {l.transferOrderId}</p>}
        <p>마감 {(l.end || l.date + 'T' + l.time).replace('T', ' ')}</p>
        {l.mine || !isOpen(l) ? (
          <Link to="/transfer/history">내 양도 내역</Link>
        ) : !user ? (
          <Link className="primary" to={'/login?next=/transfer/' + id}>
            로그인 후 구매
          </Link>
        ) : blocked ? (
          <p>양도가 제한된 회원입니다.</p>
        ) : paying ? (
          <Link className="primary" to={paymentUrl}>결제 계속하기</Link>
        ) : (
          <form className="sl-form" onSubmit={order}>
            <label>
              <input type="checkbox" required />
              양도 조건과 총액, 인수 후 원예매 취소 제한을 확인했습니다.
            </label>
            <button className="primary">
              {designated ? '지정 양도 수락' : '구매 접수'}
              {total > 0 ? ' 후 결제 진행' : ' 후 바로 인수'}
            </button>
          </form>
        )}
      </section>
    </div>
  )
}
