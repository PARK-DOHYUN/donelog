package com.donelog.domain.auth;

import com.donelog.domain.member.dto.SignupRequest;
import com.donelog.domain.member.MemberService;
import com.donelog.domain.member.dto.MemberResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
// MemberService, SignupRequest, MemberResponse는 Alt+Enter로 추가

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final MemberService memberService;

    @PostMapping("/signup")
    @ResponseStatus(HttpStatus.CREATED)
    public MemberResponse signup(@Valid @RequestBody SignupRequest request) {
        return memberService.signup(request);
    }
}