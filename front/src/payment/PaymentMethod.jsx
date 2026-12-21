export default function PaymentMethod() {
  return (
    <label>
      모의 결제 수단
      <select name="method" required>
        <option value="CARD">신용카드</option>
        <option value="ACCOUNT_TRANSFER">계좌이체</option>
        <option value="MOBILE">휴대폰 결제</option>
      </select>
    </label>
  )
}
