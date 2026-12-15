import { useSearchParams, Link } from 'react-router'
import { money } from '../utils/format'
import {
  refundAmount,
  cancellationReason,
  samplePolicy,
} from '../api/cancellationApi'
import { availableSeats, seatPrice } from '../api/transferApi'
import { transferError } from '../utils/transferValidation'
export default function AiAnalysis({ user, shows, bookings, listings }) {
  const [p, change] = useSearchParams(),
    b = bookings.find((x) => x.id === p.get('booking')) || bookings[0]
  if (!b)
    return (
      <div className="page">
        <h1>AI 취소·양도 비교</h1>
        <section className="compare">
          <h2>취소 환불액과 양도 수령액을 비교하세요</h2>
          <p>
            예매를 선택하면 전체 취소 수수료와 좌석별 양도 조건을 확인할 수
            있습니다.
          </p>
          <Link
            className="primary"
            to={user ? '/performances' : '/login?next=/ai'}
          >
            {user ? '공연 찾기' : '로그인하고 비교하기'}
          </Link>
        </section>
      </div>
    )
  const policy = shows.find((s) => s.id === b.showId)?.policy || samplePolicy
  const seats = availableSeats(b, listings),
    seat = seats.includes(p.get('seat')) ? p.get('seat') : seats[0]
  const reason = cancellationReason(b, listings),
    blocked = transferError(b, policy, user)
  const cap = seat && policy.paid ? seatPrice(b, seat) : 0,
    refund = refundAmount(b),
    net = cap - policy.sellerFee
  const warning =
    blocked ||
    (!seat || net < 0 || (!cap && !policy.free)
      ? '양도 가능한 좌석이 없습니다.'
      : '')
  return (
    <div className="page">
      <h1>AI 취소·양도 비교</h1>
      <p>
        시연용 정책을 적용한 금액입니다. 양도 성사 확률은 모델 연결 후
        제공됩니다.
      </p>
      <div className="row-actions">
        <select
          aria-label="예매 선택"
          value={b.id}
          onChange={(e) => change({ booking: e.target.value })}
        >
          {bookings.map((x) => (
            <option key={x.id} value={x.id}>
              {shows.find((s) => s.id === x.showId)?.title} · {x.date} ·{' '}
              {x.seat}
            </option>
          ))}
        </select>
        {seats.length > 0 && (
          <select
            aria-label="양도 좌석"
            value={seat}
            onChange={(e) => change({ booking: b.id, seat: e.target.value })}
          >
            {seats.map((a) => (
              <option key={a}>{a}</option>
            ))}
          </select>
        )}
      </div>
      <div className="duo">
        <section className="panel">
          <p>예매 전체 취소</p>
          {reason || (
            <>
              <strong>{money(refund)} 환불</strong>
              <p>취소 수수료 {money(b.amount - refund)}</p>
              <Link className="secondary" to={'/cancel/' + b.id}>
                취소 조건 확인
              </Link>
            </>
          )}
        </section>
        <section className="panel">
          <p>티켓 한 장 양도 · {seat}</p>
          {warning || (
            <>
              <strong>최대 {money(net)} 수령</strong>
              <p>
                상한가 {money(cap)} · 판매 수수료 {money(policy.sellerFee)}
              </p>
              <Link
                className="primary"
                to={
                  '/transfer/new?' +
                  new URLSearchParams({ booking: b.id, seat })
                }
              >
                양도 등록
              </Link>
            </>
          )}
        </section>
      </div>
      <section className="compare">
        <h2>선택 전에 확인해 주세요</h2>
        {!reason && !warning && (b.seats?.length || 1) === 1
          ? '상한가에 성사되면 취소 대비 차액은 ' +
            money(net - refund) +
            '입니다.'
          : '취소는 예매 전체, 양도는 좌석 한 장 기준입니다.'}{' '}
        양도가 성사되지 않으면 취소 기한이 지나거나 수수료가 달라질 수 있습니다.
      </section>
    </div>
  )
}
