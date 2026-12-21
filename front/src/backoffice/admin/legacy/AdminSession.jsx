import DateField from '../../../common/Calendar'
import { nextId } from '../../../utils/demoId'
import { useState } from 'react'
import { useSearchParams, Link } from 'react-router'
import { sessionError } from '../../../utils/performanceValidation'
import { fields } from '../../../utils/commonValidation'
import { seatGrid } from '../../../api/reservationApi'
import { withSessions } from '../../../api/performanceApi'
import Alert from '../../../common/Alert'
import ConfirmDialog from '../../../common/ConfirmDialog'
export default function AdminSession({
  shows,
  setShows,
  venues,
  bookings,
  listings,
}) {
  const [p, setP] = useSearchParams(),
    [edit, choose] = useState(''),
    [error, set] = useState(''),
    [remove, ask] = useState(null)
  const s = shows.find((x) => x.id === p.get('show')) || shows[0]
  if (p.has('show') && p.get('show') !== s?.id)
    return <Link to="/admin">관리 가능한 공연 선택</Link>
  if (!s) return <Link to="/admin/new">공연을 먼저 등록하세요</Link>
  const v = venues.find((x) => x.id === s.venueId)
  const t = s.sessions.find((x) => x.id === edit) || {
    grade: '일반',
    premium: 'VIP',
    price: s.price,
    topPrice: s.price + 10000,
    topRows: Math.min(2, v.rows),
    limit: 2,
    blocked: [],
  }
  const linked = (x) =>
    [...bookings, ...listings].some(
      (b) => b.showId === s.id && b.date + 'T' + b.time === x.start,
    )
  function reset(id = '') {
    set('')
    choose(id)
  }
  function update(rows) {
    setShows(shows.map((x) => (x === s ? withSessions(x, rows) : x)))
    reset()
    ask(null)
  }
  function save(e) {
    e.preventDefault()
    const form = e.target,
      d = fields(form),
      msg = sessionError(d, s.sessions, edit)
    if (msg) return set(msg)
    if (![1, 2].includes(+d.limit)) return set('회원별 매수는 1~2매로 지정해 주세요.')
    const blocked = new FormData(form).getAll('blocked')
    const next = {
      ...d,
      id: edit || nextId(),
      blocked,
      price: +d.price,
      topPrice: +d.topPrice,
      topRows: +d.topRows,
      limit: +d.limit,
    }
    if (next.topPrice < next.price)
      return set('우대 구역 가격을 일반 구역 이상으로 입력해 주세요.')
    if (
      [...bookings, ...listings].some(
        (b) =>
          b.showId === s.id &&
          b.date + 'T' + b.time === d.start &&
          (b.seats || [b.seat]).some((seat) => blocked.includes(seat)),
      )
    )
      return set('거래 좌석은 판매 제외로 변경할 수 없습니다.')
    update([...s.sessions.filter((x) => x.id !== edit), next])
  }
  return (
    <section className="panel">
      <h2>회차와 등급별 가격</h2>
      <div className="row-actions">
        <select
          aria-label="공연 선택"
          value={s.id}
          onChange={(e) => {
            setP({ show: e.target.value })
            reset()
          }}
        >
          {shows.map((x) => (
            <option key={x.id} value={x.id}>
              {x.title}
            </option>
          ))}
        </select>
        <button className="secondary" onClick={() => reset()}>
          새 회차
        </button>
      </div>
      {s.sessions.map((x) => (
        <div key={x.id} className="sl-line">
          <div>
            {x.start.replace('T', ' ')} · {x.status}
            <small>
              {x.grade} {x.price.toLocaleString()}원 / {x.premium}{' '}
              {x.topPrice.toLocaleString()}원
            </small>
          </div>
          <div className="row-actions">
            <button className="secondary" onClick={() => reset(x.id)}>
              수정
            </button>
            <button
              disabled={linked(x)}
              className="secondary"
              onClick={() => ask(x)}
            >
              삭제
            </button>
          </div>
        </div>
      ))}
      <form key={s.id + edit} className="sl-form mt-4" onSubmit={save}>
        <h3>{edit ? '회차 수정' : '회차 등록'} · 한국 시간</h3>
        <div className="sl-fields">
          {Object.entries({
            start: '공연 시작',
            end: '공연 종료',
            open: '예매 시작',
            close: '예매 마감',
            cancel: '취소 마감',
          }).map(([k, label]) => (
            <label key={k}>
              {label}
              <DateField
                name={k}
                required
                readOnly={k === 'start' && !!edit && linked(t)}
                defaultValue={t[k]}
              />
            </label>
          ))}
          <label>
            판매 상태
            <select name="status" defaultValue={t.status}>
              <option>판매중</option>
              <option>판매중지</option>
            </select>
          </label>
          <label>
            일반 구역 등급
            <input name="grade" required defaultValue={t.grade} />
          </label>
          <label>
            일반 가격 (원)
            <input
              name="price"
              required
              min="0"
              max="999999999999"
              type="number"
              defaultValue={t.price}
            />
          </label>
          <label>
            앞쪽 구역 등급
            <input name="premium" required defaultValue={t.premium} />
          </label>
          <label>
            앞쪽 구역 가격 (원)
            <input
              name="topPrice"
              required
              min="0"
              max="999999999999"
              type="number"
              defaultValue={t.topPrice}
            />
          </label>
          <label>
            앞쪽 구역 행 수
            <input
              type="number"
              name="topRows"
              min="0"
              max={v.rows}
              required
              defaultValue={t.topRows}
            />
          </label>
          <label>
            회원별 매수 제한
            <input
              type="number"
              name="limit"
              min="1"
              max="2"
              required
              defaultValue={t.limit}
            />
          </label>
        </div>
        <details>
          <summary>판매 제외 좌석 선택</summary>
          <div className="sl-seats">
            {seatGrid(v)
              .filter((a) => !v.blocked.includes(a))
              .map((a) => (
                <label key={a}>
                  <input
                    type="checkbox"
                    name="blocked"
                    value={a}
                    defaultChecked={t.blocked.includes(a)}
                  />
                  {a}
                </label>
              ))}
          </div>
        </details>
        <Alert>{error}</Alert>
        <button className="primary mt-3">회차 저장</button>
      </form>
      {remove && (
        <ConfirmDialog
          label="회차 삭제"
          onClose={() => ask(null)}
          onConfirm={() => update(s.sessions.filter((x) => x !== remove))}
        >
          {remove.start} 회차를 삭제하시겠습니까?
        </ConfirmDialog>
      )}
    </section>
  )
}
