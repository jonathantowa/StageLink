import ImageField, { imageRequest } from '../ImageField'
import { BoardList } from '../../community/NoticeBoard'
import { useMessage } from '../../common/ConfirmDialog'
import { formatPerformanceTime } from '../../api/performanceApi'
import DateField from '../../common/Calendar'
import { useState } from 'react'
import api from '../../api/axiosInstance'
import { errorText, useData } from '../../transfer/TransferUI'

const fields = {
  banners: ['sortOrder','startsAt','endsAt'],
}
const names = {
  categoryCode:'분류', question:'질문', answer:'답변', sortOrder:'표시 순서',
  startsAt:'시작 (한국 시간)', endsAt:'종료 (한국 시간)', status:'상태'
}
const options = {
  status:{DRAFT:'작성 중',PUBLISHED:'게시',ARCHIVED:'보관'},
  categoryCode:{ACCOUNT:'계정',BOOKING:'예매',PAYMENT:'결제',TICKET:'티켓',TRANSFER:'양도',CANCELLATION:'취소',OTHER:'기타'}
}

function Field({name,value,tab}) {
  const date = name.endsWith('At')
  const initial = date && value ? new Date(Date.parse(value)+9*3600000).toISOString().slice(0,19) : value
  return <label>{names[name]}
    {options[name] ? <select name={name} defaultValue={value}>
      {Object.entries(options[name]).map(([key,label])=><option key={key} value={key}>{label}</option>)}
    </select> : ['content','answer'].includes(name) ? <textarea name={name} defaultValue={value} required/> :
      date ? <DateField name={name} seconds defaultValue={initial} required/> :
      <input name={name} type={name==='sortOrder'?'number':'text'}
        required defaultValue={initial ?? (name==='sortOrder'?0:'')}/>}
  </label>
}

function Replies({id, onSaved}) {
  const showMessage = useMessage()
  const path = '/admin/inquiries/'+id+'/replies'
  const {data,error,reload} = useData(path)
  const [busy,setBusy] = useState(false)
  async function reply(e) {
    e.preventDefault()
    const form = e.currentTarget
    setBusy(true)
    try {
      await api.post(path,{content:form.elements.content.value})
      form.reset()
      reload()
      onSaved()
    } catch(e) { showMessage(errorText(e)) }
    finally { setBusy(false) }
  }
  if (error) return <p role="alert">{error} <button className="secondary" onClick={reload}>다시 조회</button></p>
  if (!data) return <p>답변을 불러오고 있습니다.</p>
  return <>{data.map(r=><blockquote key={r.replyId}>{r.content}</blockquote>)}
    <form onSubmit={reply}><label>답변 작성<textarea required name="content" rows={4}/></label>
      <button disabled={busy} className="primary">답변 등록</button></form></>
}

