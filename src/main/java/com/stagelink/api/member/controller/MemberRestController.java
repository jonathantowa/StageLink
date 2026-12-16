package com.stagelink.api.member.controller;

import com.stagelink.api.member.dto.MemberDTO;
import com.stagelink.api.member.service.MemberService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/members")
@RequiredArgsConstructor
public class MemberRestController {

    private final MemberService memberService;

    @PostMapping
    public MemberDTO insertMember(@RequestBody MemberDTO dto) {
        return memberService.insertMember(dto);
    }
}