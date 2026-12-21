import { useState } from 'react'
import { Link, useNavigate } from 'react-router'
import api from '../api/axiosInstance'
import { useData } from '../transfer/TransferUI'
import { useMessage } from '../common/ConfirmDialog'
import { formatPerformanceTime as time } from '../api/performanceApi'

const categories = {ACCOUNT:'회원',BOOKING:'예매',PAYMENT:'결제',TICKET:'티켓',TRANSFER:'양도',CANCELLATION:'취소·환불',OTHER:'기타'}
const status = {OPEN:'접수',ANSWERED:'답변 완료',CLOSED:'종료'}
const paths = {favorites:'/wishlists',reviews:'/reviews',inquiries:'/inquiries',notices:'/notices',faq:'/faqs',reservations:'/notifications'}

function Replies({id}) {
  const {data,error} = useData('/inquiries/'+id+'/replies')
  if (!data) return <p>{error || '답변 조회 중'}</p>
  return data.length ? data.map(r=><blockquote key={r.replyId}>{r.content}<small>{time(r.createdAt)}</small></blockquote>) : <p>아직 답변이 없습니다.</p>
}

function Inquiry({row={},save,busy}) {
  return <form onSubmit={e=>{
    e.preventDefault()
    const body = Object.fromEntries(new FormData(e.currentTarget))
    if (row.reservationId) body.reservationId=row.reservationId
    if (row.transferOrderId) body.transferOrderId=row.transferOrderId
    save('/inquiries'+(row.inquiryId?'/'+row.inquiryId:''),body)
  }}>
    <label>문의 유형<select name="categoryCode" defaultValue={row.categoryCode}>
      {Object.entries(categories).map(([code,label])=><option key={code} value={code}>{label}</option>)}
    </select></label>
    <label>제목<input required name="title" maxLength={200} defaultValue={row.title}/></label>
    <label>문의 내용<textarea required name="content" rows={6} defaultValue={row.content} placeholder="비밀번호나 결제 정보는 입력하지 마세요."/></label>
    <button className="primary" disabled={busy}>{row.inquiryId?'수정 저장':'문의 접수'}</button>
  </form>
}

