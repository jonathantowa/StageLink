import { useState } from 'react'
import DateField from '../common/Calendar'
import { formatPerformanceTime as time } from '../api/performanceApi'
import api from '../api/axiosInstance'
import { errorText, useData } from '../transfer/TransferUI'

const first = '2000-01-01T00:00:00Z'
const last = '2099-12-31T00:00:00Z'
const local = date => date ? new Date(Date.parse(date)+9*3600000).toISOString().slice(0,19) : ''
const utc = value => value ? new Date(value+'+09:00').toISOString() : ''
const label = o => o.name+(o.rate?' '+o.rate+'%':'')+' · 최대 '+o.limit+'매'+(o.proof?' · 현장 증빙':'')
export const basicDiscounts = data => data.discountOptions.filter(o=>o.basic)
  .map(o=>({code:o.code,sessionId:null,start:first,end:last}))

export function DiscountFields({data,id,choices,change}) {
  const [scope,select] = useState('')
  const sessions = data.sessions.filter(s=>s.showId===id && s.status!=='CANCELLED')
  const sessionId = scope || null
  const basics = basicDiscounts(data)
  const optional = choices.filter(r=>!basics.some(b=>b.code===r.code))
  function toggle(code,checked) {
    const period = ['EARLY','FLASH'].includes(code)
    change(checked ? [...choices,{code,sessionId,start:period?'':first,end:period?'':last}]
      : choices.filter(r=>r.code!==code || r.sessionId!==sessionId))
  }
  return <section className="ops-discounts">
    <h3>할인 정책 · {basics.length + optional.length}개 선택</h3>
    <p>좌석당 한 가지 할인만 적용됩니다. 현장 증빙이 필요한 티켓은 양도할 수 없습니다.</p>
    {sessions.length>0 ? <select aria-label="할인 적용 회차" value={scope} onChange={e=>select(e.target.value)}>
      <option value="">공연 전체</option>
      {sessions.map(s=><option key={s.id} value={s.id}>{time(s.start)} · {choices.filter(r=>r.sessionId===s.id).length}개</option>)}
    </select> : <p>회차가 등록되면 공연 관리에서 마티네·프리뷰 할인을 설정할 수 있습니다.</p>}
    {data.discountOptions.filter(o=>scope ? !o.basic : !o.sessionOnly).map(o=>{
      const rule = choices.find(r=>r.code===o.code && r.sessionId===sessionId)
      const period = ['EARLY','FLASH'].includes(o.code) || (rule && (Date.parse(rule.start)!==Date.parse(first) || Date.parse(rule.end)!==Date.parse(last)))
      return <div key={o.code+scope}>
        <label><input type="checkbox" disabled={o.basic} checked={o.basic || !!rule} onChange={e=>toggle(o.code,e.target.checked)}/>{label(o)}{o.basic && !scope && <small>기본 적용 · 변경 불가</small>}</label>
        {!o.basic && rule && period && <div className="ops-period">{['start','end'].map(k=><div key={k}>
          {k==='start'?'할인 시작':'할인 종료'} (한국 시간)
          <DateField seconds required value={local(rule[k])} onChange={e=>change(choices.map(r=>r===rule?{...r,[k]:utc(e.target.value)}:r))}/>
        </div>)}</div>}
      </div>
    })}
  </section>
}

export function DiscountPanel({data,id,admin=false}) {
  const [opened,open] = useState(false)
  const [draft,set] = useState(null)
  const [busy,lock] = useState(false)
  const [message,notify] = useState('')
  const path = (admin?'/admin':'/organizer')+'/shows/'+id+'/discounts'
  const query = useData(opened?path:null)
  async function save(e) {
    e.preventDefault()
    if (busy) return
    const selected = draft || query.data
    if (selected.some(r=>!r.start || !r.end || Date.parse(r.start)>=Date.parse(r.end)))
      return notify('선택한 모든 회차의 할인 기간을 확인해 주세요.')
    lock(true)
    try {
      await api.put(path,selected)
      set(null)
      query.reload()
      notify('할인 정책을 저장했습니다.')
    } catch(err) {notify(errorText(err))}
    finally {lock(false)}
  }
  return <>
    <button className="secondary" disabled={busy} aria-expanded={opened}
      onClick={()=>{open(!opened);set(null);notify('')}}>{opened?'할인 닫기':admin?'할인 확인':'할인 관리'}</button>
    {opened && (query.error ? <p role="alert">{query.error}</p> : !query.data ? <p>할인 조회 중</p> :
      admin ? <div className="ops-discounts">{!query.data.length && '적용 할인 없음'}
        {query.data.map(r=>{
          const option = data.discountOptions.find(o=>o.code===r.code)
          const session = data.sessions.find(s=>s.id===r.sessionId)
          return <p key={r.code+':'+r.sessionId}>{session?time(session.start):'공연 전체'} · {option?label(option):r.code}
            {r.start!==first && ' · '+time(r.start)+' ~ '+time(r.end)}</p>
        })}
      </div> : <form onSubmit={save}>
        <DiscountFields data={data} id={id} choices={draft || query.data} change={set}/>
        <button className="primary" disabled={busy || (!draft && basicDiscounts(data).every(b=>query.data.some(r=>r.code===b.code && !r.sessionId)))}>할인 정책 저장</button>
        <span role="status">{message}</span>
      </form>)}
  </>
}
