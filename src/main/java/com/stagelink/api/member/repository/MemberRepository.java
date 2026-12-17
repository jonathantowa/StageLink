package com.stagelink.api.member.repository;

import com.stagelink.api.member.entity.Member;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.Optional;

// member 테이블의 회원 조회, 중복 확인 및 회원 단위 잠금을 담당한다.
public interface MemberRepository extends JpaRepository<Member, Long> {

    Optional<Member> findByLoginId(String loginId);
    Optional<Member> findByLoginIdAndStatus(String loginId, String status);

    // 중복확인 버튼에 필요한 등록 여부만 조회한다. 회원 정보는 조회 결과에 포함하지 않는다.
    boolean existsByLoginId(String loginId);
    boolean existsByEmail(String email);
    boolean existsByEmailAndLoginIdNot(String email, String loginId);

    // 비관적 쓰기 잠금을 적용한 로그인 회원 조회
    // 사용 기능: ReservationService.holdSeats() (구현 예정)
    // member 테이블에서 login_id가 일치하는 회원을 조회한다.
    // login_id의 UNIQUE 제약에 따라 최대 한 건을 반환한다.
    // Principal에서 확인한 로그인 ID를 조회 조건으로 사용한다.
    // 동일 회원의 여러 좌석 선점 요청이 동시에 처리되는 것을 방지한다.
    // 잠금 획득 후 회원 상태와 회차별 누적 예매 수량을 검증한다.
    // 서로 다른 좌석을 동시에 선점하여 회원별 예매 한도를 초과하는 것을 방지한다.
    // Service의 트랜잭션 내부에서 호출하며 트랜잭션 종료 시 잠금이 해제된다.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Member> findMemberByLoginId(String loginId);
}