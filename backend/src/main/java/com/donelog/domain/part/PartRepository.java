package com.donelog.domain.part;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PartRepository extends JpaRepository<Part, Long> {

    // 이 프로젝트의 파트를 만든 순서대로
    List<Part> findByProjectIdOrderByIdAsc(Long projectId);

    // 프로젝트 삭제 전에 파트부터 지우기
    void deleteByProjectId(Long projectId);
}