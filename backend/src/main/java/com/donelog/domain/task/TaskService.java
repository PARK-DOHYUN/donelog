package com.donelog.domain.task;

import com.donelog.domain.checklist.ChecklistItemRepository;
import com.donelog.domain.part.Part;
import com.donelog.domain.part.PartRepository;
import com.donelog.domain.project.ProjectAccessChecker;
import com.donelog.domain.task.dto.TaskRequest;
import com.donelog.domain.task.dto.TaskResponse;
import com.donelog.domain.task.dto.TaskStatusRequest;
import com.donelog.global.exception.BusinessException;
import com.donelog.global.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TaskService {

    // 보드 정렬: 우선순위 높은 순 → 마감일 빠른 순(없으면 맨 뒤) → 만든 순
    private static final Comparator<Task> BOARD_ORDER = Comparator
            .comparing(Task::getPriority, Comparator.reverseOrder())
            .thenComparing(Task::getDueDate, Comparator.nullsLast(Comparator.naturalOrder()))
            .thenComparing(Task::getId);

    private final TaskRepository taskRepository;
    private final ChecklistItemRepository checklistItemRepository;
    private final PartRepository partRepository;
    private final ProjectAccessChecker projectAccessChecker;

    @Transactional
    public TaskResponse create(Long memberId, Long partId, TaskRequest request) {
        Part part = partRepository.findById(partId)
                .orElseThrow(() -> new BusinessException(ErrorCode.PART_NOT_FOUND));
        projectAccessChecker.check(memberId, part.getProject().getId());
        validateDateRange(request.startDate(), request.dueDate());

        Task task = taskRepository.save(Task.builder()
                .part(part)
                .title(request.title())
                .description(request.description())
                .priority(request.priority())
                .startDate(request.startDate())
                .dueDate(request.dueDate())
                .build());
        return TaskResponse.from(task);
    }

    public List<TaskResponse> getTasks(Long memberId, Long projectId) {
        projectAccessChecker.check(memberId, projectId);
        return taskRepository.findAllByProjectId(projectId).stream()
                .sorted(BOARD_ORDER)
                .map(TaskResponse::from)
                .toList();
    }

    public TaskResponse getTask(Long memberId, Long taskId) {
        return TaskResponse.from(findTaskWithAccess(memberId, taskId));
    }

    @Transactional
    public TaskResponse update(Long memberId, Long taskId, TaskRequest request) {
        Task task = findTaskWithAccess(memberId, taskId);
        validateDateRange(request.startDate(), request.dueDate());
        task.update(request.title(), request.description(), request.priority(),
                request.startDate(), request.dueDate());
        return TaskResponse.from(task);
    }

    @Transactional
    public TaskResponse changeStatus(Long memberId, Long taskId, TaskStatusRequest request) {
        Task task = findTaskWithAccess(memberId, taskId);
        task.changeStatus(request.status());
        return TaskResponse.from(task);
    }

    @Transactional
    public void delete(Long memberId, Long taskId) {
        Task task = findTaskWithAccess(memberId, taskId);
        checklistItemRepository.deleteByTaskId(taskId);   // 자식: 체크리스트
        taskRepository.delete(task);                      // 부모: 작업
    }

    // 작업이 있고 → 작업의 파트의 프로젝트 멤버인지 확인
    private Task findTaskWithAccess(Long memberId, Long taskId) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new BusinessException(ErrorCode.TASK_NOT_FOUND));
        projectAccessChecker.check(memberId, task.getPart().getProject().getId());
        return task;
    }

    // 둘 다 있을 때만 비교 (하나라도 비어 있으면 통과)
    private void validateDateRange(LocalDate startDate, LocalDate dueDate) {
        if (startDate != null && dueDate != null && dueDate.isBefore(startDate)) {
            throw new BusinessException(ErrorCode.TASK_INVALID_DATE_RANGE);
        }
    }
}