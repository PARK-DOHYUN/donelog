package com.donelog.domain.auth;

import com.donelog.domain.auth.dto.LoginRequest;
import com.donelog.domain.member.MemberService;
import com.donelog.domain.member.dto.MemberResponse;
import com.donelog.domain.member.dto.SignupRequest;
import com.donelog.global.security.MemberPrincipal;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.security.web.authentication.rememberme.TokenBasedRememberMeServices;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.bind.annotation.*;
// MemberService, SignupRequest, MemberResponse, LoginRequest, MemberPrincipal은 Alt+Enter로 추가


@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final MemberService memberService;
    private final AuthenticationManager authenticationManager;
    private final SecurityContextRepository securityContextRepository;
    private final SecurityContextLogoutHandler logoutHandler = new SecurityContextLogoutHandler();
    private final TokenBasedRememberMeServices rememberMeServices;

    @PostMapping("/signup")
    @ResponseStatus(HttpStatus.CREATED)
    public MemberResponse signup(@Valid @RequestBody SignupRequest request) {
        return memberService.signup(request);
    }

    @PostMapping("/login")
    public MemberResponse login(@Valid @RequestBody LoginRequest request,
                                HttpServletRequest httpRequest,
                                HttpServletResponse httpResponse) {
        // 1. 매표소 직원에게 확인 요청 (틀리면 여기서 예외 → 401)
        Authentication authentication = authenticationManager.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated(request.email(), request.password()));

        // 2. 예전 밴드가 있으면 버리기 (남이 심어둔 세션 재사용 방지)
        HttpSession oldSession = httpRequest.getSession(false);
        if (oldSession != null) {
            oldSession.invalidate();
        }

        // 3. 새 밴드 발급: 로그인 정보를 세션 장부에 저장
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);
        securityContextRepository.saveContext(context, httpRequest, httpResponse);

        // 로그인 상태 유지에 체크했으면 자동 로그인 증표 발급
        if (Boolean.TRUE.equals(request.rememberMe())) {
            rememberMeServices.loginSuccess(httpRequest, httpResponse, authentication);
        }

        // 4. 누가 로그인했는지 돌려주기
        MemberPrincipal principal = (MemberPrincipal) authentication.getPrincipal();
        return new MemberResponse(principal.getId(), principal.getEmail(), principal.getName());
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(HttpServletRequest request, HttpServletResponse response) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        rememberMeServices.logout(request, response, authentication); // 증표 삭제
        logoutHandler.logout(request, response, authentication);      // 세션 삭제
    }
}