import { DiscountPanel } from '../DiscountFields'
import { Wallet } from 'lucide-react'
import { money } from '../../utils/format'
import { useState } from 'react'
import { Link, useSearchParams } from 'react-router'
import api from '../../api/axiosInstance'
import { errorText, useData } from '../../transfer/TransferUI'
import { useMessage } from '../../common/ConfirmDialog'
import NoticeBoard from '../../community/NoticeBoard'
import DashboardLayout from '../DashboardLayout'
import DashboardOverview, { Admission, Metric } from '../DashboardOverview'
import PerformanceManagement from '../PerformanceManagement'
import SessionManagement from '../SessionManagement'
import ContentManager from './ContentManager'

const menus = {requests:'등록 의뢰 검토', notices:'공지', faqs:'FAQ', banners:'메인 배너',
  inquiries:'문의 답변', restrictions:'회원 제한'}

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
  const {shows,sessions} = data

  if (tab==='overview') {
    const sold = sessions.reduce((sum,row)=>sum+row.sold,0)
    const used = sessions.reduce((sum,row)=>sum+row.used,0)
    return <div className="ops-overview">
      <DashboardOverview admin {...{data,now}}>
        <Metric icon={Wallet} label="미완료 정산" value={data.pendingSettlements+'건'}/>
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
      if (!await showMessage(approve ? '제출된 회차와 가격 그대로 승인하며 판매 일정에 따라 예매가 열립니다.' : body.reason.trim(), action, title+' · '+action+'할까요?')) return
    }
    if (!showId) {
      const row = sessions.find(s=>path==='/admin/sessions/'+s.id+'/cancel')
      if (!row || !body.detail?.trim() || body.verify!=='회차 취소' || !body.ack) return
      delete body.verify
      delete body.ack
      const title = shows.find(s=>s.id===row.showId)?.title
      const info = title+' · '+new Date(row.start).toLocaleString('ko-KR',{timeZone:'Asia/Seoul'})
      if (!await showMessage(info+' · 판매 '+row.sold+'매 · '+body.detail.trim()+' / 해당 회차를 취소하고 전액 모의 환불합니다. 되돌릴 수 없습니다.', '회차 취소 확정', '최종 확인')) return
    }
    setApproved('')
    lock(true)
    set('')
    try {
      await api.post(path,body)
      set('처리되었습니다.')
      form.reset()
      if (body.status==='PUBLISHED') setApproved(showId)
      if (body.status) set(body.status==='PUBLISHED' ? '승인했습니다. 제출된 판매 조건이 반영되었습니다.' : reviewStatus==='REJECTED' ? '반려 사유를 수정했습니다.' : '반려했습니다.')
      reload()
    } catch(e) {set(errorText(e))}
    finally {lock(false)}
  }

  function sessionActions(s) {
    if (['DRAFT','CANCELLED','ENDED','COMPLETED'].includes(s.status) || s.used || !(Date.parse(s.start)>now)) return null
    return <details className="ops-danger"><summary>회차 취소 관리</summary>
      <form onSubmit={e=>submit(e,'/admin/sessions/'+s.id+'/cancel')}>
        <strong>회차 취소 및 전액 모의 환불 · 판매 {s.sold}매</strong>
        <p>일정 변경도 기존 회차를 취소합니다. 확정 후에는 되돌릴 수 없습니다.</p>
        <div className="ops-options">
          <label><input type="radio" name="reason" required value="PERFORMANCE_CANCELLED"/>공연 취소</label>
          <label><input type="radio" name="reason" required value="SCHEDULE_CHANGE"/>일정 변경</label>
        </div>
        <label>고객 안내 사유<input name="detail" required pattern=".*\S.*" maxLength={300}/></label>
        <label>확인을 위해 ‘회차 취소’를 입력하세요<input name="verify" required autoComplete="off" pattern="회차 취소"/></label>
        <label className="ops-ack"><input type="checkbox" name="ack" required/>대상과 환불 범위를 확인했습니다.</label>
        <button disabled={busy} className="secondary">최종 확인으로 이동</button>
      </form>
    </details>
  }

  function showActions(s) {
    if (tab==='requests') return <>
      <p>{s.description}</p><Proposal id={s.id}/><a href={s.poster} target="_blank" rel="noreferrer">포스터 확인</a>
      <form className="ops-decision" onSubmit={e=>submit(e,'/admin/shows/'+s.id+'/decision',s.id)}>
        <input name="reason" aria-label="반려 사유" placeholder="반려 시 사유 필수" defaultValue={s.reason || ''} maxLength={500}/>
        <div>
          <button type="submit" disabled={busy} value="REJECTED" className="secondary">{s.status==='REJECTED' ? '반려 사유 수정' : '반려'}</button>
          <button type="submit" disabled={busy} value="PUBLISHED" className="primary">{s.status==='REJECTED' ? '다시 승인' : '승인'}</button>
        </div>
      </form>
    </>
    return null
  }

  const visible = shows.filter(s=>tab==='requests' ? s.status===reviewStatus : s.status!=='PENDING')
  return <>
    {tab==='requests' && <div className="ops-review-tabs">
      {['PENDING','REJECTED'].map(status=><Link key={status} aria-current={reviewStatus===status?'page':undefined}
        to={'?tab=requests&status='+status}>{status==='PENDING'?'승인 대기':'반려'} {shows.filter(s=>s.status===status).length}건</Link>)}
    </div>}
    {message && <p role="status">{message} {approved && <Link to={'?tab=shows&show='+approved}>공연 관리로 이동 →</Link>}</p>}
    {tab==='sessions' ? <SessionManagement {...{data,focusId,now}} actions={sessionActions}/> :
      <PerformanceManagement tab={tab} focusId={focusId} data={{...data,shows:visible}} actions={s=><>{['PENDING','REJECTED','PUBLISHED'].includes(s.status) && <DiscountPanel admin data={data} id={s.id}/>}{showActions(s)}</>}/>}
  </>
}

function Proposal({id}) {
  const {data,error} = useData('/admin/shows/'+id+'/proposal')
  if (!data) return <p>{error || '판매 조건 조회 중'}</p>
  if (!data.length) return <p>판매 조건 미제출: 반려 후 재신청이 필요합니다.</p>
  const time = value => new Date(value).toLocaleString('ko-KR',{timeZone:'Asia/Seoul'})
  return <div className="ops-sale">{data.map((sale,i)=><section key={i}>
    <h3>회차 {i+1}</h3><p>공연 {time(sale.start)} ~ {time(sale.end)}</p>
    <p>판매 {time(sale.opens)} ~ {time(sale.closes)}</p><p>취소 마감 {time(sale.cancel)} · 회원당 {sale.limit}매</p>
    {Object.entries(sale.sections).map(([zone,p])=><p key={zone}>{zone} · {p.grade} · {money(p.amount)}</p>)}
  </section>)}</div>
}
