import { DiscountPanel } from '../DiscountFields'
import { Wallet } from 'lucide-react'
import { money } from '../../utils/format'
import { useState } from 'react'
import { Link, useSearchParams } from 'react-router'
import api from '../../api/axiosInstance'
import { errorText } from '../../transfer/TransferUI'
import { useMessage } from '../../common/ConfirmDialog'
import NoticeBoard from '../../community/NoticeBoard'
import DashboardLayout from '../DashboardLayout'
import DashboardOverview, { Admission, Metric } from '../DashboardOverview'
import PerformanceManagement from '../PerformanceManagement'
import SessionManagement from '../SessionManagement'
import SessionSale from './SessionSale'
import ContentManager from './ContentManager'

const menus = {requests:'등록 의뢰 검토', notices:'공지', faqs:'FAQ', banners:'메인 배너',
  inquiries:'문의 답변', restrictions:'회원 제한 조회', analysis:'AI 분석 보조'}

export default function AdminDashboard() {
  return <DashboardLayout admin menus={menus} page={AdminPage}/>
}

function AdminPage({tab,data,reload,now,focusId}) {
  const [params] = useSearchParams()
  const reviewStatus = params.get('status')==='REJECTED' ? 'REJECTED' : 'PENDING'
  const showMessage = useMessage()
  const [message,set] = useState('')
  const [approved,setApproved] = useState('')
  const [busy,lock] = useState(false)
  const [sale,choose] = useState('')
  const {shows,sessions} = data

  if (tab==='overview') {
    const sold = sessions.reduce((sum,row)=>sum+row.sold,0)
    const used = sessions.reduce((sum,row)=>sum+row.used,0)
    return <div className="ops-overview">
      <DashboardOverview admin {...{data,now}}>
        <Metric icon={Wallet} label="정산 대기" value={data.pendingSettlements+'건'}/>
      </DashboardOverview>
      <section className="panel ops-platform">
        <Admission sold={sold} used={used}/>
        <div>가입 회원<strong>{data.members.toLocaleString()}명</strong></div>
        <div>완료된 양도<strong>{data.transfers.toLocaleString()}건</strong></div>
        <div>누적 모의 환불<strong>{money(data.refunded)}</strong></div>
      </section>
    </div>
  }
  if (tab==='notices') return <NoticeBoard manage {...{shows,sessions}}/>
  if (tab==='analysis') return <section className="panel"><h2>거래 검토</h2><p>완료된 양도 {data.transfers}건 · 정산 대기 {data.pendingSettlements}건</p>AI 모델 연결 전입니다. 자동 제재는 실행하지 않습니다.</section>
  if (!['sessions','shows','requests'].includes(tab)) return <ContentManager {...{tab,shows}}/>

  async function submit(e,path,showId) {
    e.preventDefault()
    if (busy) return
    const form = e.currentTarget
    const body = Object.fromEntries(new FormData(form))
    if (showId) {
      body.status = e.nativeEvent.submitter?.value
      if (!body.status) return
      body.expectedStatus = reviewStatus
      if (body.status==='PUBLISHED') body.reason = null
    }
    if (body.status==='REJECTED' && !body.reason?.trim()) {
      form.elements.reason.focus()
      return set('반려 사유를 입력해 주세요.')
    }
    if (showId) {
      const correcting = reviewStatus==='REJECTED'
      const approve = body.status==='PUBLISHED'
      const action = approve ? (correcting ? '다시 승인' : '승인') : (correcting ? '반려 사유 수정' : '반려')
      const title = shows.find(s=>s.id===showId).title
      if (!await showMessage(approve ? '승인 후 회차와 가격을 등록해야 예매가 열립니다.' : body.reason.trim(), action, title+' · '+action+'할까요?')) return
    }
    if (body.detail && !await showMessage('해당 회차를 종료하고 고객 안내 후 전액 모의 환불합니다.', '종료 및 환불', '회차를 종료할까요?')) return
    setApproved('')
    lock(true)
    set('')
    try {
      await api.post(path,body)
      set('처리되었습니다.')
      form.reset()
      if (body.status==='PUBLISHED') setApproved(showId)
      if (body.status) set(body.status==='PUBLISHED' ? '승인했습니다. 공연 관리에서 판매 일정을 설정해 주세요.' : reviewStatus==='REJECTED' ? '반려 사유를 수정했습니다.' : '반려했습니다.')
      reload()
    } catch(e) {set(errorText(e))}
    finally {lock(false)}
  }

  function sessionActions(s) {
    if (['CANCELLED','ENDED','COMPLETED'].includes(s.status) || s.used || !(Date.parse(s.start)>now)) return null
    return <details><summary>회차 취소 및 자동 환불</summary>
      <form onSubmit={e=>submit(e,'/admin/sessions/'+s.id+'/cancel')}>
        <select name="reason" aria-label="회차 취소 사유"><option value="PERFORMANCE_CANCELLED">공연 취소</option><option value="SCHEDULE_CHANGE">일정 변경</option></select>
        <input name="detail" required maxLength={300} placeholder="고객에게 안내할 사유"/>
        <button disabled={busy} className="primary">안내 후 전액 모의 환불</button>
      </form>
    </details>
  }

  function showActions(s) {
    if (tab==='requests') return <>
      <p>{s.description}</p><a href={s.poster} target="_blank" rel="noreferrer">포스터 확인</a>
      <form className="ops-decision" onSubmit={e=>submit(e,'/admin/shows/'+s.id+'/decision',s.id)}>
        <input name="reason" aria-label="반려 사유" placeholder="반려 시 사유 필수" defaultValue={s.reason || ''} maxLength={500}/>
        <div>
          <button type="submit" disabled={busy} value="REJECTED" className="secondary">{s.status==='REJECTED' ? '반려 사유 수정' : '반려'}</button>
          <button type="submit" disabled={busy} value="PUBLISHED" className="primary">{s.status==='REJECTED' ? '다시 승인' : '승인'}</button>
        </div>
      </form>
    </>
    if (s.status!=='PUBLISHED' || !data.venues.some(v=>v.id===s.venueId)) return null
    return sale===s.id
      ? <SessionSale show={s} reload={reload} close={msg=>{choose('');set(msg)}}/>
      : <button className="secondary" onClick={()=>{choose(s.id);set('')}}>회차 및 판매 설정</button>
  }

  const visible = shows.filter(s=>tab==='requests' ? s.status===reviewStatus : s.status!=='PENDING')
  return <>
    {tab==='requests' && <div className="ops-review-tabs">
      {['PENDING','REJECTED'].map(status=><Link key={status} aria-current={reviewStatus===status?'page':undefined}
        to={'?tab=requests&status='+status}>{status==='PENDING'?'승인 대기':'반려'} {shows.filter(s=>s.status===status).length}건</Link>)}
    </div>}
    {message && <p role="status">{message} {approved && <Link to={'?tab=shows&show='+approved}>판매 설정으로 이동 →</Link>}</p>}
    {tab==='sessions' ? <SessionManagement {...{data,focusId,now}} actions={sessionActions}/> :
      <PerformanceManagement tab={tab} focusId={focusId} data={{...data,shows:visible}} actions={s=><>{['PENDING','REJECTED','PUBLISHED'].includes(s.status) && <DiscountPanel admin data={data} id={s.id}/>}{showActions(s)}</>}/>}
  </>
}
