package com.stagelink.api.transfer.controller;

import com.stagelink.api.transfer.dto.TransferListingDTO;
import com.stagelink.api.transfer.dto.TransferListingRequestDTO;
import com.stagelink.api.transfer.dto.TransferPreviewDTO;
import com.stagelink.api.transfer.dto.TransferOrderDTO;
import com.stagelink.api.transfer.dto.TransferPurchaseRequestDTO;
import com.stagelink.api.transfer.dto.TransferDecisionRequestDTO;
import com.stagelink.api.transfer.service.TransferService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;
import java.util.List;

// 공식 양도 매물 및 구매 주문 API. 업무 검증과 트랜잭션은 Service에서 담당한다.
@RestController
@RequestMapping("/api/transfers")
@RequiredArgsConstructor
public class TransferRestController {
    private final TransferService transferService;

    // 양도 사전 조회: 가격 상한과 예상 환불금액을 반환한다.
    @GetMapping("/preview/{ticketId}")
    public ResponseEntity<TransferPreviewDTO> preview(@PathVariable Long ticketId, Principal principal) {
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(transferService.preview(principal.getName(), ticketId));
    }

    // 공개·지정 양도 등록: 티켓 잠금 및 지정 주문 생성.
    @PostMapping
    public ResponseEntity<TransferListingDTO> register(@Valid @RequestBody TransferListingRequestDTO request, Principal principal) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .cacheControl(CacheControl.noStore())
                .body(transferService.register(principal.getName(), request));
    }

    // 공개 양도 목록: 비회원도 조회 가능하다.
    @GetMapping
    public ResponseEntity<List<TransferListingDTO>> publicListings() {
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(transferService.publicListings());
    }

    // 매물 상세: 지정 매물 접근 권한은 Service에서 검증한다.
    @GetMapping("/{listingId}")
    public ResponseEntity<TransferListingDTO> detail(@PathVariable Long listingId, Principal principal) {
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(transferService.detail(principal == null ? null : principal.getName(), listingId));
    }

    // 로그인 회원의 판매 내역 조회.
    @GetMapping("/me/listings")
    public ResponseEntity<List<TransferListingDTO>> myListings(Principal principal) {
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(transferService.myListings(principal.getName()));
    }

    // 로그인 회원이 받은 지정 양도 내역 조회.
    @GetMapping("/me/designated")
    public ResponseEntity<List<TransferListingDTO>> designatedListings(Principal principal) {
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(transferService.designatedListings(principal.getName()));
    }

    // 판매자 등록 철회: 원예매 환불 없이 티켓을 복구한다.
    @PostMapping("/{listingId}/cancel")
    public ResponseEntity<TransferListingDTO> cancel(@PathVariable Long listingId, Principal principal) {
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(transferService.cancel(principal.getName(), listingId));
    }

    // 공개 구매 신청: 멱등성 키를 사용하여 주문을 생성한다.
    @PostMapping("/orders")
    public ResponseEntity<TransferOrderDTO> purchase(@Valid @RequestBody TransferPurchaseRequestDTO request, Principal principal) {
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(transferService.purchase(principal.getName(), request));
    }

    // 지정 양도 수락·거절: 기존 주문을 변경한다.
    @PostMapping("/orders/{transferOrderId}/decision")
    public ResponseEntity<TransferOrderDTO> decide(@PathVariable Long transferOrderId, @Valid @RequestBody TransferDecisionRequestDTO request, Principal principal) {
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(transferService.decide(principal.getName(), transferOrderId, request));
    }

    // 양도 주문 상세: 거래 당사자만 조회한다.
    @GetMapping("/orders/{transferOrderId}")
    public ResponseEntity<TransferOrderDTO> orderDetail(@PathVariable Long transferOrderId, Principal principal) {
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(transferService.orderDetail(principal.getName(), transferOrderId));
    }

    // 로그인 회원의 구매 주문 목록 조회.
    @GetMapping("/me/orders")
    public ResponseEntity<List<TransferOrderDTO>> myOrders(Principal principal) {
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(transferService.myOrders(principal.getName()));
    }
}
