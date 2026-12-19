import { useState } from 'react'
import { Link } from 'react-router'
import { ArrowRight, ScanLine, CalendarDays, Ticket, Users, Wallet, ClipboardList, Check } from 'lucide-react'
import { formatPerformanceTime as time } from '../api/performanceApi'
import { money } from '../utils/format'
import { canEnter } from '../entry/EntryGate'

export function Cover({show}) {
  const [failed, set] = useState('')
  return <div className="ops-cover">{show.poster && failed!==show.poster && !show.poster.startsWith('/dev-assets/')
    ? <img src={show.poster} alt="" loading="lazy" referrerPolicy="no-referrer" onError={()=>set(show.poster)}/>
    : <Ticket size={26}/>}</div>
}

function Metric({icon:Icon,label,value,to}) {
  const content = <><span><Icon size={17}/>{label}</span><strong>{value}</strong></>
  return to ? <Link to={to}>{content}</Link> : <div>{content}</div>
}

function Admission({sold,used}) {
  const percent = sold ? Math.round(100*used/sold) : 0
  return <div className="ops-admit">
    <div className="ops-ring" style={{'--used':percent+'%'}}><b>{sold?percent+'%':'—'}</b></div>
    <div><strong>입장 {used.toLocaleString()}명</strong><p>판매 {sold.toLocaleString()}매</p>
      <span>미입장 {(sold-used).toLocaleString()}명</span></div>
  </div>
}

function Field({sessions,byId,now}) {
  const [choice,select] = useState('')
  const upcoming = sessions.filter(s=>['OPEN','CLOSED'].includes(s.status) && Date.parse(s.end)>now && byId.get(s.showId)?.status==='PUBLISHED')
  const row = upcoming.find(s=>s.id===choice) || upcoming[0]
  if (!row) return <section className="panel"><h2>현장 운영</h2><p>예정된 공연이 없습니다.</p><Link to="?tab=request">공연 등록 의뢰 →</Link></section>
  const show = byId.get(row.showId)
  const live = canEnter(row,now)
  return <section className="panel ops-field">
    <div className="ops-heading"><h2>현장 운영</h2><select aria-label="현황을 볼 공연과 회차" value={row.id} onChange={e=>select(e.target.value)}>
      {upcoming.map(s=><option key={s.id} value={s.id}>{canEnter(s,now)?'입장 중 · ':''}{byId.get(s.showId).title} · {time(s.start)}</option>)}
    </select></div>
    <div className="ops-stage">
      <div className="ops-feature"><Cover show={show}/><div>
        <small>{live?'입장 가능':'입장 예정'}</small><h3>{show.title}</h3>
        <p>{time(row.start)} · {show.venueName}</p>
        <span>입장 시작 {time(Date.parse(row.start)-3600000)}</span>
      </div></div>
      <Admission {...row}/>
      <Link className="ops-scan" to={'/entry?session='+row.id}><ScanLine size={34}/>{live?'QR 입장 확인':'입장 회차 확인'}<ArrowRight size={18}/></Link>
    </div>
  </section>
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

export default function OperationsOverview({admin,data,now}) {
  const {shows,sessions} = data
  const byId = new Map(shows.map(s=>[s.id,s]))
  const totals = new Map()
  for (const row of sessions) totals.set(row.showId,(totals.get(row.showId)||0)+row.sold)
  const ranking = [...totals].filter(([,n])=>n>0).sort((a,b)=>b[1]-a[1]).slice(0,5)
  const sum = key => sessions.reduce((n,s)=>n+s[key],0)
  const sold = sum('sold')
  const used = sum('used')
  const selling = new Set(sessions.filter(s=>s.status==='OPEN' && Date.parse(s.opens)<=now && Date.parse(s.closes)>now).map(s=>s.showId))
  const pending = shows.filter(s=>s.status==='PENDING').length
  return <div className="ops-overview">
    {!admin && <Field {...{sessions,byId,now}}/>}
    <div className="ops-stats">
      <Metric icon={ClipboardList} label="승인 대기" value={pending+'건'} to={admin?'?tab=requests':'?tab=shows'}/>
      <Metric icon={CalendarDays} label="판매 중인 공연" value={selling.size+'편'} to="?tab=sessions"/>
      <Metric icon={Ticket} label="누적 판매 티켓" value={sold.toLocaleString()+'매'} to="?tab=sessions"/>
      {admin?<Metric icon={Wallet} label="정산 대기" value={data.pendingSettlements+'건'}/>:<Metric icon={Users} label="누적 입장" value={used.toLocaleString()+'명'} to="?tab=sessions"/>}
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
    {admin && <section className="panel ops-platform">
      <Admission sold={sold} used={used}/>
      <div>가입 회원<strong>{data.members.toLocaleString()}명</strong></div>
      <div>완료된 양도<strong>{data.transfers.toLocaleString()}건</strong></div>
      <div>누적 모의 환불<strong>{money(data.refunded)}</strong></div>
    </section>}
  </div>
}
