package com.stagelink.api.member.service;

import com.stagelink.api.member.dto.MemberDTO;
import com.stagelink.api.member.entity.Member;
import com.stagelink.api.member.repository.MemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;

@Service
@RequiredArgsConstructor
public class MemberService {

    private final MemberRepository memberRepository;
    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Transactional
    public MemberDTO insertMember(MemberDTO dto) {

        String loginId = dto.getLoginId();
        String memberName = dto.getMemberName();
        String email = dto.getEmail();
        String phone = dto.getPhone();
        String password = dto.getPassword();

        if (password == null || password.isBlank() || password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "비밀번호를 확인해 주세요.");
        }

        if (memberRepository.existsByLoginId(loginId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "이미 사용 중인 아이디입니다.");
        }

        if (memberRepository.existsByEmail(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "이미 등록된 이메일입니다.");
        }

        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC).truncatedTo(ChronoUnit.MICROS);

        Member member = new Member();

        member.setLoginId(loginId);
        member.setPasswordHash(passwordEncoder.encode(password));
        member.setMemberName(memberName);
        member.setEmail(email);
        member.setPhone(phone);
        member.setRole("USER");
        member.setStatus("ACTIVE");
        member.setWithdrawnAt(null);
        member.setCreatedAt(now);
        member.setUpdatedAt(now);

        try {
            Member savedMember = memberRepository.saveAndFlush(member);
            return toDTO(savedMember);
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "회원정보 등록 중 데이터 충돌이 발생했습니다.");
        }
    }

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

    private String toUtcString(LocalDateTime value) {
        return value == null ? null : value.toInstant(ZoneOffset.UTC).toString();
    }
}