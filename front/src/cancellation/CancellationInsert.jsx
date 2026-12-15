import { useState } from 'react'
import { Link, useNavigate, useParams } from 'react-router'
import { refundAmount, cancellationReason } from '../api/cancellationApi'
import { money } from '../utils/format'
import ConfirmDialog from '../common/ConfirmDialog'
import Alert from '../common/Alert'
export default function CancellationInsert({
  bookings,
  setBookings,
  listings,
  shows,
}) {
  const { id } = useParams(),
    go = useNavigate(),
    [reason, set] = useState(''),
    [open, ask] = useState(false)
  const b = bookings.find((x) => x.id === id)
  if (!b) return <Link to="/reservations">내 예매</Link>
  const error = cancellationReason(b, listings),
    refund = error || !b.amount ? 0 : refundAmount(b)
  function cancel() {
    ask(false)
    if (!reason || cancellationReason(b, listings)) return
    const cancelledAt = new Date().toISOString()
    setBookings(
      bookings.map((x) =>
        x.id === id ? { ...x, status: '취소완료', refund, reason, cancelledAt } : x,
      ),
    )
    go('/cancellations/' + id, { replace: true })
  }
  return (
    <div className="page">
      <h1>전체 취소 및 환불</h1>
      <section className="panel">
        <h2>{shows.find((s) => s.id === b.showId)?.title}</h2>
        <p>
          {b.date} {b.time} · {b.seat}
        </p>
        <Alert>{error}</Alert>
        {!error && (
          <form
            onSubmit={(e) => {
              e.preventDefault()
              ask(true)
            }}
          >
            <p>
              결제 {money(b.amount)} · 수수료 {money(b.amount - refund)}
            </p>
            <h2>예상 환불액 {money(refund)}</h2>
            <p>
              {refund ? '결제 수단으로 모의 환불됩니다.' : '무료 예매는 환불 절차가 없습니다.'}
              {' '}모든 좌석의 입장 코드가 무효화됩니다.
            </p>
            <label>
              취소 사유{' '}
              <select
                required
                value={reason}
                onChange={(e) => set(e.target.value)}
              >
                <option value="">선택하세요</option>
                <option>일정 변경</option>
                <option>예매 정보 변경</option>
                <option>기타</option>
              </select>
            </label>
            <div className="row-actions">
              <button className="primary">전체 취소</button>
              <Link className="secondary" to={'/reservations/' + id}>예매 상세</Link>
            </div>
          </form>
        )}
        <Link to="/reservations">예매 내역</Link>
      </section>
      {open && !error && (
        <ConfirmDialog
          label="전체 취소 확정"
          onClose={() => ask(false)}
          onConfirm={cancel}
        >
          {b.seat} 모두 취소하시겠습니까?
          {refund > 0 && <span> 모의 환불액 {money(refund)}</span>}
        </ConfirmDialog>
      )}
    </div>
  )
}
