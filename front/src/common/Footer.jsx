import { Link } from 'react-router'
export default function Footer({ operator, admin }) {
  return (
    <footer className="container">
      stageLINK.　공연 예매 서비스 시연용 화면　
      {admin && <><Link to="/admin">운영 관리</Link>　</>}
      {operator && !admin && <><Link to="/organizer">주최자 공연 관리</Link>　<Link to="/entry">입장 확인</Link></>}
    </footer>
  )
}
