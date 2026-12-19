import { Link, useParams } from 'react-router'
import { Checkout, Page, useData } from './TransferUI'
export default function TransferOrderDetail() {
  const {id} = useParams()
  const q = useData('/transfers/orders/' + id)
  const o = q.data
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
