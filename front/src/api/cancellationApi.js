import { bookedSeats } from './reservationApi'
import { ticketStatus } from './demoTickets'
import { today, timestamp } from '../utils/commonValidation'
// 시연 전용 초기값. 운영 정책은 서버에서 조회합니다.
export const samplePolicy = {
  rules: [{ days: 0, type: 'RATE', value: 10 }],
  discounts: [],
  free: true,
  paid: true,
  designated: true,
  sellerFee: 0,
  buyerFee: 0,
  reissue: 0,
  count: 1,
}
export function refundAmount(b) {
  if (b.refund != null) return b.refund
  const policy = b.policy || samplePolicy
  const days = Math.max(
    0,
    Math.round((Date.parse(b.date) - Date.parse(today())) / 86400000),
  )
  if (
    policy.sameDay &&
    b.createdAt &&
    new Date(b.createdAt).toLocaleDateString('sv-SE', {
      timeZone: 'Asia/Seoul',
    }) === today()
  )
    return b.amount
  const r = policy.rules.find((x) => x.days <= days)
  const fee =
    r.type === 'RATE' ? Math.round((b.amount * r.value) / 100) : r.value
  return Math.max(0, b.amount - fee)
}
export function cancellationReason(b, listings) {
  if (b.transferred) return '양도받은 티켓은 원예매 취소 대상에서 제외됩니다.'
  if (b.status !== '예약완료') return b.status + ' 상태의 예매입니다.'
  if (Date.now() >= timestamp(b.cancelAt || b.date + 'T' + b.time))
    return '취소 가능 시간이 지났습니다.'
  if (
    bookedSeats(b).some(
      (seat) => ticketStatus(b, seat, listings) !== '입장 가능',
    )
  )
    return '입장했거나 양도 중인 티켓, 양도가 끝난 티켓이 있으면 전체 취소할 수 없습니다.'
  if (b.amount > 0 && !refundAmount(b)) return '환불 가능 금액이 없습니다.'
  return ''
}
