import { nextId } from '../utils/demoId'
import { inPeriod } from '../utils/commonValidation'

// 시연 데이터에서 예매와 티켓의 현재 소유권을 구분한다.
export function seatsOf(booking) {
  return booking.seats?.length ? booking.seats : [booking.seat]
}

export function availableSeats(booking, listings) {
  if (!booking || booking.status !== '예약완료') return []
  return seatsOf(booking).filter(
    (seat) =>
      !booking.usedSeats?.includes(seat) &&
      !listings.some(
        (item) =>
          item.bookingId === booking.id &&
          item.seat === seat &&
          (item.status === '판매중' ||
            (!booking.ticketId && item.status === '거래완료')),
      ),
  )
}

export function isOpen(item) {
  return (
    item?.status === '판매중' &&
    inPeriod(null, item.end) &&
    inPeriod(null, item.date + 'T' + item.time)
  )
}

export function canView(item, user) {
  if (!item) return false
  if (user && [item.sellerId, item.buyerId, item.recipientId].includes(user.id))
    return true
  return isOpen(item) && !item.orderStatus && !item.recipientId && !item.designatedEmail
}

export function listingStatus(item) {
  if (item.status !== '판매중') return item.status
  if (!isOpen(item)) return '만료'
  if (item.orderStatus === 'PENDING_ACCEPTANCE') return '수락 대기'
  if (item.orderStatus === 'PENDING_PAYMENT') return '결제 대기'
  return '판매중'
}

export function seatPrice(booking, seat) {
  return (
    booking.seatPrices?.[seat] ??
    Math.floor(booking.amount / seatsOf(booking).length)
  )
}

export function createListing(booking, seat, price, recipient, policy) {
  return {
    id: nextId(),
    ticketId: booking.ticketId,
    bookingId: booking.id,
    showId: booking.showId,
    date: booking.date,
    time: booking.time,
    seat,
    price,
    count: booking.count || 0,
    sellerId: booking.memberId,
    status: '판매중',
    matchingType: recipient ? 'DESIGNATED' : 'PUBLIC',
    designatedEmail: recipient?.email || null,
    recipientId: recipient?.id || null,
    transferOrderId: recipient ? nextId() : null,
    orderStatus: recipient ? 'PENDING_ACCEPTANCE' : null,
    sellerFee: policy.sellerFee,
    total: price + policy.buyerFee + policy.reissue,
    end: policy.end,
  }
}
