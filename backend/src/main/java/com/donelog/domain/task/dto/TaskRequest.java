// TaskRequest.java  (등록·수정 같이 사용)
package com.donelog.domain.task.dto;

import com.donelog.domain.task.TaskPriority;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record TaskRequest(
        @NotBlank(message = "작업 이름을 입력해주세요.")
        @Size(max = 100, message = "작업 이름은 100자 이하로 입력해주세요.")
        String title,

        @Size(max = 1000, message = "메모는 1000자 이하로 입력해주세요.")
        String description,

        @NotNull(message = "우선순위를 선택해주세요.")
        TaskPriority priority,

        LocalDate startDate,   // 선택
        LocalDate dueDate      // 선택
) {
}