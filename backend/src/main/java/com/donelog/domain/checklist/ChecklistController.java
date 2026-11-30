package com.donelog.domain.checklist;

import com.donelog.domain.checklist.dto.ChecklistItemCreateRequest;
import com.donelog.domain.checklist.dto.ChecklistItemResponse;
import com.donelog.domain.checklist.dto.ChecklistItemUpdateRequest;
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
public class ChecklistController {

    private final ChecklistService checklistService;

    @PostMapping("/tasks/{taskId}/checklist-items")
    @ResponseStatus(HttpStatus.CREATED)
    public ChecklistItemResponse add(@AuthenticationPrincipal MemberPrincipal principal,
                                     @PathVariable Long taskId,
                                     @Valid @RequestBody ChecklistItemCreateRequest request) {
        return checklistService.add(principal.getId(), taskId, request);
    }

    @GetMapping("/tasks/{taskId}/checklist-items")
    public List<ChecklistItemResponse> getItems(@AuthenticationPrincipal MemberPrincipal principal,
                                                @PathVariable Long taskId) {
        return checklistService.getItems(principal.getId(), taskId);
    }

    @PatchMapping("/checklist-items/{itemId}")
    public ChecklistItemResponse update(@AuthenticationPrincipal MemberPrincipal principal,
                                        @PathVariable Long itemId,
                                        @Valid @RequestBody ChecklistItemUpdateRequest request) {
        return checklistService.update(principal.getId(), itemId, request);
    }

    @DeleteMapping("/checklist-items/{itemId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@AuthenticationPrincipal MemberPrincipal principal,
                       @PathVariable Long itemId) {
        checklistService.delete(principal.getId(), itemId);
    }
}