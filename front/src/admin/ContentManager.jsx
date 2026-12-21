import { useMessage } from '../common/ConfirmDialog'
import DateField from '../common/Calendar'
import { useState } from 'react'
import api from '../api/axiosInstance'
import { errorText, useData } from '../transfer/TransferUI'

const fields = {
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

function PromotionShows({id, shows}) {
  const path = '/admin/promotions/' + id + '/performances'
  const {data, error, reload} = useData(path)
  const [busy, lock] = useState(false)
  const [search, find] = useState('')
  const [message, setMessage] = useState('')
  const linked = new Set(data?.map(row => row.performanceId))
  const options = shows.filter(s => s.status === 'PUBLISHED' && !linked.has(s.id) &&
    (s.title.includes(search.trim()) || s.id === search.trim()))

  async function change(showId, add) {
    if (!showId || busy) return
    lock(true)
    setMessage('')
    try {
      if (add) await api.post(path + '/' + showId)
      else await api.delete(path + '/' + showId)
      setMessage(add ? '공연을 연결했습니다.' : '기획전에서 공연을 제외했습니다.')
      reload()
    } catch (e) { setMessage(errorText(e)) }
    finally { lock(false) }
  }
  if (error) return <p role="alert">{error} <button onClick={reload}>다시 조회</button></p>
  if (!data) return <p role="status">연결된 공연을 확인하고 있습니다.</p>
  return <div className="ops-promotion">
    <h3>연결된 공연 {data.length}개</h3>
    {data.map(({performanceId}) => {
      const show = shows.find(s => s.id === performanceId)
      return <div className="ops-linked-show" key={performanceId}>
        <span>{show?.title || '공연'} · #{performanceId}{show?.status !== 'PUBLISHED' && ' (비공개)'}</span>
        <button className="secondary" disabled={busy} onClick={() => change(performanceId, false)}>연결 해제</button>
      </div>
    })}
    <form onSubmit={e => {e.preventDefault(); change(e.currentTarget.elements.show.value, true)}}>
      <input aria-label="공연명 또는 번호 검색" placeholder="공연명 또는 번호" value={search} onChange={e => find(e.target.value)}/>
      <select key={search + ':' + data.length} name="show" required aria-label="연결할 공연">
        <option value="">{options.length ? '연결할 공연 선택' : '연결 가능한 공연이 없습니다'}</option>
        {options.map(s => <option key={s.id} value={s.id}>{s.title} · #{s.id}</option>)}
      </select>
      <button className="primary" disabled={busy || !options.length}>공연 연결</button>
    </form>
    <p role="status">{message}</p>
  </div>
}

export default function ContentManager({tab, shows}) {
  const showMessage = useMessage()
  const [member,setMember] = useState('')
  const [opened, open] = useState(null)
  const [edit,setEdit] = useState({})
  const [writing, compose] = useState(false)
  const [busy,setBusy] = useState(false)
  const profile = tab==='profile'
  const restrictions = tab==='restrictions'
  const path = profile ? '/organizer/me' : restrictions ? member && '/admin/members/'+member+'/restrictions' : '/admin/'+tab
  const {data,error,reload} = useData(path)
  const key = restrictions ? 'restrictionId' : tab === 'inquiries' ? 'inquiryId' : tab.slice(0,-1)+'Id'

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
      compose(false)
      reload()
    } catch(e) { showMessage(errorText(e)) }
    finally { setBusy(false) }
  }

  const feedback = error ? <p className="panel" role="alert">{error} <button className="secondary" onClick={reload}>다시 조회</button></p>
    : path && !data ? <p className="panel">정보를 불러오고 있습니다.</p> : null
  if (profile) return feedback || <section className="panel">
    <h2>{data.organizerName}</h2>
    <dl className="ops-profile">
      <dt>계정 상태</dt><dd>{data.status === 'ACTIVE' ? '활동 중' : data.status}</dd>
      <dt>대표 이메일</dt><dd>{data.contactEmail || '미등록'}</dd>
      <dt>연락처</dt><dd>{data.contactPhone || '미등록'}</dd>
    </dl></section>
  return <>
    {restrictions && <form className="panel" onSubmit={e=>{e.preventDefault();setMember(e.currentTarget.elements.member.value)}}>
      <input name="member" placeholder="회원 번호" pattern="[1-9][0-9]{0,17}" required/><button className="primary">조회</button></form>}
    {fields[tab] && !writing && <div className="ops-toolbar"><strong>전체 {data?.length || 0}건</strong>
      <button className="primary" onClick={()=>compose(true)}>새 글 등록</button></div>}
    {fields[tab] && writing && <form key={edit[key] || 'new'} className="panel ops-editor" onSubmit={save}>
      {[...fields[tab],'status'].map(name=><Field key={name} name={name} tab={tab} value={edit[name]}/>)}
      <button className="primary" disabled={busy}>{edit[key]?'수정 저장':'등록'}</button>
      <button type="button" className="secondary" disabled={busy} onClick={()=>{setEdit({});compose(false)}}>취소</button>
    </form>}
    {feedback || (data?.length===0 && <p className="panel">조회된 내역이 없습니다.</p>)}
    {!writing && data?.map(row=><section className="panel" key={row[key]}>
      <b>{row.title || row.question || row.restrictionType}</b> {options.status[row.status] || ({OPEN:'접수',ANSWERED:'답변 완료',CLOSED:'종료',ACTIVE:'적용 중',EXPIRED:'만료'})[row.status] || row.status}
      <p>{row.content || row.answer || row.reason}</p>
      {tab==='inquiries' && <>
        <button className="secondary" aria-expanded={opened===row.inquiryId}
          onClick={()=>open(opened===row.inquiryId ? null : row.inquiryId)}>
          {opened===row.inquiryId ? '답변 접기' : '답변 확인 및 작성'}
        </button>
        {opened===row.inquiryId && <Replies id={row.inquiryId} onSaved={reload}/>}
      </>}
      {tab==='promotions' && <button className="secondary" aria-expanded={opened === row[key]}
        onClick={() => open(opened === row[key] ? null : row[key])}>공연 연결 관리</button>}
      {tab==='promotions' && opened === row[key] && <PromotionShows id={row[key]} shows={shows}/>}
      {fields[tab] && <button className="secondary" onClick={()=>{setEdit(row);compose(true);window.scrollTo(0,0)}}>수정 · 보관</button>}
    </section>)}
  </>
}
