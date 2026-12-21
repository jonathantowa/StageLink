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
    {show && <div>
      <strong>{show.title}</strong><p>{show.venueName}</p>
      <p>전용 이미지가 없으면 공연 포스터를 사용합니다.</p>
      {image.startsWith('/uploads/banner/') && <button type="button" className="secondary"
        onClick={()=>setImage(show.poster || '')}>공연 포스터로 변경</button>}
    </div>}
  </>
}

export default function ContentManager({tab, shows}) {
  const showMessage = useMessage()
  const [member,setMember] = useState('')
  const [opened, open] = useState(null)
  const [edit,setEdit] = useState({})
  const [writing, compose] = useState(false)
  const [busy,setBusy] = useState(false)
  const [search,setSearch] = useState('')
  const [status,filter] = useState('')
  const [page,move] = useState(1)
  const restrictions = tab==='restrictions'
  const path = restrictions ? member && '/admin/members/'+member+'/restrictions' : '/admin/'+tab
  const {data,error,reload} = useData(path)
  const key = restrictions ? 'restrictionId' : tab === 'inquiries' ? 'inquiryId' : tab.slice(0,-1)+'Id'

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
  return <>
    {restrictions && <form className="panel" onSubmit={e=>{e.preventDefault();setMember(e.currentTarget.elements.member.value)}}>
      <input name="member" placeholder="회원 번호" pattern="[1-9][0-9]{0,17}" required/><button className="primary">조회</button></form>}
    {fields[tab] && !writing && <div className="ops-toolbar"><strong>전체 {data?.length || 0}건</strong>
      <button className="primary" onClick={()=>compose(true)}>배너 등록</button></div>}
    {fields[tab] && writing && <form key={edit[key] || 'new'} className="panel ops-editor" onSubmit={save}>
      {tab==='banners' && <BannerFields {...{edit,shows}}/>}
      {[...fields[tab],'status'].map(name=><Field key={name} name={name} tab={tab} value={edit[name]}/>)}
      <button className="primary" disabled={busy}>{edit[key]?'수정 저장':'등록'}</button>
      <button type="button" className="secondary" disabled={busy} onClick={()=>{setEdit({});compose(false)}}>취소</button>
    </form>}
    {feedback || (data?.length===0 && <p className="panel">조회된 내역이 없습니다.</p>)}
    {!writing && rows?.map(row=><section className="panel" key={row[key]}>
      <b>{row.title || row.question || row.restrictionType}</b> {options.status[row.status] || ({OPEN:'접수',ANSWERED:'답변 완료',CLOSED:'종료',ACTIVE:'적용 중',EXPIRED:'만료'})[row.status] || row.status}
      <p>{row.content || row.answer || row.reason}</p>
      {tab==='inquiries' && <>
        <button className="secondary" aria-expanded={opened===row.inquiryId}
          onClick={()=>open(opened===row.inquiryId ? null : row.inquiryId)}>
          {opened===row.inquiryId ? '답변 접기' : '답변 확인 및 작성'}
        </button>
        {opened===row.inquiryId && <Replies id={row.inquiryId} onSaved={reload}/>}
      </>}
      {tab==='banners' && <div className="ops-feature">
        <img className="ops-cover" key={row.imagePath} src={row.imagePath} alt="" onError={e=>e.currentTarget.hidden=true}/>
        <div><strong>{shows.find(s=>'/performances/'+s.id===row.linkPath)?.title || '연결 공연을 다시 선택해 주세요'}</strong>
          <p>노출 순서 {row.sortOrder} · {formatPerformanceTime(row.startsAt)} ~ {formatPerformanceTime(row.endsAt)}</p>
        </div>
      </div>}
      {fields[tab] && <button className="secondary" onClick={()=>{setEdit(row);compose(true);window.scrollTo(0,0)}}>수정 · 보관</button>}
    </section>)}
  </>
}
