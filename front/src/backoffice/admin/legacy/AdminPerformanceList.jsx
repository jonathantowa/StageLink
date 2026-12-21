import { useState } from 'react'
import { Link } from 'react-router'
import ConfirmDialog from '../../../common/ConfirmDialog'
export default function AdminPerformanceList({
  shows,
  setShows,
  bookings,
  listings,
}) {
  const [q, set] = useState(''),
    [target, ask] = useState(null)
  return (
    <section className="panel">
      <div className="sl-line">
        <h2>공연 목록</h2>
        <Link className="primary" to="/admin/new">
          공연 등록
        </Link>
      </div>
      <input
        aria-label="공연 검색"
        placeholder="공연명 또는 공연장"
        onChange={(e) => set(e.target.value)}
      />
      {shows
        .filter((s) => (s.title + s.venue).includes(q))
        .map((s) => {
          const linked = [...bookings, ...listings].some(
            (b) => b.showId === s.id,
          )
          return (
            <div className="sl-line" key={s.id}>
              <div>
                {s.title} · {s.status}
                <small>
                  {s.venue} · {s.sessions.length}회차{' '}
                  {linked && ' · 거래 내역 보존'}
                </small>
              </div>
              <div className="row-actions">
                {s.status === '승인 대기' && <button className="primary" onClick={() =>
                  setShows(shows.map(row => row.id === s.id ? {...row, status:'공개'} : row))}>승인 및 공개</button>}
                <Link className="secondary" to={'/admin/edit/' + s.id}>
                  수정
                </Link>
                <Link className="secondary" to={'/admin/sessions?show=' + s.id}>
                  회차
                </Link>
                <Link className="secondary" to={'/admin/policies?show=' + s.id}>
                  정책
                </Link>
                <button
                  disabled={linked}
                  className="secondary"
                  onClick={() => ask(s)}
                >
                  삭제
                </button>
              </div>
            </div>
          )
        })}
      {target && (
        <ConfirmDialog
          label="공연 삭제"
          onClose={() => ask(null)}
          onConfirm={() => {
            setShows(shows.filter((x) => x !== target))
            ask(null)
          }}
        >
          {target.title}의 등록 회차와 정책도 함께 삭제됩니다.
        </ConfirmDialog>
      )}
    </section>
  )
}
