import { Link, useSearchParams } from 'react-router'
import { Page, OrderTicket, Listing, useData, stateName } from './TransferUI'
import { money } from '../utils/format'

export default function TransferHistory() {
  const [params] = useSearchParams()
  const designated = params.get('mode') === 'designated'
  const mine = useData('/transfers/me/listings')
  const received = useData('/transfers/me/designated')
  const orders = useData(designated ? null : '/transfers/me/orders')
  const invitations = received.data?.filter(t => t.status === 'OPEN' && t.transferOrderId)
  if (designated) {
    const sent = mine.data?.filter(t => t.matchingType === 'DESIGNATED')
    return <Page title="지정 양도" query={received}>
      <div className="tx-actions">
        <p>받는 회원의 아이디를 지정합니다. 양도 금액은 실구매가로 고정됩니다.</p>
        <Link className="primary" to="/transfer/new?mode=designated">지정 양도 등록</Link>
      </div>
      <h2>받은 요청</h2>
      {invitations?.map(row => <Listing key={row.listingId} row={row}>
        <Link className="primary" to={'/transfer/'+row.listingId+'?mode=designated'}>수락 또는 거절</Link>
      </Listing>)}
      {!invitations?.length && <p>수락을 기다리는 요청이 없습니다.</p>}
      <h2>보낸 요청</h2>
      {mine.error && <p role="alert">{mine.error}</p>}
      {sent?.map(row => <Listing mine key={row.listingId} row={row}>
        <Link className="secondary" to={'/transfer/'+row.listingId+'?mode=designated'}>상세 보기</Link>
      </Listing>)}
      {sent?.length === 0 && <p>보낸 요청이 없습니다.</p>}
    </Page>
  }
  return <Page title="양도 거래 내역">
    {[mine, received, orders].map((q,i) => q.error && <p key={i} role="alert">{q.error}</p>)}
    {invitations?.length > 0 && <h2>받은 지정 양도</h2>}
    {invitations?.map(row => <Listing key={row.listingId} row={row}><Link className="primary" to={'/transfer/'+row.listingId}>수락 또는 거절</Link></Listing>)}
    <h2>구매 내역</h2>
    {orders.data?.map(o => <Link className="panel tx-listing tx-history" key={o.transferOrderId} to={'/transfer/orders/'+o.transferOrderId}>
      <OrderTicket listing={o.listing}><span className="tx-tag">{stateName[o.status]} · 주문 #{o.transferOrderId}</span></OrderTicket><b>{money(o.totalAmount)} ›</b></Link>)}
    {orders.data?.length === 0 && <p>구매 내역이 없습니다.</p>}
    <h2>등록한 티켓</h2>
    {mine.data?.map(row => <Listing mine key={row.listingId} row={row}><Link className="secondary" to={'/transfer/'+row.listingId}>상세 보기</Link></Listing>)}
    {mine.data?.length === 0 && <p>등록한 티켓이 없습니다.</p>}
  </Page>
}
