import { Cover } from './DashboardOverview'
import { useState } from 'react'
import { Link } from 'react-router'
import { canEnter } from '../entry/EntryGate'
import { labels } from './PerformanceManagement'
import { money } from '../utils/format'
import { formatPerformanceTime as time } from '../api/performanceApi'

export default function SessionManagement({data, focusId, now, actions}) {
  const [search, searchFor] = useState('')
  const [limit, more] = useState(20)
  const {shows,sessions} = data
  const matches = title => title?.toLowerCase().includes(search.trim().toLowerCase())
  const byId = new Map(shows.map(s=>[s.id,s]))
  const names = new Map(shows.map(s=>[s.id,s.title]))

  const rows = sessions.filter(s=>(!focusId || focusId===s.showId) && matches(names.get(s.showId))).sort((a,b)=>
    Number(canEnter(b,now))-Number(canEnter(a,now)) || Number(Date.parse(a.end)<=now)-Number(Date.parse(b.end)<=now)
    || (Date.parse(a.end)<=now ? -1 : 1)*(Date.parse(a.start)-Date.parse(b.start)))
  function saleStatus(s) {
    if (s.status==='CANCELLED') return '취소'
    if (canEnter(s,now)) return '입장 가능'
    if (Date.parse(s.end)<=now) return '공연 종료'
    if (s.status!=='OPEN') return labels[s.status] || s.status
    if (now>=Date.parse(s.closes)) return '판매 마감'
    if (now<Date.parse(s.opens)) return '판매 예정 · '+time(s.opens)
    return '판매 중'
  }
  return <>
    {focusId && <Link className="secondary" to="?tab=sessions">전체 목록 보기</Link>}
    <div className="ops-toolbar"><strong>검색 결과 {rows.length}건</strong>
      <input type="search" aria-label="공연 검색" placeholder="공연명 검색" value={search}
        onChange={e=>{searchFor(e.target.value);more(20)}}/></div>
    {!rows.length && <p className="panel">등록된 회차가 없습니다.</p>}
    {rows.slice(0,limit).map(s=><section className="panel" key={s.id}>
      <div className="ops-session">
        <div className="ops-feature">{byId.has(s.showId) && <Cover show={byId.get(s.showId)}/>}<div><small>{time(s.start)}　·　{saleStatus(s)}</small><br/><b>{names.get(s.showId)}</b><p>{byId.get(s.showId)?.venueName}</p></div></div>
        <span>판매<strong>{s.sold}매</strong></span><span>입장<strong>{s.used}명</strong></span>
        <span>취소<strong>{s.cancelled}매</strong></span><span>판매액<strong>{money(s.sales)}</strong></span>
      </div>
      <div className="ops-session-actions">{actions(s)}</div>
    </section>)}
    {rows.length>limit && <button className="secondary" onClick={()=>more(limit+20)}>더 보기</button>}
  </>
}
