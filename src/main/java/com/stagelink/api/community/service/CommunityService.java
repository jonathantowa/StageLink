package com.stagelink.api.community.service;

import com.stagelink.api.community.dto.*;
import com.stagelink.api.community.entity.*;
import com.stagelink.api.community.repository.*;
import com.stagelink.api.member.repository.MemberRepository;
import com.stagelink.api.performance.repository.PerformanceRepository;
import com.stagelink.api.performance.repository.PerformanceSessionRepository;
import com.stagelink.api.ticket.repository.TicketRepository;
import com.stagelink.api.reservation.repository.ReservationRepository;
import com.stagelink.api.transfer.repository.TransferOrderRepository;
import com.stagelink.api.notification.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.security.Principal;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;

// 회원 활동과 게시물 관리. 관리자 요청은 /api/admin 경로의 권한 검사를 거친다.
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CommunityService {

    private final WishlistRepository wishlistRepository;
    private final ReviewRepository reviewRepository;
    private final BannerRepository bannerRepository;
    private final PromotionRepository promotionRepository;
    private final PromotionPerformanceRepository promotionPerformanceRepository;
    private final NoticeRepository noticeRepository;
    private final FaqRepository faqRepository;
    private final InquiryRepository inquiryRepository;
    private final InquiryReplyRepository inquiryReplyRepository;
    private final MemberRepository members;
    private final PerformanceRepository performances;
    private final PerformanceSessionRepository sessions;
    private final TicketRepository tickets;
    private final ReservationRepository reservations;
    private final TransferOrderRepository orders;
    private final NotificationRepository notifications;

    public Long memberId(Principal principal) {
        return members.findByLoginIdAndStatus(principal.getName(), "ACTIVE")
                .orElseThrow(this::missing).getMemberId();
    }

    private String id(Long value) { return value == null ? null : value.toString(); }
    private Long number(String value) {
        if (value == null) return null;
        if (!value.matches("[1-9][0-9]{0,17}")) throw invalid();
        return Long.valueOf(value);
    }
    private Instant instant(LocalDateTime value) { return value == null ? null : value.toInstant(ZoneOffset.UTC); }
    private LocalDateTime utc(Instant value) { return LocalDateTime.ofInstant(value, ZoneOffset.UTC); }
    private LocalDateTime now() { return LocalDateTime.now(ZoneOffset.UTC); }
    private ResponseStatusException invalid() {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, "입력 내용과 대상 정보를 확인해 주세요.");
    }
    private ResponseStatusException missing() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "조회 가능한 내역이 없습니다.");
    }
    private String text(String value, int max) {
        if (value == null || value.isBlank() || value.length() > max) throw invalid();
        return value;
    }
    private void category(String code) {
        if (!List.of("ACCOUNT","BOOKING","PAYMENT","TICKET","TRANSFER","CANCELLATION","OTHER")
                .contains(text(code, 30))) throw invalid();
    }
    private void validatePath(String value) {
        if (value != null && (!(value.startsWith("https://") || value.startsWith("/"))
                || value.startsWith("//") || value.contains("\\") || value.length() > 1000)) throw invalid();
    }

    public List<WishlistDTO> selectWishlist(Long memberId) {
        return wishlistRepository.findByMemberIdOrderByCreatedAtDesc(memberId).stream().map(this::toDTO).toList();
    }

    @Transactional
    public void changeWishlist(Long memberId, Long performanceId, boolean add) {
        var saved = wishlistRepository.findByMemberIdAndPerformanceId(memberId, performanceId);
        if (!add) {
            saved.ifPresent(wishlistRepository::delete);
        } else if (saved.isEmpty()) {
            performances.findById(performanceId).filter(p -> "PUBLISHED".equals(p.getStatus())).orElseThrow(this::missing);
            Wishlist row = new Wishlist();
            row.setMemberId(memberId);
            row.setPerformanceId(performanceId);
            row.setCreatedAt(now());
            wishlistRepository.save(row);
        }
    }

    public List<ReviewDTO> selectReviews(Long memberId) {
        var ids = tickets.findByOwnerMemberIdOrderByIssuedAtDescTicketIdDesc(memberId)
                .stream().map(t -> t.getTicketId()).toList();
        return reviewRepository.findByTicketIdInAndStatus(ids, "PUBLISHED").stream().map(this::toDTO).toList();
    }

    // 실제 관람한 티켓으로만 후기 한 건을 작성한다.
    @Transactional
    public ReviewDTO saveReview(Long memberId, Long ticketId, ReviewDTO dto) {
        tickets.findLockedByTicketId(ticketId).filter(t -> memberId.equals(t.getOwnerMemberId())
                && "USED".equals(t.getStatus())).orElseThrow(this::missing);
        Review row = reviewRepository.findByTicketId(ticketId).orElseGet(Review::new);
        if ("HIDDEN".equals(row.getStatus())) throw missing();
        if (dto == null) {
            if (row.getReviewId() == null) throw missing();
            row.setStatus("DELETED");
        } else {
            if (dto.rating() == null || dto.rating() < 1 || dto.rating() > 5) throw invalid();
            row.setTicketId(ticketId);
            row.setRating(dto.rating());
            row.setTitle(text(dto.title(), 100));
            row.setContent(text(dto.content(), 1000));
            row.setStatus("PUBLISHED");
            if (row.getReviewId() == null) row.setCreatedAt(now());
        }
        row.setUpdatedAt(now());
        return toDTO(reviewRepository.save(row));
    }

    @Transactional
    public void markAsRead(Long memberId, Long key) {
        var row = notifications.findLockedByNotificationId(key)
                .filter(n -> memberId.equals(n.getMemberId())).orElseThrow(this::missing);
        if (row.getReadAt() == null) row.setReadAt(now());
    }

    public List<PromotionPerformanceDTO> linkedPerformances(Long key, boolean admin) {
        var p = promotionRepository.findById(key).orElseThrow(this::missing);
        if (!admin && (!"PUBLISHED".equals(p.getStatus()) || p.getStartsAt().isAfter(now())
                || !p.getEndsAt().isAfter(now()))) throw missing();
        var links = promotionPerformanceRepository.findByPromotionId(key);
        if (admin || links.isEmpty()) return links.stream().map(this::toDTO).toList();

        // 기획전이 게시 중이어도 승인 대기·반려된 공연은 공개하지 않는다.
        var published = performances.findAllById(links.stream().map(PromotionPerformance::getPerformanceId).toList())
                .stream().filter(show -> "PUBLISHED".equals(show.getStatus()))
                .map(show -> show.getPerformanceId()).collect(java.util.stream.Collectors.toSet());
        return links.stream().filter(link -> published.contains(link.getPerformanceId())).map(this::toDTO).toList();
    }

    @Transactional
    public void linkPerformance(Long key, Long performanceId, boolean add) {
        if (!promotionRepository.existsById(key) || !performances.existsById(performanceId)) throw missing();
        var saved = promotionPerformanceRepository.findByPromotionIdAndPerformanceId(key, performanceId);
        if (!add) saved.ifPresent(promotionPerformanceRepository::delete);
        else if (saved.isEmpty()) {
            PromotionPerformance row = new PromotionPerformance();
            row.setPerformanceId(performanceId);
            row.setPromotionId(key);
            row.setCreatedAt(now());
            promotionPerformanceRepository.save(row);
        }
    }

    public List<InquiryDTO> selectInquiries(Long owner) {
        var rows = owner == null ? inquiryRepository.findAll() : inquiryRepository.findByMemberIdOrderByInquiryIdDesc(owner);
        return rows.stream().map(this::toDTO).toList();
    }

    @Transactional
    public InquiryDTO saveInquiry(Long owner, Long key, InquiryDTO dto) {
        Inquiry row = key == null ? new Inquiry() : inquiryRepository.findById(key)
                .filter(q -> owner.equals(q.getMemberId()) && "OPEN".equals(q.getStatus())).orElseThrow(this::missing);
        if (dto.reservationId() != null && dto.transferOrderId() != null) throw invalid();
        if (dto.reservationId() != null) reservations.findByReservationIdAndMemberId(number(dto.reservationId()), owner).orElseThrow(this::missing);
        if (dto.transferOrderId() != null) orders.findById(number(dto.transferOrderId()))
                .filter(o -> owner.equals(o.getBuyerId())).orElseThrow(this::missing);
        category(dto.categoryCode());
        row.setMemberId(owner);
        row.setCategoryCode(dto.categoryCode());
        row.setReservationId(number(dto.reservationId()));
        row.setTransferOrderId(number(dto.transferOrderId()));
        row.setTitle(text(dto.title(), 200));
        row.setContent(text(dto.content(), Integer.MAX_VALUE));
        row.setStatus("OPEN");
        if (key == null) row.setCreatedAt(now());
        row.setUpdatedAt(now());
        return toDTO(inquiryRepository.save(row));
    }

    @Transactional
    public void closeInquiry(Long owner, Long key) {
        Inquiry row = inquiryRepository.findById(key).filter(q -> owner.equals(q.getMemberId())).orElseThrow(this::missing);
        row.setStatus("CLOSED");
        row.setUpdatedAt(now());
    }

    public List<InquiryReplyDTO> replies(Long owner, Long key) {
        inquiryRepository.findById(key).filter(q -> owner == null || owner.equals(q.getMemberId())).orElseThrow(this::missing);
        return inquiryReplyRepository.findByInquiryIdOrderByReplyIdAsc(key).stream().map(this::toDTO).toList();
    }

    @Transactional
    public InquiryReplyDTO reply(Long author, Long key, InquiryReplyDTO dto) {
        Inquiry q = inquiryRepository.findById(key).filter(row -> !"CLOSED".equals(row.getStatus())).orElseThrow(this::missing);
        InquiryReply row = new InquiryReply();
        row.setAuthorId(author);
        row.setInquiryId(key);
        row.setContent(text(dto.content(), Integer.MAX_VALUE));
        row.setCreatedAt(now());
        q.setStatus("ANSWERED");
        q.setUpdatedAt(now());
        return toDTO(inquiryReplyRepository.save(row));
    }

    private WishlistDTO toDTO(Wishlist row) {
        return new WishlistDTO(
                id(row.getWishlistId()),
                id(row.getPerformanceId()),
                instant(row.getCreatedAt()));
    }

    private ReviewDTO toDTO(Review row) {
        return new ReviewDTO(
                id(row.getReviewId()),
                id(row.getTicketId()),
                row.getRating(),
                row.getTitle(),
                row.getContent(),
                row.getStatus(),
                instant(row.getCreatedAt()),
                instant(row.getUpdatedAt()));
    }

    private BannerDTO toDTO(Banner row) {
        return new BannerDTO(
                id(row.getBannerId()),
                row.getTitle(),
                row.getImageUrl(),
                row.getLinkPath(),
                row.getSortOrder(),
                instant(row.getStartsAt()),
                instant(row.getEndsAt()),
                row.getStatus(),
                instant(row.getCreatedAt()),
                instant(row.getUpdatedAt()));
    }

    // 공개 목록에는 게시 중인 배너만 표시한다.
    public List<BannerDTO> selectBannerList(boolean admin) {
        var rows = admin ? bannerRepository.findAll() : bannerRepository.findByStatusOrderBySortOrderAsc("PUBLISHED");
        return rows.stream()
                .filter(row -> admin || (!row.getStartsAt().isAfter(now()) && row.getEndsAt().isAfter(now())))
                .map(this::toDTO).toList();
    }

    @Transactional
    public BannerDTO saveBanner(Long key, BannerDTO dto, Long memberId) {
        Banner row = key == null ? new Banner() : bannerRepository.findById(key).orElseThrow(this::missing);
        if (!List.of("DRAFT", "PUBLISHED", "ARCHIVED").contains(text(dto.status(), 30))) throw invalid();
        if (dto.startsAt() == null || dto.endsAt() == null || !dto.startsAt().isBefore(dto.endsAt()))
            throw invalid();
        validatePath(dto.imageUrl());
        validatePath(dto.linkPath());
        text(dto.imageUrl(), 1000);
        text(dto.title(), 200);
        if (dto.sortOrder() == null || dto.sortOrder() < 0 || dto.sortOrder() > 99999) throw invalid();
        row.setTitle(dto.title());
        row.setImageUrl(dto.imageUrl());
        row.setLinkPath(dto.linkPath());
        row.setSortOrder(dto.sortOrder());
        row.setStartsAt(utc(dto.startsAt()));
        row.setEndsAt(utc(dto.endsAt()));
        row.setStatus(dto.status());
        if (key == null) row.setCreatedAt(now());
        row.setUpdatedAt(now());
        return toDTO(bannerRepository.save(row));
    }

    @Transactional
    public void archiveBanner(Long key) {
        Banner row = bannerRepository.findById(key).orElseThrow(this::missing);
        row.setStatus("ARCHIVED");
        row.setUpdatedAt(now());
    }

    private PromotionDTO toDTO(Promotion row) {
        return new PromotionDTO(
                id(row.getPromotionId()),
                row.getPromotionType(),
                row.getTitle(),
                row.getContent(),
                row.getImageUrl(),
                instant(row.getStartsAt()),
                instant(row.getEndsAt()),
                row.getStatus(),
                instant(row.getCreatedAt()),
                instant(row.getUpdatedAt()));
    }

    // 공개 목록에는 게시 중인 프로모션만 표시한다.
    public List<PromotionDTO> selectPromotionList(boolean admin) {
        var rows = admin ? promotionRepository.findAll() : promotionRepository.findByStatusOrderByPromotionIdDesc("PUBLISHED");
        return rows.stream()
                .filter(row -> admin || (!row.getStartsAt().isAfter(now()) && row.getEndsAt().isAfter(now())))
                .map(this::toDTO).toList();
    }

    @Transactional
    public PromotionDTO savePromotion(Long key, PromotionDTO dto, Long memberId) {
        Promotion row = key == null ? new Promotion() : promotionRepository.findById(key).orElseThrow(this::missing);
        if (!List.of("DRAFT", "PUBLISHED", "ARCHIVED").contains(text(dto.status(), 30))) throw invalid();
        if (dto.startsAt() == null || dto.endsAt() == null || !dto.startsAt().isBefore(dto.endsAt()))
            throw invalid();
        validatePath(dto.imageUrl());
        if (!List.of("EVENT", "BENEFIT").contains(text(dto.promotionType(), 30))) throw invalid();
        text(dto.title(), 200);
        text(dto.content(), Integer.MAX_VALUE);
        row.setPromotionType(dto.promotionType());
        row.setTitle(dto.title());
        row.setContent(dto.content());
        row.setImageUrl(dto.imageUrl());
        row.setStartsAt(utc(dto.startsAt()));
        row.setEndsAt(utc(dto.endsAt()));
        row.setStatus(dto.status());
        if (key == null) row.setCreatedAt(now());
        row.setUpdatedAt(now());
        return toDTO(promotionRepository.save(row));
    }

    @Transactional
    public void archivePromotion(Long key) {
        Promotion row = promotionRepository.findById(key).orElseThrow(this::missing);
        row.setStatus("ARCHIVED");
        row.setUpdatedAt(now());
    }

    private PromotionPerformanceDTO toDTO(PromotionPerformance row) {
        return new PromotionPerformanceDTO(
                id(row.getPromotionPerformanceId()),
                id(row.getPromotionId()),
                id(row.getPerformanceId()),
                instant(row.getCreatedAt()));
    }

    private NoticeDTO toDTO(Notice row) {
        return new NoticeDTO(
                id(row.getNoticeId()),
                id(row.getPerformanceId()),
                id(row.getSessionId()),
                row.getTitle(),
                row.getContent(),
                row.getStatus(),
                instant(row.getPublishedAt()),
                instant(row.getCreatedAt()),
                instant(row.getUpdatedAt()));
    }

    // 공개 목록에는 게시 중인 공지사항만 표시한다.
    public List<NoticeDTO> selectNoticeList(boolean admin) {
        var rows = admin ? noticeRepository.findAll() : noticeRepository.findByStatusOrderByNoticeIdDesc("PUBLISHED");
        return rows.stream()
                .map(this::toDTO).toList();
    }

    @Transactional
    public NoticeDTO saveNotice(Long key, NoticeDTO dto, Long memberId) {
        Notice row = key == null ? new Notice() : noticeRepository.findById(key).orElseThrow(this::missing);
        if (!List.of("DRAFT", "PUBLISHED", "ARCHIVED").contains(text(dto.status(), 30))) throw invalid();
        if (dto.performanceId() != null && dto.sessionId() != null) throw invalid();
        if (dto.performanceId() != null && !performances.existsById(number(dto.performanceId()))) throw invalid();
        if (dto.sessionId() != null && !sessions.existsById(number(dto.sessionId()))) throw invalid();
        row.setAuthorId(memberId);
        if ("PUBLISHED".equals(dto.status()) && row.getPublishedAt() == null) row.setPublishedAt(now());
        text(dto.title(), 200);
        text(dto.content(), Integer.MAX_VALUE);
        row.setPerformanceId(number(dto.performanceId()));
        row.setSessionId(number(dto.sessionId()));
        row.setTitle(dto.title());
        row.setContent(dto.content());
        row.setStatus(dto.status());
        if (key == null) row.setCreatedAt(now());
        row.setUpdatedAt(now());
        return toDTO(noticeRepository.save(row));
    }

    @Transactional
    public void archiveNotice(Long key) {
        Notice row = noticeRepository.findById(key).orElseThrow(this::missing);
        row.setStatus("ARCHIVED");
        row.setUpdatedAt(now());
    }

    private FaqDTO toDTO(Faq row) {
        return new FaqDTO(
                id(row.getFaqId()),
                row.getCategoryCode(),
                row.getQuestion(),
                row.getAnswer(),
                row.getSortOrder(),
                row.getStatus(),
                instant(row.getCreatedAt()),
                instant(row.getUpdatedAt()));
    }

    // 공개 목록에는 게시 중인 FAQ만 표시한다.
    public List<FaqDTO> selectFaqList(boolean admin) {
        var rows = admin ? faqRepository.findAll() : faqRepository.findByStatusOrderBySortOrderAsc("PUBLISHED");
        return rows.stream()
                .map(this::toDTO).toList();
    }

    @Transactional
    public FaqDTO saveFaq(Long key, FaqDTO dto, Long memberId) {
        Faq row = key == null ? new Faq() : faqRepository.findById(key).orElseThrow(this::missing);
        if (!List.of("DRAFT", "PUBLISHED", "ARCHIVED").contains(text(dto.status(), 30))) throw invalid();
        category(dto.categoryCode());
        text(dto.question(), 300);
        text(dto.answer(), Integer.MAX_VALUE);
        if (dto.sortOrder() == null || dto.sortOrder() < 0 || dto.sortOrder() > 99999) throw invalid();
        row.setCategoryCode(dto.categoryCode());
        row.setQuestion(dto.question());
        row.setAnswer(dto.answer());
        row.setSortOrder(dto.sortOrder());
        row.setStatus(dto.status());
        if (key == null) row.setCreatedAt(now());
        row.setUpdatedAt(now());
        return toDTO(faqRepository.save(row));
    }

    @Transactional
    public void archiveFaq(Long key) {
        Faq row = faqRepository.findById(key).orElseThrow(this::missing);
        row.setStatus("ARCHIVED");
        row.setUpdatedAt(now());
    }

    private InquiryDTO toDTO(Inquiry row) {
        return new InquiryDTO(
                id(row.getInquiryId()),
                row.getCategoryCode(),
                id(row.getReservationId()),
                id(row.getTransferOrderId()),
                row.getTitle(),
                row.getContent(),
                row.getStatus(),
                instant(row.getCreatedAt()),
                instant(row.getUpdatedAt()));
    }

    private InquiryReplyDTO toDTO(InquiryReply row) {
        return new InquiryReplyDTO(
                id(row.getReplyId()),
                id(row.getInquiryId()),
                row.getContent(),
                instant(row.getCreatedAt()));
    }
}
