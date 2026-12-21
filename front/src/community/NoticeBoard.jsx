import { useState } from 'react'
import { Link, useSearchParams } from 'react-router'
import { ChevronLeft, ChevronRight, PencilLine, Search } from 'lucide-react'
import { useData, errorText } from '../transfer/TransferUI'
import { useMessage } from '../common/ConfirmDialog'
import { formatPerformanceTime as time } from '../api/performanceApi'
import api from '../api/axiosInstance'
import './NoticeBoard.css'

const states = { PUBLISHED:'게시 중', DRAFT:'작성 중', ARCHIVED:'보관' }
const path = '/admin/notices'
const date = row => row.publishedAt || row.createdAt

export default function NoticeBoard({manage=false, admin=false, shows=[], sessions=[]}) {
  const [params, setParams] = useSearchParams()
  const {data, error, reload} = useData(manage ? path : '/notices')
  const confirm = useMessage()
  const [busy, lock] = useState(false)
  const [message, notify] = useState('')
  const [search, setSearch] = useState('')
  const [status, filter] = useState('')
  const [page, move] = useState(1)
  const id = params.get('notice')
  const current = data?.find(row => row.noticeId === id)
  const editing = manage && params.get('write') === '1'
  function open(key, write=false) {
    const next = new URLSearchParams(params)
    if (key) next.set('notice',key)
    else next.delete('notice')
    if (write) next.set('write','1')
    else next.delete('write')
    notify('')
    setParams(next)
    window.scrollTo(0,0)
  }
  async function save(body) {
    if (busy) return
    if (!body && !await confirm('공개 목록에서 내려 보관합니다. 보관함에서 다시 게시할 수 있습니다.', '삭제', '공지사항을 삭제할까요?')) return
    lock(true)
    notify('')
    try {
      const url = path + (id ? '/' + id : '')
      if (body) await api.post(url,body)
      else await api.delete(url)
      open(null)
      notify(body ? '공지사항을 저장했습니다.' : '공지사항을 보관함으로 옮겼습니다.')
      setSearch('')
      filter('')
      move(1)
      reload()
    } catch (e) { notify(errorText(e)) }
    finally { lock(false) }
  }
  if (error) return <p className="panel" role="alert">{error} <button className="secondary" onClick={reload}>다시 조회</button></p>
  if (!data) return <p role="status">공지사항을 불러오고 있습니다.</p>
  const rows = data.filter(row => (!status || row.status === status) &&
    (row.title+' '+row.content).toLowerCase().includes(search.trim().toLowerCase()))
    .sort((a,b) => Date.parse(date(b))-Date.parse(date(a)) || b.noticeId.localeCompare(a.noticeId,'en',{numeric:true}))
  return <section className={manage ? 'notice-board' : 'page notice-board'}>
    {!manage && <h1>공지사항</h1>}
    {message && <p role="status">{message}</p>}
    {id && !current ? <div className="panel">현재 확인할 수 없는 공지입니다. <button className="secondary" onClick={()=>open(null)}>목록 보기</button></div>
    : editing ? <Editor key={id || 'new'} row={current} {...{shows,sessions,busy,save}} cancel={()=>open(id)}/>
    : current ? <article className="notice-paper">
      <small>{manage ? states[current.status] : 'StageLink'} · {time(date(current))}</small>
      <h2>{current.title}</h2>
      <div className="notice-copy">{current.content}</div>
      {current.performanceId && <Link to={'/performances/'+current.performanceId}>관련 공연 보기 →</Link>}
      <div className="notice-tools">
        <button className="secondary" disabled={busy} onClick={()=>open(null)}>목록으로</button>
        {manage && current.status !== 'ARCHIVED' && <button className="secondary" disabled={busy} onClick={()=>save(null)}>삭제</button>}
        {manage && <button className="primary" disabled={busy} onClick={()=>open(id,true)}>수정</button>}
        {admin && <Link className="secondary" to={'/admin?tab=notices&notice='+id}>관리 화면</Link>}
      </div>
    </article> : <>
      <BoardList {...{manage,admin,rows,status,filter,search,setSearch,page,move,open}}/>
    </>}
  </section>
}

