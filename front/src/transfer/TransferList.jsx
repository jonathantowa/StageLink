import { useState } from 'react'
import { Link } from 'react-router'
import { isOpen } from '../api/transferApi'
import { money } from '../utils/format'

export default function TransferList({ shows, listings }) {
  const [q, search] = useState('')
  return (
    <div className="page">
      <h1>티켓 양도</h1>
      <input
        type="search"
        aria-label="양도 검색"
        placeholder="공연명, 공연장 또는 날짜"
        onChange={(e) => search(e.target.value)}
      />
      <div className="row-actions">
        <Link className="primary" to="/transfer/new">
          양도 등록
        </Link>
        <Link className="secondary" to="/transfer/history">
          내 양도 내역
        </Link>
        <Link className="secondary" to="/ai">
          AI 취소·양도 비교
        </Link>
      </div>
      {listings
        .filter(
          (l) =>
            isOpen(l) &&
            !l.orderStatus && !l.recipientId && !l.designatedEmail &&
            [
              shows.find((x) => x.id === l.showId)?.title,
              shows.find((x) => x.id === l.showId)?.venue,
              l.date,
            ]
              .join(' ')
              .includes(q),
        )
        .map((l) => (
          <section key={l.id} className="panel">
            <h2>{shows.find((s) => s.id === l.showId)?.title}</h2>
            <p>
              {l.date} {l.time} · {l.seat} · {money(l.price)}
            </p>
            <Link className="secondary" to={'/transfer/' + l.id}>
              상세 보기
            </Link>
          </section>
        ))}
    </div>
  )
}
