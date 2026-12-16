package com.ggojae.study_deck.subcategory.service;

import com.ggojae.study_deck.category.domain.entity.Category;
import com.ggojae.study_deck.category.exception.CategoryErrorCode;
import com.ggojae.study_deck.category.repository.CategoryRepository;
import com.ggojae.study_deck.global.exception.StudyDeckException;
import com.ggojae.study_deck.subcategory.domain.entity.Subcategory;
import com.ggojae.study_deck.subcategory.domain.service.SubcategoryValidator;
import com.ggojae.study_deck.subcategory.exception.SubcategoryErrorCode;
import com.ggojae.study_deck.subcategory.repository.SubcategoryRepository;
import com.ggojae.study_deck.subcategory.service.dto.SubcategoryResponse;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class SubcategoryService {

    private final SubcategoryValidator validator;
    private final SubcategoryRepository repository;
    private final CategoryRepository categoryRepository;

    @Transactional
    public Long createSubcategory(long categoryId, String name) {
        Category parent = findCategoryOrThrow(categoryId);
        Subcategory subcategory = Subcategory.create(parent, name);

        validator.validateUniqueName(categoryId, name);

        return repository.save(subcategory).getId();
    }


    public SubcategoryResponse readSubcategory(long subcategoryId) {
        Subcategory subcategory = findSubcategoryOrThrow(subcategoryId);

        return SubcategoryResponse.from(subcategory);
    }


    public Page<SubcategoryResponse> readSubcategoriesByCategory(long categoryId, Pageable pageable) {
        findCategoryOrThrow(categoryId);

        return repository.findByCategoryId(categoryId, pageable)
                .map(SubcategoryResponse::from);
    }


    @Transactional
    public void renameSubcategory(long subcategoryId, String newName) {
        Subcategory subcategory = findSubcategoryOrThrow(subcategoryId);
        Long categoryId = subcategory.getCategory().getId();

        validator.validateUniqueName(categoryId, newName, subcategoryId);

        subcategory.rename(newName);
    }


    @Transactional
    public void moveToCategory(long subcategoryId, long targetCategoryId) {
        Subcategory subcategory = findSubcategoryOrThrow(subcategoryId);
        Category targetCategory = findCategoryOrThrow(targetCategoryId);

        validator.validateUniqueName(targetCategoryId, subcategory.getName(), subcategoryId);

        subcategory.moveTo(targetCategory);
    }


    @Transactional
    public void deleteSubcategory(long subcategoryId) {
        Subcategory subcategory = findSubcategoryOrThrow(subcategoryId);

        validator.validateDelete(subcategoryId);

        repository.delete(subcategory);
    }


    private @NonNull Subcategory findSubcategoryOrThrow(long id) {
        return repository.findById(id)
                .orElseThrow(() -> new StudyDeckException(SubcategoryErrorCode.SUBCATEGORY_NOT_FOUND));
    }

    private @NonNull Category findCategoryOrThrow(long categoryId) {
        return categoryRepository.findById(categoryId)
                .orElseThrow(() -> new StudyDeckException(CategoryErrorCode.CATEGORY_NOT_FOUND));
    }

}