function BannerFields({edit,shows}) {
  const [search,find] = useState('')
  const [link,select] = useState(edit.linkPath?.replace(/^\/performance\//,'/performances/') || '')
  const show = shows.find(s=>'/performances/'+s.id===link)
  const [title,setTitle] = useState(edit.title || '')
  const [image,setImage] = useState(edit.imagePath || '')
  const available = shows.filter(s=>s.status==='PUBLISHED' && (s===show ||
    (s.title+' '+s.venueName).toLowerCase().includes(search.trim().toLowerCase())))
  function choose(e) {
    const target = available.find(s=>'/performances/'+s.id===e.target.value)
    select(e.target.value)
    setTitle(target?.title || '')
    setImage(target?.poster || '')
  }
  return <>
    <h2>{edit.bannerId?'메인 배너 수정':'메인 배너 등록'}</h2>
    <p>공연을 선택하면 제목과 포스터가 자동으로 입력됩니다. 배너를 누르면 해당 공연의 예매 화면으로 이동합니다.</p>
    <label>공연 검색<input type="search" placeholder="공연명 또는 공연장" value={search} onChange={e=>find(e.target.value)}/></label>
    <label>예매 연결 공연<select name="linkPath" required value={link} onChange={choose}>
      <option value="">공연 선택</option>
      {available.map(s=><option key={s.id} value={'/performances/'+s.id}>{s.title} · {s.venueName} (#{s.id})</option>)}
    </select></label>
    <label>배너 제목<input required name="title" maxLength={200} value={title} onChange={e=>setTitle(e.target.value)}/></label>
    <input type="hidden" name="imagePath" value={image}/>
    <ImageField key={link+image} current={image} banner/>
    {show && <div className="ops-banner-info">
      <strong>{show.title}</strong><p>{show.venueName}</p>
      <p>전용 이미지가 없으면 공연 포스터를 사용합니다.</p>
      {image.includes('/banner/') && <button type="button" className="secondary"
        onClick={()=>setImage(show.poster || '')}>공연 포스터로 변경</button>}
    </div>}
  </>
}

export default function ContentManager({tab, shows}) {
  const showMessage = useMessage()
  const [opened, open] = useState(null)
  const [edit,setEdit] = useState({})
  const [writing, compose] = useState(false)
  const [busy,setBusy] = useState(false)
  const [search,setSearch] = useState('')
  const [status,filter] = useState('')
  const [page,move] = useState(1)
  const restrictions = tab==='restrictions'
  const path = restrictions ? '/admin/members' : '/admin/'+tab
  const {data,error,reload} = useData(path)
  const key = restrictions ? 'loginId' : tab === 'inquiries' ? 'inquiryId' : tab.slice(0,-1)+'Id'

  async function save(e) {
    e.preventDefault()
    const body = Object.fromEntries(new FormData(e.currentTarget))
    const file = body.file
    delete body.file
    if (tab==='banners' && body.startsAt >= body.endsAt) return showMessage('종료 시각은 시작 시각보다 늦어야 합니다.')
    for (const name of Object.keys(body)) {
      if (!body[name]) body[name]=null
      else if (name.endsWith('At')) body[name]=new Date(body[name]+'+09:00').toISOString()
      else if (name==='sortOrder') body[name]=Number(body[name])
    }
    setBusy(true)
    try {
      await api.post(path+(edit[key]?'/'+edit[key]:''),tab==='banners'?imageRequest(body,file):body)
      e.target.reset()
      setEdit({})
      compose(false)
      if (tab==='faqs') {
        open(null)
        setSearch('')
        filter('')
        move(1)
      }
      reload()
    } catch(e) { showMessage(errorText(e)) }
    finally { setBusy(false) }
  }

  const rows = tab==='banners' ? data?.slice().sort((a,b)=>a.sortOrder-b.sortOrder) : data
  const feedback = error ? <p className="panel" role="alert">{error} <button className="secondary" onClick={reload}>다시 조회</button></p>
    : path && !data ? <p className="panel">정보를 불러오고 있습니다.</p> : null
  if (tab==='faqs') {
    if (feedback) return feedback
    const current = data.find(row=>row.faqId===opened)
    const rows = data.filter(row=>(!status || row.status===status) &&
      (row.question+' '+row.answer).toLowerCase().includes(search.trim().toLowerCase()))
    return <section className="notice-board">
      {writing ? <form className="notice-paper" onSubmit={save}>
        <div className="notice-tools"><h2>{edit.faqId?'FAQ 수정':'새 FAQ 작성'}</h2>
          <button type="button" className="secondary" disabled={busy} onClick={()=>compose(false)}>취소</button>
          <button className="primary" disabled={busy}>저장</button>
        </div>
        <div className="notice-target">{['categoryCode','sortOrder','status'].map(name=>
          <Field key={name} name={name} tab={tab} value={edit[name]}/>)}</div>
        <Field name="question" tab={tab} value={edit.question}/>
        <Field name="answer" tab={tab} value={edit.answer}/>
      </form> : current ? <article className="notice-paper">
        <small>{options.categoryCode[current.categoryCode]} · {options.status[current.status]} · 표시 순서 {current.sortOrder}</small>
        <h2>{current.question}</h2>
        <div className="notice-copy">{current.answer}</div>
        <div className="notice-tools">
          <button className="secondary" onClick={()=>open(null)}>목록</button>
          <button className="primary" onClick={()=>{setEdit(current);compose(true)}}>수정 · 보관</button>
        </div>
      </article> : <BoardList manage faq {...{rows,status,filter,search,setSearch,page,move}}
        open={(id,write=false)=>{open(id);setEdit({});compose(write);window.scrollTo(0,0)}}/>}
    </section>
  }
  if (feedback) return feedback
  if (restrictions || tab==='inquiries') {
    const labels = {ACTIVE:'활동 중',WITHDRAWN:'탈퇴',OPEN:'접수',ANSWERED:'답변 완료',CLOSED:'종료'}
    const roles = {ADMIN:'관리자',USER:'일반 회원',ORGANIZER:'주최자'}
    const current = data.find(row=>row[key]===opened)
    const filtered = data.filter(row=>(!status || status===row.status) &&
      (restrictions ? row.loginId : row.title+' '+row.content).toLowerCase().includes(search.trim().toLowerCase()))
    const pages = Math.ceil(filtered.length/10)
    const index = Math.max(1,Math.min(page,pages))
    if (current) return <section className="notice-board"><article className="notice-paper">
      <button className="secondary" onClick={()=>open(null)}>목록</button>
      <h2>{current.loginId || current.title}</h2>
      {restrictions ? <History member={current} onSaved={reload}/> : <>
        <div className="notice-copy">{current.content}</div>
        <Replies id={current.inquiryId} onSaved={reload}/>
      </>}
    </article></section>
    return <section className="notice-board">
      <div className="notice-tools"><strong>전체 {filtered.length}건</strong>
        <select aria-label="상태" value={status} onChange={e=>{filter(e.target.value);move(1)}}>
          <option value="">모든 상태</option>
          {[...new Set(data.map(row=>row.status))].map(code=><option key={code} value={code}>{labels[code]||code}</option>)}
        </select>
        <input type="search" value={search} placeholder={restrictions?'아이디 검색':'제목·내용 검색'}
          onChange={e=>{setSearch(e.target.value);move(1)}}/>
      </div>
      <div className="notice-table">
        <div><span>상태</span><span>{restrictions?'아이디 · 계정 분류 · 제한 이력':'제목'}</span><span>{restrictions?'가입일':'접수일'}</span></div>
        {filtered.slice((index-1)*10,index*10).map(row=><button key={row[key]} onClick={()=>open(row[key])}>
          <span>{labels[row.status]||row.status}</span>
          <b>{restrictions ? row.loginId+' · '+roles[row.role]+' · '+row.restrictions+'건 · 관리' : row.title}</b>
          <time>{formatPerformanceTime(row.joined || row.createdAt).slice(0,10)}</time>
        </button>)}
        {!filtered.length && <p>표시할 내역이 없습니다.</p>}
      </div>
      {pages>1 && <div className="notice-pages"><button className="secondary" disabled={index===1} onClick={()=>move(index-1)}>이전</button>
        {index} / {pages}<button className="secondary" disabled={index===pages} onClick={()=>move(index+1)}>다음</button></div>}
    </section>
  }
  return <>
    {fields[tab] && !writing && <div className="ops-toolbar"><strong>전체 {data?.length || 0}건</strong>
      <button className="primary" onClick={()=>compose(true)}>배너 등록</button></div>}
    {fields[tab] && writing && <form key={edit[key] || 'new'} className="panel ops-editor ops-banner-editor" onSubmit={save}>
      {tab==='banners' && <BannerFields {...{edit,shows}}/>}
      {['sortOrder','status','startsAt','endsAt'].map(name=><Field key={name} name={name} tab={tab} value={edit[name]}/>)}
      <div className="ops-form-actions"><button className="primary" disabled={busy}>{edit[key]?'수정 저장':'등록'}</button>
      <button type="button" className="secondary" disabled={busy} onClick={()=>{setEdit({});compose(false)}}>취소</button></div>
    </form>}
    {!writing && <div className="ops-banner-grid">
      {!rows.length && <p>등록된 배너가 없습니다.</p>}
      {rows.map(row=><article className="panel" key={row.bannerId}>
        <img src={row.imagePath} alt={row.title}/>
        <small>순서 {row.sortOrder} · {options.status[row.status]}</small>
        <h3>{row.title}</h3>
        <p>{formatPerformanceTime(row.startsAt)} ~ {formatPerformanceTime(row.endsAt)}</p>
        <button className="secondary" onClick={()=>{setEdit(row);compose(true);window.scrollTo(0,0)}}>순서 · 게시 설정</button>
      </article>)}
    </div>}
  </>
}

function History({member,onSaved}) {
  const path = '/admin/members/restrictions'
  const {data,error,reload,offset} = useData(path+'?account='+encodeURIComponent(member.loginId))
  const [target,select] = useState(null)
  const [busy,lock] = useState(false)
  const showMessage = useMessage()
  const types = {BOOKING:'예매',TRANSFER:'양도',ALL:'예매 및 양도'}
  const allowed = member.status==='ACTIVE' && member.role!=='ADMIN'
  const action = target?.release?'제한 해제':target?.restrictionId?'제한 변경':'제한 등록'
  async function save(e) {
    e.preventDefault()
    if (busy) return
    const body = Object.fromEntries(new FormData(e.currentTarget))
    body.account = member.loginId
    body.restrictionId = target.restrictionId
    if (target.release) body.type = 'RELEASE'
    else body.days = Number(body.days)
    const summary = target.release ? types[target.restrictionType] : types[body.type]+' · 지금부터 '+body.days+'일'
    lock(true)
    try {
      if (!await showMessage(summary+' · '+body.reason,action,member.loginId+' 회원의 '+action+'을 진행할까요?')) return
      await api.post(path,body)
      select(null)
      reload()
      onSaved()
    } catch(e) { showMessage(errorText(e)) }
    finally { lock(false) }
  }
  if (!data) return <p>{error || '이력을 불러오고 있습니다.'}</p>
  const now = Date.now()+offset
  return <>
    {allowed && !target && <button className="primary" onClick={()=>select({})}>제한 등록</button>}
    {target && <form className="ops-restrict" onSubmit={save}>
      <strong>{action} · {member.loginId} {types[target.restrictionType]}</strong>
      {!target.release && <>
        <label>제한 범위<select name="type" defaultValue={target.restrictionType}>
          {Object.entries(types).map(([key,value])=><option key={key} value={key}>{value}</option>)}
        </select></label>
        <label>지금부터 적용할 기간 (1~365일)<input name="days" type="number" required min="1" max="365"/></label>
      </>}
      <label>{action} 사유<input required name="reason" maxLength={500} pattern=".*\S.*"/></label>
      <div className="ops-form-actions">
        <button type="button" className="secondary" disabled={busy} onClick={()=>select(null)}>취소</button>
        <button className="primary" disabled={busy}>{action}</button>
      </div>
    </form>}
    <h3>제한 이력</h3>
    {!data.length && <p>회원 제한 이력이 없습니다.</p>}
    {data.map(row=>{
      const state = row.releasedAt?'해제':Date.parse(row.startsAt)>now?'예정':Date.parse(row.endsAt)<=now?'만료':'적용 중'
      return <div className="ops-history" key={row.restrictionId}>
        <b>{types[row.restrictionType]} · {state}</b>
        <p>{formatPerformanceTime(row.startsAt)} ~ {row.releasedAt || row.endsAt ? formatPerformanceTime(row.releasedAt || row.endsAt) : '기한 없음'}</p>
        <p>제한 사유 · {row.reason}</p>
        {row.releaseReason && <p>해제 사유 · {row.releaseReason}</p>}
        {allowed && !target && state==='적용 중' && <div className="ops-form-actions">
          <button className="secondary" onClick={()=>select(row)}>변경</button>
          <button className="secondary" onClick={()=>select({...row,release:true})}>해제</button>
        </div>}
      </div>
    })}
  </>
}
