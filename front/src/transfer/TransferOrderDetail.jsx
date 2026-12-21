import { useEffect, useRef } from 'react'
import { Link, useParams } from 'react-router'
import { OrderTicket, Checkout, Page, useData } from './TransferUI'
export default function TransferOrderDetail() {
  const {id} = useParams()
  const q = useData('/transfers/orders/' + id)
  const o = q.data
  const attempts = useRef(0)
  useEffect(() => { attempts.current = 0 }, [id])
  // 결제 이후 소유권 이전이 처리되는 동안 주문만 재조회한다.
  useEffect(() => {
    if (o?.status !== 'PAID' || attempts.current >= 6) return
    const timer = setTimeout(() => {
      attempts.current++
      q.reload()
    }, 3000)
    return () => clearTimeout(timer)
  }, [o, q.reload])
  if (o?.status === 'DECLINED') return <Page title="지정 양도 거절 완료" query={q}>
    <section className="panel tx-checkout">
      <div><OrderTicket listing={o.listing}><span className="tx-tag">요청 거절</span></OrderTicket>
        <small>양도 주문 #{o.transferOrderId}</small>
      </div>
      <div className="tx-form">
        <strong role="status">지정 양도 요청을 거절했습니다.</strong>
        <p>결제된 금액은 없습니다. 티켓과 입장 권리는 보낸 분에게 그대로 남습니다.</p>
        <Link className="primary" to="/transfer/history?mode=designated">지정 양도 내역 보기</Link>
        <Link className="secondary" to="/transfer/history?tab=ended">취소·만료 내역 보기</Link>
      </div>
    </section>
  </Page>
  return <Page title="양도 주문 상세" query={q}>
    {o && <Checkout query={q}>
      {o.status === 'PENDING_ACCEPTANCE' && <Link className="primary" to={'/transfer/' + o.listingId}>지정 양도 확인</Link>}
      {o.status === 'PENDING_PAYMENT' &&
        <Link className="primary" to={'/transfer/' + id + '/payment'}>결제하기</Link>}
      {o.status === 'PAID' && <button className="secondary" onClick={q.reload}>이전 결과 확인</button>}
      {o.status === 'COMPLETED' && <Link className="primary" to="/tickets">받은 티켓 확인</Link>}
    </Checkout>}
  </Page>
}