export function BoardList({manage,admin,rows,status,filter,search,setSearch,page,move,open,faq=false}) {
  const pages = Math.max(1, Math.ceil(rows.length/10))
  const index = Math.min(page,pages)
  const item = faq ? 'FAQ' : '공지'
  return <>
  <div className={manage ? 'notice-tools notice-filters' : 'notice-tools'}>
    <strong>전체 {rows.length}건</strong>
    {manage && <select aria-label="게시 상태" value={status} onChange={e=>{filter(e.target.value);move(1)}}>
      <option value="">모든 상태</option>
      {Object.entries(states).map(([k,label])=><option key={k} value={k}>{label}</option>)}
    </select>}
    <label><Search size={17}/><input type="search" placeholder={faq?'질문·답변 검색':'제목·내용 검색'} aria-label={item+' 검색'} value={search} onChange={e=>{setSearch(e.target.value);move(1)}}/></label>
    {manage && <button className="primary" onClick={()=>open(null,true)}><PencilLine size={16}/> 글쓰기</button>}
    {admin && <Link className="secondary" to="/admin?tab=notices">공지 관리</Link>}
  </div>
  <div className="notice-table">
    <div><span>{manage?'상태':'번호'}</span><span>{faq?'질문':'제목'}</span><span>등록일</span></div>
    {rows.slice((index-1)*10,index*10).map(row=><button type="button" key={(faq ? row.faqId : row.noticeId)} onClick={()=>open((faq ? row.faqId : row.noticeId))}>
      <span>{manage ? states[row.status] : row.noticeId}</span><b>{faq ? row.question : row.title}</b><time>{time(date(row)).slice(0,10)}</time>
    </button>)}
    {!rows.length && <p>{(search || status ? '검색 조건에 맞는 ' : '등록된 ')+item+'가 없습니다.'}</p>}
  </div>
  {pages>1 && <div className="notice-pages"><button aria-label="이전 페이지" disabled={index===1} onClick={()=>move(index-1)}><ChevronLeft/></button>
    {index} / {pages}<button aria-label="다음 페이지" disabled={index===pages} onClick={()=>move(index+1)}><ChevronRight/></button></div>}
  </>
}

function Editor({row={}, shows, sessions, busy, save, cancel}) {
  const [show, select] = useState(row.performanceId || sessions.find(s=>s.id===row.sessionId)?.showId || '')
  const [content, write] = useState(row.content || '')
  const [preview, toggle] = useState(false)
  function submit(e) {
    e.preventDefault()
    const form = new FormData(e.currentTarget)
    const title = form.get('title').trim()
    const sessionId = form.get('session') || null
    if (title && content.trim()) save({title, content:content.trim(), status:form.get('status'), sessionId, performanceId:sessionId ? null : show || null})
  }
  return <form className="notice-paper" onSubmit={submit}>
    <div className="notice-tools"><h2>{row.noticeId?'공지 수정':'새 공지 작성'}</h2>
      <select name="status" aria-label="공개 상태" defaultValue={row.status || 'DRAFT'}>
        {Object.entries(states).map(([k,label])=><option key={k} value={k}>{label}</option>)}
      </select>
    </div>
    <div className="notice-target">
      <label>공지 대상<select value={show} onChange={e=>select(e.target.value)}>
        <option value="">전체 공지</option>
        {shows.map(s=><option value={s.id} key={s.id}>{s.title}</option>)}
      </select></label>
      {show && <label>관련 회차<select key={show} name="session" defaultValue={row.sessionId || ''}>
        <option value="">모든 회차</option>
        {sessions.filter(s=>s.showId===show).map(s=><option value={s.id} key={s.id}>{time(s.start)}</option>)}
      </select></label>}
    </div>
    <input className="notice-title" name="title" aria-label="공지 제목" required pattern=".*\S.*" maxLength={200} placeholder="제목을 입력해 주세요" defaultValue={row.title}/>
    <div className="notice-tools"><b>본문</b><button type="button" className="secondary" onClick={()=>toggle(!preview)}>{preview?'계속 작성':'미리보기'}</button></div>
    {preview ? <div className="notice-copy">{content || '작성된 내용이 없습니다.'}</div> :
      <textarea aria-label="공지 내용" required rows={12} placeholder="공지할 내용을 입력해 주세요." value={content} onChange={e=>write(e.target.value)}/>}
    <div className="notice-tools"><small>{content.length.toLocaleString()}자</small>
      <button type="button" className="secondary" disabled={busy} onClick={cancel}>취소</button>
      <button className="primary" disabled={busy || !content.trim()}>저장</button>
    </div>
  </form>
}
