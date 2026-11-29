package com.donelog.domain.part;

import com.donelog.TestcontainersConfiguration;
import com.donelog.domain.member.Member;
import com.donelog.domain.member.MemberRepository;
import com.donelog.domain.part.dto.PartRequest;
import com.donelog.domain.part.dto.PartResponse;
import com.donelog.domain.part.dto.PartStatusRequest;
import com.donelog.domain.project.ProjectService;
import com.donelog.domain.project.dto.ProjectCreateRequest;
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
class PartServiceTest {

    @Autowired
    private PartService partService;
    @Autowired
    private PartRepository partRepository;
    @Autowired
    private ProjectService projectService;
    @Autowired
    private MemberRepository memberRepository;

    @Test
    @DisplayName("파트를 만들면 진행 중 상태이고, 목록에 만든 순서대로 나온다")
    void createAndList() {
        Long ownerId = createMember("owner@test.com");
        Long projectId = createProject(ownerId);

        partService.create(ownerId, projectId, new PartRequest("서버"));
        partService.create(ownerId, projectId, new PartRequest("클라이언트"));

        List<PartResponse> parts = partService.getParts(ownerId, projectId);
        assertThat(parts).extracting(PartResponse::name).containsExactly("서버", "클라이언트");
        assertThat(parts).allMatch(p -> p.status() == PartStatus.IN_PROGRESS);
    }

    @Test
    @DisplayName("남의 프로젝트에 파트를 만들면 FORBIDDEN 에러가 난다")
    void create_forbidden() {
        Long ownerId = createMember("owner@test.com");
        Long otherId = createMember("other@test.com");
        Long projectId = createProject(ownerId);

        assertBusinessError(() -> partService.create(otherId, projectId, new PartRequest("몰래")),
                ErrorCode.FORBIDDEN);
    }

    @Test
    @DisplayName("남의 파트 이름을 바꾸면 FORBIDDEN 에러가 난다")
    void rename_forbidden() {
        Long ownerId = createMember("owner@test.com");
        Long otherId = createMember("other@test.com");
        Long partId = partService.create(ownerId, createProject(ownerId), new PartRequest("서버")).id();

        assertBusinessError(() -> partService.rename(otherId, partId, new PartRequest("바꿈")),
                ErrorCode.FORBIDDEN);
    }

    @Test
    @DisplayName("없는 파트를 수정하면 PART_NOT_FOUND 에러가 난다")
    void rename_notFound() {
        Long ownerId = createMember("owner@test.com");

        assertBusinessError(() -> partService.rename(ownerId, 999_999L, new PartRequest("바꿈")),
                ErrorCode.PART_NOT_FOUND);
    }

    @Test
    @DisplayName("파트를 완료 처리하면 상태가 COMPLETED가 된다")
    void changeStatus() {
        Long ownerId = createMember("owner@test.com");
        Long partId = partService.create(ownerId, createProject(ownerId), new PartRequest("서버")).id();

        PartResponse result = partService.changeStatus(ownerId, partId,
                new PartStatusRequest(PartStatus.COMPLETED));

        assertThat(result.status()).isEqualTo(PartStatus.COMPLETED);
    }

    @Test
    @DisplayName("프로젝트를 삭제하면 그 프로젝트의 파트도 함께 삭제된다")
    void deleteProject_removesParts() {
        Long ownerId = createMember("owner@test.com");
        Long projectId = createProject(ownerId);
        partService.create(ownerId, projectId, new PartRequest("서버"));

        projectService.delete(ownerId, projectId);

        assertThat(partRepository.findByProjectIdOrderByIdAsc(projectId)).isEmpty();
    }

    // ===== 테스트 준비용 도우미 =====

    private Long createMember(String email) {
        return memberRepository.save(Member.builder()
                .email(email).password("encoded-password").name("테스터").build()).getId();
    }

    private Long createProject(Long ownerId) {
        return projectService.create(ownerId, new ProjectCreateRequest("테스트 프로젝트", null, null,
                LocalDate.of(2026, 11, 1), LocalDate.of(2026, 12, 31))).id();
    }

    private void assertBusinessError(ThrowingCallable action, ErrorCode expected) {
        assertThatThrownBy(action)
                .isInstanceOfSatisfying(BusinessException.class,
                        e -> assertThat(e.getErrorCode()).isEqualTo(expected));
    }
}