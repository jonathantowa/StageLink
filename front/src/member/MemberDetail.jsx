import { pendingMenus } from './ComingSoon'
import { Link } from 'react-router'
import { CalendarDays, Ticket, ArrowLeftRight, ChevronRight, ReceiptText, Sparkles } from 'lucide-react'

const shortcuts = [
  ['/reservations', '내 예매', CalendarDays],
  ['/tickets', '모바일 티켓', Ticket],
  ['/transfer/history', '양도 내역', ArrowLeftRight],
]

export default function MemberDetail({ user }) {
  return (
    <div className="page sl-my">
      <h1>마이페이지</h1>
      <section className="sl-my-pass">
        <div className="sl-my-profile">
          <strong>{user.name}님</strong>
          <Link to="/member/edit">회원정보 수정 <ChevronRight size={15} /></Link>
        </div>
        <nav aria-label="나의 티켓">
          {shortcuts.map(([path, label, Icon]) => (
            <Link key={path} to={path}>
              <Icon size={25} strokeWidth={1.7} aria-hidden="true" />
              {label}
            </Link>
          ))}
        </nav>
      </section>

      <h2>예매 관리</h2>
      <div className="sl-my-links">
        <Link to="/cancellations">
          <ReceiptText size={21} /> 취소·환불 내역
        </Link>
        <Link to="/ai">
          <Sparkles size={21} />
          <span>AI 추천<small>취소와 양도 중 유리한 방법 비교</small></span>
        </Link>
      </div>

      {Array.from(new Set(pendingMenus.map(menu => menu.group))).map(group => (
        <section key={group}>
          <h2>{group}</h2>
          <div className="sl-my-links">
            {pendingMenus.filter(menu => menu.group === group).map(({ path, title }) => (
              <Link key={path} to={path}>{title}<small>준비 중</small></Link>
            ))}
          </div>
        </section>
      ))}

      <h2>계정 관리</h2>
      <div className="sl-my-links">
        <Link to="/member/edit">회원정보 수정</Link>
        <Link to="/member/delete">회원탈퇴 안내</Link>
      </div>
    </div>
  )
}
