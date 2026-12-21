import { useState } from 'react'
import { Link } from 'react-router'
import { CalendarDays, Ticket, ClipboardList, Check } from 'lucide-react'
import { money } from '../utils/format'

export function Cover({show}) {
  const [failed, set] = useState('')
  return <span className="ops-cover">{show.poster && failed!==show.poster && !show.poster.startsWith('/dev-assets/')
    ? <img src={show.poster} alt="" loading="lazy" referrerPolicy="no-referrer" onError={()=>set(show.poster)}/>
    : <Ticket size={26}/>}</span>
}

export function Metric({icon:Icon,label,value,to}) {
  const content = <><span><Icon size={17}/>{label}</span><strong>{value}</strong></>
  return to ? <Link to={to}>{content}</Link> : <div>{content}</div>
}

export function Admission({sold,used}) {
  const percent = sold ? Math.round(100*used/sold) : 0
  return <div className="ops-admit">
    <div className="ops-ring" style={{'--used':percent+'%'}}><b>{sold?percent+'%':'—'}</b></div>
    <div><strong>입장 {used.toLocaleString()}명</strong><p>판매 {sold.toLocaleString()}매</p>
      <span>미입장 {(sold-used).toLocaleString()}명</span></div>
  </div>
}

function Requests({admin,shows,sessions,now}) {
  const status = {PENDING:'검토 중',REJECTED:'보완 필요',DRAFT:'작성 중',PUBLISHED:'승인 완료'}
  const rows = shows.filter(s=>admin?s.status==='PENDING':status[s.status]).sort((a,b)=>Number(b.id)-Number(a.id))
  const path = admin?'?tab=requests':'?tab=shows'
  return <section className="panel">
    <div className="ops-heading"><h2>{admin?'승인 대기 의뢰':'최근 등록 의뢰'}</h2><Link to={path}>전체 보기 →</Link></div>
    {!rows.length && <p>{admin?'검토를 기다리는 의뢰가 없습니다.':'접수한 등록 의뢰가 없습니다.'}</p>}
    {rows.slice(0,4).map(s=>{
      const opened = s.status==='PUBLISHED' && sessions.some(r=>r.showId===s.id && r.status!=='CANCELLED' && Date.parse(r.opens)<=now)
      const phase = opened ? 3 : s.status==='PUBLISHED'?2:1
      return <Link className="ops-request" key={s.id} to={path+'&show='+s.id}>
        <Cover show={s}/><div><b>{s.title}</b><p>{[s.organizer,s.venueName].filter(Boolean).join(' · ')}</p>
          {!admin && <div className="ops-steps">{['접수',s.status==='REJECTED'?'반려':'검토','승인','판매 개시'].map((step,i)=>
            <span key={step} className={i<=phase?'done':''}>{i<phase && <Check size={12}/>}{step}</span>)}</div>}
        </div><small>{admin?'검토하기':opened?'판매 개시':status[s.status]}</small>
      </Link>
    })}
    {!admin && <Link className="secondary" to="?tab=request">+ 공연 등록 의뢰</Link>}
  </section>
}

export default function DashboardOverview({admin,data,now,children}) {
  const {shows,sessions} = data
  const byId = new Map(shows.map(s=>[s.id,s]))
  const totals = new Map()
  for (const row of sessions) totals.set(row.showId,(totals.get(row.showId)||0)+row.sold)
  const ranking = [...totals].filter(([,n])=>n>0).sort((a,b)=>b[1]-a[1]).slice(0,5)
  const sum = key => sessions.reduce((n,s)=>n+s[key],0)
  const sold = sum('sold')
  const selling = new Set(sessions.filter(s=>s.status==='OPEN' && Date.parse(s.opens)<=now && Date.parse(s.closes)>now).map(s=>s.showId))
  const pending = shows.filter(s=>s.status==='PENDING').length
  return <>
    <div className="ops-stats">
      <Metric icon={ClipboardList} label="승인 대기" value={pending+'건'} to={admin?'?tab=requests':'?tab=shows'}/>
      <Metric icon={CalendarDays} label="판매 중인 공연" value={selling.size+'편'} to="?tab=sessions"/>
      <Metric icon={Ticket} label="누적 판매 티켓" value={sold.toLocaleString()+'매'} to="?tab=sessions"/>
      {children}
    </div>
    <div className="ops-columns">
      <Requests {...{admin,shows,sessions,now}}/>
      <section className="panel"><div className="ops-heading"><h2>공연별 판매 순위</h2><Link to="?tab=sessions">회차별 현황 →</Link></div>
        {!ranking.length && <p>판매된 티켓이 없습니다.</p>}
        {ranking.map(([id,n])=><div className="ops-rank" key={id}>
          <span>{byId.get(id)?.title}</span><b>{n.toLocaleString()}매</b>
          <div><i style={{width:100*n/ranking[0][1]+'%'}}/></div>
        </div>)}
        <div className="ops-summary">티켓 판매액 <strong>{money(sum('sales'))}</strong></div>
      </section>
    </div>
  </>
}
