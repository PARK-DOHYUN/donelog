package com.donelog.domain.part;

import com.donelog.domain.checklist.ChecklistItemRepository;
import com.donelog.domain.part.dto.PartRequest;
import com.donelog.domain.part.dto.PartResponse;
import com.donelog.domain.part.dto.PartStatusRequest;
import com.donelog.domain.project.Project;
import com.donelog.domain.project.ProjectAccessChecker;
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
public class PartService {

    private final PartRepository partRepository;
    private final TaskRepository taskRepository;
    private final ChecklistItemRepository checklistItemRepository;
    private final ProjectAccessChecker projectAccessChecker;

    @Transactional
    public PartResponse create(Long memberId, Long projectId, PartRequest request) {
        Project project = projectAccessChecker.check(memberId, projectId);
        Part part = partRepository.save(Part.builder()
                .project(project)
                .name(request.name())
                .build());
        return PartResponse.from(part);
    }

    public List<PartResponse> getParts(Long memberId, Long projectId) {
        projectAccessChecker.check(memberId, projectId);
        return partRepository.findByProjectIdOrderByIdAsc(projectId).stream()
                .map(PartResponse::from)
                .toList();
    }

    @Transactional
    public PartResponse rename(Long memberId, Long partId, PartRequest request) {
        Part part = findPartWithAccess(memberId, partId);
        part.rename(request.name());
        return PartResponse.from(part);
    }

    @Transactional
    public PartResponse changeStatus(Long memberId, Long partId, PartStatusRequest request) {
        Part part = findPartWithAccess(memberId, partId);
        part.changeStatus(request.status());
        return PartResponse.from(part);
    }

    @Transactional
    public void delete(Long memberId, Long partId) {
        Part part = findPartWithAccess(memberId, partId);
        checklistItemRepository.deleteByTaskPartId(partId);   // 손자: 체크리스트
        taskRepository.deleteByPartId(partId);                // 자식: 작업
        partRepository.delete(part);                          // 부모: 파트
    }

    // 파트가 있고 → 그 파트의 프로젝트 멤버인지 확인
    private Part findPartWithAccess(Long memberId, Long partId) {
        Part part = partRepository.findById(partId)
                .orElseThrow(() -> new BusinessException(ErrorCode.PART_NOT_FOUND));
        projectAccessChecker.check(memberId, part.getProject().getId());
        return part;
    }
}