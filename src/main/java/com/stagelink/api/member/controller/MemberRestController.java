package com.stagelink.api.member.controller;

import com.stagelink.api.member.dto.MemberDTO;
import com.stagelink.api.member.service.MemberService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
import java.security.Principal;

@RestController
@RequestMapping("/api/members")
@RequiredArgsConstructor
public class MemberRestController {

    private final MemberService memberService;

    // 중복확인 API는 사용 가능하면 true, 이미 사용 중이면 false를 반환한다.
    @GetMapping("/check-login-id")
    public boolean checkLoginId(@RequestParam("loginId") @NotBlank @Size(max = 50) String loginId) {
        return memberService.isLoginIdAvailable(loginId.trim());
    }

    @GetMapping("/check-email")
    public boolean checkEmail(@RequestParam("email") @NotBlank @Email @Size(max = 254) String email) {
        return memberService.isEmailAvailable(email);
    }

    // 수정 시 중복 조회에서 제외할 계정은 서버가 인증한 Principal로 결정한다.
    @GetMapping("/me/check-email")
    public boolean checkMyEmail(Principal principal,
                                @RequestParam("email") @NotBlank @Email @Size(max = 254) String email) {
        return memberService.isEmailAvailableForUpdate(email, principal.getName());
    }

    // 회원가입
    @PostMapping
    public MemberDTO insertMember(@Validated(MemberDTO.Signup.class) @RequestBody MemberDTO dto) {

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

        return memberService.updateMember(principal.getName(), dto);
    }

    @GetMapping("/me/withdrawal")
    public Map<String, String> withdrawal(Principal principal) {
        String reason = memberService.withdrawalBlock(principal.getName());
        return Map.of("reason", reason == null ? "" : reason);
    }

    // 회원탈퇴
    @DeleteMapping("/me")
    public void deleteMember(Principal principal, jakarta.servlet.http.HttpServletRequest request) {

        memberService.deleteMember(principal.getName());
        if (request.getSession(false) != null) request.getSession(false).invalidate();
        org.springframework.security.core.context.SecurityContextHolder.clearContext();
    }

    // CSRF 토큰 조회
    @GetMapping("/csrf")
    public CsrfToken csrf(CsrfToken csrfToken) {

        return csrfToken;
    }

    // 최초 접속 시 회원정보 조회가 필요한지 확인한다.
    // 비회원도 HTTP 200으로 응답하며 회원정보는 반환하지 않는다.
    @GetMapping("/session")
    public Map<String, Boolean> session(Principal principal) {
        return Map.of("authenticated", principal != null);
    }
}
