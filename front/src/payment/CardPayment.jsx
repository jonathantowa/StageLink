import ScheduleConsent from '../common/ScheduleConsent'
import PaymentButton from './PaymentButton'
import { useEffect, useRef, useState } from 'react'
import PaymentOptions from './PaymentOptions'
import { money } from '../utils/format'
import { loadCardWindow, openCardWindow, paymentMethods, requestPayment } from '../api/paymentApi'

export default function CardPayment({ order, total, deadline, expired, discounts, onBusy }) {
  const [scheduleAgreed, setScheduleAgreed] = useState(false)
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState('')
  const [blocked, setBlocked] = useState(false)
  const [selected, setSelected] = useState('')
  const available = order.availablePaymentMethods ?? ['CARD']
  const methods = Object.keys(paymentMethods).filter(key => available.includes(key))
  const method = methods.includes(selected) ? selected : methods[0]
  const attempt = useRef(null)
  const running = useRef(null)

  useEffect(() => () => {
    running.current?.abort()
    running.current?.card?.destroy()
  }, [])

  async function pay() {
    if (!scheduleAgreed || !method || running.current || blocked || Date.now() >= deadline) return
    const controller = new AbortController()
    running.current = controller
    setBusy(true)
    onBusy(true)
    setError('')
    try {
      const card = await loadCardWindow()
      if (controller.signal.aborted || Date.now() >= deadline) return
      controller.card = card
      // 응답이 유실된 요청만 같은 키로 재전송한다. 결제창을 다시 열 때는 새로 발급한다.
      const selection = JSON.stringify(discounts)
      if (attempt.current?.selection !== selection || attempt.current?.method !== method || attempt.current?.id !== order.reservationId) {
        attempt.current = { selection, method, id: order.reservationId, key: crypto.randomUUID() }
      }
      const payment = await requestPayment(order.reservationId, method, attempt.current.key, scheduleAgreed, controller.signal, discounts)
      attempt.current = null
      if (controller.signal.aborted || Date.now() >= deadline) return
      if (payment.status !== 'PENDING' || payment.reservationId !== order.reservationId ||
          payment.paymentMethod !== method || payment.amount !== total) {
        setBlocked(true)
        setError('주문 상태나 금액이 변경되었습니다. 예매 상세를 다시 확인해 주세요.')
        return
      }
      await openCardWindow(card, payment)
    } catch (e) {
      if (controller.signal.aborted) return
      const status = e.response?.status
      if (status === 409 || status === 404) setBlocked(true)
      setError(status === 400 ? '좌석별 할인 조건과 매수를 확인해 주세요.' :
        status === 503 ? '결제 점검 중이거나 일시적으로 이용할 수 없습니다.' :
        status === 409 ? '승인 확인 중이거나 결제할 수 없는 주문입니다. 내 예매에서 상태를 확인해 주세요.' :
        status === 403 || status === 404 ? '결제 권한과 예매 정보를 다시 확인해 주세요.' :
        e.code === 'PAY_PROCESS_CANCELED' ? '결제창을 닫았습니다. 남은 시간 안에 다시 결제할 수 있습니다.' :
        '결제창을 열지 못했습니다. 연결과 테스트 결제 설정을 확인해 주세요.')
    } finally {
      onBusy(false)
      running.current = null
      if (!controller.signal.aborted) setBusy(false)
    }
  }

  return <div className="card-payment">
    <PaymentOptions methods={methods} method={method} disabled={busy || expired || blocked}
      onSelect={key => {
        attempt.current = null
        setSelected(key)
        setError('')
      }} />
    {!method && <small>현재 이용 가능한 결제수단이 없습니다.</small>}
    {method === 'CARD' && !available.includes('EASY_PAY') &&
      <small>일반 카드 또는 간편결제에 등록한 카드로 전액 결제해 주세요. 계좌·머니·포인트는 제외됩니다.</small>}
    {error && <p role="alert">{error}</p>}
    <ScheduleConsent checked={scheduleAgreed} onChange={setScheduleAgreed} disabled={busy || expired || blocked} />
    <PaymentButton disabled={!scheduleAgreed || !method || busy || expired || blocked} onClick={pay}>
      {expired ? '선점 시간 종료' : blocked ? '결제 진행 불가' : busy ? '결제창 연결 중…' : attempt.current ? '결제 요청 다시 보내기' : money(total) + ' 결제하기'}
    </PaymentButton>
  </div>
}
