import { ticketIdFor } from '../api/demoTickets'

export function canManageEntry(user, show) {
  return user?.role === '관리자' ||
    (user?.role === '주최자' && user.id === show.organizer)
}

export function entryHistory({ user, shows, bookings }) {
  const visible = new Map(
    shows.filter((s) => canManageEntry(user, s)).map((s) => [s.id, s.title]),
  )
  return bookings
    .filter((b) => visible.has(b.showId))
    .flatMap((b) => (b.entries || []).map((entry) => ({
      ...entry,
      title: visible.get(b.showId),
      date: b.date,
      time: b.time,
      ticketId: ticketIdFor(b, entry.seat),
      localTime: new Date(entry.usedAt).toLocaleString('ko-KR', {
        timeZone: 'Asia/Seoul',
      }),
    })))
    .sort((a, b) => b.usedAt.localeCompare(a.usedAt))
}
