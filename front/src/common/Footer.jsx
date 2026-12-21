import { Link } from 'react-router'
export default function Footer({ operator, admin }) {
  return (
    <footer className="container sl-service-footer">
      <strong>stageLINK.</strong>
      <Link to="/?view=notices">공지사항</Link>
      <Link to="/member/faq">자주 묻는 질문</Link>
      <Link to="/member/contact">1:1 문의</Link>
      {admin && <><Link to="/admin">운영 관리</Link>　</>}
      {operator && !admin && <><Link to="/organizer">주최자 공연 관리</Link>　<Link to="/entry">입장 확인</Link></>}
    </footer>
  )
}
