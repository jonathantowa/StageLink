import { Link, useSearchParams } from 'react-router'
import { useData } from '../transfer/TransferUI'
import { formatPerformanceTime as time } from '../api/performanceApi'

export const reason = { USER_REQUEST: '예매 취소', SCHEDULE_CHANGE: '공연 일정 변경',
  PERFORMANCE_CANCELLED: '공연 취소', TRANSFER_FAILED: '양도 실패', ADMIN_REQUEST: '관리자 취소',
  PAYMENT_COMPENSATION: '결제 취소' }
export const state = { REQUESTED: '접수', PROCESSING: '처리 중', COMPLETED: '완료', FAILED: '실패', REJECTED: '반려' }

export default function CancellationList() {
  const [params] = useSearchParams()
  const id = params.get('reservation')
  const query = useData(id ? '/reservations/' + encodeURIComponent(id) + '/cancellations' : '/cancellations')
  return <main className="page sl-account">
    <h1>취소·환불 내역</h1>
    {id && <Link className="secondary" to="/cancellations">전체 내역 보기</Link>}
    <section className="panel">
      {query.error ? <p role="alert">{query.error} <button className="secondary" onClick={query.reload}>다시 확인</button></p>
        : !query.data ? <p>취소 내역을 확인하고 있습니다.</p>
        : !query.data.length ? <p>아직 취소한 티켓이 없습니다.</p> : query.data.map(row =>
          <Link key={row.cancellationId} className="sl-choice" to={'/cancellations/' + row.cancellationId}>
            <span>{reason[row.reasonCode] || '취소'} · {row.transferOrderId ? '양도 주문 #' + row.transferOrderId : '예매 #' + row.reservationId}
              <small>{time(row.createdAt)}</small></span>
            <b>{state[row.status] || '확인 필요'} ›</b>
          </Link>)}
    </section>
    <Link className="secondary" to="/?view=reservations">내 예매</Link>
  </main>
}
