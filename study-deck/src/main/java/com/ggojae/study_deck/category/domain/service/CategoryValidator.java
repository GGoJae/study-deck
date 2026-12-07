package com.ggojae.study_deck.category.domain.service;

import com.ggojae.study_deck.category.exception.CategoryErrorCode;
import com.ggojae.study_deck.category.repository.CategoryRepository;
import com.ggojae.study_deck.global.exception.StudyDeckException;
import com.ggojae.study_deck.subcategory.repository.SubcategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CategoryValidator {

    private final CategoryRepository repository;
    private final SubcategoryRepository subcategoryRepository;

    public void validateUniqueName(String name) {
        if (repository.existsByName(name)) {
            throw new StudyDeckException(CategoryErrorCode.CATEGORY_NAME_DUPLICATED);
        }
    }

    public void validateUniqueName(long id, String name) {
        if (repository.existsByNameAndIdNot(name, id)) {
            throw new StudyDeckException(CategoryErrorCode.CATEGORY_NAME_DUPLICATED);
        }
    }

    public void validateDelete(long id) {
        if (subcategoryRepository.existsByCategoryId(id)) {
            throw new StudyDeckException(CategoryErrorCode.CATEGORY_HAS_SUBCATEGORIES);
        }
    }

}
