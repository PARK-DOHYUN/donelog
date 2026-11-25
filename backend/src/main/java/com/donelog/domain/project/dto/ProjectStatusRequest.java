package com.donelog.domain.project.dto;

import com.donelog.domain.project.ProjectStatus;
import jakarta.validation.constraints.NotNull;

public record ProjectStatusRequest(
        @NotNull(message = "상태를 입력해주세요.")
        ProjectStatus status
) {
}