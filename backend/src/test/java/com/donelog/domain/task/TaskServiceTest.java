package com.donelog.domain.task;

import com.donelog.TestcontainersConfiguration;
import com.donelog.domain.member.Member;
import com.donelog.domain.member.MemberRepository;
import com.donelog.domain.part.PartService;
import com.donelog.domain.part.dto.PartRequest;
import com.donelog.domain.project.ProjectService;
import com.donelog.domain.project.dto.ProjectCreateRequest;
import com.donelog.domain.task.dto.TaskRequest;
import com.donelog.domain.task.dto.TaskResponse;
import com.donelog.domain.task.dto.TaskStatusRequest;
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
class TaskServiceTest {

    @Autowired
    private TaskService taskService;
    @Autowired
    private TaskRepository taskRepository;
    @Autowired
    private PartService partService;
    @Autowired
    private ProjectService projectService;
    @Autowired
    private MemberRepository memberRepository;

    @Test
    @DisplayName("작업을 만들면 할 일 상태이고, 파트 이름이 함께 나온다")
    void create() {
        Long ownerId = createMember("owner@test.com");
        Long partId = createPart(ownerId, createProject(ownerId), "서버");

        TaskResponse task = taskService.create(ownerId, partId, request("로그인 API", TaskPriority.HIGH, null));

        assertThat(task.status()).isEqualTo(TaskStatus.TODO);
        assertThat(task.partName()).isEqualTo("서버");
    }

    @Test
    @DisplayName("마감일이 시작일보다 빠르면 TASK_INVALID_DATE_RANGE 에러가 난다")
    void create_invalidDateRange() {
        Long ownerId = createMember("owner@test.com");
        Long partId = createPart(ownerId, createProject(ownerId), "서버");
        TaskRequest request = new TaskRequest("거꾸로", null, TaskPriority.MEDIUM,
                LocalDate.of(2026, 12, 10), LocalDate.of(2026, 12, 1));

        assertBusinessError(() -> taskService.create(ownerId, partId, request), ErrorCode.TASK_INVALID_DATE_RANGE);
    }

    @Test
    @DisplayName("남의 파트에 작업을 만들면 FORBIDDEN 에러가 난다")
    void create_forbidden() {
        Long ownerId = createMember("owner@test.com");
        Long otherId = createMember("other@test.com");
        Long partId = createPart(ownerId, createProject(ownerId), "서버");

        assertBusinessError(() -> taskService.create(otherId, partId, request("몰래", TaskPriority.LOW, null)),
                ErrorCode.FORBIDDEN);
    }

    @Test
    @DisplayName("작업 목록은 우선순위 높은 순, 같으면 마감일 빠른 순, 마감일 없으면 맨 뒤")
    void getTasks_order() {
        Long ownerId = createMember("owner@test.com");
        Long projectId = createProject(ownerId);
        Long partId = createPart(ownerId, projectId, "서버");
        taskService.create(ownerId, partId, request("보통-마감없음", TaskPriority.MEDIUM, null));
        taskService.create(ownerId, partId, request("보통-12월20일", TaskPriority.MEDIUM, LocalDate.of(2026, 12, 20)));
        taskService.create(ownerId, partId, request("높음", TaskPriority.HIGH, LocalDate.of(2026, 12, 31)));
        taskService.create(ownerId, partId, request("보통-12월10일", TaskPriority.MEDIUM, LocalDate.of(2026, 12, 10)));

        List<TaskResponse> tasks = taskService.getTasks(ownerId, projectId);

        assertThat(tasks).extracting(TaskResponse::title)
                .containsExactly("높음", "보통-12월10일", "보통-12월20일", "보통-마감없음");
    }

    @Test
    @DisplayName("작업 상태를 완료로 바꾸면 DONE이 된다")
    void changeStatus() {
        Long ownerId = createMember("owner@test.com");
        Long partId = createPart(ownerId, createProject(ownerId), "서버");
        Long taskId = taskService.create(ownerId, partId, request("작업", TaskPriority.MEDIUM, null)).id();

        TaskResponse result = taskService.changeStatus(ownerId, taskId, new TaskStatusRequest(TaskStatus.DONE));

        assertThat(result.status()).isEqualTo(TaskStatus.DONE);
    }

    @Test
    @DisplayName("남의 작업을 수정하면 FORBIDDEN 에러가 난다")
    void update_forbidden() {
        Long ownerId = createMember("owner@test.com");
        Long otherId = createMember("other@test.com");
        Long partId = createPart(ownerId, createProject(ownerId), "서버");
        Long taskId = taskService.create(ownerId, partId, request("작업", TaskPriority.MEDIUM, null)).id();

        assertBusinessError(() -> taskService.update(otherId, taskId, request("바꿈", TaskPriority.HIGH, null)),
                ErrorCode.FORBIDDEN);
    }

    @Test
    @DisplayName("파트를 삭제하면 그 파트의 작업도 함께 삭제된다")
    void deletePart_removesTasks() {
        Long ownerId = createMember("owner@test.com");
        Long projectId = createProject(ownerId);
        Long partId = createPart(ownerId, projectId, "서버");
        taskService.create(ownerId, partId, request("작업", TaskPriority.MEDIUM, null));

        partService.delete(ownerId, partId);

        assertThat(taskRepository.findAllByProjectId(projectId)).isEmpty();
    }

    @Test
    @DisplayName("프로젝트를 삭제하면 작업까지 모두 삭제된다")
    void deleteProject_removesTasks() {
        Long ownerId = createMember("owner@test.com");
        Long projectId = createProject(ownerId);
        Long partId = createPart(ownerId, projectId, "서버");
        taskService.create(ownerId, partId, request("작업", TaskPriority.MEDIUM, null));

        projectService.delete(ownerId, projectId);

        assertThat(taskRepository.findAllByProjectId(projectId)).isEmpty();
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

    private Long createPart(Long ownerId, Long projectId, String name) {
        return partService.create(ownerId, projectId, new PartRequest(name)).id();
    }

    private TaskRequest request(String title, TaskPriority priority, LocalDate dueDate) {
        return new TaskRequest(title, null, priority, null, dueDate);
    }

    private void assertBusinessError(ThrowingCallable action, ErrorCode expected) {
        assertThatThrownBy(action)
                .isInstanceOfSatisfying(BusinessException.class,
                        e -> assertThat(e.getErrorCode()).isEqualTo(expected));
    }
}