import api from './axiosInstance'

// StageLink 결제수단과 토스 결제창 코드를 구분한다.
export const paymentMethods = {
  CARD: ['카드·간편결제', 'CARD'],
  ACCOUNT_TRANSFER: ['계좌이체', 'TRANSFER'],
  MOBILE: ['휴대폰 결제', 'MOBILE_PHONE'],
  CULTURE_GIFT_CERTIFICATE: ['문화상품권', 'CULTURE_GIFT_CERTIFICATE'],
  BOOK_GIFT_CERTIFICATE: ['도서문화상품권', 'BOOK_GIFT_CERTIFICATE'],
  GAME_GIFT_CERTIFICATE: ['게임문화상품권', 'GAME_GIFT_CERTIFICATE'],
}

export async function requestPayment(reservationId, paymentMethod, idempotencyKey, scheduleAgreed, signal, discounts) {
  return (await api.post('/payments/request', { reservationId, paymentMethod, idempotencyKey, scheduleAgreed, discounts }, { signal })).data
}

export async function getPayment(paymentId, signal) {
  return (await api.get('/payments/' + encodeURIComponent(paymentId), { signal })).data
}

export async function confirmPayment(request) {
  return (await api.post('/payments/confirm', request, { timeout: 45000 })).data
}

export async function notifyFailure(request) {
  return (await api.post('/payments/fail', request)).data
}

let loading
export function loadCardWindow() {
  const clientKey = import.meta.env.VITE_TOSS_CLIENT_KEY
  if (!clientKey?.startsWith('test_ck_')) throw new Error('테스트 클라이언트 키를 확인해 주세요.')
  if (!loading) loading = new Promise((resolve, reject) => {
    const script = document.createElement('script')
    script.src = 'https://js.tosspayments.com/v2/standard'
    script.onload = () => resolve(window.TossPayments)
    script.onerror = () => {
      script.remove()
      loading = null
      reject(new Error('결제창을 불러오지 못했습니다.'))
    }
    document.head.append(script)
  })
  return loading.then(TossPayments => TossPayments(clientKey).payment({ customerKey: TossPayments.ANONYMOUS }))
}

// 주문번호가 없는 창 닫기와 결과 화면 새로고침에도 본인 결제를 다시 조회할 수 있게 한다.
function callback(path, paymentId) {
  const url = new URL(path)
  if (url.origin !== location.origin) throw new Error('결제 복귀 주소를 확인해 주세요.')
  url.searchParams.set('pid', paymentId)
  return url.href
}

export function openCardWindow(card, payment) {
  return card.requestPayment({
    ...(window.innerWidth <= 768 && { windowTarget: 'self' }),
    method: paymentMethods[payment.paymentMethod][1],
    amount: { currency: 'KRW', value: payment.amount },
    orderId: payment.orderId,
    orderName: payment.orderName,
    successUrl: callback(payment.successUrl, payment.paymentId),
    failUrl: callback(payment.failUrl, payment.paymentId),
  })
}
