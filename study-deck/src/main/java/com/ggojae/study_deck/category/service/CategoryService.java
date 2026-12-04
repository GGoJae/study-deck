package com.ggojae.study_deck.category.service;

import com.ggojae.study_deck.category.domain.entity.Category;
import com.ggojae.study_deck.category.domain.service.CategoryValidator;
import com.ggojae.study_deck.category.repository.CategoryRepository;
import com.ggojae.study_deck.category.service.dto.CategoryResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryValidator validator;
    private final CategoryRepository repository;

    @Transactional
    public Long createCategory(String name) {
        Category category = Category.create(name);

        validator.validateUniqueName(name);

        return repository.save(category).getId();
    }


    public CategoryResponse readCategory(long id) {
        Category category = repository.findById(id).orElseThrow(
                () -> new IllegalArgumentException("해당 카테고리를 찾을 수 없습니다.")
        );

        return new CategoryResponse(category.getId(), category.getName());
    }


    public Page<CategoryResponse> readAllCategories(Pageable pageable) {
        Page<Category> categories = repository.findAll(pageable);

        return categories.map(c ->
                new CategoryResponse(c.getId(), c.getName())
        );
    }


    @Transactional
    public void updateCategory(long id, String name) {
        Category category = repository.findById(id)
                .orElseThrow(() ->
                    new IllegalArgumentException(
                            "해당 카테고리를 찾을 수 없습니다."
                    )
                );

        validator.validateUniqueName(id, name);

        category.updateName(name);

    }

}
