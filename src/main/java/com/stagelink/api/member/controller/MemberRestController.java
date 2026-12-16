package com.stagelink.api.member.controller;

import com.stagelink.api.member.dto.MemberDTO;
import com.stagelink.api.member.service.MemberService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.security.Principal;

@RestController
@RequestMapping("/api/members")
@RequiredArgsConstructor
public class MemberRestController {

    private final MemberService memberService;

    // 회원가입
    @PostMapping
    public MemberDTO insertMember(@Valid @RequestBody MemberDTO dto) {

        if (dto.getLoginId() == null || dto.getLoginId().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "아이디를 확인해 주세요.");
        }

        validatePassword(dto.getPassword());

        return memberService.insertMember(dto);
    }

    // 회원정보 조회
    @GetMapping("/me")
    public MemberDTO selectMember(Principal principal) {

        return memberService.selectMember(principal.getName());
    }

    // 회원정보 수정
    @PutMapping("/me")
    public MemberDTO updateMember(Principal principal, @Valid @RequestBody MemberDTO dto) {

        if (dto.getPassword() != null && !dto.getPassword().isEmpty()) {
            validatePassword(dto.getPassword());
        }

        return memberService.updateMember(principal.getName(), dto);
    }

    // 회원탈퇴
    @DeleteMapping("/me")
    public void deleteMember(Principal principal) {

        memberService.deleteMember(principal.getName());
    }

    // CSRF 토큰 조회
    @GetMapping("/csrf")
    public CsrfToken csrf(CsrfToken csrfToken) {

        return csrfToken;
    }

    // 비밀번호 입력 검증
    private void validatePassword(String password) {

        if (password == null || password.isBlank() || password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "비밀번호를 확인해 주세요.");
        }
    }
}