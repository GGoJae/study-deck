package com.ggojae.study_deck.subcategory.service.dto;

import com.ggojae.study_deck.subcategory.domain.entity.Subcategory;

public record SubcategoryResponse(
        Long id,
        String name,
        Long categoryId
        ) {

    public static SubcategoryResponse from(Subcategory subcategory) {
        return new SubcategoryResponse(subcategory.getId(), subcategory.getName(), subcategory.getCategory().getId());
    }
}
