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
  const total = t.transferred
    ? (t.transferAmount == null || t.transferFeeAmount == null ? null : t.transferAmount + t.transferFeeAmount)
    : t.faceAmount - t.discountAmount + t.bookingFeeAmount
  return <article className="mobile-pass">
    <div className="pass-head">
      <span className={'pass-state ' + t.status}>{states[t.status] ?? '상태 확인 필요'}</span>
      <h2>{t.performanceTitle}</h2>
      <p><CalendarDays size={16} aria-hidden />{time(t.startsAt)}</p>
      <p><MapPin size={16} aria-hidden />{t.venueName}</p>
    </div>
    <div className="pass-seat">
      <div><small>{t.gradeName}</small><strong>{seatName(t.seatLabel)}</strong></div>
      <div><small>{t.transferred ? '양도 구매금액' : '예매금액'}</small>
        <strong>{total == null ? '금액 미확인' : money(total)}</strong>
      </div>
    </div>
    {children}
    {detail ? <dl>
      <dt>티켓 번호</dt><dd>{t.ticketNo}</dd>
      <dt>정가</dt><dd>{money(t.faceAmount)}</dd>
      {t.transferred ? <>
        {total != null && <>
          <dt>양도 금액</dt><dd>{money(t.transferAmount)}</dd>
          <dt>구매 수수료</dt><dd>{money(t.transferFeeAmount)}</dd>
        </>}
        <dt>양도 내역</dt><dd><Link to={t.transferOrderId ? '/transfer/orders/' + t.transferOrderId : '/transfer/history'}>
          {t.transferOrderId ? '주문 #' + t.transferOrderId : '거래 내역 확인'}</Link></dd>
      </> : <>
        <dt>할인 금액</dt><dd>{money(t.discountAmount)}{t.proofRequired && " · 현장 증빙 필수 · 양도 불가"}</dd>
        <dt>예매 수수료</dt><dd>{money(t.bookingFeeAmount)}</dd>
      </>}
      <dt>발급 일시</dt><dd>{time(t.issuedAt)}</dd>
      {t.usedAt && <><dt>사용 일시</dt><dd>{time(t.usedAt)}</dd></>}
    </dl> : <Link className="primary" to={'/tickets/' + t.ticketId}
      aria-label={t.performanceTitle + ' ' + seatName(t.seatLabel) + ' 티켓 상세'}>티켓 상세</Link>}
  </article>
}

export function TicketNotice({ title, status, onRetry }) {
  const missing = status === 400 || status === 404
  const restricted = status === 403
  return <div className="page ticket-view ticket-notice">
    <h1><Ticket aria-hidden /> {title}</h1>
    <section className="panel">
      <div role="alert">
        <h2>{missing ? '보유 티켓 목록에 없는 티켓입니다' : restricted
          ? '티켓 이용이 제한되어 있습니다' : '티켓 정보를 불러오지 못했습니다'}</h2>
        <p>{missing ? '예매한 계정으로 로그인했는지 확인해 주세요. 양도가 완료된 티켓은 양도받은 분만 볼 수 있습니다.'
          : restricted ? '현재 계정의 티켓 이용 권한을 확인해 주세요.'
          : '일시적인 오류일 수 있습니다. 잠시 후 다시 시도해 주세요.'}</p>
      </div>
      <nav aria-label="티켓 조회 안내">
        {!missing && !restricted && onRetry && <button className="secondary" onClick={onRetry}>다시 조회</button>}
        {title !== '보유 티켓' && <Link className="secondary" to="/tickets">보유 티켓 전체</Link>}
        <Link className="secondary" to="/?view=reservations">내 예매</Link>
      </nav>
    </section>
  </div>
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
        setError(e.response?.status || 'network')
      }
    })
    return () => controller.abort()
  }, [id, retry])

  if (error) return <TicketNotice title={title} status={error}
    onRetry={() => { setError(''); setRetry(n => n + 1) }} />

  return <div className="page ticket-view">
    <h1><Ticket aria-hidden /> {title}</h1>
    {data ? children(data) : <p role="status">티켓을 확인하고 있습니다.</p>}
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
