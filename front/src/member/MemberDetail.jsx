import { Link } from 'react-router'
export default function MemberDetail({ user }) {
  return (
    <div className="page">
      <h1>마이페이지</h1>
      <div className="row-actions">
        {Object.entries({
          '/reservations': '내 예매',
          '/cancellations': '취소·환불 내역',
          '/tickets': '모바일 티켓',
          '/transfer/history': '양도 내역',
          '/ai': 'AI 비교',
          ...(['관리자', '주최자'].includes(user.role)
            ? { '/admin': '운영 관리', '/entry': '입장 확인' }
            : {}),
        }).map(([to, label]) => (
          <Link className="secondary" key={to} to={to}>
            {label}
          </Link>
        ))}
      </div>
      <section className="panel">
        <h2>
          {user.name} · {user.role}
        </h2>
        <p>
          {user.loginId} · {user.email} · {user.phone}
        </p>
        {user.organization && (
          <p>
            {user.organization} · {user.contactEmail} · {user.contactPhone}
          </p>
        )}
        <div className="row-actions">
          <Link className="primary" to="/member/edit">
            회원정보 수정
          </Link>
          <Link className="secondary" to="/member/delete">
            회원탈퇴
          </Link>
        </div>
      </section>
    </div>
  )
}
