import { useState, useRef } from 'react'
import { layoutSeats, recommend } from './venueLayout'
import { Check, Minus, Plus, RotateCcw } from 'lucide-react'
import { money } from '../utils/format'
import { seatPrice } from '../api/reservationApi'

export default function ReservationSeat(props) {
  return props.session.inventory ? <VenueSeats key={props.session.id} {...props}/> : <DemoSeats {...props}/>
}

function VenueSeats({ session, venue, taken, picked, limit, onPick }) {
  const [level, setLevel] = useState(0)
  const [scale, setScale] = useState(1)
  const [notice, setNotice] = useState('')
  const scroller = useRef(null)
  const floors = layoutSeats(session.inventory, venue)
  const [, seats] = floors[level]
  const available = a => a.bookable && !taken.has(a.label)
  const standing = seats[0].sectionName === '자유입장'
  const [selectedGrade, setSelectedGrade] = useState(null)
  const grades = new Map()
  for (const [, items] of floors) {
    for (const a of items) {
      if (!grades.has(a.gradeId)) grades.set(a.gradeId, { ...a, remaining: 0 })
      if (available(a) && !a.accessible) grades.get(a.gradeId).remaining++
    }
  }
  const gradeId = grades.size === 1 ? grades.keys().next().value : selectedGrade
  const zones = new Map()
  for (const a of seats) {
    if (!zones.has(a.sectionName)) zones.set(a.sectionName, [])
    if (available(a)) zones.get(a.sectionName).push(a)
  }
  const width = 2 * Math.max(3, ...seats.map(a => Math.abs(a.x))) + 2
  const top = Math.min(0, ...seats.map(a => a.y))
  const height = Math.max(...seats.map(a => a.y)) - top + 2
  const maxScale = Math.max(3, Math.ceil(width / 7))

  function zoomTo(next, target) {
    const box = scroller.current
    const chart = box.querySelector('.rs-chart')
    const x = target ? target.offsetLeft : box.scrollLeft + box.clientWidth / 2 - chart.offsetLeft
    const y = target ? target.offsetTop : box.scrollTop + box.clientHeight / 2 - chart.offsetTop
    setScale(next)
    requestAnimationFrame(() => box.scrollTo(chart.offsetLeft + x * next / scale - box.clientWidth / 2,
      chart.offsetTop + y * next / scale - box.clientHeight / 2))
  }

  function auto(count) {
    const next = recommend(floors, count, available, gradeId, standing)
    if (next.length !== count) return setNotice(standing ? '입장권이 부족합니다.' :
      count === 2 ? '선택한 등급에 남은 연석이 없습니다.' : '자동 선택 가능한 좌석이 없습니다.')
    setNotice('')
    setLevel(floors.findIndex(([floor]) => floor === next[0].floorLabel))
    onPick(next.map(a => a.label))
    if (!standing) requestAnimationFrame(() => {
      const board = scroller.current
      const target = board?.querySelector('[aria-pressed=true]')
      if (target) board.scrollTo(target.offsetLeft - board.clientWidth / 2, target.offsetTop + target.offsetParent.offsetTop - board.clientHeight / 2)
    })
  }

  return <>
    <div className="rs-key">
      {[...grades.values()].map(a => grades.size === 1 ? <span key={a.gradeId}>
        <i className={a.gradeName === 'VIP' ? 'rs-vip' : ''}/>{a.gradeName} {money(a.baseAmount)}
      </span> : <button type="button" key={a.gradeId} aria-pressed={gradeId === a.gradeId}
        disabled={!a.remaining} onClick={() => { setSelectedGrade(a.gradeId); setNotice('') }}>
        <i className={a.gradeName === 'VIP' ? 'rs-vip' : ''}/>{a.gradeName} {money(a.baseAmount)}
        <small>{a.remaining ? a.remaining.toLocaleString() + '석' : '자동 선택 불가'}</small>
      </button>)}
      {!standing && <span><i className="rs-unavailable"/>선택 불가</span>}
    </div>
    <div className="rs-auto">
      <strong>{standing ? '입장권 수량' : gradeId ? '전 층 무작위 선택' : '자동 선택할 등급을 먼저 눌러주세요'}</strong>
      {[1,2].map(n => <button type="button" key={n} disabled={n > limit || !(grades.get(gradeId)?.remaining >= n)} onClick={() => auto(n)}>
        {standing ? n + '매' : n === 1 ? '1석 자동 선택' : '2석 연석 자동 선택'}
      </button>)}
    </div>
    {notice && <p role="status" className="text-center">{notice}</p>}
    {standing ? <p className="text-center">자유입장 · 잔여 {seats.filter(available).length}매</p> : <>
      <div className="rs-levels">
        {floors.map(([floor, items], i) => <button key={floor} aria-pressed={i === level}
          onClick={() => { setLevel(i); setScale(1); scroller.current.scrollTo(0,0) }}>
          {floor}층 · {items.filter(available).length.toLocaleString()}석
        </button>)}
      </div>
      {zones.size > 1 && <div className="rs-zones" aria-label="구역별 잔여석">
        {[...zones].sort(([a],[b]) => a.localeCompare(b,'ko')).map(([name, free]) =>
          <button key={name} disabled={!free.length} onClick={() => {
            const a = free[Math.floor(free.length / 2)]
            const target = scroller.current.querySelector('[data-seat="' + a.sessionSeatId + '"]')
            zoomTo(Math.max(1, Math.ceil(scale * 28 / target.offsetWidth)), target)
          }}>{name} <b>{free.length || '매진'}</b></button>)}
      </div>}
      <div className="rs-scroll" ref={scroller}>
        <div className="rs-surface" style={{ '--width':width, '--height':height, '--scale':scale }}>
          <div className="rs-stage">STAGE</div>
          <div className="rs-chart">
            {seats.map(a => {
              const active = picked.includes(a.label)
              const label = a.label + (a.accessible ? ' 휠체어석' : '') + ' · ' + (available(a) ? a.gradeName + ' ' + money(a.baseAmount) : '선택 불가')
              return <button key={a.sessionSeatId} data-seat={a.sessionSeatId} title={label} aria-label={label} aria-pressed={active}
                style={{left: (50 + a.x / width * 100) + '%', top: (a.y - top + .5) / height * 100 + '%'}}
                className={!available(a) ? 'rs-unavailable' : a.gradeName === 'VIP' ? 'rs-vip' : ''}
                disabled={!available(a) || (!active && picked.length >= limit)}
                onClick={e => {
                  if (!active && e.detail && e.currentTarget.offsetWidth < 20) {
                    zoomTo(Math.min(maxScale, Math.ceil(scale * 30 / e.currentTarget.offsetWidth)), e.currentTarget)
                    setNotice('확대된 좌석에서 번호를 선택해 주세요.')
                    return
                  }
                  setNotice('')
                  onPick(active ? picked.filter(x => x !== a.label) : [...picked,a.label])
                }}>
                {active ? '✓' : a.accessible ? '♿' : a.seatNumber}
              </button>
            })}
          </div>
        </div>
      </div>
      <div className="rs-zoom">
        <button aria-label="축소" disabled={scale <= .5} onClick={() => zoomTo(scale - .5)}><Minus size={16}/></button>
        <button onClick={() => { setScale(1); scroller.current.scrollTo(0,0) }}><RotateCcw size={14}/> 전체 보기</button>
        <button aria-label="확대" disabled={scale >= maxScale} onClick={() => zoomTo(scale + .5)}><Plus size={16}/></button>
      </div>
    </>}
  </>
}

