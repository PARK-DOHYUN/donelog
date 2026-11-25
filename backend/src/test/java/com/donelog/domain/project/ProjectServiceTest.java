package com.donelog.domain.project;

import com.donelog.TestcontainersConfiguration;
import com.donelog.domain.member.Member;
import com.donelog.domain.member.MemberRepository;
import com.donelog.domain.project.dto.ProjectCreateRequest;
import com.donelog.domain.project.dto.ProjectResponse;
import com.donelog.domain.project.dto.ProjectUpdateRequest;
import com.donelog.global.exception.BusinessException;
import com.donelog.global.exception.ErrorCode;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
@Transactional
class ProjectServiceTest {

    @Autowired
    private ProjectService projectService;
    @Autowired
    private ProjectRepository projectRepository;
    @Autowired
    private ProjectMemberRepository projectMemberRepository;
    @Autowired
    private MemberRepository memberRepository;

    // ===== 생성·목록 =====

    @Test
    @DisplayName("프로젝트를 만들면 진행 중 상태이고, 만든 사람이 멤버로 연결된다")
    void create() {
        Long ownerId = createMember("owner@test.com");

        ProjectResponse response = projectService.create(ownerId, createRequest());

        assertThat(response.status()).isEqualTo(ProjectStatus.IN_PROGRESS);
        assertThat(projectMemberRepository.existsByProjectIdAndMemberId(response.id(), ownerId)).isTrue();
    }

    @Test
    @DisplayName("마감일이 시작일보다 빠르면 INVALID_DATE_RANGE 에러가 난다")
    void create_invalidDateRange() {
        Long ownerId = createMember("owner@test.com");
        ProjectCreateRequest request = new ProjectCreateRequest("프로젝트", null, null,
                LocalDate.of(2026, 12, 31), LocalDate.of(2026, 11, 1));   // 거꾸로

        assertBusinessError(() -> projectService.create(ownerId, request), ErrorCode.INVALID_DATE_RANGE);
    }

    @Test
    @DisplayName("내 프로젝트 목록에는 내가 멤버인 프로젝트만 나온다")
    void getMyProjects_onlyMine() {
        Long meId = createMember("me@test.com");
        Long otherId = createMember("other@test.com");
        projectService.create(meId, createRequest());
        projectService.create(otherId, createRequest());

        List<ProjectResponse> result = projectService.getMyProjects(meId);

        assertThat(result).hasSize(1);
    }

    // ===== 권한 검사 (핵심) =====

    @Test
    @DisplayName("없는 프로젝트를 조회하면 PROJECT_NOT_FOUND 에러가 난다")
    void getProject_notFound() {
        Long ownerId = createMember("owner@test.com");

        assertBusinessError(() -> projectService.getProject(ownerId, 999_999L), ErrorCode.PROJECT_NOT_FOUND);
    }

    @Test
    @DisplayName("남의 프로젝트를 조회하면 FORBIDDEN 에러가 난다")
    void getProject_forbidden() {
        Long ownerId = createMember("owner@test.com");
        Long otherId = createMember("other@test.com");
        Long projectId = projectService.create(ownerId, createRequest()).id();

        assertBusinessError(() -> projectService.getProject(otherId, projectId), ErrorCode.FORBIDDEN);
    }

    @Test
    @DisplayName("남의 프로젝트를 수정하면 FORBIDDEN 에러가 난다")
    void update_forbidden() {
        Long ownerId = createMember("owner@test.com");
        Long otherId = createMember("other@test.com");
        Long projectId = projectService.create(ownerId, createRequest()).id();
        ProjectUpdateRequest request = new ProjectUpdateRequest("몰래 바꾼 이름", null, null,
                LocalDate.of(2026, 11, 1), LocalDate.of(2026, 12, 31));

        assertBusinessError(() -> projectService.update(otherId, projectId, request), ErrorCode.FORBIDDEN);
    }

    @Test
    @DisplayName("남의 프로젝트를 삭제하면 FORBIDDEN 에러가 나고, 프로젝트는 그대로 남는다")
    void delete_forbidden() {
        Long ownerId = createMember("owner@test.com");
        Long otherId = createMember("other@test.com");
        Long projectId = projectService.create(ownerId, createRequest()).id();

        assertBusinessError(() -> projectService.delete(otherId, projectId), ErrorCode.FORBIDDEN);
        assertThat(projectRepository.existsById(projectId)).isTrue();   // 안 지워졌는지까지 확인
    }

    // ===== 테스트 준비용 도우미 =====

    private Long createMember(String email) {
        Member member = Member.builder()
                .email(email)
                .password("encoded-password")
                .name("테스터")
                .build();
        return memberRepository.save(member).getId();
    }

    private ProjectCreateRequest createRequest() {
        return new ProjectCreateRequest("테스트 프로젝트", null, null,
                LocalDate.of(2026, 11, 1), LocalDate.of(2026, 12, 31));
    }

    // "이 동작을 하면 이 ErrorCode의 BusinessException이 나야 한다"
    private void assertBusinessError(ThrowingCallable action, ErrorCode expected) {
        assertThatThrownBy(action)
                .isInstanceOfSatisfying(BusinessException.class,
                        e -> assertThat(e.getErrorCode()).isEqualTo(expected));
    }
}