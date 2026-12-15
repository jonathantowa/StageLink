import { bookedSeats } from './reservationApi'

// 시연용 식별자. 서버 연동 후에는 결제 응답의 ticketIds를 사용한다.
export function ticketIdFor(booking, seat) {
  return booking.id + String(bookedSeats(booking).indexOf(seat) + 1)
}

export function ticketUrl(booking, seat) {
  return '/tickets/' + ticketIdFor(booking, seat)
}

// 원예매를 유지하고 완료된 거래만 좌석별 소유권에 반영한다.
export function issuedTickets(bookings, listings) {
  return bookings.filter((b) => b.status === '예약완료').flatMap((b) =>
    bookedSeats(b).map((seat) => {
      const ticketId = ticketIdFor(b, seat)
      const transfers = listings.filter(
        (l) => l.ticketId === ticketId && l.status === '거래완료',
      )
      const latest = transfers.reduce(
        (last, l) => !last || l.count > last.count ? l : last, null,
      )
      const amount = b.seatPrices?.[seat] ?? b.amount
      return {
        id: b.id,
        ticketId,
        showId: b.showId,
        sessionId: b.sessionId,
        date: b.date,
        time: b.time,
        seat,
        seats: [seat],
        amount,
        status: b.status,
        memberId: latest?.buyerId ?? b.memberId,
        transferred: !!latest,
        count: transfers.length,
        codeVersion: String(1 + transfers.length),
        usedSeats: b.usedSeats?.includes(seat) ? [seat] : [],
      }
    }),
  )
}

export function ticketStatus(b, seat, listings) {
  if (b.status !== '예약완료') return b.status
  const id = b.ticketId ?? ticketIdFor(b, seat)
  const matches = listings.filter((l) => l.ticketId === id)
  if (!b.ticketId && matches.some((l) => l.status === '거래완료')) return '양도완료'
  if (b.usedSeats?.includes(seat)) return '입장완료'
  if (matches.some((l) => l.status === '판매중')) return '양도 진행 중'
  return '입장 가능'
}

// 이 문자열은 시연용이다. 실제 코드는 소유자 전용 API 응답으로 대체한다.
export function entryCode(ticket) {
  return 'SL-' + ticket.ticketId + '-' + ticket.codeVersion
}
