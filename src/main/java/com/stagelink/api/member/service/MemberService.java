package com.stagelink.api.member.service;

import com.stagelink.api.member.dto.MemberDTO;
import com.stagelink.api.member.entity.Member;
import com.stagelink.api.member.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.time.ZoneOffset;

@Service
@RequiredArgsConstructor
public class MemberService implements UserDetailsService {

    private final MemberRepository memberRepository;
    private final WithdrawalService withdrawalService;
    private final PasswordEncoder passwordEncoder;

    // 로그인 회원 정보 조회
    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String loginId) {

        Member member = memberRepository.findByLoginId(loginId)
                .orElseThrow(() -> new UsernameNotFoundException("회원을 찾을 수 없습니다."));

        return User.withUsername(member.getLoginId())
                .password(member.getPasswordHash())
                .roles(member.getRole())
                .disabled(!"ACTIVE".equals(member.getStatus()))
                .build();
    }

    // 중복확인은 조회 시점의 안내용이다. 동시 요청을 포함한 최종 중복 저장 방지는 DB UNIQUE 제약이 담당한다.
    @Transactional(readOnly = true)
    public boolean isLoginIdAvailable(String loginId) {
        return !memberRepository.existsByLoginId(loginId);
    }

    @Transactional(readOnly = true)
    public boolean isEmailAvailable(String email) {
        return !memberRepository.existsByEmail(email);
    }

    @Transactional(readOnly = true)
    public boolean isEmailAvailableForUpdate(String email, String loginId) {
        return !memberRepository.existsByEmailAndLoginIdNot(email, loginId);
    }

    // 회원가입
    @Transactional
    public MemberDTO insertMember(MemberDTO dto) {

        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);

        Member member = new Member();

        toEntity(dto, member);

        member.setLoginId(dto.getLoginId());
        member.setPasswordHash(passwordEncoder.encode(dto.getPassword()));
        member.setRole("USER");
        member.setStatus("ACTIVE");
        member.setCreatedAt(now);
        member.setUpdatedAt(now);

        return toDTO(memberRepository.save(member));
    }

    // 회원정보 조회
    @Transactional(readOnly = true)
    public MemberDTO selectMember(String loginId) {

        return toDTO(findActiveMember(loginId));
    }

    // 회원정보 수정
    @Transactional
    public MemberDTO updateMember(String loginId, MemberDTO dto) {

        Member member = findActiveMember(loginId);

        toEntity(dto, member);

        if (dto.getPassword() != null && !dto.getPassword().isEmpty()) {
            member.setPasswordHash(passwordEncoder.encode(dto.getPassword()));
        }

        member.setUpdatedAt(LocalDateTime.now(ZoneOffset.UTC));

        return toDTO(memberRepository.save(member));
    }

    // 회원탈퇴
    @Transactional(readOnly = true)
    public String withdrawalBlock(String loginId) {
        Member member = findActiveMember(loginId);
        if (!"USER".equals(member.getRole())) return "일반 회원만 탈퇴할 수 있습니다.";
        return withdrawalService.withdrawalBlock(member.getMemberId());
    }

    @Transactional
    public void deleteMember(String loginId) {

        Member member = memberRepository.findMemberByLoginId(loginId)
                .filter(m -> "ACTIVE".equals(m.getStatus()) && "USER".equals(m.getRole()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN, "일반 회원만 탈퇴할 수 있습니다."));
        withdrawalService.validateWithdrawal(member.getMemberId());

        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);

        member.setStatus("WITHDRAWN");
        member.setWithdrawnAt(now);
        member.setUpdatedAt(now);

        memberRepository.save(member);
    }

    // 활성 회원 조회
    private Member findActiveMember(String loginId) {

        return memberRepository.findByLoginIdAndStatus(loginId, "ACTIVE")
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN, "이용할 수 없는 회원입니다."));
    }

    // DTO → Entity
    private void toEntity(MemberDTO dto, Member member) {

        member.setMemberName(dto.getMemberName());
        member.setEmail(dto.getEmail());
        member.setPhone(dto.getPhone());
    }

    // Entity → DTO
    private MemberDTO toDTO(Member member) {

        MemberDTO dto = new MemberDTO();

        dto.setMemberId(member.getMemberId().toString());
        dto.setLoginId(member.getLoginId());
        dto.setMemberName(member.getMemberName());
        dto.setEmail(member.getEmail());
        dto.setPhone(member.getPhone());
        dto.setRole(member.getRole());
        dto.setStatus(member.getStatus());
        dto.setWithdrawnAt(toUtcString(member.getWithdrawnAt()));
        dto.setCreatedAt(toUtcString(member.getCreatedAt()));
        dto.setUpdatedAt(toUtcString(member.getUpdatedAt()));

        return dto;
    }

    // UTC 시각 변환
    private String toUtcString(LocalDateTime value) {

        return value == null ? null : value.toInstant(ZoneOffset.UTC).toString();
    }
}
