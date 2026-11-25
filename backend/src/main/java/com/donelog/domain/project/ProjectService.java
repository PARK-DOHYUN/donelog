package com.donelog.domain.project;

import com.donelog.domain.member.Member;
import com.donelog.domain.member.MemberRepository;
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
        Project project = findProjectWithAccess(memberId, projectId);
        return ProjectResponse.from(project);
    }

    @Transactional
    public ProjectResponse update(Long memberId, Long projectId, ProjectUpdateRequest request) {
        Project project = findProjectWithAccess(memberId, projectId);
        validateDateRange(request.startDate(), request.endDate());

        project.update(request.name(), request.description(), request.goal(),
                request.startDate(), request.endDate());

        return ProjectResponse.from(project);   // save() 안 불러도 DB에 반영됨
    }

    @Transactional
    public ProjectResponse changeStatus(Long memberId, Long projectId, ProjectStatusRequest request) {
        Project project = findProjectWithAccess(memberId, projectId);   // 403 검사 재사용
        project.changeStatus(request.status());                         // 변경 감지로 저장
        return ProjectResponse.from(project);
    }

    @Transactional
    public void delete(Long memberId, Long projectId) {
        Project project = findProjectWithAccess(memberId, projectId);
        projectMemberRepository.deleteByProjectId(projectId);   // 자식(연결표) 먼저
        projectRepository.delete(project);                      // 부모(프로젝트) 나중
    }

    // 프로젝트가 있고, 내가 그 프로젝트 멤버인지 확인
    private Project findProjectWithAccess(Long memberId, Long projectId) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new BusinessException(ErrorCode.PROJECT_NOT_FOUND));

        if (!projectMemberRepository.existsByProjectIdAndMemberId(projectId, memberId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }
        return project;
    }

    private void validateDateRange(LocalDate startDate, LocalDate endDate) {
        if (endDate.isBefore(startDate)) {
            throw new BusinessException(ErrorCode.INVALID_DATE_RANGE);
        }
    }
}