import { entryCode, issuedTickets, ticketStatus } from './demoTickets'

export function verifyEntry(code, sessionId, bookings, listings) {
  const ticket = issuedTickets(bookings, listings).find(
    (t) => t.sessionId === sessionId && entryCode(t) === code.trim().toUpperCase(),
  )
  if (!ticket) return { error: '이 회차의 유효한 입장 코드가 아닙니다.' }
  const status = ticketStatus(ticket, ticket.seat, listings)
  if (status !== '입장 가능') return { error: '입장 불가 · ' + status }
  const booking = bookings.find((b) => b.id === ticket.id)
  return {
    updated: { ...booking, usedSeats: [...(booking.usedSeats || []), ticket.seat] },
    seat: ticket.seat,
  }
}
