import { Link } from 'react-router'
import { Page, stateName, useData } from '../transfer/TransferUI'
import { money } from '../utils/format'
import { formatPerformanceTime } from '../api/performanceApi'

export default function SettlementList() {
  const query = useData('/settlements')
  const account = useData("/settlements/account")
  const sales = '/transfer/history?tab=sales'
  return <Page title="판매대금 정산" query={query}>
    {account.data?.mode === 'TEST' && <p>개발 환경의 모의 지급 내역입니다. 실제 이체는 발생하지 않습니다.</p>}
    {query.data?.length > 0 && <>
      <div className="tx-settlement-summary">
        {['PENDING','PROCESSING','PAID','HELD'].map(status => {
          const rows = query.data.filter(s => s.status === status)
          return <div className="panel" key={status}>
            <span>{status === 'PAID' ? '지급 완료' : stateName[status]} · {rows.length}건</span>
            <strong>{money(rows.reduce((sum, row) => sum + row.netAmount, 0))}</strong>
          </div>
        })}
      </div>
      <div className="tx-actions">
        <Link className="secondary" to={sales}>판매 내역 확인</Link>
        <button className="secondary" onClick={query.reload}>정산 상태 새로고침</button>
      </div>
    </>}
    {query.data?.map(s => <section className="panel tx-listing" key={s.settlementId}>
      <div><span className="tx-tag">{s.status === 'PAID' ? '지급 완료' : stateName[s.status] || '상태 확인 필요'}</span>
        <h2>양도 주문 #{s.transferOrderId}</h2><p>{s.paidAt ? '지급 완료' : '지급 기준'} {formatPerformanceTime(s.paidAt || s.payableAt)}</p>
        {s.holdReason && <p>{s.holdReason}</p>}</div><div className="tx-price"><small>판매자 수령액</small><b>{money(s.netAmount)}</b></div>
    </section>)}
    {!query.data?.length && <section className="panel tx-checkout">
      <div><span className="tx-tag">판매대금</span><h2>아직 정산 내역이 없습니다.</h2>
        <p>유료 양도가 완료되면 지급 상태와 수령액을 확인할 수 있습니다.</p></div>
      <div className="tx-form"><Link className="secondary" to="/settlements/account">계좌 관리</Link>
        <Link className="primary" to={sales}>판매 내역 확인</Link></div>
    </section>}
  </Page>
}
