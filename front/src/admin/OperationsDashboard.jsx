import { useState } from 'react'
import { Link, useSearchParams } from 'react-router'
import api from '../api/axiosInstance'
import { useData, errorText } from '../transfer/TransferUI'
import { money } from '../utils/format'
import { formatPerformanceTime as time } from '../api/performanceApi'
import ContentManager from './ContentManager'
import './Operations.css'

const labels = {PUBLISHED:'승인 완료', PENDING:'승인 대기', REJECTED:'반려', DRAFT:'작성 중', OPEN:'판매 중', CLOSED:'판매 종료', CANCELLED:'취소', ENDED:'종료'}
const menus = {overview:'한눈에 보기', shows:'공연 관리', sessions:'회차 · 입장 현황'}
const adminMenus = {notices:'공지', faqs:'FAQ', banners:'배너', promotions:'기획전', inquiries:'문의 답변', restrictions:'회원 제한 조회', analysis:'AI 분석 보조'}

export default function OperationsDashboard({admin, entry}) {
  const [params] = useSearchParams()
  const root = admin ? '/admin' : '/organizer'
  const tab = entry ? 'entry' : params.get('tab') || 'overview'
  const {data, error, reload} = useData(root + '/dashboard')
  if (!data) return <section className="page">{error || '운영 현황을 불러오고 있습니다.'}</section>
  return <main className="page sl-ops">
    <small>{admin ? '관리자' : '주최자'} · StageLink</small>
    <h1>{admin ? '운영 대시보드' : '내 공연 관리'}</h1>
    <nav>{Object.entries({...menus,...(admin ? adminMenus : {entry:'현장 입장', profile:'주최자 정보'})}).map(([key,title]) =>
      <Link key={key} aria-current={tab === key ? 'page' : undefined} to={key === 'entry' ? '/entry' : root+'?tab='+key}>{title}</Link>)}
      {admin && <Link to="/admin?demo=1">기존 시연 메뉴</Link>}</nav>
    <Workspace key={tab} {...{tab,admin,data,reload}}/>
  </main>
}

