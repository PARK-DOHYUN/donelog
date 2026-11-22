package com.donelog.domain.project.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record ProjectUpdateRequest(
        @NotBlank(message = "프로젝트 이름을 입력해주세요.")
        @Size(max = 100, message = "이름은 100자 이하로 입력해주세요.")
        String name,

        @Size(max = 1000, message = "설명은 1000자 이하로 입력해주세요.")
        String description,

        @Size(max = 500, message = "목표는 500자 이하로 입력해주세요.")
        String goal,

        @NotNull(message = "시작일을 입력해주세요.")
        LocalDate startDate,

        @NotNull(message = "마감일을 입력해주세요.")
        LocalDate endDate
) {
}