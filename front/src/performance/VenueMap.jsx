import { memo, useEffect, useRef, useState } from 'react'
import { Minus, Plus, RotateCcw } from 'lucide-react'
import { venueSeats } from '../api/reservationApi'
import { layoutSeats } from '../reservation/venueLayout'

// 확대할 때마다 전체 좌석을 다시 그리지 않는다.
const FloorPlan = memo(function FloorPlan({ seats, floor }) {
  const half = Math.max(5, ...seats.map(a => Math.abs(a.x))) + 1
  const top = Math.min(...seats.map(a => a.y)) - 1
  const height = Math.max(...seats.map(a => a.y)) - top + 1
  return <svg viewBox={[-half, top, half * 2, height].join(' ')} role="img"
    aria-label={floor + '층 기본 좌석도, 무대는 위쪽'}>
    {seats.map(a => <circle key={a.seatId} cx={a.x} cy={a.y} r=".38">
      <title>{a.sectionName}구역 {a.rowLabel}열 {a.seatNumber}번</title>
    </circle>)}
  </svg>
})

export default function VenueMap({ id, name }) {
  const [floors, setFloors] = useState(null)
  const [attempt, retry] = useState(0)
  const [level, setLevel] = useState(0)
  const [zoom, setZoom] = useState(1)
  const viewport = useRef(null)

  useEffect(() => {
    const controller = new AbortController()
    // 공개 공연장 API만 사용한다. 회차별 판매 좌석은 인증 후 예매 화면에서 조회한다.
    venueSeats(id, controller.signal).then(rows => {
      if (!controller.signal.aborted) setFloors(layoutSeats(rows, name))
    }).catch(() => {
      if (!controller.signal.aborted) setFloors(false)
    })
    return () => controller.abort()
  }, [id, name, attempt])

  if (floors === null) return <p role="status">좌석도를 불러오는 중입니다.</p>
  if (floors === false) return <p role="alert">좌석도를 불러오지 못했습니다.{' '}
    <button onClick={() => { setFloors(null); retry(attempt + 1) }}>다시 시도</button></p>
  if (!floors.length) return <p>등록된 좌석도가 없습니다.</p>
  const [floor, seats] = floors[level]
  if (seats[0].sectionName === '자유입장') return <p>자유입장 공연으로 지정 좌석이 없습니다.</p>

  function resize(next) {
    const box = viewport.current
    const centerX = (box.scrollLeft + box.clientWidth / 2) / box.scrollWidth
    const centerY = (box.scrollTop + box.clientHeight / 2) / box.scrollHeight
    setZoom(next)
    requestAnimationFrame(() => {
      if (next === 1) box.scrollTo(0, 0)
      else box.scrollTo(centerX * box.scrollWidth - box.clientWidth / 2,
        centerY * box.scrollHeight - box.clientHeight / 2)
    })
  }

  return <div className="pd-map">
    <strong>기본 좌석도</strong>
    <div className="pd-map-tools">
      <div role="group" aria-label="층 선택">
        {floors.map(([label], i) => <button key={label} aria-pressed={level === i}
          onClick={() => { setLevel(i); resize(1) }}>{label}층</button>)}
      </div>
      <div role="group" aria-label="좌석도 배율">
        <button aria-label="축소" disabled={zoom <= 1} onClick={() => resize(zoom - .5)}><Minus size={17}/></button>
        <output>{zoom * 100}%</output>
        <button aria-label="확대" disabled={zoom >= 5} onClick={() => resize(zoom + .5)}><Plus size={17}/></button>
        <button aria-label="전체 보기" onClick={() => resize(1)}><RotateCcw size={16}/></button>
      </div>
    </div>
    <div className="pd-map-scroll" ref={viewport} tabIndex={0} aria-label="좌석도 스크롤 영역" role="region">
      <div style={{ width: zoom * 100 + '%' }}>
        <div className="pd-map-stage">STAGE</div>
        <FloorPlan floor={floor} seats={seats}/>
      </div>
    </div>
    <small>{floor}층 전체 {seats.length.toLocaleString()}석 · 잔여 좌석은 로그인과 보안문자 인증 후 확인할 수 있습니다.</small>
  </div>
}
