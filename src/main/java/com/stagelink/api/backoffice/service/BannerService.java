package com.stagelink.api.backoffice.service;

import com.stagelink.api.backoffice.dto.BannerDTO;
import com.stagelink.api.backoffice.entity.Banner;
import com.stagelink.api.backoffice.repository.BannerRepository;
import com.stagelink.api.performance.repository.PerformanceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.*;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BannerService {

    private final ImageStorage images;

    private final BannerRepository bannerRepository;
    private final PerformanceRepository performances;
    private final BackofficeService backoffice;

    private ResponseStatusException invalid() {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, "배너 제목, 이미지, 노출 순서와 기간을 확인해 주세요.");
    }

    private ResponseStatusException missing() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "배너를 찾을 수 없습니다.");
    }

    private Instant instant(LocalDateTime value) { return value.toInstant(ZoneOffset.UTC); }
    private LocalDateTime utc(Instant value) { return LocalDateTime.ofInstant(value, ZoneOffset.UTC); }
    private LocalDateTime now() { return LocalDateTime.now(ZoneOffset.UTC); }

    private BannerDTO toDTO(Banner row) {
        return new BannerDTO(
                row.getBannerId().toString(),
                row.getTitle(),
                row.getImagePath(),
                row.getLinkPath(),
                row.getSortOrder(),
                instant(row.getStartsAt()),
                instant(row.getEndsAt()),
                row.getStatus(),
                instant(row.getCreatedAt()),
                instant(row.getUpdatedAt()));
    }

    // 공개 목록에는 게시 중인 배너만 표시한다.
    public List<BannerDTO> selectBannerList(String login) {
        boolean admin = login != null;
        if (admin) backoffice.operator(login, "ADMIN");
        var rows = admin ? bannerRepository.findAll() : bannerRepository.findByStatusOrderBySortOrderAsc("PUBLISHED");
        return rows.stream()
                .filter(row -> admin || (!row.getStartsAt().isAfter(now()) && row.getEndsAt().isAfter(now())))
                .map(this::toDTO).toList();
    }

    @Transactional
    public BannerDTO saveBanner(Long key, BannerDTO dto, String login, MultipartFile file) {
        backoffice.operator(login, "ADMIN");
        Banner row = key == null ? new Banner() : bannerRepository.findById(key).orElseThrow(this::missing);
        if (dto.status() == null || !List.of("DRAFT", "PUBLISHED", "ARCHIVED").contains(dto.status())) throw invalid();
        if (dto.startsAt() == null || dto.endsAt() == null || !dto.startsAt().isBefore(dto.endsAt()))
            throw invalid();
        if (dto.title() == null || dto.title().isBlank() || dto.title().length() > 200) throw invalid();
        // 메인 광고는 공개 공연의 예매 화면으로만 연결한다.
        String link = dto.linkPath();
        if (link == null || !link.matches("/performances/[1-9][0-9]{0,17}")) throw invalid();
        var show = performances.findByPerformanceIdAndStatus(Long.valueOf(link.substring(link.lastIndexOf('/') + 1)), "PUBLISHED")
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "공개된 공연을 선택해 주세요."));
        if (dto.sortOrder() == null || dto.sortOrder() < 0 || dto.sortOrder() > 99999) throw invalid();
        row.setTitle(dto.title());
        // 파일이 없으면 기존 전용 이미지 또는 선택한 공연의 포스터를 사용한다.
        if (file != null) row.setImagePath(images.save("banner", file));
        else if (!link.equals(row.getLinkPath()) || !Objects.equals(row.getImagePath(), dto.imagePath()))
            row.setImagePath(show.getPosterPath());
        if (row.getImagePath() == null || row.getImagePath().isBlank()) throw invalid();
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
    public void archiveBanner(Long key, String login) {
        backoffice.operator(login, "ADMIN");
        Banner row = bannerRepository.findById(key).orElseThrow(this::missing);
        row.setStatus("ARCHIVED");
        row.setUpdatedAt(now());
    }
}
