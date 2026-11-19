package com.donelog.domain.auth.dto;

import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank(message = "이메일을 입력해주세요.")
        String email,

        @NotBlank(message = "비밀번호를 입력해주세요.")
        String password,

        Boolean rememberMe  // 로그인 상태 유지 체크 여부 (안 보내면 null)
) {
}