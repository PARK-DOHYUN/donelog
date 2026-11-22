package com.donelog.domain.project;

import com.donelog.domain.project.dto.ProjectCreateRequest;
import com.donelog.domain.project.dto.ProjectResponse;
import com.donelog.global.security.MemberPrincipal;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/projects")
@RequiredArgsConstructor
public class ProjectController {

    private final ProjectService projectService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProjectResponse create(@AuthenticationPrincipal MemberPrincipal principal,
                                  @Valid @RequestBody ProjectCreateRequest request) {
        return projectService.create(principal.getId(), request);
    }

    @GetMapping
    public List<ProjectResponse> getMyProjects(@AuthenticationPrincipal MemberPrincipal principal) {
        return projectService.getMyProjects(principal.getId());
    }
}