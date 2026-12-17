import { useEffect, useMemo, useState } from 'react'
import { Link, useSearchParams } from 'react-router'
import { selectReservation, selectReservations } from '../api/reservationApi'
import { formatPerformanceTime } from '../api/performanceApi'
import { money } from '../utils/format'
import './ReservationOrder.css'

const labels = {
  PENDING: '결제 대기', CONFIRMED: '예매 확정', EXPIRED: '선점 만료',
  CANCELLED: '취소 완료', PARTIALLY_CANCELLED: '부분 취소', VALID: '유효',
}

// LocalDateTime에는 시간대가 없으므로 서버의 UTC 기준으로 해석한다.
const utc = value => /(?:Z|[+-]\d\d:\d\d)$/.test(value) ? value : value + 'Z'
const amount = item => item.faceAmount - item.discountAmount + item.bookingFeeAmount
const tabs = [
  ['pending', '결제 대기', '결제 대기 중인 예매가 없습니다.'],
  ['confirmed', '예매 완료', '완료된 예매가 없습니다.'],
  ['closed', '취소·만료', '취소되거나 만료된 예매가 없습니다.'],
]

// 만료 처리 전에도 기한이 지난 선점은 결제 대상에서 제외한다.
function group(order, now) {
  if (order.status === 'PENDING') return Date.parse(utc(order.holdExpiresAt)) > now ? 'pending' : 'closed'
  return ['CONFIRMED', 'PARTIALLY_CANCELLED'].includes(order.status) ? 'confirmed' : 'closed'
}

function seatName(item, seats) {
  const { floorLabel, sectionName, rowLabel, seatNumber, gradeName } = item
  if (!seatNumber) return seats?.[item.sessionSeatId]
  if (sectionName === '자유입장') return '자유입장 ' + seatNumber + '번'
  return [gradeName, floorLabel && floorLabel + '층', sectionName && sectionName + '구역',
    rowLabel && rowLabel + '열', seatNumber + '번'].filter(Boolean).join(' ')
}

