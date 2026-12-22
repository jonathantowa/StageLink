import { useData } from '../transfer/TransferUI'
import { useMessage } from '../common/ConfirmDialog'
import ScheduleConsent from '../common/ScheduleConsent'
import { useEffect, useMemo, useState } from 'react'
import api from '../api/axiosInstance'
import { Link, useNavigate, useSearchParams } from 'react-router'
import { Armchair, CalendarDays, Clock, Copy, MapPin, RefreshCw, TicketX } from 'lucide-react'
import { Poster } from '../common/PerformanceCard'
import CardPayment from '../payment/CardPayment'
import { selectReservation, selectReservations } from '../api/reservationApi'
import { formatPerformanceTime } from '../api/performanceApi'
import { money } from '../utils/format'
import './ReservationOrder.css'

function HoldActions({ id, free }) {
  const showMessage = useMessage()
  const navigate = useNavigate()
  const [scheduleAgreed, setScheduleAgreed] = useState(false)
  const [busy, setBusy] = useState(false)
  const [message, setMessage] = useState('')
  async function submit(action) {
    if (busy || (action === 'free' && !scheduleAgreed) || (action === 'release' && !await showMessage('해제한 좌석은 다른 회원이 예매할 수 있습니다.', '선점 해제', '선점한 좌석을 모두 해제할까요?'))) return
    setBusy(true)
    try {
      await api.post('/payments/reservations/' + id + '/' + action, action === 'free' ? {scheduleAgreed} : undefined)
      navigate(action === 'free' ? '/tickets?reservation=' + id : '/?view=reservations', { replace: true })
    } catch (e) {
      setMessage(e.response?.data?.message || '예매 상태를 다시 확인해 주세요.')
      setBusy(false)
    }
  }
  return <>
    {free && <ScheduleConsent free checked={scheduleAgreed} onChange={setScheduleAgreed} disabled={busy} />}
    {free && <button className="primary" disabled={busy || !scheduleAgreed} onClick={() => submit('free')}>무료 예매 확정</button>}
    <button className="secondary" disabled={busy} onClick={() => submit('release')}>좌석 선점 취소</button>
    {message && <p role="alert">{message}</p>}
  </>
}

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
  ['closed', '취소 내역', '취소된 예매가 없습니다.'],
]

// 만료 처리 전에도 기한이 지난 선점은 결제 대상에서 제외한다.
function group(order, now) {
  if (order.status === 'EXPIRED') return 'expired'
  if (order.status === 'PENDING') return Date.parse(utc(order.holdExpiresAt)) > now ? 'pending' : 'expired'
  return ['CONFIRMED', 'PARTIALLY_CANCELLED'].includes(order.status) ? 'confirmed' : 'closed'
}

function seatName(item, seats) {
  const { floorLabel, sectionName, rowLabel, seatNumber, gradeName } = item
  if (sectionName === '자유입장') return null
  if (!seatNumber) return seats?.[item.sessionSeatId]
  return [gradeName, floorLabel && floorLabel + '층', sectionName && sectionName + '구역',
    rowLabel && rowLabel + '열', seatNumber + '번'].filter(Boolean).join(' ')
}

function CheckoutAmounts({ items }) {
  const sum = field => items.reduce((total, item) => total + item[field], 0)
  const discount = sum('discountAmount')
  return <dl className="checkout-amounts">
    <div><dt>티켓 금액 ({items.length}매)</dt><dd>{money(sum('faceAmount'))}</dd></div>
    <div><dt>할인 금액</dt><dd>{discount > 0 ? '−' : ''}{money(discount)}</dd></div>
    <div><dt>예매 수수료</dt><dd>{money(sum('bookingFeeAmount'))}</dd></div>
  </dl>
}

function OrderNumber({ id, number }) {
  // 예매 ID를 자르지 않고 표시용으로만 앞에 0을 채운다. API에는 기존 ID를 사용한다.
  const reference = 'R-' + String(id).padStart(9, '0')
  const [message, setMessage] = useState('')
  async function copy(value) {
    try {
      await navigator.clipboard.writeText(value)
      setMessage(value === reference ? '상담번호 복사 완료' : '예매번호 복사 완료')
    } catch {
      setMessage('번호를 직접 복사해 주세요.')
    }
  }
  return <div>예매 상담번호 <span>{reference}</span>
    <button type="button" onClick={() => copy(reference)} aria-label="상담번호 복사"><Copy size={14}/> 복사</button>
    <details>
      <summary>전체 예매번호</summary>
      <span>{number}</span>{' '}
      <button type="button" onClick={() => copy(number)} aria-label="전체 예매번호 복사"><Copy size={14}/> 복사</button>
    </details>
    <span role="status">{message}</span>
  </div>
}

