import { scheduleTerms } from '../common/ScheduleConsent'
import { Poster } from '../common/PerformanceCard'
import { useEffect, useState } from 'react'
import { Link, useLocation } from 'react-router'
import api from '../api/axiosInstance'
import { money } from '../utils/format'
import { formatPerformanceTime } from '../api/performanceApi'
import './Transfer.css'

export function requestKey() {
  return Array.from(crypto.getRandomValues(new Uint8Array(16)), n => n.toString(16).padStart(2, '0')).join('')
}

export function Cover({ row }) {
  return <Poster show={{
    poster: row.posterUrl?.startsWith('/dev-assets/') ? null : row.posterUrl,
    title: row.performanceTitle, category: row.categoryName, artwork: 'STAGE',
    colors: ['#354a74', '#161d39']
  }} />
}

export function OrderTicket({ listing, children }) {
  return <div className="tx-show">
    <div className="tx-poster"><Cover row={listing} /></div>
    <div>{children}<strong>{listing.performanceTitle}</strong>
    <p>{formatPerformanceTime(listing.startsAt)} · {listing.venueName}</p>
    <b>{listing.gradeName} · {listing.seatLabel}</b></div></div>
}

export const terms = '1.2'
export const requiredItems = ['TERMS', 'RIGHTS', 'REFUND', 'SCHEDULE']
export const stateName = { OPEN: '양도 가능', LOCKED: '거래 중', CLOSED: '양도 완료', CANCELLED: '취소', EXPIRED: '만료',
  PENDING_ACCEPTANCE: '수락 대기', PENDING_PAYMENT: '결제 대기', PAID: '이전 처리 중', COMPLETED: '양도 완료',
  DECLINED: '거절', FAILED: '실패', PENDING: '지급 대기', PROCESSING: '지급 중', HELD: '지급 보류' }

export function errorText(e) {
  const msg = e.response?.data?.message
  if (msg && /[가-힣]/.test(msg) && msg.length < 140) return msg
  return ({401: '다시 로그인해 주세요.', 404: '조회할 수 없는 거래입니다.', 409: '거래 상태가 바뀌었습니다. 내역을 확인해 주세요.'})[e.response?.status]
    || '요청을 처리하지 못했습니다. 거래 내역을 확인해 주세요.'
}

export function useData(path) {
  const [result, set] = useState({})
  const [revision, change] = useState(0)
  useEffect(() => {
    if (!path) return
    const abort = new AbortController()
    api.get(path, {signal: abort.signal}).then(({data, headers}) => {
      if (!abort.signal.aborted) set({path, data, offset: (Date.parse(headers?.date) || Date.now()) - Date.now()})
    }).catch(e => { if (!abort.signal.aborted) set({path, error: errorText(e)}) })
    return () => abort.abort()
  }, [path, revision])
  return { ...(result.path === path ? result : {}), reload: () => change(n => n + 1) }
}

export function TransferNav() {
  const { pathname, search } = useLocation()
  useEffect(() => {
    const header = document.querySelector('.sl-site-header')
    const page = document.querySelector('.sl-transfer')
    if (!header || !page) return
    const observer = new ResizeObserver(() => page.style.setProperty('--tx-offset', header.offsetHeight + 'px'))
    observer.observe(header)
    return () => observer.disconnect()
  }, [])
  const designated = new URLSearchParams(search).get('mode') === 'designated'
  const active = designated ? '/transfer/history?mode=designated'
    : pathname.startsWith('/transfer/orders/') || pathname.endsWith('/payment') ? '/transfer/history'
    : /^\/transfer\/\d+$/.test(pathname) ? '/transfer' : pathname
  return <nav aria-label="양도 메뉴">{[
    ['/transfer','양도 티켓 찾기'], ['/transfer/new','양도 등록'],
    ['/transfer/history?mode=designated','지정 양도'], ['/transfer/history','거래 내역'],
    ['/settlements/account','계좌 관리'], ['/settlements','정산 내역']
  ].map(([to,label]) => <Link key={to} to={to} aria-current={active === to ? 'page' : undefined}
    className={active === to ? 'active' : ''}>{label}</Link>)}</nav>
}

export function Page({ title, query, children }) {
  return <div className="page sl-transfer">
    <TransferNav />
    <h1>{title}</h1>
    {query?.error ? <section className="panel" role="alert">{query.error} <button className="secondary" onClick={query.reload}>다시 확인</button></section>
      : query && !query.data ? <p role="status">내역을 확인하고 있습니다.</p> : children}
  </div>
}

export function Listing({ row, children, mine = false }) {
  return <article className="panel tx-listing">
    <div className="tx-show"><div className="tx-poster"><Cover row={row}/></div><div><span className="tx-tag">{row.matchingType === 'PUBLIC' ? '일반 양도' : '지정 양도'} · {stateName[row.status]}</span>
      <h2><Link to={'/transfer/' + row.listingId}>{row.performanceTitle}</Link></h2>
      <p>{formatPerformanceTime(row.startsAt)} · {row.venueName}</p>
      <b>{row.gradeName} · {row.seatLabel}</b>
      <small>양도 마감 {formatPerformanceTime(row.expiresAt)}</small></div></div>
    <div className="tx-price"><b>{money(row.askingPrice)}</b>{mine ? <small>내가 등록한 티켓</small> : <small>수수료 포함 {money(row.totalAmount)}</small>}{children}</div>
  </article>
}

