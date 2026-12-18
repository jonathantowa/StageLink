import { Link } from 'react-router'
import ReservationOrder from './ReservationOrder'

export default function ReservationList({ shows }) {
  return (
    <div className="page">
      <div className="d-flex align-items-center justify-content-between gap-2 mb-4"><h1 className="mb-0">내 예매</h1><Link className="secondary" to="/tickets">보유 티켓</Link></div>
      <ReservationOrder shows={shows} />
    </div>
  )
}