function saving(price, rule) {
  if (!rule) return 0
  return rule.discountType==='RATE' ? Math.floor(price * Number(rule.ratePct) / 100) : rule.fixedAmount
}

export default function ReservationOrder({ shows, id, checkout = false, seats, held }) {
  const [choices,choose] = useState({})
  const [paying,lock] = useState(false)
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
        status === 409 ? '선점 시간이 지났거나 결제할 수 없는 주문입니다.' :
        '예매 정보를 불러오지 못했습니다.')
    })
    return () => controller.abort()
  }, [list, id, checkout, retry])

  const showId = checkout && sessions.get(orders?.[0]?.sessionId)?.show.id
  const rules = useData(showId ? '/performances/'+showId+'/discounts' : null)
  const groups = { pending: [], confirmed: [], closed: [], expired: [] }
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
    {list && active[0] === 'pending' && groups.expired.some(o => group(o, loadedAt) === 'pending') &&
      <p role="status">선점 시간이 종료된 주문은 결제 대기 목록에서 제외했습니다.</p>}
    {error && checkout ? <section className="panel checkout-notice">
      <TicketX size={32} strokeWidth={1.7} aria-hidden="true" />
      <div role="alert">
        <h2>{error}</h2>
        <p>내 예매에서 주문을 확인하거나 이 페이지에서 다시 조회해 주세요.</p>
      </div>
      <div className="checkout-notice-actions">
        <button type="button" className="secondary" onClick={() => { setError(''); setRetry(n => n + 1) }}>
          <RefreshCw size={16} aria-hidden="true" /> 다시 조회
        </button>
        <Link className="primary" to="/?view=reservations">내 예매 보기</Link>
      </div>
    </section> : error ? <div className="panel">
      <p role="alert">{error}</p>
      <button className="secondary" onClick={() => { setError(''); setRetry(n => n + 1) }}>다시 시도</button>
    </div> : !orders ? <p role="status">예매 정보를 확인하고 있습니다.</p> :
      !visible.length && <div className="panel order-empty" role="status">
        <p>{active[2]}</p>
        <Link className="secondary" to="/performances">공연 찾기</Link>
      </div>}
    {visible?.map(order => {
      const { reservationId, reservationNo, sessionId, status } = order
      const selecting = checkout && status==='PENDING'
      const options = (rules.data || []).filter(r=>!r.sessionId || r.sessionId===sessionId)
      const selected = {}
      const items = !selecting ? order.items : order.items.map(item=>{
        const key = item.reservationItemId
        const rule = options.find(r=>r.discountId===(choices[key] ?? item.discountId))
        const discount = saving(item.faceAmount,rule)
        if (discount>0 && discount<item.faceAmount) selected[key] = rule.discountId
        return {...item,discountId:selected[key],discountAmount:selected[key]?discount:0}
      })
      const exceeds = options.some(r=>Object.values(selected).filter(key=>
        options.find(o=>o.discountId===key)?.discountCode===r.discountCode).length>r.maxQuantity)
      const { show, session } = sessions.get(sessionId) ?? {}
      const seconds = status === 'PENDING'
        ? Math.max(0, Math.ceil((Date.parse(utc(order.holdExpiresAt)) - now) / 1000)) : 0
      const ended = status === 'EXPIRED' || (status === 'PENDING' && !seconds)
      const detail = '/?view=reservations&reservation=' + reservationId
      const positions = items.map(item => seatName(item, seats)).filter(Boolean)
      const total = items.reduce((sum, item) => sum + amount(item), 0)
      return <section className="order-card" key={reservationId}>
        <div className="order-show">
          {show && <Link className="order-art" to={'/performances/' + show.id} aria-label={show.title + ' 공연 상세'}>
            <Poster show={show} />
          </Link>}
          <div className="order-info">
            <span className={'order-badge ' + (ended ? 'closed' : group(order, now))}>
              {ended ? labels.EXPIRED : labels[status] ?? status}
            </span>
            <h2>{show?.title ?? '공연 회차 ' + sessionId}</h2>
            {session && <>
              <div><CalendarDays size={16} aria-hidden="true" />{formatPerformanceTime(utc(session.start))}</div>
              <div><MapPin size={16} aria-hidden="true" />{show.venue}</div>
            </>}
            {list && positions.length > 0 && <div><Armchair size={16} aria-hidden="true" />{positions.join(' · ')}</div>}
          </div>
        </div>
        {!list && <div className="order-seats">
          <h3>{positions.length ? '좌석 정보' : '입장권 정보'} <span>{items.length}매</span></h3>
          {items.map((item, index) => <div className="order-seat" key={item.reservationItemId}>
            <b>{seatName(item, seats) || (items.length === 1 ? '입장권' : '입장권 ' + (index + 1))}</b>
            <b>{money(amount(item))}</b>
            {selecting && !ended && item.faceAmount>0 && <div className="seat-discount">
              <select disabled={paying || !rules.data} aria-label={(seatName(item,seats) || (index+1)+'번 입장권')+' 할인'}
                value={item.discountId || ''} onChange={e=>choose({...choices,[item.reservationItemId]:e.target.value})}>
                <option value="">일반 · 할인 없음</option>
                {options.map(r=>{
                  const value = saving(item.faceAmount,r)
                  return value>0 && value<item.faceAmount && <option key={r.discountId} value={r.discountId}>
                    {r.discountName} · {money(value)} 할인 · 최대 {r.maxQuantity}매{r.proofRequired?' (증빙 필수 · 양도 불가)':''}
                  </option>
                })}
              </select>
              {item.discountId && <small>정가 {money(item.faceAmount)} · 할인 {money(item.discountAmount)}
              </small>}
              {item.discountId && options.find(r=>r.discountId===item.discountId)?.proofRequired &&
                <small role="status">현장 증빙이 필요하며 이 티켓은 양도할 수 없습니다. 취소·환불은 공연별 규정에 따라 가능합니다.</small>}
            </div>}
            {!checkout && <small>{ended ? labels.EXPIRED : labels[item.status] ?? item.status}
              {' · 정가 '}{money(item.faceAmount)} · 할인 {money(item.discountAmount)} · 수수료 {money(item.bookingFeeAmount)}
            </small>}
          </div>)}
        </div>}
        <div className="order-summary">
          {checkout && <h3>{total ? '결제 정보' : '무료 예매'}</h3>}
          {seconds > 0 && <div className="order-timer">
            <Clock size={18} aria-hidden="true"/>
            {held || !total ? '좌석 선점 완료 · 남은 시간' : '결제 남은 시간'}
            <b role="timer">{Math.floor(seconds / 60)}:{String(seconds % 60).padStart(2, '0')}</b>
          </div>}
          {seconds > 0 && !list && <small>선점 만료 {formatPerformanceTime(utc(order.holdExpiresAt))} (한국시간)</small>}
          {ended && <p role="status">선점 시간이 종료되었습니다.</p>}
          {selecting && rules.error && <p role="alert">할인을 불러오지 못했습니다. <button onClick={rules.reload}>다시 조회</button></p>}
          {selecting && exceeds && <p role="alert">할인별 적용 가능 매수를 초과했습니다. 다른 할인을 선택해 주세요.</p>}
          {checkout && <CheckoutAmounts items={items} />}
          <div className="order-price">
            <span>{seconds > 0 ? '결제 예정 금액' : '주문 금액'}{!checkout && ' · ' + items.length + '매'}</span>
            <strong>{money(total)}</strong>
          </div>
          {checkout && total > 0 && status === 'PENDING' && !exceeds && (!showId || rules.data) && <CardPayment discounts={selected} onBusy={lock} key={reservationId} order={order} total={total}
            deadline={Date.parse(utc(order.holdExpiresAt))} expired={ended} />}
          <div className="order-actions">
            {!list && !checkout && group(order, now) === 'confirmed' && <Link className="primary" to={'/tickets?reservation=' + reservationId}>티켓 확인</Link>}
            {!list && !checkout && group(order, now) === 'confirmed' &&
              <Link className="secondary" to={'/cancel/' + reservationId}>취소할 티켓 선택</Link>}
            {!list && !checkout && ['CANCELLED', 'PARTIALLY_CANCELLED'].includes(status) &&
              <Link className="secondary" to={'/cancellations?reservation=' + reservationId}>취소·환불 내역</Link>}
            {(list || checkout) && <Link className="secondary" state={{ seats }} to={detail}>예매 상세</Link>}
            {ended && <Link className="secondary" to={show ? '/performances/' + show.id : '/performances'}>회차 다시 선택</Link>}
            {seconds > 0 && !list && <HoldActions key={reservationId} id={reservationId} free={total === 0} />}
            {seconds > 0 && !checkout && (list || total > 0) && <Link className="primary" state={{ seats }}
              to={'/?view=payment&reservation=' + reservationId}>{total ? '결제 이어가기' : '무료 예매 확인'}</Link>}
          </div>
        </div>
        <div className="order-reference">
          <OrderNumber id={reservationId} number={reservationNo} />
          {!list && <span>주문 일시 {formatPerformanceTime(utc(order.createdAt))}</span>}
        </div>
      </section>
    })}
    {!list && !(checkout && error) && <Link className="secondary" to={'/?view=reservations' +
      (orders?.[0] && group(orders[0], now) !== 'expired' ? '&tab=' + group(orders[0], now) : '')}>내 예매</Link>}
  </>
}
