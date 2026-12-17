import ReservationOrder from './ReservationOrder'

export default function ReservationList({ shows }) {
  return (
    <div className="page">
      <h1>내 예매</h1>
      <ReservationOrder shows={shows} />
    </div>
  )
}
