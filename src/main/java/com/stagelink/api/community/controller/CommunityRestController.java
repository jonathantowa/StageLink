package com.stagelink.api.community.controller;

import com.stagelink.api.community.dto.*;
import com.stagelink.api.community.service.CommunityService;
import com.stagelink.api.notification.dto.NotificationDTO;
import com.stagelink.api.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.security.Principal;
import java.util.List;

// 본인 활동과 운영자 게시물 관리 경로를 구분한다.
@RestController
@RequiredArgsConstructor
public class CommunityRestController {

    private final CommunityService service;
    private final NotificationService notifications;

    @GetMapping("/api/wishlists")
    public List<WishlistDTO> wishlist(Principal principal) {
        return service.selectWishlist(service.memberId(principal));
    }

    @PostMapping("/api/wishlists/{id}")
    public void addWishlist(@PathVariable Long id, Principal principal) {
        service.changeWishlist(service.memberId(principal), id, true);
    }

    @DeleteMapping("/api/wishlists/{id}")
    public void removeWishlist(@PathVariable Long id, Principal principal) {
        service.changeWishlist(service.memberId(principal), id, false);
    }

    @GetMapping("/api/reviews")
    public List<ReviewDTO> reviews(Principal principal) {
        return service.selectReviews(service.memberId(principal));
    }

    @PostMapping("/api/reviews/{ticketId}")
    public ReviewDTO saveReview(@PathVariable Long ticketId, @RequestBody ReviewDTO dto, Principal principal) {
        return service.saveReview(service.memberId(principal), ticketId, dto);
    }

    @DeleteMapping("/api/reviews/{ticketId}")
    public void deleteReview(@PathVariable Long ticketId, Principal principal) {
        service.saveReview(service.memberId(principal), ticketId, null);
    }

    @GetMapping("/api/notifications")
    public List<NotificationDTO> recent(Principal principal) {
        return notifications.recent(service.memberId(principal));
    }

    @PatchMapping("/api/notifications/{id}/read")
    public void read(@PathVariable Long id, Principal principal) {
        service.markAsRead(service.memberId(principal), id);
    }

    @GetMapping("/api/inquiries")
    public List<InquiryDTO> inquiries(Principal principal) {
        return service.selectInquiries(service.memberId(principal));
    }

    @GetMapping("/api/admin/inquiries")
    public List<InquiryDTO> allInquiries() {
        return service.selectInquiries(null);
    }

    @PostMapping({"/api/inquiries","/api/inquiries/{id}"})
    public InquiryDTO saveInquiry(@PathVariable(required = false) Long id, @RequestBody InquiryDTO dto, Principal principal) {
        return service.saveInquiry(service.memberId(principal), id, dto);
    }

    @DeleteMapping("/api/inquiries/{id}")
    public void closeInquiry(@PathVariable Long id, Principal principal) {
        service.closeInquiry(service.memberId(principal), id);
    }

    @GetMapping("/api/inquiries/{id}/replies")
    public List<InquiryReplyDTO> replies(@PathVariable Long id, Principal principal) {
        return service.replies(service.memberId(principal), id);
    }

    @GetMapping("/api/admin/inquiries/{id}/replies")
    public List<InquiryReplyDTO> allReplies(@PathVariable Long id) {
        return service.replies(null, id);
    }

    @PostMapping("/api/admin/inquiries/{id}/replies")
    public InquiryReplyDTO reply(@PathVariable Long id, @RequestBody InquiryReplyDTO dto, Principal principal) {
        return service.reply(service.memberId(principal), id, dto);
    }

    @GetMapping("/api/promotions/{id}/performances")
    public List<PromotionPerformanceDTO> linked(@PathVariable Long id) {
        return service.linkedPerformances(id, false);
    }

    @GetMapping("/api/admin/promotions/{id}/performances")
    public List<PromotionPerformanceDTO> adminLinked(@PathVariable Long id) {
        return service.linkedPerformances(id, true);
    }

    @PostMapping("/api/admin/promotions/{id}/performances/{performanceId}")
    public void link(@PathVariable Long id, @PathVariable Long performanceId) {
        service.linkPerformance(id, performanceId, true);
    }

    @DeleteMapping("/api/admin/promotions/{id}/performances/{performanceId}")
    public void unlink(@PathVariable Long id, @PathVariable Long performanceId) {
        service.linkPerformance(id, performanceId, false);
    }

    @GetMapping("/api/banners")
    public List<BannerDTO> selectBannerList() {
        return service.selectBannerList(false);
    }

    @GetMapping("/api/admin/banners")
    public List<BannerDTO> manageBannerList() {
        return service.selectBannerList(true);
    }

    @RequestMapping(path = {"/api/admin/banners", "/api/admin/banners/{id}"}, method = RequestMethod.POST)
    public BannerDTO saveBanner(@PathVariable(required = false) Long id, @RequestBody BannerDTO dto, Principal principal) {
        return service.saveBanner(id, dto, service.memberId(principal));
    }

    @DeleteMapping("/api/admin/banners/{id}")
    public void archiveBanner(@PathVariable Long id) {
        service.archiveBanner(id);
    }

    @GetMapping("/api/promotions")
    public List<PromotionDTO> selectPromotionList() {
        return service.selectPromotionList(false);
    }

    @GetMapping("/api/admin/promotions")
    public List<PromotionDTO> managePromotionList() {
        return service.selectPromotionList(true);
    }

    @RequestMapping(path = {"/api/admin/promotions", "/api/admin/promotions/{id}"}, method = RequestMethod.POST)
    public PromotionDTO savePromotion(@PathVariable(required = false) Long id, @RequestBody PromotionDTO dto, Principal principal) {
        return service.savePromotion(id, dto, service.memberId(principal));
    }

    @DeleteMapping("/api/admin/promotions/{id}")
    public void archivePromotion(@PathVariable Long id) {
        service.archivePromotion(id);
    }

    @GetMapping("/api/notices")
    public List<NoticeDTO> selectNoticeList() {
        return service.selectNoticeList(false);
    }

    @GetMapping("/api/admin/notices")
    public List<NoticeDTO> manageNoticeList() {
        return service.selectNoticeList(true);
    }

    @RequestMapping(path = {"/api/admin/notices", "/api/admin/notices/{id}"}, method = RequestMethod.POST)
    public NoticeDTO saveNotice(@PathVariable(required = false) Long id, @RequestBody NoticeDTO dto, Principal principal) {
        return service.saveNotice(id, dto, service.memberId(principal));
    }

    @DeleteMapping("/api/admin/notices/{id}")
    public void archiveNotice(@PathVariable Long id) {
        service.archiveNotice(id);
    }

    @GetMapping("/api/faqs")
    public List<FaqDTO> selectFaqList() {
        return service.selectFaqList(false);
    }

    @GetMapping("/api/admin/faqs")
    public List<FaqDTO> manageFaqList() {
        return service.selectFaqList(true);
    }

    @RequestMapping(path = {"/api/admin/faqs", "/api/admin/faqs/{id}"}, method = RequestMethod.POST)
    public FaqDTO saveFaq(@PathVariable(required = false) Long id, @RequestBody FaqDTO dto, Principal principal) {
        return service.saveFaq(id, dto, service.memberId(principal));
    }

    @DeleteMapping("/api/admin/faqs/{id}")
    public void archiveFaq(@PathVariable Long id) {
        service.archiveFaq(id);
    }
}
