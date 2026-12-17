import { Link, NavLink, useSearchParams } from 'react-router'
import { House, Grid2X2, CalendarCheck, Repeat2, UserRound } from 'lucide-react'
export default function Navigation() {
  const [params] = useSearchParams()
  const orders = ['reservations', 'payment'].includes(params.get('view'))
  return (
    <nav className="sl-mobile-nav">
      {[
        ['/', '홈', House],
        ['/performances', '탐색', Grid2X2],
        ['/reservations', '내 예매', CalendarCheck],
        ['/transfer', '양도', Repeat2],
        ['/member', '마이페이지', UserRound],
      ].map(([to, label, I]) => orders && (to === '/' || to === '/reservations') ? (
        <Link key={to} className={to === '/' ? 'sl-tab' : 'sl-tab active'}
          aria-current={to === '/' ? undefined : 'page'} to={to}>
          <I size={20} />
          {label}
        </Link>
      ) : (
        <NavLink key={to} className="sl-tab" to={to}>
          <I size={20} />
          {label}
        </NavLink>
      ))}
    </nav>
  )
}
