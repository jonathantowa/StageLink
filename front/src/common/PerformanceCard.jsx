import { useState } from 'react'
import { Link } from 'react-router'
export function Poster({ show: s }) {
  const [failed, setFailed] = useState(null)
  if (s.poster && failed !== s.poster)
    return (
      <img
        className="sl-poster sl-poster-compact"
        style={{ objectFit: 'cover', width: '100%' }}
        src={s.poster}
        loading="lazy"
        referrerPolicy="no-referrer"
        onError={() => setFailed(s.poster)}
        alt={s.title}
      />
    )
  return (
    <div
      className="sl-poster sl-poster-compact"
      style={{
        background: 'linear-gradient(145deg,' + s.colors.join(',') + ')',
      }}
    >
      <span className="sl-poster-eyebrow">{s.category}</span>
      <span className="sl-poster-art">{s.artwork}</span>
      <span className="sl-poster-subtitle">{s.subtitle}</span>
      <span className="sl-poster-caption">{s.title}</span>
      <span className="sl-poster-date">{s.period}</span>
    </div>
  )
}
export default function PerformanceCard({ show: s, label = s.tag, compact = false, listView = false, minPrice }) {
  return (
    <Link className="sl-performance-card" to={'/performances/' + s.id}>
      <div className="sl-card-cover">
        <Poster show={s} />
      </div>
      <div className="sl-card-text">
        <span className="sl-card-tag">
          {compact && label === '예매 기간 진행 중' ? '예매 중' : label}
          {listView && <span className="bk-category">{s.category}</span>}
        </span>
        <h3>{s.title}</h3>
        <p>{s.venue}</p>
        {minPrice != null && <strong>{minPrice.toLocaleString('ko-KR')}원부터</strong>}
        {listView && <p>{[s.duration, s.age].filter(Boolean).join(' · ')}</p>}
        <p>{compact ? s.period.replace(/\b(\d{2})(\d{2})-(\d{2})-(\d{2})/g, '$2.$3.$4') : s.period}</p>
      </div>
    </Link>
  )
}
