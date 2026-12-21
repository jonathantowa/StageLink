import { nextId } from '../../../utils/demoId'
import { useState } from 'react'
import Alert from '../../../common/Alert'
import ConfirmDialog from '../../../common/ConfirmDialog'
import { fields, validPhone } from '../../../utils/commonValidation'
import { seatGrid } from '../../../api/reservationApi'
export default function AdminVenue({ venues, setVenues, shows, setShows }) {
  const [id, select] = useState(venues[0]?.id || ''),
    [error, set] = useState(''),
    [remove, ask] = useState(false)
  const v = venues.find((x) => x.id === id) || {
    rows: 6,
    cols: 10,
    blocked: [],
  }
  const linked = shows.some((s) => s.venueId === id)
  const locked = shows.some((s) => s.venueId === id && s.sessions.length)
  function change(value) {
    select(value)
    set('')
  }
  function save(e) {
    e.preventDefault()
    const d = fields(e.target)
    if (
      !d.name ||
      !d.region ||
      venues.some((x) => x.id !== id && x.name === d.name)
    )
      return set('공연장명과 지역 또는 이름 중복을 확인하세요.')
    if (d.phone && !validPhone(d.phone)) return set('연락처를 확인해 주세요.')
    const next = {
      ...v,
      ...d,
      id: id || nextId(),
      rows: +d.rows,
      cols: +d.cols,
    }
    next.blocked = v.blocked.filter((x) => seatGrid(next).includes(x))
    setVenues(
      id ? venues.map((x) => (x.id === id ? next : x)) : [...venues, next],
    )
    setShows(
      shows.map((s) =>
        s.venueId === id ? { ...s, venue: d.name, region: d.region } : s,
      ),
    )
    change(next.id)
  }
  function toggle(seat) {
    setVenues(
      venues.map((x) =>
        x !== v
          ? x
          : {
              ...x,
              blocked: x.blocked.includes(seat)
                ? x.blocked.filter((y) => y !== seat)
                : [...x.blocked, seat],
            },
      ),
    )
  }
  return (
    <section className="panel">
      <h2>공연장 및 기본 좌석</h2>
      <div className="row-actions">
        <select
          aria-label="공연장 선택"
          value={id}
          onChange={(e) => change(e.target.value)}
        >
          <option value="">새 공연장</option>
          {venues.map((x) => (
            <option key={x.id} value={x.id}>
              {x.name}
            </option>
          ))}
        </select>
        <button className="secondary" onClick={() => change('')}>
          신규 등록
        </button>
      </div>
      <form className="sl-form" key={id} onSubmit={save}>
        <div className="sl-fields">
          <label>
            공연장명
            <input required name="name" maxLength={200} defaultValue={v.name} />
          </label>
          <label>
            지역
            <input required name="region" defaultValue={v.region} />
          </label>
          <label>
            주소
            <input name="address" defaultValue={v.address} />
          </label>
          <label>
            연락처
            <input type="tel" name="phone" defaultValue={v.phone} />
          </label>
          <label>
            행 수 (A~Z)
            <input
              name="rows"
              type="number"
              min="1"
              max="26"
              required
              readOnly={locked}
              defaultValue={v.rows}
            />
          </label>
          <label>
            행당 좌석 수
            <input
              name="cols"
              type="number"
              min="1"
              max="50"
              required
              readOnly={locked}
              defaultValue={v.cols}
            />
          </label>
        </div>
        <Alert>{error}</Alert>
        <div className="row-actions">
          <button className="primary">공연장 저장</button>
          {id && (
            <button
              type="button"
              className="secondary"
              disabled={linked}
              onClick={() => ask(true)}
            >
              삭제
            </button>
          )}
        </div>
      </form>
      {id && (
        <>
          <h3>기본 좌석 · {v.rows * v.cols - v.blocked.length}석</h3>
          <p>
            {locked
              ? '등록된 회차가 있어 기본 좌석을 고정했습니다. 회차별 판매 제외 좌석은 회차 관리에서 설정하세요.'
              : '좌석을 누르면 사용 여부가 즉시 전환됩니다.'}
          </p>
          <div className="sl-map">
            <div
              className="seatmap"
              style={{
                gridTemplateColumns: 'repeat(' + v.cols + ',minmax(32px,1fr))',
              }}
            >
              {seatGrid(v).map((seat) => (
                <button
                  disabled={locked}
                  key={seat}
                  className={v.blocked.includes(seat) ? 'active' : ''}
                  aria-pressed={v.blocked.includes(seat)}
                  onClick={() => toggle(seat)}
                >
                  {seat.replace('열 ', '').replace('번', '')}
                </button>
              ))}
            </div>
          </div>
        </>
      )}
      {remove && (
        <ConfirmDialog
          label="공연장 삭제"
          onConfirm={() => {
            setVenues(venues.filter((x) => x !== v))
            change('')
            ask(false)
          }}
          onClose={() => ask(false)}
        >
          {v.name} 기본 좌석도 삭제됩니다.
        </ConfirmDialog>
      )}
    </section>
  )
}
