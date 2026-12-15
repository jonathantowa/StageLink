import { useState } from 'react'
import { Link, useNavigate } from 'react-router'
import ConfirmDialog from '../common/ConfirmDialog'
import Alert from '../common/Alert'
export default function MemberDelete({
  user,
  setUser,
  setMembers,
  listings,
  bookings,
  tickets,
}) {
  const [open, set] = useState(false),
    go = useNavigate()
  const blocked =
    listings.some((l) =>
      l.status === '판매중' && (l.mine || l.buyerId === user.id || l.recipientId === user.id),
    ) ||
    bookings.some((b) => b.status === '결제대기') ||
    tickets.some((t) => !t.usedSeats.includes(t.seat))
  function remove() {
    setMembers((ms) =>
      ms.map((m) =>
        m.id === user.id ? { id: m.id, withdrawn: true, name: '탈퇴 회원' } : m,
      ),
    )
    setUser(null)
    go('/')
  }
  return (
    <div className="page sl-narrow">
      <h1>회원탈퇴</h1>
      <section className="panel">
        <p>시연 계정의 회원정보를 삭제합니다. 거래 내역은 유지됩니다.</p>
        {blocked ? (
          <Alert>
            사용 가능한 티켓 또는 진행 중인 양도를 먼저 확인해 주세요.
          </Alert>
        ) : (
          <form
            onSubmit={(e) => {
              e.preventDefault()
              set(true)
            }}
          >
            <label>
              <input type="checkbox" required /> 안내 사항을 확인했습니다.
            </label>
            <div>
              <button className="primary">탈퇴 신청</button>
            </div>
          </form>
        )}
        <Link to="/member">돌아가기</Link>
      </section>
      {open && (
        <ConfirmDialog
          label="회원탈퇴"
          onClose={() => set(false)}
          onConfirm={remove}
        >
          이 체험 계정을 삭제하시겠습니까?
        </ConfirmDialog>
      )}
    </div>
  )
}
