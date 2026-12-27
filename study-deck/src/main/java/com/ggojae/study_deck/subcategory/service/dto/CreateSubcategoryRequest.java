package com.ggojae.study_deck.subcategory.service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateSubcategoryRequest(
        @NotBlank
        @Size(max = 100)
        String name
) {
}
