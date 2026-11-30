package com.donelog.domain.checklist;

import com.donelog.domain.checklist.dto.ChecklistItemCreateRequest;
import com.donelog.domain.checklist.dto.ChecklistItemResponse;
import com.donelog.domain.checklist.dto.ChecklistItemUpdateRequest;
import com.donelog.domain.project.ProjectAccessChecker;
import com.donelog.domain.task.Task;
import com.donelog.domain.task.TaskRepository;
import com.donelog.global.exception.BusinessException;
import com.donelog.global.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ChecklistService {

    private final ChecklistItemRepository checklistItemRepository;
    private final TaskRepository taskRepository;
    private final ProjectAccessChecker projectAccessChecker;

    @Transactional
    public ChecklistItemResponse add(Long memberId, Long taskId, ChecklistItemCreateRequest request) {
        Task task = findTaskWithAccess(memberId, taskId);
        int nextOrder = checklistItemRepository.findMaxSortOrder(taskId) + 1;   // 맨 아래에 붙이기

        ChecklistItem item = checklistItemRepository.save(ChecklistItem.builder()
                .task(task)
                .content(request.content())
                .sortOrder(nextOrder)
                .build());
        return ChecklistItemResponse.from(item);
    }

    public List<ChecklistItemResponse> getItems(Long memberId, Long taskId) {
        findTaskWithAccess(memberId, taskId);
        return checklistItemRepository.findByTaskIdOrderBySortOrderAsc(taskId).stream()
                .map(ChecklistItemResponse::from)
                .toList();
    }

    @Transactional
    public ChecklistItemResponse update(Long memberId, Long itemId, ChecklistItemUpdateRequest request) {
        ChecklistItem item = findItemWithAccess(memberId, itemId);

        if (request.content() != null) {            // 내용을 보냈으면
            if (request.content().isBlank()) {      // 빈칸은 안 돼요
                throw new BusinessException(ErrorCode.INVALID_INPUT);
            }
            item.changeContent(request.content());
        }
        if (request.done() != null) {               // 체크를 보냈으면
            item.check(request.done());
        }
        return ChecklistItemResponse.from(item);
    }

    @Transactional
    public void delete(Long memberId, Long itemId) {
        ChecklistItem item = findItemWithAccess(memberId, itemId);
        checklistItemRepository.delete(item);
    }

    // 작업이 있고 → 작업 → 파트 → 프로젝트의 멤버인지
    private Task findTaskWithAccess(Long memberId, Long taskId) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new BusinessException(ErrorCode.TASK_NOT_FOUND));
        projectAccessChecker.check(memberId, task.getPart().getProject().getId());
        return task;
    }

    // 항목이 있고 → 항목 → 작업 → 파트 → 프로젝트의 멤버인지
    private ChecklistItem findItemWithAccess(Long memberId, Long itemId) {
        ChecklistItem item = checklistItemRepository.findById(itemId)
                .orElseThrow(() -> new BusinessException(ErrorCode.CHECKLIST_ITEM_NOT_FOUND));
        projectAccessChecker.check(memberId, item.getTask().getPart().getProject().getId());
        return item;
    }
}