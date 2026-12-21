import { BookOpen, Check, CreditCard, Gamepad2, Landmark, Smartphone, Ticket } from 'lucide-react'
import { paymentMethods } from '../api/paymentApi'
import '../reservation/ReservationOrder.css'

const methodIcons = {
  CARD: CreditCard, ACCOUNT_TRANSFER: Landmark, MOBILE: Smartphone,
  CULTURE_GIFT_CERTIFICATE: Ticket, BOOK_GIFT_CERTIFICATE: BookOpen, GAME_GIFT_CERTIFICATE: Gamepad2,
}

export default function PaymentOptions({ methods, method, disabled, onSelect }) {
  return <>
    <div className="payment-heading">결제수단 <span>테스트 결제</span></div>
    <div className="payment-options" role="radiogroup" aria-label="결제수단">
      {methods.map(key => {
        const Icon = methodIcons[key]
        return <label key={key} className="payment-option">
          <input type="radio" name="paymentMethod" value={key} checked={method === key}
            disabled={disabled} onChange={() => onSelect(key)} />
          <span>
            <Icon size={21} aria-hidden="true" />
            {paymentMethods[key][0]}
            {method === key && <Check className="payment-check" size={15} strokeWidth={3} aria-hidden="true" />}
          </span>
        </label>
      })}
    </div>
  </>
}
