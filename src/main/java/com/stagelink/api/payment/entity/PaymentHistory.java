package com.stagelink.api.payment.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

// payment_history 테이블의 결제 처리 이력을 관리한다.
// payment 테이블의 결제 요청, 승인, 실패 및 취소에 대한 상태 변경 기록을 저장한다.
// 기존 이력을 수정하거나 삭제하지 않고 결제 이벤트 발생 시 신규 이력을 추가한다.
@Entity
@Table(name = "payment_history")
@Getter
@Setter
@NoArgsConstructor
public class PaymentHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "event_id")
    private Long eventId;

    // payment 테이블의 payment_id와 연결되는 결제 정보
    // PaymentService에서 결제 상태 변경 시 해당 결제의 처리 이력을 저장한다.
    @Column(name = "payment_id", nullable = false)
    private Long paymentId;

    // 결제 이벤트 유형
    // REQUESTED: 결제 요청 정보 생성
    // APPROVED: 결제 승인 완료
    // FAILED: 결제 실패 확정
    // CANCELLED: 결제 취소 완료
    @Column(name = "event_type", nullable = false, length = 30)
    private String eventType;

    // 결제 이벤트 발생 이전의 payment.status 값
    // 최초 REQUESTED 이벤트는 이전 결제 상태가 없으므로 NULL로 관리한다.
    @Column(name = "from_status", length = 30)
    private String fromStatus;

    // 결제 이벤트 발생 이후의 payment.status 값
    // PENDING, APPROVED, FAILED, CANCELLED 중 하나를 저장한다.
    @Column(name = "to_status", nullable = false, length = 30)
    private String toStatus;

    // 결제 이벤트의 처리 결과 코드
    // 결제 승인, 실패 및 취소에 대한 처리 결과를 확인할 때 사용한다.
    @Column(name = "result_code", length = 50)
    private String resultCode;

    // 외부 결제 서비스의 이벤트 식별자
    // DB UNIQUE 제약조건을 통해 동일 외부 이벤트의 중복 등록을 방지한다.
    // 18회차에서는 웹훅을 구현하지 않으므로 NULL로 관리한다.
    @Column(name = "provider_event_ref", unique = true, length = 150)
    private String providerEventRef;

    // 결제 이벤트 발생 시각을 UTC 기준으로 저장한다.
    @Column(name = "occurred_at", nullable = false)
    private LocalDateTime occurredAt;
}