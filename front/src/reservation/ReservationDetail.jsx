import { useLocation } from 'react-router'
import ReservationOrder from './ReservationOrder'

export default function ReservationDetail({ shows, id }) {
  const { state } = useLocation()
  return (
    <div className="page">
      <h1>예매 상세</h1>
      <ReservationOrder shows={shows} id={id} seats={state?.seats} held={state?.held} />
    </div>
  )
}
