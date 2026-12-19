package com.stagelink.api.member.service;

import com.stagelink.api.member.repository.MemberRestrictionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

@Service
@RequiredArgsConstructor
public class RestrictionService {

    private final MemberRestrictionRepository restrictions;

    // 시작 전이거나 종료된 제재는 새 거래를 제한하지 않는다.
    public void validateRestriction(Long memberId, String type) {
        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);
        for (var row : restrictions.findByMemberIdAndReleasedAtIsNullOrderByStartsAtDesc(memberId)) {
            if (row.getStartsAt().isAfter(now) || (row.getEndsAt() != null && !row.getEndsAt().isAfter(now))) continue;
            if ("ALL".equals(row.getRestrictionType()) || type.equals(row.getRestrictionType()))
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "이용이 제한된 거래입니다.");
        }
    }
}
