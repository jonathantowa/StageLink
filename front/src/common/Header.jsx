import { useMessage } from '../common/ConfirmDialog'
import { useState } from 'react'
import { logoutMember } from '../api/memberApi'
import { Link, NavLink, useLocation, useNavigate } from 'react-router'
import { Search, UserRound, CalendarDays, Ticket, LayoutDashboard, Home } from 'lucide-react'
export default function Header({ user, setUser, onTickets }) {
  const showMessage = useMessage()
  const go = useNavigate()
  const { pathname, search, hash } = useLocation()
  const dashboard = user?.role === '관리자' ? '/admin' : user?.role === '주최자' ? '/organizer' : null
  const operating = /^\/(admin|organizer|entry)(\/|$)/.test(pathname)
  const orders = pathname === '/' && ['reservations', 'payment'].includes(new URLSearchParams(search).get('view'))
  const [pending, setPending] = useState(false)

  async function logout() {
    setPending(true)
    try {
      await logoutMember()
      setUser(null)
      go('/', { replace: true })
    } catch {
      await showMessage('로그아웃에 실패했습니다. 다시 시도해 주세요.')
    } finally {
      setPending(false)
    }
  }
  return (
    <header className="sl-site-header">
      <div className="container sl-header-inner">
          {dashboard && <Link className="sl-header-action sl-mode" to={operating ? '/' : dashboard}>
            {operating ? <Home size={16}/> : <LayoutDashboard size={16}/>}
            {operating ? '일반 사용자 화면' : user.role + ' 대시보드'}
          </Link>}
        <Link className="sl-brand" to="/">
          <img
            className="sl-brand-mark"
            src="/react/stagelink-mark.svg"
            width="34"
            alt=""
          />
          <span>
            stage<span>LINK.</span>
          </span>
        </Link>
        <form
          className="sl-header-search"
          onSubmit={(e) => {
            e.preventDefault()
            go('/performances?q=' + encodeURIComponent(e.target.q.value.trim()))
          }}
        >
          <input
            name="q"
            autoComplete="off"
            aria-label="공연 검색"
            placeholder="공연명·공연장 검색"
          />
          <button aria-label="검색">
            <Search size={20} />
          </button>
        </form>
        <div className="sl-header-actions">
          <Link
            className="sl-header-action sl-header-action-desktop"
            to="/?view=reservations"
            aria-current={orders ? 'page' : undefined}
          >
            <CalendarDays size={18} />내 예매
          </Link>
          <button type="button" className="sl-header-action" onClick={onTickets} aria-haspopup="dialog">
            <Ticket size={18} />티켓
          </button>
          <Link className="sl-header-action sl-header-account" aria-label={user ? '내 정보' : '로그인'}
            to={user ? '/member' : '/login?next=' + encodeURIComponent(pathname + search + hash)}>
            <UserRound size={18} />
            <span>{user?.name || '로그인'}</span>
          </Link>

          {user && (
            <button
              className="sl-header-action"
              onClick={logout}
              disabled={pending}
            >
              로그아웃
            </button>
          )}
        </div>
        <nav className="sl-desktop-nav">
          {Object.entries({
            '/': '홈',
            '/performances': '예매',
            '/transfer': '양도',
            '/ai': 'AI 공연 추천',
          }).map(([to, label]) => orders && to === '/' ? (
            <Link key={to} to={to}>{label}</Link>
          ) : (
            <NavLink end key={to} to={to}>
              {label}
            </NavLink>
          ))}
        </nav>
      </div>
    </header>
  )
}
