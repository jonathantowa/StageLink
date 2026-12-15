import { useSearchParams } from 'react-router'
import { categories } from '../api/performanceApi'
import PerformanceCard from '../common/PerformanceCard'

import { inPeriod, timestamp } from '../utils/commonValidation'
export default function PerformanceList({ shows }) {
  const [params, setParams] = useSearchParams()
  const q = params.get('q')?.trim() || ''
  const category = params.get('category') || '전체'
  const region = params.get('region') || ''
  const status = params.get('status') || ''
  const order = params.get('sort')
  const update = (key, value) => {
    const next = new URLSearchParams(params)
    if (value) next.set(key, value)
    else next.delete(key)
    setParams(next)
  }
  const results = shows.filter(
    (show) =>
      (!status ||
        show.sessions.some(
          (t) =>
            t.status === '판매중' &&
            (status === 'open'
              ? inPeriod(t.open, t.close)
              : timestamp(t.open) > Date.now()),
        )) &&
      (category === '전체' || show.category === category) &&
      (!region || show.region === region) &&
      [show.title, show.venue, show.category, show.region]
        .join(' ')
        .toLowerCase()
        .includes(q.toLowerCase()),
  )
  if (order === 'date')
    results.sort((a, b) =>
      (a.dates[0] || '9999').localeCompare(b.dates[0] || '9999'),
    )
  if (order === 'price') results.sort((a, b) => a.price - b.price)
  return (
    <div className="page bk">
      <h1>{q ? '“' + q + '” 검색 결과' : '공연 둘러보기'}</h1>
      <div className="bk-chips">
        {[
          '전체',
          ...categories
            .map((c) => c.name)
            .filter((name) => !['공연장', '전체'].includes(name)),
        ].map((name) => (
          <button
            key={name}
            aria-pressed={category === name}
            onClick={() => update('category', name === '전체' ? '' : name)}
          >
            {name}
          </button>
        ))}
      </div>
      <div className="bk-liner">
        <select
          aria-label="판매 상태"
          value={status}
          onChange={(e) => update('status', e.target.value)}
        >
          <option value="">전체 공연</option>
          <option value="open">예매 가능</option>
          <option value="upcoming">오픈 예정</option>
        </select>
        <strong>총 {results.length}개 공연</strong>
        <div className="row-actions">
          <select
            aria-label="지역 선택"
            value={region}
            onChange={(e) => update('region', e.target.value)}
          >
            <option value="">전체 지역</option>
            {[...new Set(shows.map((show) => show.region))].map((value) => (
              <option key={value}>{value}</option>
            ))}
          </select>
          <select
            aria-label="정렬 순서"
            value={order || ''}
            onChange={(e) => update('sort', e.target.value)}
          >
            <option value="">추천순</option>
            <option value="date">공연일순</option>
            <option value="price">낮은 가격순</option>
          </select>
        </div>
      </div>
      <div className="bk-grid">
        {results.map((show) => (
          <PerformanceCard key={show.id} show={show} />
        ))}
      </div>
      {!results.length && (
        <div className="panel bk-empty">
          <p>조건에 맞는 공연을 찾지 못했습니다.</p>
          <button className="secondary" onClick={() => setParams({})}>
            전체 공연 보기
          </button>
        </div>
      )}
    </div>
  )
}
