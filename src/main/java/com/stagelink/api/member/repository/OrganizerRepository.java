package com.stagelink.api.member.repository;

import com.stagelink.api.member.entity.Organizer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

// organizer 테이블의 주최자 정보를 조회하고 저장한다.
public interface OrganizerRepository
        extends JpaRepository<Organizer, Long> {

    // 로그인 회원과 연결된 주최자를 조회한다. 활성 상태는 별도로 확인한다.
    Optional<Organizer> findByMemberId(
            Long memberId
    );
}
