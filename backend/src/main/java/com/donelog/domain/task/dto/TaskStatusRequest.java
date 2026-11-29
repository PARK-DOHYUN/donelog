// TaskStatusRequest.java
package com.donelog.domain.task.dto;

import com.donelog.domain.task.TaskStatus;
import jakarta.validation.constraints.NotNull;

public record TaskStatusRequest(
        @NotNull(message = "상태를 입력해주세요.")
        TaskStatus status
) {
}