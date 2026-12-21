import { useLocation } from 'react-router'
import ReservationOrder from '../reservation/ReservationOrder'

export default function ReservationPayment({ shows, id }) {
  const { state } = useLocation()
  return (
    <div className="page order-checkout">
      <h1>주문 확인 및 결제</h1>
      <ReservationOrder shows={shows} id={id} checkout seats={state?.seats} />
    </div>
  )
}
