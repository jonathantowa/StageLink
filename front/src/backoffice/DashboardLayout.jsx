import { LayoutDashboard, Ticket, CalendarDays, ClipboardList, ScanLine, Building2, Megaphone, CircleHelp, Image, MessagesSquare, ShieldCheck, ChartColumn } from 'lucide-react'
import { useEffect } from 'react'
import { Link, useSearchParams } from 'react-router'
import { useData } from '../transfer/TransferUI'
import './Backoffice.css'

const icons = {overview:LayoutDashboard, shows:Ticket, sessions:CalendarDays, requests:ClipboardList, request:ClipboardList,
  entry:ScanLine, profile:Building2, notices:Megaphone, faqs:CircleHelp, banners:Image,
  inquiries:MessagesSquare, restrictions:ShieldCheck, analysis:ChartColumn}
const menus = {overview:'한눈에 보기', shows:'공연 관리', sessions:'회차 · 입장 현황'}

export default function DashboardLayout({admin=false, entry=false, menus:extra, page:Page}) {
  const [params] = useSearchParams()
  const root = admin ? '/admin' : '/organizer'
  const tabs = {...menus,...extra}
  const requested = params.get('tab')
  const tab = entry ? 'entry' : Object.hasOwn(tabs, requested) ? requested : 'overview'
  const {data, error, reload, offset} = useData(root + '/dashboard')
  const live = !admin && ['overview','sessions','entry'].includes(tab)
  useEffect(()=>{
    if (!live) return
    const update = () => { if (!document.hidden) reload() }
    const timer = setInterval(update,15000)
    document.addEventListener('visibilitychange',update)
    return ()=>{clearInterval(timer);document.removeEventListener('visibilitychange',update)}
  },[live,reload])
  if (!data) return <section className="page"><div className="panel" role="status">{error
    ? <>운영 현황을 불러오지 못했습니다. <button className="secondary" onClick={reload}>다시 조회</button></>
    : '운영 현황을 불러오고 있습니다.'}</div></section>
  const role = admin ? '관리자' : '주최자'
  return <div className="page sl-ops">
    <nav className="ops-sidebar" aria-label="운영 메뉴">
      {Object.entries(tabs).map(([key,title]) => {
        const Icon = icons[key]
        const group = {overview:'운영 현황',shows:'공연 운영',notices:'콘텐츠',inquiries:'고객 지원',profile:'파트너'}[key]
        return <div key={key}>
          {group && <small>{group}</small>}
          <Link aria-current={tab === key ? 'page' : undefined} to={key === 'entry' ? '/entry' : root+'?tab='+key}>
            <Icon size={17}/>{title}
          </Link>
        </div>
      })}
    </nav>
    <div className="ops-work">
      <div className="ops-heading">
        <div><small>StageLink　/　{role} 센터</small><h1>{tab==='overview' ? role+' 대시보드' : tabs[tab]}</h1></div>
        {tab!=='notices' && <div className="ops-live">{live && '15초마다 갱신'}{(live || admin) && <button className="secondary" onClick={reload}>새로고침</button>}</div>}
      </div>
      <Page key={tab==='notices' ? tab : tab+params.toString()} focusId={params.get('show')}
          now={Date.now()+offset} {...{tab,data,reload}}/>
    </div>
  </div>
}
