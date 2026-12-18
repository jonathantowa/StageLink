import { useEffect, useRef, useState } from 'react'
import { Link } from 'react-router'
import { ChevronLeft, X, Maximize2, Minimize2, Grid3X3, QrCode } from 'lucide-react'
import { selectTickets } from '../api/ticketApi'
import { selectVenueSeats } from '../api/performanceApi'
import { AccessCode } from './TicketDetail'
import { seatName, time } from './TicketList'
import './TicketPopup.css'

function SeatMap({ ticket }) {
  const [rows, setRows] = useState(null)
  const mine = useRef(null)
  useEffect(() => {
    const controller = new AbortController()
    const { signal } = controller
    selectVenueSeats(ticket.performanceId, signal).then(seats => {
      if (signal.aborted) return
      const target = seats.find(s => s.seatId === ticket.seatId)
      const section = target ? seats.filter(s => s.floorLabel === target.floorLabel &&
        s.sectionName === target.sectionName && s.rowLabel && s.seatNumber) : []
      const order = (a, b) => String(a).localeCompare(String(b), 'ko', { numeric: true })
      section.sort((a, b) => order(a.rowLabel, b.rowLabel) || order(a.seatNumber, b.seatNumber))
      const grouped = new Map()
      for (const s of section) {
        if (!grouped.has(s.rowLabel)) grouped.set(s.rowLabel, [])
        grouped.get(s.rowLabel).push(s)
      }
      setRows(section.includes(target) ? [...grouped] : [])
    }).catch(() => { if (!signal.aborted) setRows([]) })
    return () => controller.abort()
  }, [ticket])
  useEffect(() => {
    mine.current?.scrollIntoView({ block: 'center', inline: 'center' })
  }, [rows])
  if (!rows) return <p role="status">좌석도를 불러오고 있습니다.</p>
  if (!rows.length) return <p role="status">이 좌석의 배치를 확인할 수 없습니다.</p>
  return <>
    <p>내 구역 · 빨간색이 내 자리입니다.</p>
    <div className="wallet-map" tabIndex={0} aria-label="내 구역 좌석도">
      {rows.map(([row, seats]) => <div key={row}>
        <b>{row}열</b>
        {seats.map(s => s.seatId === ticket.seatId
          ? <strong key={s.seatId} ref={mine} aria-label={'내 좌석 ' + s.seatNumber + '번'}>{s.seatNumber}</strong>
          : <span key={s.seatId}>{s.seatNumber}</span>)}
      </div>)}
    </div>
    <small>열과 번호 순서로 표시해 실제 통로와 간격은 다를 수 있습니다.</small>
  </>
}

export default function TicketPopup({ user, onClose }) {
  const dialog = useRef(null)
  const [groups, setGroups] = useState(null)
  const [error, setError] = useState(false)
  const [ticket, select] = useState(null)
  const [mode, setMode] = useState('qr')
  useEffect(() => {
    dialog.current.scrollTop = 0
  }, [ticket, mode])
  useEffect(() => {
    const el = dialog.current
    el.showModal()
    return () => el.close()
  }, [])
  useEffect(() => {
    if (!user) return
    const controller = new AbortController()
    const { signal } = controller
    selectTickets(signal).then(data => {
      if (signal.aborted) return
      const sessions = new Map()
      const active = data.filter(t => t.status === 'ACTIVE')
      active.sort((a, b) => a.startsAt.localeCompare(b.startsAt))
      for (const item of active) {
        if (!sessions.has(item.sessionId)) sessions.set(item.sessionId, [])
        sessions.get(item.sessionId).push(item)
      }
      setGroups([...sessions.values()])
    }).catch(() => { if (!signal.aborted) setError(true) })
    return () => controller.abort()
  }, [user])
  function back() {
    if (mode !== 'qr') setMode('qr')
    else if (ticket) select(null)
    else onClose()
  }
  const large = mode === 'large'
  const map = mode === 'map'
  return <dialog ref={dialog} className="wallet" data-mode={mode} aria-labelledby="wallet-title"
    onCancel={e => { e.preventDefault(); back() }}
    onClick={e => { if (e.target === dialog.current) onClose() }}>
    <div className="wallet-body">
      <header>
        {ticket && <button aria-label="뒤로" onClick={back}><ChevronLeft /></button>}
        <strong id="wallet-title">{!ticket ? '모바일 티켓' : map ? '내 구역 좌석도' : '입장 QR 코드'}</strong>
        <button aria-label="닫기" onClick={onClose}><X /></button>
      </header>
      {ticket ? <>
        {!large && <h2>{ticket.performanceTitle}</h2>}
        {map ? <SeatMap ticket={ticket} /> : <AccessCode id={ticket.ticketId} />}
        <div className="wallet-tools">
          {!map && <button onClick={() => setMode(large ? 'qr' : 'large')}>
            {large ? <Minimize2 /> : <Maximize2 />}{large ? '원래 크기' : '크게 보기'}
          </button>}
          {!large && ticket.seatId && seatName(ticket.seatLabel) !== '자유입장' &&
            <button onClick={() => setMode(map ? 'qr' : 'map')}>
              {map ? <QrCode /> : <Grid3X3 />}{map ? '입장 QR' : '좌석도'}
            </button>}
        </div>
        {!large && <footer>
          <strong>{ticket.gradeName} · {seatName(ticket.seatLabel)}</strong>
          <div>{time(ticket.startsAt)} · {ticket.venueName}</div>
          <Link to={'/tickets/' + ticket.ticketId} onClick={onClose}>티켓 상세</Link>
        </footer>}
      </> : !user ? <Link to="/login?next=%2Ftickets" onClick={onClose}>로그인하고 티켓 보기</Link> : <>
        {error ? <p role="alert">티켓을 불러오지 못했습니다.</p>
          : !groups ? <p role="status">티켓을 확인하고 있습니다.</p>
          : !groups.length ? <p>현재 유효한 티켓이 없습니다.</p>
          : groups.map(items => <section className="wallet-show" key={items[0].sessionId}>
            <h2>{items[0].performanceTitle}</h2>
            <p>{time(items[0].startsAt)} · {items[0].venueName}</p>
            {items.map(t => <button key={t.ticketId} onClick={() => select(t)}>
              <span>{t.gradeName} · {seatName(t.seatLabel)}</span><QrCode aria-label="입장 QR 보기" />
            </button>)}
          </section>)}
        <Link to="/tickets" onClick={onClose}>전체 티켓 보기</Link>
      </>}
    </div>
  </dialog>
}
