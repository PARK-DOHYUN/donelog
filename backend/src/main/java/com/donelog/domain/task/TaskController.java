package com.donelog.domain.task;

import com.donelog.domain.task.dto.TaskRequest;
import com.donelog.domain.task.dto.TaskResponse;
import com.donelog.domain.task.dto.TaskStatusRequest;
import com.donelog.global.security.MemberPrincipal;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class TaskController {

    private final TaskService taskService;

    @PostMapping("/parts/{partId}/tasks")
    @ResponseStatus(HttpStatus.CREATED)
    public TaskResponse create(@AuthenticationPrincipal MemberPrincipal principal,
                               @PathVariable Long partId,
                               @Valid @RequestBody TaskRequest request) {
        return taskService.create(principal.getId(), partId, request);
    }

    @GetMapping("/projects/{projectId}/tasks")
    public List<TaskResponse> getTasks(@AuthenticationPrincipal MemberPrincipal principal,
                                       @PathVariable Long projectId) {
        return taskService.getTasks(principal.getId(), projectId);
    }

    @GetMapping("/tasks/{taskId}")
    public TaskResponse getTask(@AuthenticationPrincipal MemberPrincipal principal,
                                @PathVariable Long taskId) {
        return taskService.getTask(principal.getId(), taskId);
    }

    @PutMapping("/tasks/{taskId}")
    public TaskResponse update(@AuthenticationPrincipal MemberPrincipal principal,
                               @PathVariable Long taskId,
                               @Valid @RequestBody TaskRequest request) {
        return taskService.update(principal.getId(), taskId, request);
    }

    @PatchMapping("/tasks/{taskId}/status")
    public TaskResponse changeStatus(@AuthenticationPrincipal MemberPrincipal principal,
                                     @PathVariable Long taskId,
                                     @Valid @RequestBody TaskStatusRequest request) {
        return taskService.changeStatus(principal.getId(), taskId, request);
    }

    @DeleteMapping("/tasks/{taskId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@AuthenticationPrincipal MemberPrincipal principal,
                       @PathVariable Long taskId) {
        taskService.delete(principal.getId(), taskId);
    }
}