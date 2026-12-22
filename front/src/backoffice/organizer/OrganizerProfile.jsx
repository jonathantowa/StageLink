import { Link } from 'react-router'
import { useState } from 'react'
import api from '../../api/axiosInstance'
import { useMessage } from '../../common/ConfirmDialog'
import { formatPerformanceTime } from '../../api/performanceApi'
import { useData, errorText } from '../../transfer/TransferUI'

export default function OrganizerProfile() {
  const {data,error,reload} = useData('/organizer/me')
  const {data:account} = useData('/members/me')
  const message = useMessage()
  const [busy,setBusy] = useState(false)
  async function save(e) {
    e.preventDefault()
    setBusy(true)
    try {
      await api.put('/organizer/me',Object.fromEntries(new FormData(e.currentTarget)))
      reload()
      message('대표 연락처를 저장했습니다.')
    } catch (err) { message(errorText(err)) }
    finally { setBusy(false) }
  }
  if (error) return <p className="panel" role="alert">{error} <button className="secondary" onClick={reload}>다시 조회</button></p>
  if (!data) return <p className="panel">주최사 정보를 불러오고 있습니다.</p>
  return <section className="panel">
    <h2>{data.organizerName}</h2>
    <dl className="ops-profile">
      <dt>계정 상태</dt><dd>{data.status === 'ACTIVE' ? '활동 중' : data.status}</dd>
      <dt>아이디</dt><dd>{account?.loginId}</dd>
      <dt>담당자</dt><dd>{account?.memberName}</dd>
      <dt>계정 이메일</dt><dd>{account?.email}</dd>
      <dt>개인 연락처</dt><dd>{account?.phone}</dd>
      <dt>사업자 번호</dt><dd>{data.businessNumber}</dd>
      <dt>등록일</dt><dd>{formatPerformanceTime(data.createdAt)}</dd>
      <dt>수정일</dt><dd>{formatPerformanceTime(data.updatedAt)}</dd>
    </dl>
    <form className="ops-editor" onSubmit={save}>
      <label>대표 이메일<input type="email" name="email" required maxLength={254} defaultValue={data.contactEmail}/></label>
      <label>연락처<input type="tel" name="phone" required minLength={7} maxLength={20} defaultValue={data.contactPhone}/></label>
      <button className="primary" disabled={busy}>대표 연락처 저장</button>
      <Link className="secondary" to="/member/edit">내 정보 · 비밀번호 변경</Link>
    </form>
  </section>
}
