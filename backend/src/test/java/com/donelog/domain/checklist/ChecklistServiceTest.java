package com.donelog.domain.checklist;

import com.donelog.TestcontainersConfiguration;
import com.donelog.domain.checklist.dto.ChecklistItemCreateRequest;
import com.donelog.domain.checklist.dto.ChecklistItemResponse;
import com.donelog.domain.checklist.dto.ChecklistItemUpdateRequest;
import com.donelog.domain.member.Member;
import com.donelog.domain.member.MemberRepository;
import com.donelog.domain.part.PartService;
import com.donelog.domain.part.dto.PartRequest;
import com.donelog.domain.project.ProjectService;
import com.donelog.domain.project.dto.ProjectCreateRequest;
import com.donelog.domain.task.TaskPriority;
import com.donelog.domain.task.TaskService;
import com.donelog.domain.task.dto.TaskRequest;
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
class ChecklistServiceTest {

    @Autowired
    private ChecklistService checklistService;
    @Autowired
    private ChecklistItemRepository checklistItemRepository;
    @Autowired
    private TaskService taskService;
    @Autowired
    private PartService partService;
    @Autowired
    private ProjectService projectService;
    @Autowired
    private MemberRepository memberRepository;

    @Test
    @DisplayName("항목을 추가하면 미완료 상태로 맨 아래에 붙는다")
    void addAndList() {
        Long ownerId = createMember("owner@test.com");
        Long taskId = createTask(ownerId, createProject(ownerId));

        checklistService.add(ownerId, taskId, new ChecklistItemCreateRequest("DTO 만들기"));
        checklistService.add(ownerId, taskId, new ChecklistItemCreateRequest("테스트 쓰기"));

        List<ChecklistItemResponse> items = checklistService.getItems(ownerId, taskId);
        assertThat(items).extracting(ChecklistItemResponse::content).containsExactly("DTO 만들기", "테스트 쓰기");
        assertThat(items).extracting(ChecklistItemResponse::sortOrder).containsExactly(0, 1);
        assertThat(items).noneMatch(ChecklistItemResponse::done);
    }

    @Test
    @DisplayName("done만 보내면 체크만 바뀌고 내용은 그대로다")
    void update_checkOnly() {
        Long ownerId = createMember("owner@test.com");
        Long taskId = createTask(ownerId, createProject(ownerId));
        Long itemId = checklistService.add(ownerId, taskId, new ChecklistItemCreateRequest("DTO 만들기")).id();

        ChecklistItemResponse result = checklistService.update(ownerId, itemId,
                new ChecklistItemUpdateRequest(null, true));

        assertThat(result.done()).isTrue();
        assertThat(result.content()).isEqualTo("DTO 만들기");
    }

    @Test
    @DisplayName("내용을 빈칸으로 바꾸면 INVALID_INPUT 에러가 난다")
    void update_blankContent() {
        Long ownerId = createMember("owner@test.com");
        Long taskId = createTask(ownerId, createProject(ownerId));
        Long itemId = checklistService.add(ownerId, taskId, new ChecklistItemCreateRequest("DTO 만들기")).id();

        assertBusinessError(() -> checklistService.update(ownerId, itemId,
                new ChecklistItemUpdateRequest("   ", null)), ErrorCode.INVALID_INPUT);
    }

    @Test
    @DisplayName("남의 작업에 항목을 추가하면 FORBIDDEN 에러가 난다")
    void add_forbidden() {
        Long ownerId = createMember("owner@test.com");
        Long otherId = createMember("other@test.com");
        Long taskId = createTask(ownerId, createProject(ownerId));

        assertBusinessError(() -> checklistService.add(otherId, taskId, new ChecklistItemCreateRequest("몰래")),
                ErrorCode.FORBIDDEN);
    }

    @Test
    @DisplayName("남의 항목을 체크하면 FORBIDDEN 에러가 난다")
    void update_forbidden() {
        Long ownerId = createMember("owner@test.com");
        Long otherId = createMember("other@test.com");
        Long taskId = createTask(ownerId, createProject(ownerId));
        Long itemId = checklistService.add(ownerId, taskId, new ChecklistItemCreateRequest("DTO 만들기")).id();

        assertBusinessError(() -> checklistService.update(otherId, itemId,
                new ChecklistItemUpdateRequest(null, true)), ErrorCode.FORBIDDEN);
    }

    @Test
    @DisplayName("작업을 삭제하면 그 작업의 항목도 함께 삭제된다")
    void deleteTask_removesItems() {
        Long ownerId = createMember("owner@test.com");
        Long taskId = createTask(ownerId, createProject(ownerId));
        checklistService.add(ownerId, taskId, new ChecklistItemCreateRequest("DTO 만들기"));

        taskService.delete(ownerId, taskId);

        assertThat(checklistItemRepository.findByTaskIdOrderBySortOrderAsc(taskId)).isEmpty();
    }

    @Test
    @DisplayName("프로젝트를 삭제하면 체크리스트까지 모두 삭제된다")
    void deleteProject_removesItems() {
        Long ownerId = createMember("owner@test.com");
        Long projectId = createProject(ownerId);
        Long taskId = createTask(ownerId, projectId);
        checklistService.add(ownerId, taskId, new ChecklistItemCreateRequest("DTO 만들기"));

        projectService.delete(ownerId, projectId);

        assertThat(checklistItemRepository.findByTaskIdOrderBySortOrderAsc(taskId)).isEmpty();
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

    // 프로젝트 안에 파트 하나, 그 안에 작업 하나
    private Long createTask(Long ownerId, Long projectId) {
        Long partId = partService.create(ownerId, projectId, new PartRequest("서버")).id();
        return taskService.create(ownerId, partId,
                new TaskRequest("로그인 API", null, TaskPriority.MEDIUM, null, null)).id();
    }

    private void assertBusinessError(ThrowingCallable action, ErrorCode expected) {
        assertThatThrownBy(action)
                .isInstanceOfSatisfying(BusinessException.class,
                        e -> assertThat(e.getErrorCode()).isEqualTo(expected));
    }
}