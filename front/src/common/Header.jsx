import { Link, NavLink, useNavigate } from 'react-router'
import { Search, UserRound, Ticket, CalendarDays } from 'lucide-react'
export default function Header({ user, setUser }) {
  const go = useNavigate()
  return (
    <header className="sl-site-header">
      <div className="container sl-header-inner">
        <Link className="sl-brand" to="/">
          <img
            className="sl-brand-mark"
            src="/stagelink-mark.svg"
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
            to="/reservations"
          >
            <CalendarDays size={18} />내 예매
          </Link>
          <Link
            className="sl-header-action sl-header-action-desktop"
            to="/tickets"
          >
            <Ticket size={18} />내 티켓
          </Link>
          <Link className="sl-header-action" to="/member">
            <UserRound size={18} />
            {user?.name || '로그인'}
          </Link>
          {user && (
            <button
              className="sl-header-action"
              onClick={() => {
                setUser(null)
                go('/')
              }}
            >
              로그아웃
            </button>
          )}
        </div>
        <nav className="sl-desktop-nav">
          {Object.entries({
            '/': '홈',
            '/performances': '공연·전시',
            '/transfer': '티켓 양도',
            '/transfer/history': '양도 내역',
            '/ai': 'AI 취소·양도 비교',
          }).map(([to, label]) => (
            <NavLink end key={to} to={to}>
              {label}
            </NavLink>
          ))}
        </nav>
      </div>
    </header>
  )
}
