export const scheduleTerms = '주최 측 사정으로 공연이 취소되거나 일정이 변경되면, 안내 후 수수료를 포함한 결제금액 전액이 자동 환불됩니다.'

export default function ScheduleConsent({ checked, onChange, disabled, free }) {
  return <label className="sl-schedule-consent">
    <input type="checkbox" checked={checked} disabled={disabled} onChange={e => onChange(e.target.checked)} />
    <span><b>[필수] 공연 취소·일정 변경 안내</b>
      {free ? '주최 측 사정으로 공연이 취소되거나 일정이 변경되면 안내 후 예매가 자동 취소됩니다. 무료 티켓은 환불액이 없습니다.' : scheduleTerms}
      <strong>위 처리 방식에 동의합니다.</strong></span>
  </label>
}
