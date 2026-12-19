package com.stagelink.api.payment.controller;

import com.stagelink.api.payment.dto.PaymentDTO;
import com.stagelink.api.payment.dto.TransferPaymentRequestDTO;
import com.stagelink.api.payment.dto.PaymentHistoryDTO;
import com.stagelink.api.payment.dto.PaymentRequestDTO;
import com.stagelink.api.payment.dto.PaymentConfirmRequestDTO;
import com.stagelink.api.payment.dto.PaymentFailRequestDTO;
import com.stagelink.api.payment.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

// 예매 및 양도 결제 요청, 승인 및 결제 내역 조회를 담당한다.
// 로그인 회원의 결제만 처리하며 실제 업무 검증은 PaymentService에서 수행한다.
@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentRestController {

    private final PaymentService paymentService;

    // 예매 결제와 양도 결제 화면에서 점검 시작 및 종료 시각에 다시 조회한다.
    @GetMapping("/maintenance")
    public ResponseEntity<PaymentService.Maintenance> maintenance() {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(paymentService.maintenance());
    }

    // ==================================================
    // 1. 결제 요청
    // ==================================================

    // POST /api/payments/request
    // 기존 예매 주문을 검증하고 payment 및 payment_history를 생성한다.
    // 토스 결제창 실행에 필요한 orderId, amount 및 이동 주소를 반환한다.
    @PostMapping("/request")
    public ResponseEntity<PaymentDTO> requestPayment(@Valid @RequestBody PaymentRequestDTO request,
                                                     Principal principal) {

        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(paymentService.requestPayment(request, principal));
    }

    // ==================================================
    // 2. 결제 승인
    // ==================================================

    // POST /api/payments/confirm
    // 토스 결제 인증 결과를 전달받아 서버에서 실제 승인 API를 호출한다.
    // 예매 승인 시 예매 및 좌석 상태를 변경하고, 양도 승인 시 양도 주문을 PAID로 변경한다.
    @PostMapping("/confirm")
    public ResponseEntity<PaymentDTO> confirmPayment(@Valid @RequestBody PaymentConfirmRequestDTO request,
                                                     Principal principal) {

        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(paymentService.confirmPayment(request, principal));
    }

    // ==================================================
    // 3. 결제 실패 통지
    // ==================================================

    // POST /api/payments/fail
    // 클라이언트의 실패 통지만으로 payment 상태를 변경하지 않는다.
    // orderId가 없는 경우 HTTP 204를 반환한다.
    // orderId가 있는 경우 본인 결제의 현재 상태를 반환한다.
    @PostMapping("/fail")
    public ResponseEntity<PaymentDTO> notifyPaymentFailure(@Valid @RequestBody PaymentFailRequestDTO request,
                                                           Principal principal) {

        PaymentDTO payment = paymentService.notifyPaymentFailure(request, principal);

        if (payment == null) {
            return ResponseEntity.noContent()
                    .cacheControl(CacheControl.noStore())
                    .build();
        }

        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(payment);
    }

    // ==================================================
    // 4. 결제 상세 조회
    // ==================================================

    // GET /api/payments/{paymentId}
    // 로그인 회원 본인의 payment 정보만 반환한다.
    // 결제 승인 결과 및 미확정 결제의 복구 상태 확인에 사용한다.
    @GetMapping("/{paymentId}")
    public ResponseEntity<PaymentDTO> selectPayment(@PathVariable Long paymentId,
                                                    Principal principal) {

        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(paymentService.selectPayment(paymentId, principal));
    }

    // ==================================================
    // 5. 예매별 결제 내역 조회
    // ==================================================

    // GET /api/payments/reservations/{reservationId}
    // 본인 예매 주문에 연결된 결제 시도 내역을 최신순으로 반환한다.
    @GetMapping("/reservations/{reservationId}")
    public ResponseEntity<List<PaymentDTO>> selectReservationPayments(@PathVariable Long reservationId,
                                                                      Principal principal) {

        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(paymentService.selectReservationPayments(reservationId, principal));
    }

    // ==================================================
    // 6. 결제 처리 이력 조회
    // ==================================================

    // GET /api/payments/{paymentId}/history
    // 본인 결제에 대한 payment_history 정보를 시간순으로 반환한다.
    @GetMapping("/{paymentId}/history")
    public ResponseEntity<List<PaymentHistoryDTO>> selectPaymentHistory(@PathVariable Long paymentId,
                                                                        Principal principal) {

        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(paymentService.selectPaymentHistory(paymentId, principal));
    }
    // 양도 주문의 결제 요청. 금액과 구매자 권한은 Service에서 검증한다.
    @PostMapping("/transfers/request")
    public ResponseEntity<PaymentDTO> requestTransferPayment(
            @Valid @RequestBody TransferPaymentRequestDTO request, Principal principal) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .body(paymentService.requestTransferPayment(request, principal));
    }

    // 로그인 구매자의 양도 주문별 결제 시도 내역을 최신순으로 조회한다.
    @GetMapping("/transfers/{transferOrderId}")
    public ResponseEntity<List<PaymentDTO>> selectTransferPayments(
            @PathVariable Long transferOrderId, Principal principal) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .body(paymentService.selectTransferPayments(transferOrderId, principal));
    }

    @PostMapping("/reservations/{reservationId}/free")
    public ResponseEntity<Void> confirmFree(@PathVariable Long reservationId,
            @RequestBody java.util.Map<String, Boolean> consent, Principal principal) {
        if (!Boolean.TRUE.equals(consent.get("scheduleAgreed")))
            return ResponseEntity.badRequest().build();
        paymentService.confirmFree(reservationId, principal);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/reservations/{reservationId}/release")
    public ResponseEntity<Void> releaseHold(@PathVariable Long reservationId, Principal principal) {
        paymentService.releaseHold(reservationId, principal);
        return ResponseEntity.noContent().build();
    }
}
