import { useState } from 'react'
import { Link } from 'react-router'
export default function AdminMemberList({ members }) {
  const [q, set] = useState(''),
    [role, filter] = useState('')
  const rows = members.filter(
    (m) =>
      (!role || m.role === role) &&
      [m.loginId, m.name, m.email]
        .join(' ')
        .toLowerCase()
        .includes(q.toLowerCase()),
  )
  return (
    <section className="panel">
      <h2>회원 조회</h2>
      <div className="sl-fields">
        <input
          aria-label="회원 검색"
          placeholder="아이디, 이름, 이메일"
          value={q}
          onChange={(e) => set(e.target.value)}
        />
        <select aria-label="회원 역할" onChange={(e) => filter(e.target.value)}>
          <option value="">전체 역할</option>
          <option>회원</option>
          <option>주최자</option>
          <option>관리자</option>
        </select>
      </div>
      {rows.map((m) => (
        <div key={m.id} className="sl-line">
          <div>
            {m.name} · {m.role}
            <small>
              {m.loginId}　{m.email}
            </small>
          </div>
          {!m.withdrawn && (
            <Link className="secondary" to={'/admin/members/' + m.id}>
              상세·제재
            </Link>
          )}
        </div>
      ))}
      {!rows.length && <p>검색 결과가 없습니다.</p>}
    </section>
  )
}
