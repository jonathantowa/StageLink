package com.stagelink.api.member.repository;

import com.stagelink.api.member.entity.MemberRestriction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

// member_restriction 테이블의 회원 제재 정보를 조회하고 저장한다.
public interface MemberRestrictionRepository
        extends JpaRepository<MemberRestriction, Long> {

    // 해제되지 않은 제재를 조회한다. 시작 및 종료 시각은 서비스에서 확인한다.
    List<MemberRestriction> findByMemberIdAndReleasedAtIsNullOrderByStartsAtDesc(
            Long memberId
    );

    List<MemberRestriction> findByMemberIdOrderByStartsAtDesc(Long memberId);
}