function Workspace({tab, admin, data, reload}) {
  const [edit,setEdit] = useState({})
  const [message,set] = useState('')
  const [busy,lock] = useState(false)
  const {shows,sessions} = data
  const names = new Map(shows.map(s=>[s.id,s.title]))
  const count = field => sessions.reduce((sum,s)=>sum+s[field],0)
  const sold = count('sold')
  const percent = sold ? Math.round(count('used')*100/sold) : 0
  const ranking = shows.map(s=>({...s,n:sessions.filter(r=>r.showId===s.id).reduce((n,r)=>n+r.sold,0)})).sort((a,b)=>b.n-a.n).slice(0,6)
  async function submit(e,path) {
    e.preventDefault()
    const form = e.currentTarget
    const body = Object.fromEntries(new FormData(form))
    if (body.detail && !confirm('해당 회차를 종료하고 고객 안내 후 전액 모의 환불합니다. 계속하시겠습니까?')) return
    lock(true)
    set('')
    try {
      const response = await api.post(path,body)
      set(body.token ? '입장 처리 완료 · 티켓 #'+response.data.ticketId : '처리되었습니다.')
      if (!body.token) {form.reset(); setEdit({})}
      reload()
    } catch(e) {set(errorText(e))}
    finally {if (body.token) {form.elements.token.value=''; form.elements.token.focus()} lock(false)}
  }
  return <>
    {message && <p role="status">{message}</p>}
    {tab==='overview' && <>
      <div className="ops-metrics">{Object.entries({'등록 공연':shows.length,'판매 티켓':sold,'입장 완료':count('used'),'판매액':money(count('sales')),...(admin ? {'회원':data.members,'완료 양도':data.transfers,'정산 대기':data.pendingSettlements,'환불액':money(data.refunded)} : {})}).map(([key,value])=><section className="panel" key={key}>{key}<h2>{value}</h2></section>)}</div>
      <div className="ops-grid"><section className="panel"><h2>공연별 판매 상위 6건</h2>
        {ranking.map(s=><div className="ops-bar" key={s.id}>{s.title} · {s.n}매<div style={{width:100*s.n/(ranking[0].n||1)+'%'}}/></div>)}</section>
        <section className="panel"><h2>입장률</h2><div className="ops-ring" style={{'--used':percent+'%'}}><b>{percent}%</b></div>
        <Link to="?tab=sessions">회차별 현황 보기 →</Link></section></div>
    </>}
    {tab==='shows' && <>
      {!admin && <form className="panel" key={edit.id || 'new'} onSubmit={e=>submit(e,'/organizer/shows'+(edit.id?'/'+edit.id:''))}>
        <h2>공연 승인 요청</h2>
        <input required name="title" placeholder="공연명" defaultValue={edit.title}/>
        {['category','venue'].map(k=><select required key={k} name={k+'Id'} defaultValue={edit[k+'Id']||''}><option value="">{k==='venue'?'공연장':'장르'} 선택</option>{data[k==='venue'?'venues':'categories'].map(o=><option key={o.id} value={o.id}>{o.name}</option>)}</select>)}
        <input name="poster" type="url" placeholder="포스터 HTTPS 주소" defaultValue={edit.poster}/>
        <textarea name="description" placeholder="공연 소개" defaultValue={edit.description}/>
        <button disabled={busy} className="primary">승인 요청</button></form>}
      {[...shows].sort((a,b)=>Number(b.status==='PENDING')-Number(a.status==='PENDING')).map(s=><section className="panel" key={s.id}>
        <b>{s.title} · {labels[s.status]||s.status}</b> {s.reason}
        {s.status==='PUBLISHED' && <Link to={'/performances/'+s.id}> 공연 보기</Link>}
        {admin && s.status==='PENDING' && <><p>{s.description}</p><a href={s.poster} target="_blank" rel="noreferrer">포스터 확인</a>
        <form onSubmit={e=>submit(e,'/admin/shows/'+s.id+'/decision')}><select name="status"><option value="PUBLISHED">승인</option><option value="REJECTED">반려</option></select><input name="reason" placeholder="반려 시 사유 필수" maxLength={500}/><button disabled={busy} className="primary">결정 저장</button></form></>}
        {!admin && ['DRAFT','REJECTED'].includes(s.status) && <button className="secondary" onClick={()=>{setEdit(s);window.scrollTo(0,0)}}>수정</button>}
      </section>)}
    </>}
    {tab==='sessions' && sessions.map(s=><section className="panel" key={s.id}>
      <b>{names.get(s.showId)} · {time(s.start)}</b>
      <p>{labels[s.status]||s.status} · 판매 {s.sold}매 · 입장 {s.used}명 · 취소 {s.cancelled}매 · {money(s.sales)}</p>
      {admin && !['CANCELLED','ENDED'].includes(s.status) && <details><summary>회차 취소 및 자동 환불</summary>
        <form onSubmit={e=>submit(e,'/admin/sessions/'+s.id+'/cancel')}><select name="reason"><option value="PERFORMANCE_CANCELLED">공연 취소</option><option value="SCHEDULE_CHANGE">일정 변경</option></select><input name="detail" required maxLength={300} placeholder="고객에게 안내할 사유"/><button disabled={busy} className="primary">안내 후 전액 모의 환불</button></form></details>}
    </section>)}
    {!admin && tab==='entry' && <form className="panel" onSubmit={e=>submit(e,'/entry-validations')}>
      <h2>현장 입장 확인</h2><p>공연 시작 1시간 전부터 종료 전까지 처리할 수 있습니다.</p>
      <select name="sessionId" required><option value="">회차 선택</option>{sessions.map(s=><option key={s.id} value={s.id}>{names.get(s.showId)} · {time(s.start)}</option>)}</select>
      <input name="token" type="password" autoComplete="off" required placeholder="QR 리더기로 입장 코드를 스캔하세요"/>
      <button disabled={busy} className="primary">입장 처리</button></form>}
    {admin && tab==='analysis' && <section className="panel"><h2>거래 검토</h2><p>완료된 양도 {data.transfers}건 · 정산 대기 {data.pendingSettlements}건</p>AI 모델 연결 전입니다. 자동 제재는 실행하지 않습니다.</section>}
    {((admin && tab in adminMenus && tab!=='analysis') || (!admin && tab==='profile')) && <ContentManager tab={tab}/>}
  </>
}