function DemoSeats({
  grid, cols, session, taken, blocked, picked, limit, onPick,
}) {
  const [zoom, setZoom] = useState(1)
  const middle = Math.floor(cols / 2)
  return (
    <>
      <div className="rs-scroll">
        <div className="rs-map" style={{ '--cols': cols, '--zoom': zoom }}>
          <div className="rs-stage">STAGE</div>
          {Array.from({ length: grid.length / cols }, (_, row) => (
            <div className="rs-row" key={row}>
              <span>{String.fromCharCode(65 + row)}</span>
              {grid.slice(row * cols, (row + 1) * cols).map((seat, col) => {
                const active = picked.includes(seat)
                const unavailable = taken.has(seat) || blocked(seat)
                const grade = row < session.topRows ? session.premium : session.grade
                const label = seat + ' · ' + (unavailable ? '선택 불가' : grade + ' ' + money(seatPrice(session, seat)))
                return <button key={seat} title={label} aria-label={label} aria-pressed={active}
                  style={col === middle ? { marginLeft: 'var(--aisle)' } : undefined}
                  className={unavailable ? 'rs-unavailable' : row < session.topRows ? 'rs-vip' : ''}
                  disabled={unavailable || (!active && picked.length >= limit)}
                  onClick={() => onPick(active ? picked.filter(x => x !== seat) : [...picked, seat])}>
                  {active ? <Check size={16} strokeWidth={3}/> : col + 1}
                </button>
              })}
              <span>{String.fromCharCode(65 + row)}</span>
            </div>
          ))}
        </div>
      </div>
      <div className="rs-zoom">
        <button aria-label="축소" disabled={zoom <= 1} onClick={() => setZoom(zoom - .25)}><Minus size={16}/></button>
        <button aria-label="기본 크기로" onClick={() => setZoom(1)}><RotateCcw size={14}/> {zoom * 100}%</button>
        <button aria-label="확대" disabled={zoom >= 2} onClick={() => setZoom(zoom + .25)}><Plus size={16}/></button>
      </div>
    </>
  )
}
