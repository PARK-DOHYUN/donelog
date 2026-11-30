// ChecklistItemCreateRequest.java
package com.donelog.domain.checklist.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ChecklistItemCreateRequest(
        @NotBlank(message = "내용을 입력해주세요.")
        @Size(max = 200, message = "내용은 200자 이하로 입력해주세요.")
        String content
) {
}