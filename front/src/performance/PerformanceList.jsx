import { useEffect, useRef, useState } from 'react'
import { Check, ChevronDown, LayoutGrid, List } from 'lucide-react'
import { useSearchParams } from 'react-router'
import { categories, formatPerformanceTime, isBookingOpen, isBookingUpcoming } from '../api/performanceApi'
import PerformanceCard from '../common/PerformanceCard'

function FilterMenu({ name, label, value, options, onSelect }) {
  const [open, setOpen] = useState(false)
  const root = useRef(null)
  const trigger = useRef(null)
  const current = options.find(([key]) => key === value)?.[1] ?? options[0][1]

  useEffect(() => {
    if (!open) return
    function closeOutside(event) {
      if (!root.current?.contains(event.target)) setOpen(false)
    }
    document.addEventListener('pointerdown', closeOutside)
    document.addEventListener('focusin', closeOutside)
    return () => {
      document.removeEventListener('pointerdown', closeOutside)
      document.removeEventListener('focusin', closeOutside)
    }
  }, [open])

  function close() {
    setOpen(false)
    trigger.current.focus()
  }

  return (
    <div className="bk-filter" ref={root}
      onKeyDown={(e) => {
        if (open && e.key === 'Escape') close()
      }}
    >
      <button type="button" ref={trigger} className="bk-trigger"
        aria-label={label + ' · ' + current} aria-expanded={open}
        onClick={() => setOpen(!open)}>
        {current}<ChevronDown size={15} aria-hidden="true" />
      </button>
      {open && (
        <div className={'bk-options bk-' + name} role="group" aria-label={label}>
          {options.map(([key, text]) => (
            <button type="button" key={key} aria-pressed={value === key}
              onClick={() => { close(); onSelect(name, key) }}>
              {text}{value === key && <Check size={15} aria-hidden="true" />}
            </button>
          ))}
        </div>
      )}
    </div>
  )
}

export default function PerformanceList({ shows, genres = [] }) {
  const [params, setParams] = useSearchParams()
  const listView = params.get('view') === 'list'
  function changeView(list) {
    if (list === listView) return
    const next = new URLSearchParams(params)
    if (list) next.set('view', 'list')
    else next.delete('view')
    setParams(next, { replace: true, preventScrollReset: true })
  }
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
              <FilterMenu name="region" label="지역 선택" value={region} onSelect={update}
                options={[
                  ['', '전체 지역'],
                  ...[...new Set(shows.map((show) => show.region))].map((r) => [r, r]),
                ]} />
              <FilterMenu name="sort" label="정렬 순서" value={order || ''} onSelect={update}
                options={[
                  ['', upcoming ? '오픈순' : '추천순'],
                  ['date', '공연일순'],
                  ['price', '낮은 가격순 (시연)'],
                ]} />
              <div className="bk-view" role="group" aria-label="목록 표시 방식">
                <button type="button" aria-label="격자형 보기" title="격자형 보기"
                  aria-pressed={!listView} onClick={() => changeView(false)}>
                  <LayoutGrid size={18} aria-hidden="true" />
                </button>
                <button type="button" aria-label="목록형 보기" title="목록형 보기"
                  aria-pressed={listView} onClick={() => changeView(true)}>
                  <List size={20} aria-hidden="true" />
                </button>
              </div>
            </div>
          </div>
          <p className="bk-caption">시연용 공연 목록입니다. 일정과 장소는 실제 행사와 다를 수 있습니다.</p>
          <div className={listView ? 'bk-list' : 'bk-grid'}>
            {results.map((show) => (
              <PerformanceCard key={show.id} show={show} compact listView={listView}
                label={upcoming ? formatPerformanceTime(nextOpen(show)).slice(5) + ' 오픈' : undefined} />
            ))}
          </div>
          {!results.length && (
            <div className="panel bk-empty">
              <p>조건에 맞는 공연을 찾지 못했습니다.</p>
              <button className="secondary" onClick={() => setParams(listView ? { view: 'list' } : {})}>
                전체 공연 보기
              </button>
            </div>
          )}
        </>
      )}
    </div>
  )
}
