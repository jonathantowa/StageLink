import DateField from '../../common/Calendar'
import { basicDiscounts, DiscountFields } from '../DiscountFields'
import ImageField, { imageRequest } from '../ImageField'
import { useState } from 'react'
import api from '../../api/axiosInstance'
import { errorText, useData } from '../../transfer/TransferUI'

export default function PerformanceRequest({data, edit={}, reload, onSaved, cancel}) {
  const existing = useData(edit.id?'/organizer/shows/'+edit.id+'/discounts':null)
  const proposal = useData(edit.id?'/organizer/shows/'+edit.id+'/proposal':null)
  const [venue,setVenue] = useState(edit.venueId || '')
  const zones = useData(venue?'/organizer/venues/'+venue+'/sections':null)
  const [count,setCount] = useState(null)
  const total = count ?? Math.max(1,proposal.data?.length || 0)
  const dates = {start:'공연 시작',end:'공연 종료',opens:'판매 시작',closes:'판매 마감',cancel:'취소 마감'}
  const local = value => value ? new Date(Date.parse(value)+9*3600000).toISOString().slice(0,16) : ''
  const [draft,change] = useState(null)
  const choices = draft || (edit.id?existing.data:basicDiscounts(data))
  const [busy,lock] = useState(false)
  const [message,set] = useState('')
  async function submit(e) {
    e.preventDefault()
    if (busy) return
    const form = e.currentTarget
    const body = Object.fromEntries(new FormData(form))
    if (!choices || choices.some(r=>!r.start || !r.end || Date.parse(r.start)>=Date.parse(r.end)))
      return set('할인 적용 기간을 확인해 주세요.')
    body.discounts = choices
    body.sales = []
    if (!zones.data || !Object.keys(zones.data).length) return set('공연장 좌석을 확인해 주세요.')
    for (let i=0;i<total;i++) {
      const sale = {limit:Number(body['limit'+i]),sections:{}}
      delete body['limit'+i]
      for (const key of Object.keys(dates)) {
        const name = key+i
        if (!body[name]) return set('회차 일정을 모두 입력해 주세요.')
        sale[key] = new Date(body[name]+'+09:00').toISOString()
        delete body[name]
      }
      for (const [j,zone] of Object.keys(zones.data).entries()) {
        const grade = 'grade'+i+'_'+j, price = 'price'+i+'_'+j
        sale.sections[zone] = {grade:body[grade].trim(),amount:Number(body[price])}
        delete body[grade]; delete body[price]
      }
      body.sales.push(sale)
    }
    const file = body.file
    delete body.file
    lock(true)
    set('')
    try {
      await api.post('/organizer/shows'+(edit.id?'/'+edit.id:''),imageRequest(body,file))
      form.reset()
      setVenue(edit.venueId || '')
      setCount(null)
      change(null)
      onSaved('등록 의뢰를 접수했습니다. 공연 관리에서 진행 상태를 확인하세요.')
      reload()
    } catch(e) {set(errorText(e))}
    finally {lock(false)}
  }
  return <form className="panel ops-editor ops-registration" onSubmit={submit}>
    {message && <p role="alert">{message}</p>}
    <h2>공연 등록 의뢰</h2>
    <p>공연 기본정보와 회차별 판매 조건을 직접 결정해 제출하세요. 관리자는 제출 조건을 검토하여 승인 또는 반려합니다.</p>
    <label>공연명<input required name="title" maxLength={200} defaultValue={edit.title}/></label>
    {['category','venue'].map(k=><label key={k}>{k==='venue'?'공연장':'장르'}<select required name={k+'Id'} {...(k==='venue'?{value:venue,onChange:e=>setVenue(e.target.value)}:{defaultValue:edit[k+'Id']||''})}><option value="">{k==='venue'?'공연장':'장르'} 선택</option>{data[k==='venue'?'venues':'categories'].map(o=><option key={o.id} value={o.id}>{o.name}</option>)}</select></label>)}
    <ImageField current={edit.poster}/>
    <label>공연 소개<textarea name="description" rows={5} defaultValue={edit.description}/></label>
    <h3>회차별 판매 조건 (한국 시간)</h3>
    {!venue && <p>공연장을 선택하면 회차 일정과 구역별 좌석 등급·가격을 입력할 수 있습니다.</p>}
    {zones.error && <p role="alert">{zones.error}</p>}
    {edit.id && !proposal.data ? <p>{proposal.error || '기존 판매 조건 조회 중'}</p> : zones.data && Array.from({length:total},(_,i)=>{
      const prior = proposal.data?.[i]
      return <section key={venue+'-'+i} className="ops-sale">
        <h4>회차 {i+1}</h4>
        {Object.entries(dates).map(([key,label])=><div key={key}>{label}<DateField name={key+i} required defaultValue={local(prior?.[key])}/></div>)}
        <label>회원당 예매 한도<select name={'limit'+i} defaultValue={prior?.limit || 2}><option value="1">1매</option><option value="2">2매</option></select></label>
        <h4>구역별 좌석 등급 및 가격 (원)</h4>
        {Object.entries(zones.data).map(([zone,n],j)=><div className="ops-zone" key={zone}><b>{zone} · {n}석</b>
          <input name={'grade'+i+'_'+j} required maxLength={50} aria-label={zone+" 좌석 등급"} placeholder="등급명" defaultValue={prior?.sections?.[zone]?.grade}/>
          <input name={'price'+i+'_'+j} required type="number" min="0" max="999999999999" aria-label={zone+" 가격(원)"} placeholder="가격(원)" defaultValue={prior?.sections?.[zone]?.amount}/></div>)}
      </section>
    })}
    <div className="ops-form-actions"><button type="button" className="secondary" disabled={!zones.data || total>=30} onClick={()=>setCount(total+1)}>회차 추가</button>
    <button type="button" className="secondary" disabled={total<=1} onClick={()=>setCount(total-1)}>마지막 회차 제거</button></div>
    <p>취소 수수료 및 양도 정책은 기존 플랫폼 기본 정책을 적용합니다.</p>
    {choices ? <DiscountFields {...{data,choices,change}}/> : <p>{existing.error || '할인 정책 조회 중'}</p>}
    <div className="ops-form-actions">{cancel && <button type="button" className="secondary" disabled={busy} onClick={cancel}>수정 취소</button>}
    <button disabled={busy || !choices || !zones.data || !Object.keys(zones.data).length || (edit.id && !proposal.data)} className="primary">{edit.id?'수정 후 재의뢰':'등록 의뢰하기'}</button>
    </div>
  </form>
}
