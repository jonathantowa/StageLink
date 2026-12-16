import { Link } from 'react-router'
import Alert from '../common/Alert'

export default function MemberDelete() {
  return (
    <div className="page sl-narrow">
      <h1>회원탈퇴</h1>
      <section className="panel">
        <p>회원탈퇴는 진행 중인 예매, 티켓 및 양도 거래 확인 기능이 완료된 이후 이용할 수 있습니다.</p>
        <Alert>현재 회원탈퇴 기능은 이용할 수 없습니다.</Alert>
        <div className="row-actions">
          <button className="primary" disabled>탈퇴 신청</button>
          <Link to="/member">돌아가기</Link>
        </div>
      </section>
    </div>
  )
}
