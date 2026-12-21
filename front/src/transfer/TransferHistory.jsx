import { Link, useSearchParams } from 'react-router'
import { Page, OrderTicket, Listing, useData, stateName } from './TransferUI'
import { money } from '../utils/format'

function SellerListings({ rows, designated = false }) {
  if (!rows) return null
  const completed = rows.filter(row => row.status === 'CLOSED')
  const active = rows.filter(row => ['OPEN', 'LOCKED'].includes(row.status))
  const card = row => <Listing mine key={row.listingId} row={row}>
    <Link className="secondary" to={'/transfer/' + row.listingId + (designated ? '?mode=designated' : '')}>상세 보기</Link>
  </Listing>
  return <>
    <h2>{designated ? '보낸 요청' : '판매 진행 중'} · {active.length}건</h2>
    {active.length ? active.map(card) : <p className="panel tx-request-empty">
      {designated ? '진행 중인 지정 양도 요청이 없습니다.' : '현재 양도 중인 티켓이 없습니다.'}
    </p>}
    {!designated && completed.length > 0 && <>
      <h2>판매 완료 · {completed.length}건</h2>
      {completed.map(card)}
    </>}
  </>
}

const ended = row => ['DECLINED', 'CANCELLED', 'EXPIRED', 'FAILED'].includes(row.status)

function HistoryTabs({ orders, mine }) {
  const [params, setParams] = useSearchParams()
  const tab = ['sales', 'ended'].includes(params.get('tab')) ? params.get('tab') : 'purchases'
  // 수락 전 지정 요청은 지정 양도 메뉴에서만 관리한다.
  const purchases = orders.data?.filter(o => !ended(o) && o.status !== 'PENDING_ACCEPTANCE')
  const sales = mine.data?.filter(row => !ended(row))
  const closedOrders = orders.data?.filter(ended)
  const closedListings = mine.data?.filter(ended)
  const tabs = [
    ['purchases', '구매 내역', purchases?.length],
    ['sales', '판매 내역', sales?.length],
    ['ended', '취소·만료', closedOrders && closedListings && closedOrders.length + closedListings.length],
  ]
  const query = tab === 'purchases' ? orders : tab === 'sales' ? mine : orders.error || !orders.data ? orders : mine

  return <Page title="양도 거래 내역">
    <div className="bk tx-history-tabs">
      <div className="bk-tabs" role="group" aria-label="거래 내역 구분">
        {tabs.map(([key, title, count]) =>
          <button type="button" key={key} aria-pressed={tab === key}
            onClick={() => setParams({tab:key}, {replace:true})}>
            {title}{count != null && <span> ({count})</span>}
          </button>)}
      </div>
    </div>
    {query.error ? <p className="panel" role="alert">{query.error} <button className="secondary" onClick={query.reload}>다시 확인</button></p>
      : !query.data ? <p role="status">내역을 확인하고 있습니다.</p>
      : tab === 'sales' ? <SellerListings rows={sales}/>
      : tab === 'purchases' ? <>
        {purchases.map(o => <Link className="panel tx-listing tx-history" key={o.transferOrderId} to={'/transfer/orders/'+o.transferOrderId}>
          <OrderTicket listing={o.listing}><span className="tx-tag">{stateName[o.status]} · 주문 #{o.transferOrderId}</span></OrderTicket>
          <b>{money(o.totalAmount)} ›</b>
        </Link>)}
        {!purchases.length && <p className="panel tx-request-empty">구매 내역이 없습니다.</p>}
      </> : <>
        {closedOrders.map(o => <Link className="panel tx-listing tx-history" key={'order'+o.transferOrderId} to={'/transfer/orders/'+o.transferOrderId}>
          <OrderTicket listing={o.listing}><span className="tx-tag">구매 · {stateName[o.status]} · 주문 #{o.transferOrderId}</span></OrderTicket>
          <b>{o.status === 'DECLINED' ? '거절 완료 · 결제 없음' : '상세 보기'} ›</b>
        </Link>)}
        {closedListings.map(row => <Link className="panel tx-listing tx-history" key={'listing'+row.listingId} to={'/transfer/'+row.listingId}>
          <OrderTicket listing={row}><span className="tx-tag tx-sale-tag">판매 · {row.matchingType === 'DESIGNATED' ? '지정 양도' : '일반 양도'} · {stateName[row.status]}</span></OrderTicket>
          <b>등록 #{row.listingId} ›</b>
        </Link>)}
        {!closedOrders.length && !closedListings.length && <p className="panel tx-request-empty">취소·만료된 거래가 없습니다.</p>}
      </>}
  </Page>
}

export default function TransferHistory() {
  const [params] = useSearchParams()
  const designated = params.get('mode') === 'designated'
  const mine = useData('/transfers/me/listings')
  const received = useData(designated ? '/transfers/me/designated' : null)
  const orders = useData(designated ? null : '/transfers/me/orders')
  const invitations = received.data?.filter(t => t.status === 'OPEN' && t.transferOrderId)
  if (designated) {
    const sent = mine.data?.filter(t => t.matchingType === 'DESIGNATED')
    return <Page title="지정 양도" query={received}>
      <div className="tx-actions">
        <p>받는 회원의 아이디를 지정합니다. 양도 금액은 실구매가로 고정됩니다.</p>
        <Link className="primary" to="/transfer/new?mode=designated">지정 양도 등록</Link>
      </div>
      <div className="tx-actions">
        <h2>받은 요청</h2>
        <Link className="secondary" to="/member/notifications/transfers">양도 알림</Link>
      </div>
      {invitations?.map(row => <Listing key={row.listingId} row={row}>
        <Link className="primary" to={'/transfer/'+row.listingId+'?mode=designated'}>수락 또는 거절</Link>
      </Listing>)}
      {invitations?.length === 0 && <p className="panel tx-request-empty">수락을 기다리는 요청이 없습니다.</p>}
      {mine.error ? <p className="panel" role="alert">보낸 요청을 불러오지 못했습니다. <button className="secondary" onClick={mine.reload}>다시 조회</button></p>
        : !sent ? <p role="status">보낸 요청을 확인하고 있습니다.</p>
        : <SellerListings rows={sent} designated/>}
    </Page>
  }
  return <HistoryTabs orders={orders} mine={mine}/>
}
