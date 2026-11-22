package com.donelog.domain.project;

import com.donelog.domain.member.Member;
import com.donelog.domain.member.MemberRepository;
import com.donelog.domain.project.dto.ProjectCreateRequest;
import com.donelog.domain.project.dto.ProjectResponse;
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

    private void validateDateRange(LocalDate startDate, LocalDate endDate) {
        if (endDate.isBefore(startDate)) {
            throw new BusinessException(ErrorCode.INVALID_DATE_RANGE);
        }
    }
}