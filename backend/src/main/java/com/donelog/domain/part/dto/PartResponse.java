package com.donelog.domain.part.dto;

import com.donelog.domain.part.Part;
import com.donelog.domain.part.PartStatus;

public record PartResponse(Long id, String name, PartStatus status) {

    public static PartResponse from(Part part) {
        return new PartResponse(part.getId(), part.getName(), part.getStatus());
    }
}