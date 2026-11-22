package com.donelog.domain.project;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ProjectMemberRepository extends JpaRepository<ProjectMember, Long> {

    @Query("select p from ProjectMember pm join pm.project p " +
            "where pm.member.id = :memberId order by p.createdAt desc")
    List<Project> findProjectsByMemberId(@Param("memberId") Long memberId);
}