package com.donelog.domain.task;

import com.donelog.domain.part.Part;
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
public class Task extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)   // 작업 여러 개 → 파트 하나
    @JoinColumn(name = "part_id")
    private Part part;

    @Column(nullable = false, length = 100)
    private String title;

    @Column(length = 1000)
    private String description;     // 선택

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 20)
    private TaskStatus status;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 20)
    private TaskPriority priority;

    private LocalDate startDate;    // 선택 (일정표 막대의 시작)
    private LocalDate dueDate;      // 선택 (마감, 지연 판단)

    @Builder
    private Task(Part part, String title, String description, TaskPriority priority,
                 LocalDate startDate, LocalDate dueDate) {
        this.part = part;
        this.title = title;
        this.description = description;
        this.priority = priority;
        this.startDate = startDate;
        this.dueDate = dueDate;
        this.status = TaskStatus.TODO;   // 새 작업은 항상 할 일
    }

    public void update(String title, String description, TaskPriority priority,
                       LocalDate startDate, LocalDate dueDate) {
        this.title = title;
        this.description = description;
        this.priority = priority;
        this.startDate = startDate;
        this.dueDate = dueDate;
    }

    public void changeStatus(TaskStatus status) {
        this.status = status;
    }
}