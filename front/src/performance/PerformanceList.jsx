import { useSearchParams } from 'react-router'
import { categories, formatPerformanceTime, isBookingOpen, isBookingUpcoming } from '../api/performanceApi'
import PerformanceCard from '../common/PerformanceCard'

export default function PerformanceList({ shows, genres = [] }) {
  const [params, setParams] = useSearchParams()
  const q = params.get('q')?.trim() || ''
  const category = params.get('category') || '전체'
  const region = params.get('region') || ''
  const status = params.get('status') || ''
  const upcoming = status === 'upcoming'
  const ranking = status === 'ranking'
  const order = params.get('sort')
  const nextOpen = (s) => Math.min(...s.sessions.filter(isBookingUpcoming).map((t) => Date.parse(t.open)))
  const update = (key, value) => {
    const next = new URLSearchParams(params)
    if (key === 'status') next.delete('sort')
    if (value) next.set(key, value)
    else next.delete(key)
    setParams(next)
  }
  const results = ranking ? [] : shows.filter(
    (show) =>
      (!status ||
        show.sessions.some(status === 'open' ? isBookingOpen : isBookingUpcoming)) &&
      (category === '전체' || show.category === category) &&
      (!region || show.region === region) &&
      [show.title, show.venue, show.category, show.region]
        .join(' ')
        .toLowerCase()
        .includes(q.toLowerCase()),
  )
  if (upcoming && !order) results.sort((a, b) => nextOpen(a) - nextOpen(b))
  if (order === 'date')
    results.sort((a, b) =>
      (a.dates[0] || '9999').localeCompare(b.dates[0] || '9999'),
    )
  if (order === 'price') results.sort((a, b) => a.demoPrice - b.demoPrice)
  return (
    <div className="page bk">
      <h1>{q ? '“' + q + '” 검색 결과' : '공연 둘러보기'}</h1>
      <div className="bk-tabs" role="group" aria-label="공연 보기">
        {Object.entries({ '': '전체 공연', open: '예매 가능', upcoming: '오픈 예정', ranking: '랭킹' })
          .map(([key, title]) => (
            <button key={key} aria-pressed={status === key} onClick={() => update('status', key)}>
              {title}
            </button>
          ))}
      </div>
      {ranking ? (
        <div className="panel bk-empty">
          <h2>예매 랭킹</h2>
          <p>예매 집계가 시작되면 공연별 순위를 확인하실 수 있습니다.</p>
          <button className="secondary" onClick={() => update('status', '')}>전체 공연 보기</button>
        </div>
      ) : (
        <>
          <div className="bk-genres" role="group" aria-label="장르">
            {[
              '전체',
              ...new Set([...categories, ...genres]
                .map((c) => c.name)
                .filter((name) => !['공연장', '전체'].includes(name))),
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
                <option value="">{upcoming ? '오픈순' : '추천순'}</option>
                <option value="date">공연일순</option>
                <option value="price">낮은 가격순 (시연)</option>
              </select>
            </div>
          </div>
          <p className="bk-caption">시연용 공연 목록입니다. 일정과 장소는 실제 행사와 다를 수 있습니다.</p>
          <div className="bk-grid">
            {results.map((show) => (
              <PerformanceCard key={show.id} show={show}
                label={upcoming ? formatPerformanceTime(nextOpen(show)).slice(5) + ' 오픈' : undefined} />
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
        </>
      )}
    </div>
  )
}
