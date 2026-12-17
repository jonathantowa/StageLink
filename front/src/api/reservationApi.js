import { nextId } from '../utils/demoId'
import api from './axiosInstance'
import { timestamp } from '../utils/commonValidation'

// 시연 시간입니다. API 연동 시 서버의 holdExpiresAt과 serverNow를 사용합니다.
const demoHoldMs = 5 * 60 * 1000

export function seatGrid(venue) {
  return Array.from({ length: venue.rows }, (_, r) =>
    Array.from(
      { length: venue.cols },
      (_, c) => String.fromCharCode(65 + r) + '열 ' + (c + 1) + '번',
    ),
  ).flat()
}
export const bookedSeats = (b) => (b.seats?.length ? b.seats : [b.seat])
export const expired = (b, now = Date.now()) =>
  b.status === '선점만료' ||
  (b.status === '결제대기' && Date.parse(b.holdExpiresAt) <= now)

export function expireHolds(rows) {
  const now = Date.now()
  const due = (b) => b.status === '결제대기' && expired(b, now)
  return rows.some(due)
    ? rows.map((b) => due(b) ? { ...b, status: '선점만료' } : b)
    : rows
}

function sameSession(b, showId, t) {
  return b.showId === showId &&
    (b.sessionId ? b.sessionId === t.id : b.date + 'T' + b.time === t.start)
}

export function occupiedSeats(bookings, showId, session) {
  const taken = new Map()
  for (const b of bookings) {
    if (!sameSession(b, showId, session) || b.status === '취소완료' || expired(b)) continue
    const label = b.status === '결제대기' ? '선점 중' : '판매 완료'
    for (const seat of bookedSeats(b)) taken.set(seat, label)
  }
  return taken
}
const sessionPath = id => '/reservations/sessions/' + encodeURIComponent(id)

export async function venueSeats(id, signal) {
  return (await api.get('/performances/' + encodeURIComponent(id) + '/venue/seats', { signal })).data
}

export async function captchaStatus(id, signal) {
  return (await api.get(sessionPath(id) + '/captcha/status', { signal })).data
}

export async function captchaImage(id, refresh, signal) {
  const { data, headers } = await api.post(sessionPath(id) + '/captcha/' + (refresh ? 'refresh' : 'image'),
    null, { responseType: 'blob', signal })
  const challengeId = headers['x-captcha-id']
  if (!challengeId || !data.type.startsWith('image/png')) throw new Error('보안문자 발급 실패')
  return { challengeId, url: URL.createObjectURL(data) }
}

export async function verifyCaptcha(id, challengeId, answer, signal) {
  return (await api.post(sessionPath(id) + '/captcha/verify', { challengeId, answer }, { signal })).data
}

export async function holdSeats(id, request) {
  return (await api.post(sessionPath(id) + '/hold', request)).data
}

export async function sessionSeats(id, signal) {
  const { data } = await api.get('/reservations/sessions/' + encodeURIComponent(id) + '/seats', { signal })
  return data.map(a => ({
    ...a,
    label: a.sectionName === '자유입장' ? '입장권 ' + a.seatNumber :
      a.floorLabel + '층 ' + a.sectionName + '구역 ' + a.rowLabel + '열 ' + a.seatNumber + '번',
  }))
}

export const seatPrice = (session, seat) => session.inventory
  ? session.inventory.get(seat).baseAmount
  : seat.charCodeAt(0) - 65 < session.topRows ? session.topPrice : session.price
export function discounted(price, rule) {
  if (!rule) return price
  return Math.max(
    0,
    price -
      (rule.type === 'RATE'
        ? Math.round((price * rule.value) / 100)
        : rule.value),
  )
}

export function makeHold(show, session, memberId, seats, rule) {
  const [date, time] = session.start.split('T')
  const seatPrices = Object.fromEntries(
    seats.map((seat) => [seat, discounted(seatPrice(session, seat), rule)]),
  )
  const now = Date.now()
  const deadline = Math.min(now + demoHoldMs, timestamp(session.close || session.start))
  return {
    id: nextId(),
    memberId,
    showId: show.id,
    sessionId: session.id,
    date,
    time,
    seats,
    seat: seats.join(', '),
    amount: Object.values(seatPrices).reduce((a, b) => a + b, 0),
    seatPrices,
    status: '결제대기',
    discount: rule?.name,
    cancelAt: session.cancel,
    policy: show.policy,
    createdAt: new Date(now).toISOString(),
    holdExpiresAt: new Date(deadline).toISOString(),
  }
}
export function remaining(t, id, bookings, memberId) {
  const count = bookings
    .filter(
      (b) =>
        b.memberId === memberId &&
        !b.transferred &&
        sameSession(b, id, t) &&
        b.status !== '취소완료' &&
        !expired(b),
    )
    .reduce((n, b) => n + bookedSeats(b).length, 0)
  return Math.max(0, Math.min(2, t.limit - count))
}
