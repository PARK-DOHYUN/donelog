package com.donelog.domain.project;

import com.donelog.domain.checklist.ChecklistItemRepository;
import com.donelog.domain.task.TaskRepository;
import com.donelog.domain.member.Member;
import com.donelog.domain.member.MemberRepository;
import com.donelog.domain.part.PartRepository;
import com.donelog.domain.project.dto.ProjectCreateRequest;
import com.donelog.domain.project.dto.ProjectResponse;
import com.donelog.domain.project.dto.ProjectStatusRequest;
import com.donelog.domain.project.dto.ProjectUpdateRequest;
import com.donelog.global.exception.BusinessException;
import com.donelog.global.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final ProjectMemberRepository projectMemberRepository;
    private final MemberRepository memberRepository;
    private final PartRepository partRepository;
    private final TaskRepository taskRepository;
    private final ChecklistItemRepository checklistItemRepository;
    private final ProjectAccessChecker projectAccessChecker;

    @Transactional
    public ProjectResponse create(Long memberId, ProjectCreateRequest request) {
        validateDateRange(request.startDate(), request.endDate());

        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND));

        Project project = projectRepository.save(Project.builder()
                .name(request.name())
                .description(request.description())
                .goal(request.goal())
                .startDate(request.startDate())
                .endDate(request.endDate())
                .build());

        // 만든 사람을 OWNER로 연결
        projectMemberRepository.save(ProjectMember.builder()
                .project(project)
                .member(member)
                .role(ProjectRole.OWNER)
                .build());

        return ProjectResponse.from(project);
    }

    public List<ProjectResponse> getMyProjects(Long memberId) {
        return projectMemberRepository.findProjectsByMemberId(memberId).stream()
                .map(ProjectResponse::from)
                .toList();
    }

    public ProjectResponse getProject(Long memberId, Long projectId) {
        Project project = projectAccessChecker.check(memberId, projectId);
        return ProjectResponse.from(project);
    }

    @Transactional
    public ProjectResponse update(Long memberId, Long projectId, ProjectUpdateRequest request) {
        Project project = projectAccessChecker.check(memberId, projectId);
        validateDateRange(request.startDate(), request.endDate());

        project.update(request.name(), request.description(), request.goal(),
                request.startDate(), request.endDate());

        return ProjectResponse.from(project);   // save() 안 불러도 DB에 반영됨 (변경 감지)
    }

    @Transactional
    public ProjectResponse changeStatus(Long memberId, Long projectId, ProjectStatusRequest request) {
        Project project = projectAccessChecker.check(memberId, projectId);
        project.changeStatus(request.status());
        return ProjectResponse.from(project);
    }

    @Transactional
    public void delete(Long memberId, Long projectId) {
        Project project = projectAccessChecker.check(memberId, projectId);
        checklistItemRepository.deleteByTaskPartProjectId(projectId);   // 증손자: 체크리스트
        taskRepository.deleteByPartProjectId(projectId);                // 손자: 작업
        partRepository.deleteByProjectId(projectId);                    // 자식 1: 파트
        projectMemberRepository.deleteByProjectId(projectId);           // 자식 2: 연결표
        projectRepository.delete(project);                              // 부모: 프로젝트
    }

    private void validateDateRange(LocalDate startDate, LocalDate endDate) {
        if (endDate.isBefore(startDate)) {
            throw new BusinessException(ErrorCode.INVALID_DATE_RANGE);
        }
    }
}