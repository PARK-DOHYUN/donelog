package com.donelog.domain.part.dto;

import com.donelog.domain.part.PartStatus;
import jakarta.validation.constraints.NotNull;

public record PartStatusRequest(
        @NotNull(message = "상태를 입력해주세요.")
        PartStatus status
) {
}