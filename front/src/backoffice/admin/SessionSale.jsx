import { useState } from 'react'
import DateField from '../../common/Calendar'
import { useMessage } from '../../common/ConfirmDialog'
import api from '../../api/axiosInstance'
import { useData, errorText } from '../../transfer/TransferUI'
import { money } from '../../utils/format'

const dates = {start:'공연 시작',end:'공연 종료',opens:'판매 시작',closes:'판매 마감',cancel:'취소 마감'}

export default function SessionSale({show, reload, close}) {
  const path = '/admin/shows/' + show.id
  const {data, error} = useData(path + '/sections')
  const confirm = useMessage()
  const [busy, lock] = useState(false)
  const [message, set] = useState('')
  const zones = Object.entries(data || {})

  async function open(e) {
    e.preventDefault()
    if (busy) return
    const form = new FormData(e.currentTarget)
    const body = {limit:Number(form.get('limit')), sections:{}}
    for (const key of Object.keys(dates)) {
      body[key] = new Date(form.get(key) + '+09:00').toISOString()
    }
    const {start,end,opens,closes,cancel} = body
    if (end <= start || opens >= closes || closes > start || cancel < opens || cancel > start || Date.parse(closes) <= Date.now())
      return set('공연과 판매 기간을 확인해 주세요. 취소 마감은 판매 시작부터 공연 시작 사이로 설정해 주세요.')
    const prices = new Map()
    for (const [i,[zone]] of zones.entries()) {
      const grade = form.get('grade'+i).trim()
      const amount = Number(form.get('price'+i))
      if (!grade || (prices.has(grade) && prices.get(grade) !== amount)) return set('등급명을 입력하고 같은 등급은 가격을 통일해 주세요.')
      prices.set(grade,amount)
      body.sections[zone] = {grade,amount}
    }
    const detail = [...prices].map(([grade,n])=>grade+' '+money(n)).join(' · ')
    if (!await confirm(show.title+' · '+form.get('start').replace('T',' ')+' 공연입니다. '+detail+'. '+(Date.parse(opens)<=Date.now()?'즉시 판매를 시작합니다.':form.get('opens').replace('T',' ')+'부터 판매합니다.'),'회차 등록','판매 일정을 확정할까요?')) return
    lock(true)
    try {
      await api.post(path+'/sessions',body)
      reload()
      close('회차를 등록했습니다. 회차 · 입장 현황에서 확인할 수 있습니다.')
    } catch (err) {
      set(err.response?.status === 409 ? '시간이 겹치거나 좌석 구성이 변경되었습니다. 일정을 다시 확인해 주세요.' : errorText(err))
    } finally {lock(false)}
  }

  return <form className="ops-sale" onSubmit={open}>
    <h2>회차 등록 및 판매 설정</h2>
    <p>한국 시간 기준입니다. 판매 시작 시각이 지났다면 등록과 동시에 예매할 수 있습니다.</p>
    {Object.entries(dates).map(([name,label])=><div key={name}>{label}<DateField name={name} required/></div>)}
    <label>회원당 예매 한도<select name="limit" defaultValue="2"><option value="1">1매</option><option value="2">2매</option></select></label>
    <h3>구역별 좌석 등급과 가격</h3>
    {!zones.length && <p>{error || (data?'등록된 좌석이 없습니다.':'좌석을 확인하고 있습니다.')}</p>}
    {zones.map(([zone,count],i)=><div className="ops-zone" key={zone}>
      <b>{zone} · {count}석</b>
      <input aria-label={zone+' 등급'} name={'grade'+i} required maxLength={50} placeholder="등급명"/>
      <input aria-label={zone+' 가격(원)'} name={'price'+i} required type="number" min="0" max="999999999999" placeholder="가격(원)"/>
    </div>)}
    <p>신규 공연 기본 조건 · 예매 당일 무료 취소, 이후 공연 10일 전까지 무료, 9~7일 전 10%, 6~3일 전 20%, 2~1일 전 30%, 공연 당일 90%입니다. 취소 마감 전까지만 적용됩니다. 공개·지정 양도는 티켓당 1회, 유료 양도 구매 수수료는 10%입니다.</p>
    {message && <p role="alert">{message}</p>}
    <button className="secondary" type="button" disabled={busy} onClick={()=>close('')}>닫기</button>
    <button className="primary" disabled={busy || !zones.length}>판매 일정 확인</button>
  </form>
}
