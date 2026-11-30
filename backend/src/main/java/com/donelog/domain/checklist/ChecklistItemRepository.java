package com.donelog.domain.checklist;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ChecklistItemRepository extends JpaRepository<ChecklistItem, Long> {

    // 이 작업의 항목을 순서대로
    List<ChecklistItem> findByTaskIdOrderBySortOrderAsc(Long taskId);

    // 이 작업의 마지막 순서 번호 (항목이 없으면 -1 → 새 항목은 0번)
    @Query("select coalesce(max(c.sortOrder), -1) from ChecklistItem c where c.task.id = :taskId")
    int findMaxSortOrder(@Param("taskId") Long taskId);

    // 삭제 순서용: 작업 / 파트 / 프로젝트 단위로 지우기
    void deleteByTaskId(Long taskId);

    void deleteByTaskPartId(Long partId);

    void deleteByTaskPartProjectId(Long projectId);
}