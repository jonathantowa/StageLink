import { useEffect, useRef, useState } from 'react'
import { Link } from 'react-router'
import { CheckCircle2, Clock, AlertCircle } from 'lucide-react'
import { confirmPayment, getPayment, notifyFailure } from '../api/paymentApi'
import { selectReservation } from '../api/reservationApi'
import { formatPerformanceTime } from '../api/performanceApi'
import { money } from '../utils/format'

// BrowserRouter가 주소를 읽기 전에 인증 정보를 제거한다. 새로고침은 결제 ID로 조회만 한다.
function readReturn() {
  if (!['/payment/success', '/payment/fail'].includes(location.pathname)) return null
  const query = new URLSearchParams(location.search)
  const pid = query.get('pid')
  if (!/^[1-9]\d{0,17}$/.test(pid)) {
    history.replaceState(history.state, '', location.pathname)
    return null
  }
  history.replaceState(history.state, '', location.pathname + '?pid=' + pid)
  return { pid, query, failed: location.pathname === '/payment/fail' }
}

let returned = readReturn()

async function resolveResult({ pid, query, failed }) {
  const orderId = query.get('orderId')
  if (failed) {
    const code = query.get('code')
    if (code && code.length <= 50) await notifyFailure({ code, orderId: orderId || undefined })
    return getPayment(pid)
  }
  const paymentKey = query.get('paymentKey')
  const amount = query.get('amount')
  const payment = await getPayment(pid)
  if (payment.status !== 'PENDING' || !paymentKey) return payment
  if (paymentKey.length > 200 || orderId !== payment.orderId ||
      !/^[1-9]\d{0,11}$/.test(amount) || Number(amount) !== payment.amount) {
    throw new Error('결제 정보 불일치')
  }
  return confirmPayment({ orderId, paymentKey, amount: payment.amount })
}

const titles = {
  APPROVED: '결제가 완료되었습니다', FAILED: '결제가 승인되지 않았습니다',
  CANCELLED: '결제가 취소되었습니다', PENDING: '결제 결과를 확인하고 있습니다',
  CLOSED: '결제창을 닫았습니다', INTERRUPTED: '결제 인증이 중단되었습니다',
  ERROR: '결제 정보를 확인할 수 없습니다',
  AUTH: '결제 내역을 확인할 권한이 없습니다', LOADING: '결제 상태를 확인하고 있습니다',
}

export default function PaymentResult() {
  const first = useRef(null)
  const [result, setResult] = useState({ status: 'LOADING' })
  const [retry, setRetry] = useState(0)

  useEffect(() => {
    const controller = new AbortController()
    const { signal } = controller
    let timer
    let count = 0
    if (!first.current && returned) {
      const { pid, failed, query } = returned
      const code = query.get('code')
      const message = query.get('message')
      first.current = {
        pid, failed: failed && Boolean(code), canceled: code === 'PAY_PROCESS_CANCELED',
        reason: message && !query.has('paymentKey') ? message.slice(0, 120) : '',
        promise: resolveResult(returned),
      }
      returned = null
    }

    async function check(initial) {
      const entry = first.current
      if (!entry) return setResult({ status: 'ERROR' })
      let payment
      try {
        payment = await (initial ? entry.promise : getPayment(entry.pid, signal))
        if (payment?.paymentId !== entry.pid) return setResult({ status: 'ERROR' })
      } catch (e) {
        if (signal.aborted) return
        const http = e.response?.status
        if ([401, 403, 404].includes(http)) return setResult({ status: 'AUTH' })
        if (initial) return check(false)
      }
      if (signal.aborted) return
      let status = payment?.status ?? 'PENDING'
      if (payment && status === 'PENDING' && entry.failed) status = entry.canceled ? 'CLOSED' : 'INTERRUPTED'
      setResult({ status, payment, reason: entry.failed && ['FAILED', 'INTERRUPTED'].includes(status) ? entry.reason : '' })
      if (status === 'PENDING') {
        if (++count < 13) timer = setTimeout(() => check(false), 8000)
        else setResult({ status, payment, stopped: true })
      } else if (['FAILED', 'CLOSED', 'INTERRUPTED'].includes(status) && payment?.reservationId) {
        try {
          const order = await selectReservation(payment.reservationId, true, signal)
          if (!signal.aborted && order.status === 'PENDING') {
            const until = Date.parse(order.holdExpiresAt.replace(/Z?$/, 'Z'))
            if (until > Date.now()) {
              setResult(prev => ({ ...prev, payable: true }))
              timer = setTimeout(() => setResult(prev => ({ ...prev, payable: false })), until - Date.now())
            }
          }
        } catch { /* 만료되거나 조회할 수 없는 주문은 재결제 링크를 숨긴다. */ }
      }
    }
    check(retry === 0)
    return () => { controller.abort(); clearTimeout(timer) }
  }, [retry])

  const { status, payment, payable, stopped, reason } = result
  const Icon = status === 'APPROVED' ? CheckCircle2 : ['LOADING', 'PENDING'].includes(status) ? Clock : AlertCircle
  return <div className="page payment-result">
    <section className="panel">
      <Icon size={42} aria-hidden="true" />
      <h1 role="status">{titles[status] ?? titles.ERROR}</h1>
      {status === 'PENDING' && <p>승인 여부가 확인될 때까지 다시 결제하지 마세요.</p>}
      {reason && <p>{reason}</p>}
      {payment && <dl className="checkout-amounts">
        <div><dt>결제번호</dt><dd>{payment.paymentNo}</dd></div>
        <div><dt>요청 금액</dt><dd>{money(payment.amount)}</dd></div>
        {status === 'APPROVED' && payment.approvedAt && <div><dt>승인 일시</dt>
          <dd>{formatPerformanceTime(payment.approvedAt.replace(/Z?$/, 'Z'))}</dd></div>}
      </dl>}
      <div className="order-actions">
        {stopped && <button className="secondary" onClick={() => { setResult({ status: 'LOADING' }); setRetry(n => n + 1) }}>결과 다시 확인</button>}
        {payable && <Link className="primary" to={'/?view=payment&reservation=' + payment.reservationId}>결제 다시 시도</Link>}
        {payment?.reservationId && status === 'APPROVED' &&
          <><Link className="primary" to={'/tickets?reservation=' + payment.reservationId}>티켓 확인</Link>
          <Link className="secondary" to={'/?view=reservations&reservation=' + payment.reservationId}>예매 상세</Link></>}
        {payment?.transferOrderId ? <Link className="primary" to={'/transfer/orders/' + payment.transferOrderId}>양도 주문 확인</Link>
          : <Link className="secondary" to="/?view=reservations">내 예매</Link>}
      </div>
    </section>
  </div>
}
