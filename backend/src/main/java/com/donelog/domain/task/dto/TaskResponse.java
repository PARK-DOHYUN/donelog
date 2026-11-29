// TaskResponse.java
package com.donelog.domain.task.dto;

import com.donelog.domain.task.Task;
import com.donelog.domain.task.TaskPriority;
import com.donelog.domain.task.TaskStatus;

import java.time.LocalDate;

public record TaskResponse(
        Long id,
        Long partId,
        String partName,      // 보드 카드에 "서버" 같은 파트 이름 표시용
        String title,
        String description,
        TaskStatus status,
        TaskPriority priority,
        LocalDate startDate,
        LocalDate dueDate
) {
    public static TaskResponse from(Task task) {
        return new TaskResponse(
                task.getId(), task.getPart().getId(), task.getPart().getName(),
                task.getTitle(), task.getDescription(), task.getStatus(), task.getPriority(),
                task.getStartDate(), task.getDueDate());
    }
}