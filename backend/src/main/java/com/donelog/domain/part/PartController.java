package com.donelog.domain.part;

import com.donelog.domain.part.dto.PartRequest;
import com.donelog.domain.part.dto.PartResponse;
import com.donelog.domain.part.dto.PartStatusRequest;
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
public class PartController {

    private final PartService partService;

    @PostMapping("/projects/{projectId}/parts")
    @ResponseStatus(HttpStatus.CREATED)
    public PartResponse create(@AuthenticationPrincipal MemberPrincipal principal,
                               @PathVariable Long projectId,
                               @Valid @RequestBody PartRequest request) {
        return partService.create(principal.getId(), projectId, request);
    }

    @GetMapping("/projects/{projectId}/parts")
    public List<PartResponse> getParts(@AuthenticationPrincipal MemberPrincipal principal,
                                       @PathVariable Long projectId) {
        return partService.getParts(principal.getId(), projectId);
    }

    @PutMapping("/parts/{partId}")
    public PartResponse rename(@AuthenticationPrincipal MemberPrincipal principal,
                               @PathVariable Long partId,
                               @Valid @RequestBody PartRequest request) {
        return partService.rename(principal.getId(), partId, request);
    }

    @PatchMapping("/parts/{partId}/status")
    public PartResponse changeStatus(@AuthenticationPrincipal MemberPrincipal principal,
                                     @PathVariable Long partId,
                                     @Valid @RequestBody PartStatusRequest request) {
        return partService.changeStatus(principal.getId(), partId, request);
    }

    @DeleteMapping("/parts/{partId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@AuthenticationPrincipal MemberPrincipal principal,
                       @PathVariable Long partId) {
        partService.delete(principal.getId(), partId);
    }
}