import { DiscountPanel } from '../DiscountFields'
import { ArrowRight, ScanLine, CalendarDays, Users } from 'lucide-react'
import { formatPerformanceTime as time } from '../../api/performanceApi'
import FilterMenu from '../../common/FilterMenu'
import { useState } from 'react'
import { Link } from 'react-router'
import DashboardLayout from '../DashboardLayout'
import DashboardOverview, { Admission, Metric, Cover } from '../DashboardOverview'
import PerformanceManagement from '../PerformanceManagement'
import SessionManagement from '../SessionManagement'
import EntryGate, { canEnter, isToday } from '../../entry/EntryGate'
import OrganizerProfile from './OrganizerProfile'
import PerformanceRequest from './PerformanceRequest'

const menus = {request:'공연 등록 의뢰', entry:'현장 입장', profile:'주최자 정보'}

export default function OrganizerDashboard({entry}) {
  return <DashboardLayout entry={entry} menus={menus} page={OrganizerPage}/>
}

function OrganizerPage({tab,data,reload,now,focusId}) {
  const [edit,setEdit] = useState(null)
  const [message,set] = useState('')
  const {shows,sessions} = data
  if (tab==='overview') {
    const used = sessions.reduce((sum,row)=>sum+row.used,0)
    return <div className="ops-overview">
      <Field sessions={sessions} byId={new Map(shows.map(s=>[s.id,s]))} now={now}/>
      <DashboardOverview {...{data,now}}>
        <Metric icon={Users} label="누적 입장" value={used.toLocaleString()+'명'} to="?tab=sessions"/>
      </DashboardOverview>
    </div>
  }
  if (tab==='profile') return <OrganizerProfile/>
  if (tab==='entry') return <EntryGate {...{shows,sessions,reload,now,Cover}}/>
  if (tab==='sessions') return <SessionManagement {...{data,focusId,now}} actions={s=>
    isToday(s,now) && canEnter(s,now) && <Link className="primary" to={'/entry?session='+s.id}>현장 QR 확인</Link>}/>
  return <>
    {message && <p role="status">{message}</p>}
    {(tab==='request' || edit) && <PerformanceRequest key={edit?.id || 'new'} edit={edit || {}} data={data}
      reload={reload} cancel={edit ? ()=>setEdit(null) : null} onSaved={msg=>{setEdit(null);set(msg)}}/>}
    {tab==='shows' && <PerformanceManagement {...{data,tab,focusId}} actions={s=>
      s.status==='PUBLISHED' ? <DiscountPanel data={data} id={s.id}/> : ['DRAFT','REJECTED'].includes(s.status) && <button className="secondary"
        onClick={()=>{set('');setEdit(s);window.scrollTo(0,0)}}>공연 수정</button>}/>}
  </>
}

function Field({sessions,byId,now}) {
  const [choice,select] = useState('')
  const upcoming = sessions.filter(s=>['OPEN','CLOSED'].includes(s.status) && Date.parse(s.end)>now && byId.get(s.showId)?.status==='PUBLISHED')
  const row = upcoming.find(s=>s.id===choice) || upcoming[0]
  if (!row) return <section className="panel"><h2>현장 운영</h2><p>예정된 공연이 없습니다.</p><Link to="?tab=request">공연 등록 의뢰 →</Link></section>
  const show = byId.get(row.showId)
  const live = canEnter(row,now)
  return <section className="panel ops-field">
    <div className="ops-heading"><h2>현장 운영</h2><FilterMenu name="field" label="현황을 볼 공연과 회차" value={row.id}
      options={upcoming.map(s=>[s.id,(canEnter(s,now)?'입장 중 · ':'')+byId.get(s.showId).title+' · '+time(s.start)])}
      onSelect={(_,id)=>select(id)}/></div>
    <div className="ops-stage">
      <div className="ops-feature"><Cover show={show}/><div>
        <small>{live?'입장 가능':'입장 예정'}</small><h3>{show.title}</h3>
        <p>{time(row.start)} · {show.venueName}</p>
        <span>입장 시작 {time(Date.parse(row.start)-3600000)}</span>
      </div></div>
      <Admission {...row}/>
      <Link className="ops-scan" to={isToday(row,now) ? '/entry?session='+row.id : '?tab=sessions&show='+row.showId}>
        {isToday(row,now) ? <ScanLine size={34}/> : <CalendarDays size={34}/>}
        {live && isToday(row,now) ? 'QR 입장 확인' : isToday(row,now) ? '오늘의 회차 확인' : '회차 일정 보기'}<ArrowRight size={18}/></Link>
    </div>
  </section>
}
