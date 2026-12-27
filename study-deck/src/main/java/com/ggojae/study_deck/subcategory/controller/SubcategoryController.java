package com.ggojae.study_deck.subcategory.controller;

import com.ggojae.study_deck.subcategory.service.SubcategoryService;
import com.ggojae.study_deck.subcategory.service.dto.CreateSubcategoryRequest;
import com.ggojae.study_deck.subcategory.service.dto.SubcategoryResponse;
import com.ggojae.study_deck.subcategory.service.dto.UpdateSubcategoryRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class SubcategoryController {

    private final SubcategoryService service;


    @GetMapping("/subcategories/{subcategoryId}")
    public ResponseEntity<SubcategoryResponse> readSubcategory(
            @PathVariable("subcategoryId") long subcategoryId
    ) {
        SubcategoryResponse subcategoryResponse = service.readSubcategory(subcategoryId);

        return ResponseEntity.ok(subcategoryResponse);
    }


    @GetMapping("/categories/{categoryId}/subcategories")
    public ResponseEntity<Page<SubcategoryResponse>> readSubcategoriesByCategory(
            @PathVariable("categoryId") long categoryId,
            Pageable pageable
    ) {
        var response = service.readSubcategoriesByCategory(categoryId, pageable);

        return ResponseEntity.ok(response);
    }


    @PostMapping("/categories/{categoryId}/subcategories")
    public ResponseEntity<Long> createSubcategory(
            @PathVariable("categoryId") long categoryId,
            @Validated @RequestBody CreateSubcategoryRequest request
    ) {
        Long subcategoryId = service.createSubcategory(categoryId, request.name());

        URI location = ServletUriComponentsBuilder
                .fromCurrentContextPath()
                .path("/api/subcategories/{subcategoryId}")
                .buildAndExpand(subcategoryId)
                .toUri();

        return ResponseEntity.created(location)
                .body(subcategoryId);
    }


    @PatchMapping("/subcategories/{subcategoryId}")
    public ResponseEntity<Void> renameSubcategory(
            @PathVariable("subcategoryId") long subcategoryId,
            @Validated @RequestBody UpdateSubcategoryRequest request
            ) {
        service.renameSubcategory(subcategoryId, request.name());

        return ResponseEntity.noContent()
                .build();
    }


    @DeleteMapping("/subcategories/{subcategoryId}")
    public ResponseEntity<Void> deleteSubcategory(
            @PathVariable("subcategoryId") long subcategoryId
    ) {
        service.deleteSubcategory(subcategoryId);

        return ResponseEntity.noContent()
                .build();
    }
}
