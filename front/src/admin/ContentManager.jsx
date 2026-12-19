import { useMessage } from '../common/ConfirmDialog'
import DateField from '../common/Calendar'
import { useState } from 'react'
import api from '../api/axiosInstance'
import { errorText, useData } from '../transfer/TransferUI'

const fields = {
  notices: ['title','content','performanceId','sessionId'],
  faqs: ['categoryCode','question','answer','sortOrder'],
  banners: ['title','imageUrl','linkPath','sortOrder','startsAt','endsAt'],
  promotions: ['title','promotionType','content','imageUrl','startsAt','endsAt'],
}
const names = {
  title:'제목', content:'내용', performanceId:'공연 번호 (선택)', sessionId:'회차 번호 (선택)',
  categoryCode:'분류', question:'질문', answer:'답변', sortOrder:'표시 순서', imageUrl:'이미지 주소',
  linkPath:'연결 주소', startsAt:'시작 (한국 시간)', endsAt:'종료 (한국 시간)', promotionType:'유형', status:'상태'
}
const options = {
  status:{DRAFT:'작성 중',PUBLISHED:'게시',ARCHIVED:'보관'},
  promotionType:{EVENT:'이벤트',BENEFIT:'혜택'},
  categoryCode:{ACCOUNT:'계정',BOOKING:'예매',PAYMENT:'결제',TICKET:'티켓',TRANSFER:'양도',CANCELLATION:'취소',OTHER:'기타'}
}

function Field({name,value,tab}) {
  const date = name.endsWith('At')
  const optional = name.endsWith('Id') || name==='linkPath' || (name==='imageUrl' && tab==='promotions')
  const initial = date && value ? new Date(Date.parse(value)+9*3600000).toISOString().slice(0,19) : value
  return <label>{names[name]}
    {options[name] ? <select name={name} defaultValue={value}>
      {Object.entries(options[name]).map(([key,label])=><option key={key} value={key}>{label}</option>)}
    </select> : ['content','answer'].includes(name) ? <textarea name={name} defaultValue={value} required/> :
      date ? <DateField name={name} seconds defaultValue={initial} required/> :
      <input name={name} type={name==='sortOrder'?'number':'text'}
        required={!optional} defaultValue={initial ?? (name==='sortOrder'?0:'')}/>}
  </label>
}

function Replies({id}) {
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
    } catch(e) { showMessage(errorText(e)) }
    finally { setBusy(false) }
  }
  return <>{error}{data?.map(r=><p key={r.replyId}>{r.content}</p>)}
    <form onSubmit={reply}><textarea required name="content" placeholder="답변 작성"/>
      <button disabled={busy} className="primary">답변 등록</button></form></>
}

export default function ContentManager({tab}) {
  const showMessage = useMessage()
  const [member,setMember] = useState('')
  const [edit,setEdit] = useState({})
  const [busy,setBusy] = useState(false)
  const profile = tab==='profile'
  const restrictions = tab==='restrictions'
  const path = profile ? '/organizer/me' : restrictions ? member && '/admin/members/'+member+'/restrictions' : '/admin/'+tab
  const {data,error,reload} = useData(path)
  const key = tab.slice(0,-1)+'Id'

  async function save(e) {
    e.preventDefault()
    const body = Object.fromEntries(new FormData(e.currentTarget))
    if (body.performanceId && body.sessionId) return showMessage('공연과 회차 중 하나만 지정해 주세요.')
    for (const name of Object.keys(body)) {
      if (!body[name]) body[name]=null
      else if (name.endsWith('At')) body[name]=new Date(body[name]+'+09:00').toISOString()
      else if (name==='sortOrder') body[name]=Number(body[name])
    }
    setBusy(true)
    try {
      await api.post(path+(edit[key]?'/'+edit[key]:''),body)
      e.target.reset()
      setEdit({})
      reload()
    } catch(e) { showMessage(errorText(e)) }
    finally { setBusy(false) }
  }

  if (profile) return <section className="panel">{error || (data && <>
    <h2>{data.organizerName}</h2><p>{data.contactEmail} · {data.contactPhone}</p>{data.status}</>)}</section>
  return <>
    {restrictions && <form className="panel" onSubmit={e=>{e.preventDefault();setMember(e.currentTarget.elements.member.value)}}>
      <input name="member" placeholder="회원 번호" pattern="[1-9][0-9]{0,17}" required/><button className="primary">조회</button></form>}
    {fields[tab] && <form key={edit[key] || 'new'} className="panel" onSubmit={save}>
      {[...fields[tab],'status'].map(name=><Field key={name} name={name} tab={tab} value={edit[name]}/>)}
      <button className="primary" disabled={busy}>{edit[key]?'수정 저장':'등록'}</button>
      {edit[key] && <button type="button" className="secondary" onClick={()=>setEdit({})}>수정 취소</button>}
    </form>}
    {error || (data?.length===0 && <p>조회된 내역이 없습니다.</p>)}
    {data?.map(row=><section className="panel" key={row[key]}>
      <b>{row.title || row.question || row.restrictionType}</b> {options.status[row.status] || row.status}
      <p>{row.content || row.answer || row.reason}</p>
      {tab==='inquiries' && <Replies id={row.inquiryId}/>}
      {fields[tab] && <button className="secondary" onClick={()=>{setEdit(row);window.scrollTo(0,0)}}>수정 · 보관</button>}
    </section>)}
  </>
}
