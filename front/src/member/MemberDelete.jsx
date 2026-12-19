import { useState } from 'react'
import { Link, useNavigate } from 'react-router'
import api from '../api/axiosInstance'
import { useMessage } from '../common/ConfirmDialog'
import { useData } from '../transfer/TransferUI'

export default function MemberDelete({ setUser }) {
  const navigate = useNavigate()
  const confirm = useMessage()
  const check = useData('/members/me/withdrawal')
  const [agreed, agree] = useState(false)
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState('')
  const ready = check.data?.reason === ''

  async function withdraw() {
    if (!ready || !agreed || busy) return
    if (!await confirm('탈퇴하면 로그아웃되며 이 계정으로 다시 로그인할 수 없습니다.', '탈퇴하기', '정말 탈퇴하시겠어요?')) return
    setBusy(true)
    try {
      await api.delete('/members/me')
      setUser(null)
      navigate('/', { replace: true })
    } catch {
      agree(false)
      setError('탈퇴가 완료되지 않았습니다. 계정 상태를 다시 확인해 주세요.')
      check.reload()
      setBusy(false)
    }
  }

  return <main className="page sl-narrow sl-account">
    <h1>회원 탈퇴</h1>
    <section className="panel">
      <h2>탈퇴 전 확인해 주세요</h2>
      <p>보유 티켓과 진행 중인 예매, 양도, 정산, 환불 및 분쟁이 있으면 처리가 끝난 뒤 탈퇴할 수 있습니다.</p>
      {ready ? <label className="sl-choice"><input type="checkbox" checked={agreed} disabled={busy}
        onChange={e => agree(e.target.checked)} />탈퇴 후 이 계정으로 로그인할 수 없음을 확인했습니다.</label>
        : <p role="status">{check.error || check.data?.reason || '탈퇴 가능 여부를 확인하고 있습니다.'}</p>}
      {error && <p role="alert">{error}</p>}
      <div className="row-actions">
        <Link className="secondary" to="/member">돌아가기</Link>
        {ready ? <button className="primary" disabled={busy || !agreed} onClick={withdraw}>회원 탈퇴</button>
          : <button className="secondary" onClick={check.reload}>다시 확인</button>}
      </div>
    </section>
  </main>
}
