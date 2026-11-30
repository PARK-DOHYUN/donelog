package com.donelog.domain.checklist;

import com.donelog.domain.task.Task;
import com.donelog.global.common.BaseTimeEntity;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ChecklistItem extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)   // 항목 여러 개 → 작업 하나
    @JoinColumn(name = "task_id")
    private Task task;

    @Column(nullable = false, length = 200)
    private String content;

    @Column(name = "is_done", nullable = false)
    private boolean done;          // 완료 체크 (기본 false)

    @Column(nullable = false)
    private int sortOrder;         // 목록 안의 순서 (0, 1, 2 …)

    @Builder
    private ChecklistItem(Task task, String content, int sortOrder) {
        this.task = task;
        this.content = content;
        this.sortOrder = sortOrder;
        this.done = false;         // 새 항목은 항상 미완료
    }

    public void changeContent(String content) {
        this.content = content;
    }

    public void check(boolean done) {
        this.done = done;
    }
}