import { useData } from '../../transfer/TransferUI'

export default function OrganizerProfile() {
  const {data,error,reload} = useData('/organizer/me')
  if (error) return <p className="panel" role="alert">{error} <button className="secondary" onClick={reload}>다시 조회</button></p>
  if (!data) return <p className="panel">주최사 정보를 불러오고 있습니다.</p>
  return <section className="panel">
    <h2>{data.organizerName}</h2>
    <dl className="ops-profile">
      <dt>계정 상태</dt><dd>{data.status === 'ACTIVE' ? '활동 중' : data.status}</dd>
      <dt>대표 이메일</dt><dd>{data.contactEmail || '미등록'}</dd>
      <dt>연락처</dt><dd>{data.contactPhone || '미등록'}</dd>
    </dl></section>
}
