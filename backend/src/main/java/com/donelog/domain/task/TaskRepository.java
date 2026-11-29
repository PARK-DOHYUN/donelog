package com.donelog.domain.task;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface TaskRepository extends JpaRepository<Task, Long> {

    // 프로젝트의 모든 작업 + 파트까지 한 번에 (join fetch → N+1 방지)
    @Query("select t from Task t join fetch t.part p where p.project.id = :projectId")
    List<Task> findAllByProjectId(@Param("projectId") Long projectId);

    // 파트 삭제 전에 그 파트의 작업부터
    void deleteByPartId(Long partId);

    // 프로젝트 삭제 전에 그 프로젝트의 작업부터 (part.project.id 로 찾기)
    void deleteByPartProjectId(Long projectId);
}