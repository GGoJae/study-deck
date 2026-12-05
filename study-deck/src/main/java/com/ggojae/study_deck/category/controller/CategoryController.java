package com.ggojae.study_deck.category.controller;

import com.ggojae.study_deck.category.service.CategoryService;
import com.ggojae.study_deck.category.service.dto.CategoryResponse;
import com.ggojae.study_deck.category.service.dto.CreateCategoryRequest;
import com.ggojae.study_deck.category.service.dto.UpdateCategoryRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService service;

    @GetMapping
    public ResponseEntity<Page<CategoryResponse>> readAllCategories(Pageable pageable) {
        Page<CategoryResponse> categoryResponses = service.readAllCategories(pageable);

        return ResponseEntity.ok(categoryResponses);
    }


    @GetMapping("/{categoryId}")
    public ResponseEntity<CategoryResponse> readCategory(
            @PathVariable("categoryId") long categoryId
    ) {
        CategoryResponse categoryResponse = service.readCategory(categoryId);

        return ResponseEntity.ok(categoryResponse);
    }


    @PostMapping
    public ResponseEntity<Long> createCategory(
            @Validated @RequestBody CreateCategoryRequest request
    ) {
        Long categoryId = service.createCategory(request.name());

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequestUri()
                .path("/{categoryId}")
                .buildAndExpand(categoryId)
                .toUri();

        return ResponseEntity.created(location)
                .body(categoryId);
    }


    @PatchMapping("/{categoryId}")
    public ResponseEntity<Void> updateCategory(
            @PathVariable long categoryId,
            @Validated @RequestBody UpdateCategoryRequest request
    ) {
        service.updateCategory(categoryId, request.name());

        return ResponseEntity.noContent()
                .build();
    }


    @DeleteMapping("/{categoryId}")
    public ResponseEntity<Void> deleteCategory(
            @PathVariable long categoryId
    ) {
        service.deleteCategory(categoryId);

        return ResponseEntity.noContent()
                .build();
    }

}
