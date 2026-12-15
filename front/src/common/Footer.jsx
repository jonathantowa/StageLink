import { Link } from 'react-router'
export default function Footer({ operator }) {
  return (
    <footer className="container">
      stageLINK.　공연 예매 서비스 시연용 화면　
      {operator && <><Link to="/admin">운영 관리</Link>　<Link to="/entry">입장 확인</Link></>}
    </footer>
  )
}
