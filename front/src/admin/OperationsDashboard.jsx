import NoticeBoard from '../common/NoticeBoard'
import { LayoutDashboard, Ticket, CalendarDays, ClipboardList, ScanLine, Building2, Megaphone, CircleHelp, Image, Gift, MessagesSquare, ShieldCheck, ChartColumn } from 'lucide-react'
import { useMessage } from '../common/ConfirmDialog'
import EntryGate, { canEnter } from '../entry/EntryGate'
import { useState, useEffect, useRef } from 'react'
import { Link, useSearchParams } from 'react-router'
import api from '../api/axiosInstance'
import { useData, errorText } from '../transfer/TransferUI'
import { money } from '../utils/format'
import { formatPerformanceTime as time } from '../api/performanceApi'
import OperationsOverview, { Cover } from './OperationsOverview'
import SessionSale from './SessionSale'
import ContentManager from './ContentManager'
import './Operations.css'

const icons = {overview:LayoutDashboard, shows:Ticket, sessions:CalendarDays, requests:ClipboardList, request:ClipboardList,
  entry:ScanLine, profile:Building2, notices:Megaphone, faqs:CircleHelp, banners:Image, promotions:Gift,
  inquiries:MessagesSquare, restrictions:ShieldCheck, analysis:ChartColumn}
const labels = {PUBLISHED:'승인 완료', PENDING:'승인 대기', REJECTED:'반려', DRAFT:'작성 중', OPEN:'판매 설정 완료', COMPLETED:'공연 종료', PAUSED:'판매 중지', CLOSED:'판매 종료', CANCELLED:'취소', ENDED:'종료'}
const menus = {overview:'한눈에 보기', shows:'공연 관리', sessions:'회차 · 입장 현황'}
const adminMenus = {notices:'공지', faqs:'FAQ', banners:'배너', promotions:'기획전', inquiries:'문의 답변', restrictions:'회원 제한 조회', analysis:'AI 분석 보조'}

export default function OperationsDashboard({admin, entry}) {
  const [params] = useSearchParams()
  const root = admin ? '/admin' : '/organizer'
  const tabs = admin ? {...menus, requests:'등록 의뢰 검토', ...adminMenus}
    : {...menus, request:'공연 등록 의뢰', entry:'현장 입장', profile:'주최자 정보'}
  const requested = params.get('tab')
  const tab = entry ? 'entry' : Object.hasOwn(tabs, requested) ? requested : 'overview'
  const {data, error, reload, offset} = useData(root + '/dashboard')
  const refresh = useRef(reload)
  const live = !admin && ['overview','sessions','entry'].includes(tab)
  useEffect(()=>{
    if (!live) return
    const update = () => { if (!document.hidden) refresh.current() }
    const timer = setInterval(update,15000)
    document.addEventListener('visibilitychange',update)
    return ()=>{clearInterval(timer);document.removeEventListener('visibilitychange',update)}
  },[live])
  if (!data) return <section className="page"><div className="panel" role="status">{error
    ? <>운영 현황을 불러오지 못했습니다. <button className="secondary" onClick={reload}>다시 조회</button></>
    : '운영 현황을 불러오고 있습니다.'}</div></section>
  const role = admin ? '관리자' : '주최자'
  return <div className="page sl-ops">
    <nav className="ops-sidebar" aria-label="운영 메뉴">
      {Object.entries(tabs).map(([key,title]) => {
        const Icon = icons[key]
        const group = {overview:'운영 현황',shows:'공연 운영',notices:'콘텐츠',inquiries:'고객 지원',profile:'파트너'}[key]
        return <div key={key}>
          {group && <small>{group}</small>}
          <Link aria-current={tab === key ? 'page' : undefined} to={key === 'entry' ? '/entry' : root+'?tab='+key}>
            <Icon size={17}/>{title}
          </Link>
        </div>
      })}
    </nav>
    <div className="ops-work">
      <div className="ops-heading">
        <div><small>StageLink　/　{role} 센터</small><h1>{tab==='overview' ? role+' 대시보드' : tabs[tab]}</h1></div>
        {tab!=='notices' && <div className="ops-live">{live && '15초마다 갱신'}{(live || admin) && <button className="secondary" onClick={reload}>새로고침</button>}</div>}
      </div>
      {admin && tab==='notices' ? <NoticeBoard manage shows={data.shows} sessions={data.sessions}/> :
        <Workspace focusId={params.get('show')} now={Date.now()+offset} key={tab+params.toString()} {...{tab,admin,data,reload}}/>}
    </div>
  </div>
}

