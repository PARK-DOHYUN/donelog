// ChecklistItemResponse.java
package com.donelog.domain.checklist.dto;

import com.donelog.domain.checklist.ChecklistItem;

public record ChecklistItemResponse(Long id, String content, boolean done, int sortOrder) {

    public static ChecklistItemResponse from(ChecklistItem item) {
        return new ChecklistItemResponse(item.getId(), item.getContent(), item.isDone(), item.getSortOrder());
    }
}