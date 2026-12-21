import { basicDiscounts, DiscountFields } from '../DiscountFields'
import ImageField, { imageRequest } from '../ImageField'
import { useState } from 'react'
import api from '../../api/axiosInstance'
import { errorText, useData } from '../../transfer/TransferUI'

export default function PerformanceRequest({data, edit={}, reload, onSaved, cancel}) {
  const existing = useData(edit.id?'/organizer/shows/'+edit.id+'/discounts':null)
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
    const file = body.file
    delete body.file
    lock(true)
    set('')
    try {
      await api.post('/organizer/shows'+(edit.id?'/'+edit.id:''),imageRequest(body,file))
      form.reset()
      change(null)
      onSaved('등록 의뢰를 접수했습니다. 공연 관리에서 진행 상태를 확인하세요.')
      reload()
    } catch(e) {set(errorText(e))}
    finally {lock(false)}
  }
  return <form className="panel ops-editor" onSubmit={submit}>
    {message && <p role="alert">{message}</p>}
    <h2>공연 등록 의뢰</h2>
    <p>계약한 공연의 기본 정보를 입력해 주세요. 회차와 가격은 별도로 협의한 조건을 따릅니다. 좌석 배치가 확인된 공연장만 선택할 수 있습니다. 관리자가 검토 후 판매 일정을 설정합니다.</p>
    <label>공연명<input required name="title" maxLength={200} defaultValue={edit.title}/></label>
    {['category','venue'].map(k=><label key={k}>{k==='venue'?'공연장':'장르'}<select required name={k+'Id'} defaultValue={edit[k+'Id']||''}><option value="">{k==='venue'?'공연장':'장르'} 선택</option>{data[k==='venue'?'venues':'categories'].map(o=><option key={o.id} value={o.id}>{o.name}</option>)}</select></label>)}
    <ImageField current={edit.poster}/>
    <label>공연 소개<textarea name="description" rows={9} defaultValue={edit.description}/></label>
    {choices ? <DiscountFields {...{data,choices,change}}/> : <p>{existing.error || '할인 정책 조회 중'}</p>}
    {cancel && <button type="button" className="secondary" disabled={busy} onClick={cancel}>수정 취소</button>}
    <button disabled={busy || !choices} className="primary">{edit.id?'수정 후 재의뢰':'등록 의뢰하기'}</button>
  </form>
}
