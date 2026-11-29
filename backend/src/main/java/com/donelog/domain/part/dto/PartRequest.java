package com.donelog.domain.part.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PartRequest(
        @NotBlank(message = "파트 이름을 입력해주세요.")
        @Size(max = 50, message = "파트 이름은 50자 이하로 입력해주세요.")
        String name
) {
}