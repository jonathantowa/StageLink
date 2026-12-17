import { useLocation } from 'react-router'
import ReservationOrder from './ReservationOrder'

export default function ReservationPayment({ shows, id }) {
  const { state } = useLocation()
  return (
    <div className="page">
      <h1>결제 준비</h1>
      <ReservationOrder shows={shows} id={id} checkout seats={state?.seats} />
    </div>
  )
}
