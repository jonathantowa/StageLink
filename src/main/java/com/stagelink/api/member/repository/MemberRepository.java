package com.stagelink.api.member.repository;

import com.stagelink.api.member.entity.Member;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface MemberRepository extends JpaRepository<Member, Long> {

    Optional<Member> findByLoginId(String loginId);
    Optional<Member> findByLoginIdAndStatus(String loginId, String status);
    // 중복확인 버튼에 필요한 등록 여부만 조회한다. 회원 정보는 조회 결과에 포함하지 않는다.
    boolean existsByLoginId(String loginId);
    boolean existsByEmail(String email);
    boolean existsByEmailAndLoginIdNot(String email, String loginId);

}
