import { useEffect, useState } from 'react'
import { Link, useParams } from 'react-router'
import { QRCodeSVG } from 'qrcode.react'
import { selectAccessCode } from '../api/ticketApi'
import { TicketCard, TicketNotice, TicketView } from './TicketList'

const messages = {
  401: '로그인 후 다시 확인해 주세요.',
  403: '현재 회원 상태에서는 입장 QR을 이용할 수 없습니다.',
  404: '조회할 수 없는 티켓입니다.',
  409: '현재 이 티켓의 입장 인증정보를 이용할 수 없습니다.',
}

export function AccessCode({ id }) {
  const [code, setCode] = useState(null)
  const [error, setError] = useState(null)

  useEffect(() => {
    let timer
    let request
    function clear() {
      clearTimeout(timer)
      request?.abort()
      setCode(null)
    }

    async function load() {
      if (document.hidden) return
      request = new AbortController()
      const { signal } = request
      const sent = performance.now()
      try {
        const { token, remaining } = await selectAccessCode(id, signal)
        if (signal.aborted) return
        // 왕복 지연만큼 먼저 숨기고, 서버의 다음 구간이 시작된 뒤 조회한다.
        const refreshAt = performance.now() + remaining
        function tick() {
          const now = performance.now()
          const left = remaining - (now - sent)
          if (left <= 0) {
            setCode(null)
            timer = setTimeout(load, Math.max(0, refreshAt - now) + 50)
            return
          }
          const seconds = Math.ceil(left / 1000)
          setCode({ token, seconds })
          timer = setTimeout(tick, Math.ceil(left - (seconds - 1) * 1000))
        }
        tick()
      } catch (e) {
        if (signal.aborted) return
        setCode(null)
        setError(messages[e.response?.status] ?? 'retry')
      }
    }

    function resume() {
      clear()
      if (!document.hidden && !error) timer = setTimeout(load, 0)
    }
    function restored(event) {
      if (event.persisted) resume()
    }
    resume()
    document.addEventListener('visibilitychange', resume)
    window.addEventListener('pagehide', clear)
    window.addEventListener('pageshow', restored)
    return () => {
      clearTimeout(timer)
      request?.abort()
      document.removeEventListener('visibilitychange', resume)
      window.removeEventListener('pagehide', clear)
      window.removeEventListener('pageshow', restored)
    }
  }, [id, error])

  return <section className="pass-qr" aria-label="입장 QR">
    {code ? <>
      <QRCodeSVG value={code.token} size={246} marginSize={4} level="M"
        title="모바일 티켓 입장 QR" />
      <strong role="timer">남은 시간 {code.seconds}초</strong>
      <p>시간이 지나면 QR이 자동으로 바뀝니다.</p>
    </> : error === 'retry' ? <>
      <p role="alert">입장 QR을 불러오지 못했습니다.</p>
      <button type="button" className="secondary" onClick={() => setError(null)}>다시 조회</button>
    </> : <p role="status">{error ?? '입장 QR을 확인하고 있습니다.'}</p>}
  </section>
}

export default function TicketDetail({ paused }) {
  const { id } = useParams()
  if (!/^[1-9]\d{0,17}$/.test(id)) return <TicketNotice title="모바일 티켓" status={400} />
  return <TicketView key={id} id={id} title="모바일 티켓">{ticket =>
    <TicketCard ticket={ticket} detail>
      {ticket.status === 'ACTIVE' && <Link className="secondary" to={'/transfer/new?ticket=' + ticket.ticketId}>이 티켓 양도하기</Link>}
      {!paused && ticket.status === 'ACTIVE' && <AccessCode key={ticket.ticketId} id={ticket.ticketId} />}
    </TicketCard>
  }</TicketView>
}
