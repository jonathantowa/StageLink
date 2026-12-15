import { NavLink, Navigate, Routes, Route } from 'react-router'
import AdminMemberList from './AdminMemberList'
import AdminMemberDetail from './AdminMemberDetail'
import AdminPerformanceList from './AdminPerformanceList'
import AdminPerformanceForm from './AdminPerformanceForm'
import AdminSession from './AdminSession'
import AdminVenue from './AdminVenue'
import AdminPolicy from './AdminPolicy'
import AdminReservationList from './AdminReservationList'
import AdminTransferList from './AdminTransferList'

export default function AdminMain(props) {
  const { user, shows, bookings, listings } = props
  const admin = user.role === '관리자'
  const own = (s) => s.organizer === user.id
  const visibleShows = admin ? shows : shows.filter(own)
  const showIds = new Set(visibleShows.map((s) => s.id))
  const visible = (row) => showIds.has(row.showId)
  const scope = {
    shows: visibleShows,
    bookings: admin ? bookings : bookings.filter(visible),
    listings: admin ? listings : listings.filter(visible),
    setListings: admin ? props.setListings : undefined,
    members: props.members,
    venues: props.venues,
    setShows: admin ? props.setShows : (next) => {
      // 주최자가 목록을 저장할 때 다른 주최자의 공연과 정렬 순서를 유지한다.
      const updates = new Map(next.map((s) => [s.id, s]))
      const added = next.filter((s) => !showIds.has(s.id))
      props.setShows((rows) => [
        ...added,
        ...rows.flatMap((s) => own(s) ? updates.get(s.id) || [] : s),
      ])
    },
  }
  const form = (
    <AdminPerformanceForm {...scope} user={user} allShows={shows} />
  )
  const tabs = [
    ['', '공연'],
    ['/venues', '공연장·좌석', true],
    ['/sessions', '회차·가격'],
    ['/policies', '정책'],
    ['/members', '회원', true],
    ['/reservations', '예매·환불'],
    ['/transfers', '양도·정산'],
  ]
  return (
    <div className="page sl-admin">
      <h1>운영 관리</h1>
      <p className="muted">
        {admin ? '관리자 · 전체 공연' : '주최자 · 내 공연'} 시연 화면입니다.
        새로고침하면 변경 사항이 초기화됩니다.
      </p>
      <nav className="row-actions">
        {tabs.filter(([, , adminOnly]) => admin || !adminOnly).map(([path, name]) => (
          <NavLink end key={path} className="secondary" to={'/admin' + path}>
            {name}
          </NavLink>
        ))}
      </nav>
      <Routes>
        <Route index element={<AdminPerformanceList {...scope} />} />
        {admin && (
          <>
            <Route path="members" element={<AdminMemberList {...props} />} />
            <Route path="members/:id" element={<AdminMemberDetail {...props} />} />
            <Route path="venues" element={<AdminVenue {...props} />} />
          </>
        )}
        <Route path="new" element={form} />
        <Route path="edit/:id" element={form} />
        <Route path="sessions" element={<AdminSession {...scope} />} />
        <Route path="policies" element={<AdminPolicy {...scope} />} />
        <Route path="reservations" element={<AdminReservationList {...scope} />} />
        <Route path="transfers" element={<AdminTransferList {...scope} />} />
        <Route path="*" element={<Navigate to="/admin" replace />} />
      </Routes>
    </div>
  )
}
