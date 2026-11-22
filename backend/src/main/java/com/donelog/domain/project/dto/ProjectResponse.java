package com.donelog.domain.project.dto;

import com.donelog.domain.project.Project;
import com.donelog.domain.project.ProjectStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record ProjectResponse(
        Long id,
        String name,
        String description,
        String goal,
        LocalDate startDate,
        LocalDate endDate,
        ProjectStatus status,
        LocalDateTime createdAt
) {
    public static ProjectResponse from(Project project) {
        return new ProjectResponse(
                project.getId(), project.getName(), project.getDescription(), project.getGoal(),
                project.getStartDate(), project.getEndDate(), project.getStatus(), project.getCreatedAt());
    }
}