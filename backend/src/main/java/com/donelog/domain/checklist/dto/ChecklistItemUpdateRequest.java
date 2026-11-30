// ChecklistItemUpdateRequest.java
package com.donelog.domain.checklist.dto;

import jakarta.validation.constraints.Size;

// PATCH: 보낸 칸만 바뀌어요. 안 보낸 칸은 null → 그대로 둠
public record ChecklistItemUpdateRequest(
        @Size(max = 200, message = "내용은 200자 이하로 입력해주세요.")
        String content,

        Boolean done
) {
}