export default function ReservationOrder({ shows, id, checkout = false, seats, held }) {
  const [orders, setOrders] = useState(null)
  const [error, setError] = useState('')
  const [now, setNow] = useState(Date.now)
  const [retry, setRetry] = useState(0)
  const [params] = useSearchParams()
  const [initialTab, setInitialTab] = useState('confirmed')
  const [loadedAt, setLoadedAt] = useState(0)
  const list = id === undefined && !checkout
  const sessions = useMemo(() => {
    const index = new Map()
    for (const show of shows) {
      for (const session of show.sessions) index.set(session.id, { show, session })
    }
    return index
  }, [shows])

  useEffect(() => {
    if (!list && !/^[1-9]\d{0,17}$/.test(id)) {
      setError('예매 번호를 확인해 주세요.')
      return
    }
    const controller = new AbortController()
    const { signal } = controller
    const request = list ? selectReservations(signal) : selectReservation(id, checkout, signal)
    request.then(data => {
      if (signal.aborted) return
      const received = Date.now()
      setLoadedAt(received)
      setNow(received)
      if (list) setInitialTab(tabs.find(([key]) => data.some(o => group(o, received) === key))?.[0] ?? 'confirmed')
      setOrders(list ? data : [data])
    }).catch(e => {
      if (signal.aborted) return
      const status = e.response?.status
      setError(status === 404 ? '예매 내역을 찾을 수 없습니다.' :
        status === 409 ? '선점 시간이 지났거나 결제할 수 없는 주문입니다. 내 예매에서 상태를 확인해 주세요.' :
        '예매 정보를 불러오지 못했습니다.')
    })
    return () => controller.abort()
  }, [list, id, checkout, retry])

  const groups = { pending: [], confirmed: [], closed: [] }
  for (const order of orders ?? []) groups[group(order, now)].push(order)
  const active = tabs.find(([key]) => key === params.get('tab')) ?? tabs.find(([key]) => key === initialTab)
  const visible = list ? groups[active[0]] : orders
  const pending = groups.pending.length > 0
  useEffect(() => {
    if (!pending) return
    const tick = () => setNow(Date.now())
    const timer = setInterval(tick, 1000)
    window.addEventListener('focus', tick)
    return () => {
      clearInterval(timer)
      window.removeEventListener('focus', tick)
    }
  }, [pending])

  return <>
    {list && orders && <nav className="order-tabs" aria-label="예매 상태">
      {tabs.map(([key, name]) => <Link key={key} replace to={'/?view=reservations&tab=' + key}
        aria-current={active[0] === key ? 'page' : undefined}>
        {name} <span>{groups[key].length}</span>
      </Link>)}
    </nav>}
    {list && active[0] === 'pending' && groups.closed.some(o => group(o, loadedAt) === 'pending') &&
      <p role="status">선점 시간이 종료된 주문은 취소·만료 탭으로 이동했습니다.</p>}
    {error ? <div className="panel">
      <p role="alert">{error}</p>
      <button className="secondary" onClick={() => { setError(''); setRetry(n => n + 1) }}>다시 시도</button>
    </div> : !orders ? <p role="status">예매 정보를 확인하고 있습니다.</p> :
      !visible.length && <div className="panel order-empty" role="status">
        <p>{active[2]}</p>
        {active[0] === 'pending' && groups.closed.length > 0 &&
          <Link to="/?view=reservations&tab=closed">취소·만료 내역 확인</Link>}
        <Link className="secondary" to="/performances">공연 찾기</Link>
      </div>}
    {visible?.map(order => {
      const { reservationId, reservationNo, sessionId, items, status } = order
      const { show, session } = sessions.get(sessionId) ?? {}
      const seconds = status === 'PENDING'
        ? Math.max(0, Math.ceil((Date.parse(utc(order.holdExpiresAt)) - now) / 1000)) : 0
      const ended = status === 'EXPIRED' || (status === 'PENDING' && !seconds)
      const detail = '/?view=reservations&reservation=' + reservationId
      const positions = items.map(item => seatName(item, seats)).filter(Boolean)
      return <section className="panel order-card" key={reservationId}>
        {held && seconds > 0 && <p role="status"><strong>좌석 선점 완료</strong></p>}
        <div className="order-meta">
          <span>{ended ? labels.EXPIRED : labels[status] ?? status}</span>
          예매번호 {reservationNo}
        </div>
        <h2>{show?.title ?? '공연 회차 ' + sessionId}</h2>
        {session && <p>{formatPerformanceTime(utc(session.start))} · {show.venue}</p>}
        {list && positions.length > 0 && <p>{positions.join(' · ')}</p>}
        {!list && <>
          <p>주문 일시 {formatPerformanceTime(utc(order.createdAt))}</p>
          {items.map((item, index) => <div className="sl-line" key={item.reservationItemId}>
            <strong>{seatName(item, seats) ?? '예매권 ' + (index + 1) + ' · 좌석 정보 미제공'}</strong>
            <p>{ended ? labels.EXPIRED : labels[item.status] ?? item.status} · {money(amount(item))}</p>
            <small>정가 {money(item.faceAmount)} · 할인 {money(item.discountAmount)} · 수수료 {money(item.bookingFeeAmount)}</small>
          </div>)}
        </>}
        <p>{items.length}매 · 주문 금액 <strong>{money(items.reduce((sum, item) => sum + amount(item), 0))}</strong></p>
        {ended && <p role="status">선점 시간이 종료되었습니다. 좌석을 다시 선택해 주세요.</p>}
        {seconds > 0 && <>
          <div className="order-timer">
            <span>결제까지 남은 시간</span>
            <b role="timer">{Math.floor(seconds / 60)}:{String(seconds % 60).padStart(2, '0')}</b>
          </div>
          {!list && <small>선점 만료 {formatPerformanceTime(utc(order.holdExpiresAt))} (한국시간)</small>}
          {checkout && <p role="status">결제 가능한 주문입니다. 아직 결제는 진행되지 않습니다.</p>}
        </>}
        <div className="row-actions">
          {(list || checkout) && <Link className="secondary" state={{ seats }} to={detail}>예매 상세</Link>}
          {ended && <Link className="secondary" to={show ? '/performances/' + show.id : '/performances'}>회차 다시 선택</Link>}
          {seconds > 0 && !checkout && <Link className="primary" state={{ seats }}
            to={'/?view=payment&reservation=' + reservationId}>결제 페이지로 이동</Link>}
        </div>
      </section>
    })}
    {!list && <Link className="secondary" to={'/?view=reservations' +
      (orders?.[0] ? '&tab=' + group(orders[0], now) : '')}>내 예매</Link>}
  </>
}
