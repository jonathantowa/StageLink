import { Link, useParams } from 'react-router'
import { useData } from '../transfer/TransferUI'
import { formatPerformanceTime as time } from '../api/performanceApi'
import { money } from '../utils/format'
import { reason, state } from './CancellationList'

export default function CancellationDetail() {
  const { id } = useParams()
  const history = useData('/cancellations')
  const row = history.data?.find(c => c.cancellationId === id)
  const items = useData(row ? '/cancellations/' + id + '/items' : null)
  const refunds = useData(row ? '/cancellations/' + id + '/refunds' : null)
  const failed = [history, items, refunds].find(q => q.error)

  return <main className="page sl-account">
    <h1>취소·환불 상세</h1>
    <section className="panel">
      {failed ? <p role="alert">{failed.error} <button className="secondary" onClick={failed.reload}>다시 확인</button></p>
        : history.data && !row ? <p>조회할 수 없는 취소 내역입니다.</p>
        : !items.data || !refunds.data ? <p>환불 정보를 확인하고 있습니다.</p> : <>
          <h2>{reason[row.reasonCode] || '취소'} · {state[row.status] || '확인 필요'}</h2>
          <p>{time(row.createdAt)} · 취소 번호 {row.cancellationNo}</p>
          {row.reasonDetail && <p>{row.reasonDetail}</p>}
          {items.data.map((item, i) => <div className="sl-choice" key={item.cancellationItemId}>
            <span>티켓 {i + 1}<small>환불 기준액 {money(item.refundableBaseAmount)}</small></span>
            <span>취소 수수료 {money(item.cancelFeeAmount)}</span>
          </div>)}
          <div className="sl-amount">모의 환불 완료액
            <b>{money(refunds.data.reduce((sum,r) => sum + (r.status === 'COMPLETED' ? r.amount : 0), 0))}</b>
          </div>
          {refunds.data.map(r => <p key={r.refundId}>환불 {state[r.status] || '확인 필요'} · {money(r.amount)}</p>)}
          <Link className="secondary" to={row.transferOrderId ? '/transfer/orders/' + row.transferOrderId :
            '/?view=reservations&reservation=' + row.reservationId}>{row.transferOrderId ? '양도 주문 보기' : '예매 상세 보기'}</Link>
        </>}
    </section>
    <Link className="secondary" to="/cancellations">전체 취소 내역</Link>
  </main>
}
