import DateField from '../common/Calendar'
import { Link, useSearchParams } from 'react-router'
import { Search, Ticket, SlidersHorizontal } from 'lucide-react'
import { formatPerformanceTime, regionNames } from '../api/performanceApi'
import { money } from '../utils/format'
import FilterMenu from '../common/FilterMenu'
import { Cover, TransferNav, useData } from './TransferUI'

const day = value => {
  const date = new Date(new Date(value).getTime() + 9 * 3600000)
  return value && Number.isFinite(date.getTime()) ? date.toISOString().slice(0,10) : ''
}
const daysLeft = value => (Date.parse(day(value)) - Date.parse(day(Date.now()))) / 86400000
const price = n => n === 0 ? '무료' : money(n)
const region = r => regionNames[r.regionCode] || r.regionCode
const unique = values => [...new Set(values.filter(Boolean))].sort()

export default function TransferList({ user }) {
  const query = useData('/transfers')
  const mine = useData(user ? '/transfers/me/listings' : null)
  const ids = new Set(mine.data?.map(r => r.listingId))
  const [params, setParams] = useSearchParams()
  const get = key => params.get(key) || ''
  function update(key, value) {
    const next = new URLSearchParams(params)
    if (value) next.set(key, value)
    else next.delete(key)
    setParams(next, {replace:true})
  }
  const all = query.data || []
  const shows = new Map()
  for (const row of all) {
    const group = shows.get(row.performanceId) || {row, count:0, min:row.totalAmount}
    group.count++
    group.min = Math.min(group.min, row.totalAmount)
    shows.set(row.performanceId, group)
  }
  const featured = [...shows.values()].sort((a,b) => b.count - a.count).slice(0,5)
  const selected = get('performance')
  const filter = (key, values, label) =>
    <div>{label}<FilterMenu name={key} label={label} value={get(key)} onSelect={update}
      options={[['','전체'], ...unique(values).map(v => [v,v])]} /></div>
  const rows = all.filter(r =>
    (!selected || selected === r.performanceId) &&
    (!get('category') || get('category') === r.categoryName) &&
    (!get('region') || get('region') === region(r)) &&
    (!get('grade') || get('grade') === r.gradeName) &&
    (!get('period') || (get('period') === 'week' ? daysLeft(r.startsAt) >= 7 : daysLeft(r.startsAt) <= Number(get('period')))) &&
    (!get('date') || get('date') === day(r.startsAt)) &&
    (!get('max') || r.totalAmount <= Number(get('max'))) &&
    (!get('free') || r.totalAmount === 0) &&
    (!get('discount') || r.totalAmount < r.faceAmount) &&
    (!get('soon') || Date.parse(r.expiresAt) <= Date.now()+86400000) &&
    [r.performanceTitle,r.venueName,r.castDescription,r.seatLabel,r.gradeName].join(' ')
      .toLowerCase().includes(get('q').trim().toLowerCase()))
  if (get('sort') === 'price') rows.sort((a,b) => a.totalAmount-b.totalAmount)
  if (get('sort') === 'end') rows.sort((a,b) => Date.parse(a.expiresAt)-Date.parse(b.expiresAt))
  return <div className="page sl-transfer tx-market">
    <TransferNav />
    <header className="tx-actions">
      <h1>공식 티켓 양도</h1>
      <div className="row-actions">
        <Link className="secondary" to="/transfer/history">내 거래 내역</Link>
        <Link className="primary" to="/transfer/new"><Ticket size={17}/> 판매 등록</Link>
      </div>
    </header>
    <label className="market-search"><Search size={18} aria-hidden/>
      <input type="search" aria-label="양도 티켓 검색" placeholder="공연명, 출연진, 공연장 검색"
        value={get('q')} onChange={e => update('q',e.target.value)}/>
    </label>
    {query.error ? <p role="alert">{query.error} <button onClick={query.reload}>다시 확인</button></p>
      : !query.data ? <p role="status">매물을 불러오고 있습니다.</p> : <>
      {selected ? <div className="tx-actions panel">
        <strong>{shows.get(selected)?.row.performanceTitle || '선택한 공연'}</strong>
        <Link to="/transfer">전체 공연 보기</Link>
      </div> : <>
        <div className="market-types">{['',...unique(all.map(r => r.categoryName))].map(c =>
          <button key={c} aria-pressed={get('category')===c} onClick={() => update('category',c)}>{c || '전체'}</button>)}</div>
        {!params.size && !!featured.length && <section>
          <h2>양도 티켓이 많은 공연</h2>
          <div className="market-covers">{featured.map(({row,count,min}) =>
            <Link key={row.performanceId} to={'/transfer?performance='+row.performanceId}>
              <div><Cover row={row}/><span>{count}매</span></div>
              <strong>{row.performanceTitle}</strong><b>{price(min)}부터</b>
            </Link>)}</div>
        </section>}
      </>}
      <div className="market-body">
        <aside className="panel">
          <div className="tx-actions"><strong><SlidersHorizontal size={16}/> 상세 조건</strong>
            <button onClick={() => setParams(selected ? {performance:selected} : {})}>초기화</button></div>
          <label>공연 날짜<DateField dateOnly value={get('date')} onChange={e => update('date',e.target.value)}/></label>
          <div>공연까지 남은 기간<FilterMenu name="period" label="공연까지 남은 기간" value={get('period')}
            onSelect={update} options={[[ '', '전체'],['3','3일 이내'],['5','5일 이내'],['week','7일 이상']]} /></div>
          {filter('region',all.map(region),'지역')}
          {filter('grade',all.map(r=>r.gradeName),'좌석 등급')}
          <label>최대 결제금액<input type="number" min="0" placeholder="원" value={get('max')} onChange={e=>update('max',e.target.value)}/></label>
          {[['free','무료 양도'],['discount','정가 미만'],['soon','24시간 내 마감']].map(([key,name]) =>
            <label key={key}><input type="checkbox" checked={!!get(key)} onChange={e=>update(key,e.target.checked?'1':'')}/> {name}</label>)}
        </aside>
        <section>
          <div className="tx-actions"><strong aria-live="polite">양도 티켓 {rows.length}매 · 수수료 포함</strong>
            <FilterMenu name="sort" label="정렬 순서" value={get('sort')} onSelect={update}
              options={[[ '', '최신순'],['price','낮은 가격순'],['end','마감 임박순']]} /></div>
          {rows.map(r => <Link key={r.listingId} to={'/transfer/'+r.listingId} className="market-row panel">
            <div><Cover row={r}/></div>
            <div><small><b>{daysLeft(r.startsAt) ? "D-" + daysLeft(r.startsAt) : "오늘"}</b> · {r.categoryName} · {region(r)} {ids.has(r.listingId) && <b> · 내가 등록한 티켓</b>}</small>
              <h2>{r.performanceTitle}</h2><p>{formatPerformanceTime(r.startsAt)} · {r.venueName}</p>
              <strong>{r.gradeName} · {r.seatLabel}</strong><small>양도 마감 {formatPerformanceTime(r.expiresAt)}</small>
            </div>
            <div><small>정가 {money(r.faceAmount)}</small>
              <b>{price(r.totalAmount)}</b>
              {r.totalAmount < r.faceAmount && <small>{money(r.faceAmount-r.totalAmount)} 절약</small>}
              <span>{ids.has(r.listingId) ? '매물 관리' : '상세 보기'} ›</span></div>
          </Link>)}
          {!rows.length && <p className="panel">{selected && !shows.has(selected) ? '이 공연에는 현재 양도 가능한 티켓이 없습니다.' : '조건에 맞는 양도 티켓이 없습니다.'}</p>}
        </section>
      </div>
    </>}
  </div>
}