export function Consent({ seller, checks, onChange }) {
  const items = seller ? [
    ['티켓과 판매 조건', '선택한 좌석, 양도 방식, 받는 회원과 금액을 확인했습니다. 판매자 수수료는 0원이며 유료 거래 완료 시 지급을 요청합니다. 분쟁 시 지급이 보류될 수 있습니다.'],
    ['소유권 이전', '티켓당 한 번만 양도할 수 있습니다. 등록 중에는 입장할 수 없습니다. 거래 완료 시 티켓과 입장 권리가 구매자에게 넘어가고 기존 QR은 폐기됩니다.'],
    ['마감과 환불', '미판매 상태로 마감돼도 자동 환불되지 않으며 대기 중 취소 수수료가 달라질 수 있습니다. 거래 완료 후 공연 취소 환불은 구매자에게 돌아가며 판매자에게 차액을 지급하지 않습니다.']
  ] : [
    ['티켓과 구매 비용', '공연 일시, 좌석, 양도 금액과 수수료를 포함한 총액을 확인했습니다. 무료 양도는 신청 또는 수락 즉시 이전됩니다.'],
    ['티켓 수령과 취소', '거래 완료 시 티켓과 입장 권리를 받습니다. 양도받은 티켓은 단순 변심으로 취소하거나 다시 양도할 수 없습니다.'],
    ['환불 기준', '환불은 최종 구매자의 실결제액을 기준으로 하며 원예매자에게 중복 지급하지 않습니다.']
  ]
  items.push(['주최 측 사정에 따른 취소·일정 변경', seller
    ? '안내 후 최종 소유자에게 결제금액 전액이 자동 환불됩니다. 무료 티켓은 환불액이 없습니다.'
    : scheduleTerms + ' 무료 티켓은 자동 취소되며 환불액은 없습니다.'])
  return <fieldset className="tx-terms tx-consent">
    <legend>공식 양도 거래 조건 · v{terms}</legend>
    {items.map(([title, text], i) => <label key={title}>
      <input type="checkbox" checked={checks.includes(requiredItems[i])}
        onChange={e => onChange(e.target.checked ? [...checks, requiredItems[i]] : checks.filter(value => value !== requiredItems[i]))} />
      <span><b><em>필수</em>{title}</b><small>{text}</small></span>
    </label>)}
    <small aria-live="polite">필수 항목 {checks.length} / {items.length}개 동의</small>
  </fieldset>
}

export function Expired() {
  return <div className="tx-note" role="alert">
    거래가 완료되지 않았습니다. 거래 내역을 확인한 뒤 양도 티켓을 다시 선택해 주세요.
    <Link className="secondary" to="/transfer">양도 티켓 찾기</Link>
  </div>
}

export function Checkout({ query, children }) {
  const o = query.data
  const [now, tick] = useState(Date.now)
  const waiting = o.status === 'PENDING_PAYMENT'
  const seconds = Math.max(0, Math.ceil((Date.parse(o.expiresAt) - now - query.offset) / 1000))
  const elapsed = waiting && !seconds
  useEffect(() => {
    if (!waiting) return
    const timer = setInterval(() => tick(Date.now()), 1000)
    const refresh = () => { tick(Date.now()); query.reload() }
    window.addEventListener('pageshow', refresh)
    window.addEventListener('focus', refresh)
    return () => {
      clearInterval(timer)
      window.removeEventListener('pageshow', refresh)
      window.removeEventListener('focus', refresh)
    }
  }, [waiting, o.transferOrderId])
  useEffect(() => {
    if (!elapsed) return
    query.reload()
    const timer = setInterval(query.reload, 10000)
    return () => clearInterval(timer)
  }, [elapsed, o.transferOrderId])
  return <section className="panel tx-checkout">
    <div><OrderTicket listing={o.listing}>
      <span className="tx-tag">{elapsed ? "결제 기한 종료" : stateName[o.status]}</span>
    </OrderTicket><small>양도 주문 #{o.transferOrderId}</small></div>
    <div className="tx-form">
      {waiting && seconds > 0 && <div className="tx-clock tx-actions"><span>결제 남은 시간</span>
        <b>{Math.floor(seconds / 60)}:{String(seconds % 60).padStart(2,'0')}</b></div>}
      <div className="tx-actions"><span>양도 금액</span><b>{money(o.saleAmount)}</b></div>
      <div className="tx-actions"><span>서비스 수수료</span><b>{money(o.buyerFeeAmount + o.reissueFeeAmount)}</b></div>
      <div className="tx-actions tx-total"><b>총 결제금액</b><b>{money(o.totalAmount)}</b></div>
      {['EXPIRED','CANCELLED'].includes(o.status) ? <Expired />
        : elapsed ? <div className="tx-note" role="status">결제 시간이 지났습니다. 승인 여부를 확인하고 있습니다.
          <Link className="secondary" to="/transfer/history">거래 내역 확인</Link></div> : children}
    </div>
  </section>
}