function Workspace({tab, admin, data, reload, now, focusId}) {
  const showMessage = useMessage()
  const [edit,setEdit] = useState({})
  const [message,set] = useState('')
  const [approved, setApproved] = useState('')
  const [busy,lock] = useState(false)
  const [sale, choose] = useState('')
  const [search, searchFor] = useState('')
  const [target, focus] = useState(focusId)
  const [limit, more] = useState(20)
  const {shows,sessions} = data
  const matches = title => title?.toLowerCase().includes(search.trim().toLowerCase())
  const visible = shows.filter(s => (tab==='requests' ? s.status==='PENDING' : !admin || s.status!=='PENDING') &&
    (!target || target===s.id) && (matches(s.title) || matches(s.organizer))).reverse()
  const venue = s => data.venues.find(v=>v.id===s.venueId)?.name
  const category = s => data.categories.find(c=>c.id===s.categoryId)?.name
  const names = new Map(shows.map(s=>[s.id,s.title]))

  const rows = sessions.filter(s=>(!target || target===s.showId) && matches(names.get(s.showId))).sort((a,b)=>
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
  async function submit(e,path) {
    e.preventDefault()
    if (busy) return
    const form = e.currentTarget
    const body = Object.fromEntries(new FormData(form))
    if (body.title && !body.poster) body.poster = edit.poster
    if (body.status==='REJECTED' && !body.reason?.trim()) {
      form.elements.reason.focus()
      return set('반려 사유를 입력해 주세요.')
    }
    if (body.status==='PUBLISHED' && !await showMessage('승인 후 회차와 가격을 등록해야 예매가 열립니다.', '승인', '공연 등록을 승인할까요?')) return
    if (body.detail && !await showMessage('해당 회차를 종료하고 고객 안내 후 전액 모의 환불합니다.', '종료 및 환불', '회차를 종료할까요?')) return
    setApproved('')
    lock(true)
    setApproved('')
    set('')
    try {
      await api.post(path,body)
      set('처리되었습니다.')
      form.reset()
      setEdit({})
      if (body.title) set('등록 의뢰를 접수했습니다. 공연 관리에서 진행 상태를 확인하세요.')
      if (body.status==='PUBLISHED') setApproved(path.split('/')[3])
      if (body.status) focus(null)
      if (body.status) set(body.status==='PUBLISHED' ? '승인했습니다. 공연 관리에서 판매 일정을 설정해 주세요.' : '반려했습니다.')
      reload()
    } catch(e) {set(errorText(e))}
    finally {lock(false)}
  }
  return <>
    {message && <p role="status">{message} {approved && <Link to={'?tab=shows&show='+approved}>판매 설정으로 이동 →</Link>}</p>}
    {tab==='overview' && <OperationsOverview {...{admin,data,now}}/>}
    {target && <Link className="secondary" to={'?tab='+tab}>전체 목록 보기</Link>}
    {['shows','requests','sessions'].includes(tab) && <div className="ops-toolbar"><strong>검색 결과 {(tab==='sessions'?rows:visible).length}건</strong><input type="search" aria-label="공연 검색" placeholder="공연명 검색" value={search}
      onChange={e=>{focus(null);searchFor(e.target.value);more(20)}}/></div>}
    {!admin && (tab==='request' || (tab==='shows' && edit.id)) && <form className="panel ops-editor" key={edit.id || 'new'} onSubmit={e=>submit(e,'/organizer/shows'+(edit.id?'/'+edit.id:''))}>
        <h2>공연 등록 의뢰</h2>
        <p>계약한 공연의 기본 정보를 입력해 주세요. 회차와 가격은 별도로 협의한 조건을 따릅니다. 좌석 배치가 확인된 공연장만 선택할 수 있습니다. 관리자가 검토 후 판매 일정을 설정합니다.</p>
        <label>공연명<input required name="title" maxLength={200} defaultValue={edit.title}/></label>
        {['category','venue'].map(k=><label key={k}>{k==='venue'?'공연장':'장르'}<select required name={k+'Id'} defaultValue={edit[k+'Id']||''}><option value="">{k==='venue'?'공연장':'장르'} 선택</option>{data[k==='venue'?'venues':'categories'].map(o=><option key={o.id} value={o.id}>{o.name}</option>)}</select></label>)}
        <label>포스터 주소
          <input required={!edit.poster} name="poster" type="url" pattern="https://.+"
            placeholder={edit.poster?'변경할 때만 HTTPS 주소를 입력해 주세요':'https://'} maxLength={1000}/>
        </label>
        <label>공연 소개<textarea name="description" rows={9} defaultValue={edit.description}/></label>
        <button disabled={busy} className="primary">등록 의뢰하기</button></form>}
    {(tab==='shows' || (admin && tab==='requests')) && <>
      {!visible.length && <p className="panel">조건에 맞는 공연이 없습니다.</p>}
      {visible.slice(0,limit).map(s=><section className="panel" key={s.id}>
        <div className="ops-feature"><Cover show={s}/><div><small>{labels[s.status]||s.status}</small>
          <h3>{s.title}</h3><p>{[s.organizer,category(s),s.venueName].filter(Boolean).join(' · ')}</p>
          {s.reason && <p>반려 사유 · {s.reason}</p>}</div></div>
        {admin && venue(s) && s.status==='PUBLISHED' && (sale===s.id
          ? <SessionSale show={s} reload={reload} close={msg=>{choose('');set(msg)}}/>
          : <button className="secondary" onClick={()=>{choose(s.id);set('')}}>회차 및 판매 설정</button>)}
        {s.status==='PUBLISHED' && <Link to={'/performances/'+s.id}> 공연 보기</Link>}
        {admin && s.status==='PENDING' && <><p>{s.description}</p><a href={s.poster} target="_blank" rel="noreferrer">포스터 확인</a>
        <form className="ops-decision" onSubmit={e=>submit(e,'/admin/shows/'+s.id+'/decision')}><select name="status"><option value="PUBLISHED">승인</option><option value="REJECTED">반려</option></select><input name="reason" placeholder="반려 시 사유 필수" maxLength={500}/><button disabled={busy} className="primary">결정 저장</button></form></>}
        {!admin && ['DRAFT','REJECTED'].includes(s.status) && <button className="secondary" onClick={()=>{setEdit(s);window.scrollTo(0,0)}}>수정</button>}
      </section>)}
    </>}
    {tab==='sessions' && !rows.length && <p className="panel">등록된 회차가 없습니다.</p>}
    {tab==='sessions' && rows.slice(0,limit).map(s=><section className="panel" key={s.id}>
      <div className="ops-session">
        <div><small>{time(s.start)}　·　{saleStatus(s)}</small><br/><b>{names.get(s.showId)}</b></div>
        <span>판매<strong>{s.sold}매</strong></span><span>입장<strong>{s.used}명</strong></span>
        <span>취소<strong>{s.cancelled}매</strong></span><span>판매액<strong>{money(s.sales)}</strong></span>
      </div>
      {!admin && canEnter(s,now) && <Link className="primary" to={'/entry?session='+s.id}>현장 QR 확인</Link>}
      {admin && !['CANCELLED','ENDED','COMPLETED'].includes(s.status) && !s.used && Date.parse(s.start)>now && <details><summary>회차 취소 및 자동 환불</summary>
        <form onSubmit={e=>submit(e,'/admin/sessions/'+s.id+'/cancel')}><select name="reason"><option value="PERFORMANCE_CANCELLED">공연 취소</option><option value="SCHEDULE_CHANGE">일정 변경</option></select><input name="detail" required maxLength={300} placeholder="고객에게 안내할 사유"/><button disabled={busy} className="primary">안내 후 전액 모의 환불</button></form></details>}
    </section>)}
    {(tab==='sessions'?rows.length:['requests','shows'].includes(tab)?visible.length:0)>limit &&
      <button className="secondary" onClick={()=>more(limit+20)}>더 보기</button>}
    {!admin && tab==='entry' && <EntryGate {...{shows,sessions,reload,now}}/>}
    {admin && tab==='analysis' && <section className="panel"><h2>거래 검토</h2><p>완료된 양도 {data.transfers}건 · 정산 대기 {data.pendingSettlements}건</p>AI 모델 연결 전입니다. 자동 제재는 실행하지 않습니다.</section>}
    {((admin && tab in adminMenus && tab!=='analysis') || (!admin && tab==='profile')) && <ContentManager tab={tab} shows={shows}/>}
  </>
}
