import { useEffect, useState } from 'react'
import api from '../api/axiosInstance'

// 점검 여부는 서버 설정을 따르고, 결제 화면을 계속 열어 둔 경우에도 경계 시각에 갱신한다.
export default function PaymentButton({ disabled, onClick, children }) {
  const [status, setStatus] = useState(null)
  const [revision, reload] = useState(0)

  useEffect(() => {
    let timer
    let request
    async function refresh() {
      clearTimeout(timer)
      request?.abort()
      const controller = new AbortController()
      request = controller
      setStatus(null)
      try {
        const { data } = await api.get('/payments/maintenance', {
          signal: controller.signal, timeout: 5000
        })
        if (controller.signal.aborted) return
        setStatus(data)
        if (data.refreshAfterMillis > 0) timer = setTimeout(refresh, data.refreshAfterMillis)
      } catch {
        if (!controller.signal.aborted) setStatus({ error: true })
      }
    }
    refresh()
    window.addEventListener('focus', refresh)
    window.addEventListener('pageshow', refresh)
    return () => {
      clearTimeout(timer)
      request?.abort()
      window.removeEventListener('focus', refresh)
      window.removeEventListener('pageshow', refresh)
    }
  }, [revision])

  return <>
    {status?.active && <div className="sl-payment-notice" role="status">
      <strong>결제 시스템 점검 중입니다</strong>
      <span>{status.start === status.end ? '점검이 끝나면 다시 이용해 주세요.'
        : '한국 시간 ' + status.start + ' ~ ' + status.end + '에는 결제할 수 없습니다.'}</span>
      <span>점검 중에도 선점 시간은 계속 줄어듭니다.</span>
    </div>}
    {status?.error && <div className="sl-payment-notice" role="alert">
      결제 가능 여부를 확인하지 못했습니다.
      <button type="button" className="secondary" onClick={() => reload(n => n + 1)}>다시 확인</button>
    </div>}
    <button type="button" className="primary" disabled={disabled || status?.active !== false} onClick={onClick}>
      {!status ? '결제 가능 여부 확인 중' : status.active ? '점검 중' : children}
    </button>
  </>
}