export default function MemberActivity({path,title,catalog}) {
  const menu = path.split('/').at(-1)
  const query = useData(paths[menu])
  const tickets = useData(menu==='reviews'?'/tickets':null)
  const confirm = useMessage()
  const navigate = useNavigate()
  const [busy,lock] = useState(false)
  const [message,set] = useState('')
  const [edit,choose] = useState('')
  const [reply,open] = useState('')
  const failed = query.error ? query : tickets.error ? tickets : null
  const ready = menu==='contact' || (query.data && (menu!=='reviews' || tickets.data))
  const rows = menu==='reviews' ? tickets.data?.filter(t=>t.status==='USED')
    : menu==='reservations' ? query.data?.filter(n=>['BOOKING','TICKET','PAYMENT','CANCELLATION','REFUND'].includes(n.notificationType))
    : query.data

  async function save(url,body,remove) {
    if (busy || (remove && !await confirm(remove+'하시겠어요?',remove,'내역 확인'))) return
    lock(true)
    set('')
    try {
      if (remove) await api.delete(url)
      else if (url.endsWith('/read')) await api.patch(url)
      else await api.post(url,body)
      if (menu==='contact') return navigate('/member/inquiries',{replace:true})
      choose('')
      query.reload()
      set('처리되었습니다.')
    } catch {set('처리하지 못했습니다. 입력 내용과 현재 상태를 확인해 주세요.')}
    finally {lock(false)}
  }

  return <main className="page sl-account sl-activity">
    <h1>{title}</h1>
    {menu==='inquiries' && <Link className="primary" to="/member/contact">문의하기</Link>}
    {menu==='reservations' && <p>최근 알림 50건 중 예매·결제·티켓·취소 소식을 표시합니다.</p>}
    {message && <p role="status">{message}</p>}
    {failed ? <p role="alert">내역을 불러오지 못했습니다. <button className="secondary" onClick={failed.reload}>다시 조회</button></p>
      : !ready ? <p>내역을 불러오고 있습니다.</p>
      : menu==='contact' ? <section className="panel"><Inquiry {...{save,busy}}/></section>
      : !rows.length ? <section className="panel">{menu==='reviews'?'입장한 티켓이 있으면 후기를 작성할 수 있습니다.':'아직 표시할 내역이 없습니다.'}</section>
      : rows.map(row=>{
        if (menu==='favorites') {
          const show = catalog.shows.find(s=>s.id===row.performanceId)
          return <section className="panel sl-choice" key={row.performanceId}>
            {show ? <Link to={'/performances/'+row.performanceId}>{show.title}<small>{show.venue} · {show.period}</small></Link>
              : <span>{catalog.loading ? '공연 정보 확인 중' : catalog.error || '현재 공개되지 않은 공연입니다.'}</span>}
            <button className="secondary" disabled={busy} onClick={()=>save('/wishlists/'+row.performanceId,null,'찜 해제')}>찜 해제</button>
          </section>
        }
        if (menu==='reviews') {
          const review = query.data.find(r=>r.ticketId===row.ticketId)
          const url = '/reviews/'+row.ticketId
          return <section className="panel" key={row.ticketId}>
            <h2>{row.performanceTitle} · {row.seatLabel}</h2>
            {review && <><b>{review.rating}점 · {review.title}</b><p>{review.content}</p></>}
            {edit===row.ticketId ? <form onSubmit={e=>{
              e.preventDefault()
              const body=Object.fromEntries(new FormData(e.currentTarget))
              save(url,{...body,rating:Number(body.rating)})
            }}>
              <label>평점<select name="rating" defaultValue={review?.rating||5}>{[5,4,3,2,1].map(n=><option value={n} key={n}>{n}점</option>)}</select></label>
              <label>제목<input required name="title" maxLength={100} defaultValue={review?.title}/></label>
              <label>후기<textarea required name="content" maxLength={1000} defaultValue={review?.content}/></label>
              <button className="primary" disabled={busy}>후기 저장</button>
            </form> : <button className="secondary" onClick={()=>choose(row.ticketId)}>{review?'수정':'후기 작성'}</button>}
            {review && <button disabled={busy} className="secondary" onClick={()=>save(url,null,'후기 삭제')}>삭제</button>}
          </section>
        }
        if (menu==='inquiries') return <section className="panel" key={row.inquiryId}>
          <small>{status[row.status]} · {time(row.createdAt)}</small><h2>{row.title}</h2><p>{row.content}</p>
          <button className="secondary" onClick={()=>open(reply===row.inquiryId?'':row.inquiryId)}>답변 {reply===row.inquiryId?'닫기':'확인'}</button>
          {row.status==='OPEN' && <button className="secondary" onClick={()=>choose(row.inquiryId)}>수정</button>}
          {row.status!=='CLOSED' && <button disabled={busy} className="secondary" onClick={()=>save('/inquiries/'+row.inquiryId,null,'문의 종료')}>문의 종료</button>}
          {reply===row.inquiryId && <Replies id={reply}/>}
          {edit===row.inquiryId && <Inquiry {...{row,save,busy}}/>}
        </section>
        if (menu==='reservations') return <section className="panel" key={row.notificationId}>
          <small>{time(row.createdAt)}</small><h2>{row.title}</h2><p>{row.content}</p>
          {!row.readAt && <button className="secondary" disabled={busy} onClick={()=>save('/notifications/'+row.notificationId+'/read')}>읽음 처리</button>}
        </section>
        return <details className="panel" key={row.noticeId || row.faqId}>
          <summary>{row.question || row.title}</summary><p>{row.answer || row.content}</p>
        </details>
      })}
    <Link className="secondary" to="/member">마이페이지</Link>
  </main>
}
