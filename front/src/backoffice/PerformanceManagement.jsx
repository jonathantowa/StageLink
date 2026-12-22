import { useState } from 'react'
import { Link } from 'react-router'
import { Cover } from './DashboardOverview'

export const labels = {PUBLISHED:'승인 완료', PENDING:'승인 대기', REJECTED:'반려', DRAFT:'작성 중', OPEN:'판매 설정 완료', COMPLETED:'공연 종료', PAUSED:'판매 중지', CLOSED:'판매 종료', CANCELLED:'취소', ENDED:'종료'}

export default function PerformanceManagement({data, tab, focusId, actions}) {
  const [search, searchFor] = useState('')
  const [limit, more] = useState(20)
  const matches = title => title?.toLowerCase().includes(search.trim().toLowerCase())
  const visible = data.shows.filter(s => (!focusId || focusId===s.id) &&
    (matches(s.title) || matches(s.organizer))).reverse()
  const category = s => data.categories.find(c=>c.id===s.categoryId)?.name
  return <>
    {focusId && <Link className="secondary" to={'?tab='+tab}>전체 목록 보기</Link>}
    <div className="ops-toolbar"><strong>검색 결과 {visible.length}건</strong>
      <input type="search" aria-label="공연 검색" placeholder="공연명 또는 주최사 검색" value={search}
        onChange={e=>{searchFor(e.target.value);more(20)}}/></div>
      {!visible.length && <p className="panel">조건에 맞는 공연이 없습니다.</p>}
      {visible.slice(0,limit).map(s=><section className="panel" key={s.id}>
        <div className="ops-feature"><Cover show={s}/><div><small>{labels[s.status]||s.status}</small>
          <h3>{s.title}</h3><p>{[s.organizer,category(s),s.venueName].filter(Boolean).join(' · ')}</p>
          {s.reason && <p>반려 사유 · {s.reason}</p>}</div></div>
        <div className="ops-show-actions">{actions(s)}
        {s.status==='PUBLISHED' && <Link className="secondary" to={'/performances/'+s.id}> 공연 보기</Link>}</div>
      </section>)}
    {visible.length>limit && <button className="secondary" onClick={()=>more(limit+20)}>더 보기</button>}
  </>
}
