package com.donelog.domain.project;

import com.donelog.global.common.BaseTimeEntity;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDate;

@Getter
@Entity
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Project extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(length = 1000)
    private String description;   // 선택

    @Column(length = 500)
    private String goal;          // 선택

    @Column(nullable = false)
    private LocalDate startDate;  // 날짜만 (시간 없음)

    @Column(nullable = false)
    private LocalDate endDate;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 20)
    private ProjectStatus status;

    @Builder
    private Project(String name, String description, String goal,
                    LocalDate startDate, LocalDate endDate) {
        this.name = name;
        this.description = description;
        this.goal = goal;
        this.startDate = startDate;
        this.endDate = endDate;
        this.status = ProjectStatus.IN_PROGRESS;   // 새 프로젝트는 항상 진행 중
    }

    public void update(String name, String description, String goal,
                       LocalDate startDate, LocalDate endDate) {
        this.name = name;
        this.description = description;
        this.goal = goal;
        this.startDate = startDate;
        this.endDate = endDate;
    }

    public void changeStatus(ProjectStatus status) {
        this.status = status;
    }
}