package com.ggojae.study_deck.subcategory.domain.service;

import com.ggojae.study_deck.card.repository.CardRepository;
import com.ggojae.study_deck.global.exception.StudyDeckException;
import com.ggojae.study_deck.subcategory.exception.SubcategoryErrorCode;
import com.ggojae.study_deck.subcategory.repository.SubcategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SubcategoryValidator {

    private final SubcategoryRepository repository;
    private final CardRepository cardRepository;

    public void validateUniqueName(long categoryId, String name) {
        if (repository.existsByCategoryIdAndName(categoryId, name)) {
            throw new StudyDeckException(SubcategoryErrorCode.SUBCATEGORY_NAME_DUPLICATED);
        }
    }

    public void validateUniqueName(long categoryId, String name, long excludedSubcategoryId) {
        if (repository.existsByCategoryIdAndNameAndIdNot(categoryId, name, excludedSubcategoryId)) {
            throw new StudyDeckException(SubcategoryErrorCode.SUBCATEGORY_NAME_DUPLICATED);
        }
    }


    public void validateDelete(long subcategoryId) {
        if (cardRepository.existsBySubcategoryId(subcategoryId)) {
            throw new StudyDeckException(SubcategoryErrorCode.SUBCATEGORY_HAS_CARDS);
        }
    }
}
