import ScheduleConsent from '../common/ScheduleConsent'
import PaymentButton from '../common/PaymentButton'
import PaymentOptions from '../common/PaymentOptions'
import { useState } from 'react'
import { Link, useParams } from 'react-router'
import { requestKey, terms, Checkout, Page, useData, errorText } from './TransferUI'
import { money } from '../utils/format'
import api from '../api/axiosInstance'
import { paymentMethods, loadCardWindow, openCardWindow } from '../api/paymentApi'

export default function TransferPayment() {
  const {id} = useParams()
  const query = useData('/transfers/orders/' + id)
  const order = query.data
  const [method, change] = useState('CARD')
  const [scheduleAgreed, setScheduleAgreed] = useState(false)
  const [busy, setBusy] = useState(false)
  const [key, setKey] = useState(() => requestKey())
  const [error, setError] = useState('')
  const [confirmed, confirm] = useState('')
  const selection = [id, method, order?.totalAmount, terms].join('/')
  const paymentAgreed = selection === confirmed
  async function pay() {
    if (busy || !scheduleAgreed || !paymentAgreed) return
    const expired = () => Date.now() + query.offset >= Date.parse(order.expiresAt)
    if (expired()) return query.reload()
    setBusy(true)
    setError('')
    try {
      const card = await loadCardWindow()
      const {data} = await api.post('/payments/transfers/request', {transferOrderId:id, paymentMethod:method, idempotencyKey:key, paymentAgreed, scheduleAgreed, confirmedAmount:order.totalAmount, termsVersion:terms})
      if (data.status !== 'PENDING' || data.amount !== order.totalAmount) return query.reload()
      if (expired()) return query.reload()
      await openCardWindow(card, data)
    } catch (e) {
      query.reload()
      setError(e.response ? errorText(e) : '결제창이 닫혔거나 열리지 않았습니다. 주문 상태를 확인해 주세요.')}
    finally {setBusy(false)}
  }
  return <Page title="양도 결제" query={query}>
    {order && <Checkout query={query}>
      {order.status === 'PENDING_PAYMENT' && <>
        <div className="card-payment">
          <PaymentOptions methods={Object.keys(paymentMethods)} method={method} disabled={busy}
            onSelect={code => { confirm(''); change(code); setKey(requestKey()); setError('') }} />
        </div>
        <ScheduleConsent checked={scheduleAgreed} onChange={setScheduleAgreed} disabled={busy} />
        <label className="tx-terms tx-confirm">
          <input type="checkbox" disabled={busy} checked={paymentAgreed}
            onChange={e => confirm(e.target.checked ? selection : '')} />
          <span><em>필수</em>선택한 티켓과 수수료를 확인했으며 {paymentMethods[method][0]}로 총 {money(order.totalAmount)} 결제에 동의합니다.</span>
        </label>
        <PaymentButton disabled={busy || !paymentAgreed || !scheduleAgreed} onClick={pay}>
          {money(order.totalAmount)} 결제하기
        </PaymentButton>
      </>}
      {error && order.status === 'PENDING_PAYMENT' && <p role="alert">{error}</p>}
      <Link className="secondary" to={'/transfer/orders/'+id}>주문 상태 확인</Link>
    </Checkout>}
  </Page>
}
