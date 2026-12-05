package com.ggojae.study_deck.category.domain.service;

import com.ggojae.study_deck.category.repository.CategoryRepository;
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
            throw new IllegalArgumentException("같은 이름을 가진 카테고리가 존재합니다.");
        }
    }

    public void validateUniqueName(long id, String name) {
        if (repository.existsByNameAndIdNot(name, id)) {
            throw new IllegalArgumentException("같은 이름을 가진 카테고리가 존재합니다.");
        }
    }

    public void validateDelete(long id) {
        if (subcategoryRepository.existsByCategoryId(id)) {
            throw new IllegalArgumentException("하위에 서브카테고리가 존재합니다.");
        }
    }

}
