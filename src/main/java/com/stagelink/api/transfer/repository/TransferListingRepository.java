package com.stagelink.api.transfer.repository;

import com.stagelink.api.transfer.entity.TransferListing;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

// transfer_listing 테이블의 양도 매물을 조회하고 관리한다.
// 공개 매물 조회, 판매자 등록 내역, 직접 취소 및 자동 만료 처리에 사용한다.
public interface TransferListingRepository
        extends JpaRepository<TransferListing, Long> {

    // listing_id를 기준으로 양도 매물을 비관적 쓰기 잠금 상태로 조회한다.
    // TransferService의 직접 취소 및 자동 만료 처리에서 사용한다.
    // 이후 구매 주문 생성 시에도 동일한 잠금 메서드를 재사용한다.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<TransferListing> findLockedByListingId(
            Long listingId
    );

    // ticket_id와 status 목록을 기준으로 활성 양도 매물의 존재 여부를 확인한다.
    // OPEN 또는 LOCKED 상태의 중복 양도 매물 등록을 방지한다.
    // TransferService의 양도 등록에서 사용한다.
    boolean existsByTicketIdAndStatusIn(
            Long ticketId,
            List<String> statuses
    );

    // matching_type, status, expires_at을 조건으로 구매 가능한 공개 매물을 조회한다.
    // 현재 시각보다 만료 시각이 늦은 매물만 조회한다.
    // 등록 시각 및 매물 ID 내림차순으로 정렬한다.
    // TransferService의 공개 양도 목록 조회에서 사용한다.
    List<TransferListing>
    findByMatchingTypeAndStatusAndExpiresAtAfterOrderByCreatedAtDescListingIdDesc(
            String matchingType,
            String status,
            LocalDateTime now
    );

    // seller_id를 조건으로 로그인 회원이 등록한 양도 매물을 조회한다.
    // 등록 시각 및 매물 ID 내림차순으로 정렬한다.
    // TransferService의 내 양도 판매 내역 조회에서 사용한다.
    List<TransferListing>
    findBySellerIdOrderByCreatedAtDescListingIdDesc(
            Long sellerId
    );

    // designated_member_id와 matching_type을 조건으로 지정 양도 매물을 조회한다.
    // 등록 시각 및 매물 ID 내림차순으로 정렬한다.
    // TransferService의 받은 지정 양도 내역 조회에서 사용한다.
    List<TransferListing>
    findByDesignatedMemberIdAndMatchingTypeOrderByCreatedAtDescListingIdDesc(
            Long designatedMemberId,
            String matchingType
    );

    // status 목록과 expires_at을 조건으로 자동 만료 대상 매물을 조회한다.
    // 만료 시각 및 매물 ID 오름차순으로 정렬한다.
    // 한 번의 조회에서 최대 100건을 가져온다.
    // TransferService의 양도 자동 만료 스케줄링에서 사용한다.
    List<TransferListing>
    findTop100ByStatusInAndExpiresAtLessThanEqualOrderByExpiresAtAscListingIdAsc(
            List<String> statuses,
            LocalDateTime now
    );

    // ticket_id와 status를 조건으로 티켓의 완료된 양도 매물을 조회한다.
    // 매물 ID 내림차순으로 정렬한다.
    // TransferService에서 현재 소유자의 취득금액 및 양도 횟수를 확인할 때 사용한다.
    List<TransferListing> findByTicketIdAndStatusOrderByListingIdDesc(
            Long ticketId,
            String status
    );

    // 회원탈퇴 전에 진행 중인 거래를 확인한다.
    java.util.List<TransferListing> findBySellerId(Long memberId);

    java.util.Optional<TransferListing> findByTicketIdAndStatusIn(Long ticketId, java.util.List<String> statuses);
}
