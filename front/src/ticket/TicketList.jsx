import { useEffect, useState } from 'react'
import { Link, useSearchParams } from 'react-router'
import { CalendarDays, MapPin, Ticket } from 'lucide-react'
import { selectTicket, selectTickets } from '../api/ticketApi'
import { formatPerformanceTime } from '../api/performanceApi'
import { money } from '../utils/format'
import './Tickets.css'

const states = { ACTIVE: '유효', LOCKED: '잠금', USED: '사용 완료', VOID: '무효' }
export const time = value => formatPerformanceTime(value.replace(/Z?$/, 'Z'))

export function seatName(label) {
  if (!label || label.includes('자유입장')) return '자유입장'
  return label.replace(/^(\d+) (.+?) (\d+) (\d+)$/, '$1층 $2구역 $3열 $4번')
}

export function TicketCard({ ticket: t, detail = false, children }) {
  const total = t.faceAmount - t.discountAmount + t.bookingFeeAmount
  return <article className="mobile-pass">
    <div className="pass-head">
      <span className={'pass-state ' + t.status}>{states[t.status] ?? '상태 확인 필요'}</span>
      <h2>{t.performanceTitle}</h2>
      <p><CalendarDays size={16} aria-hidden />{time(t.startsAt)}</p>
      <p><MapPin size={16} aria-hidden />{t.venueName}</p>
    </div>
    <div className="pass-seat">
      <div><small>{t.gradeName}</small><strong>{seatName(t.seatLabel)}</strong></div>
      <strong>{money(total)}</strong>
    </div>
    {children}
    {detail ? <dl>
      <dt>티켓 번호</dt><dd>{t.ticketNo}</dd>
      <dt>정가</dt><dd>{money(t.faceAmount)}</dd>
      <dt>할인 금액</dt><dd>{money(t.discountAmount)}</dd>
      <dt>예매 수수료</dt><dd>{money(t.bookingFeeAmount)}</dd>
      <dt>발급 일시</dt><dd>{time(t.issuedAt)}</dd>
      {t.usedAt && <><dt>사용 일시</dt><dd>{time(t.usedAt)}</dd></>}
    </dl> : <Link className="primary" to={'/tickets/' + t.ticketId}
      aria-label={t.performanceTitle + ' ' + seatName(t.seatLabel) + ' 티켓 상세'}>티켓 상세</Link>}
  </article>
}

export function TicketView({ id, title, children }) {
  const [data, setData] = useState(null)
  const [error, setError] = useState('')
  const [retry, setRetry] = useState(0)
  useEffect(() => {
    const controller = new AbortController()
    const { signal } = controller
    // StrictMode에서 바로 정리되는 첫 effect는 요청을 보내지 않는다.
    queueMicrotask(async () => {
      if (signal.aborted) return
      try {
        const result = await (id ? selectTicket(id, signal) : selectTickets(signal))
        if (!signal.aborted) setData(result)
      } catch (e) {
        if (signal.aborted) return
        const status = e.response?.status
        if (status === 403) setError('현재 회원 상태에서는 티켓을 이용할 수 없습니다.')
        else if (status === 400 || status === 404) setError('조회할 수 없는 티켓입니다.')
        else setError('티켓을 불러오지 못했습니다.')
      }
    })
    return () => controller.abort()
  }, [id, retry])

  return <div className="page ticket-view">
    <h1><Ticket aria-hidden /> {title}</h1>
    {error ? <div className="panel" role="alert"><p>{error}</p>
      <button className="secondary" onClick={() => { setError(''); setRetry(n => n + 1) }}>다시 조회</button>
    </div> : data ? children(data) : <p role="status">티켓을 확인하고 있습니다.</p>}
    <nav className="order-actions">
      {title !== '보유 티켓' && <Link className="secondary" to="/tickets">보유 티켓 전체</Link>}
      <Link className="secondary" to="/?view=reservations">내 예매</Link>
    </nav>
  </div>
}

export default function TicketList() {
  const [params] = useSearchParams()
  const reservation = params.get('reservation')
  return <TicketView title={reservation ? '예매한 티켓' : '보유 티켓'}>{tickets => {
    const rows = reservation ? tickets.filter(t => t.reservationId === reservation) : tickets
    if (!rows.length) return <div className="panel">{reservation
      ? '이 예매에서 현재 보유 중인 티켓이 없습니다. 결제 직후라면 잠시 후 다시 확인해 주세요.'
      : '현재 보유한 티켓이 없습니다.'}</div>
    return <div className="pass-grid">{rows.map(t => <TicketCard key={t.ticketId} ticket={t} />)}</div>
  }}</TicketView>
}
