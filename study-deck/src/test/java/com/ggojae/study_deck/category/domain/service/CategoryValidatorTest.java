package com.ggojae.study_deck.category.domain.service;

import com.ggojae.study_deck.category.repository.CategoryRepository;
import com.ggojae.study_deck.global.exception.StudyDeckException;
import com.ggojae.study_deck.subcategory.repository.SubcategoryRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static com.ggojae.study_deck.category.exception.CategoryErrorCode.CATEGORY_HAS_SUBCATEGORIES;
import static com.ggojae.study_deck.category.exception.CategoryErrorCode.CATEGORY_NAME_DUPLICATED;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;

@ExtendWith(MockitoExtension.class)
class CategoryValidatorTest {

    @Mock
    CategoryRepository categoryRepository;

    @Mock
    SubcategoryRepository subcategoryRepository;

    @InjectMocks
    CategoryValidator categoryValidator;


    @Test
    @DisplayName("생성시에 같은 이름의 카테고리가 이미 있으면 CATEGORY_NAME_DUPLICATED 오류로 거부한다.")
    void rejectsDuplicateNameOnCreate() {
        // given
        String name = "Java";
        given(categoryRepository.existsByName(name)).willReturn(true);

        // when
        StudyDeckException ex = Assertions.assertThrows(
                StudyDeckException.class,
                () -> categoryValidator.validateUniqueName(name)
        );

        // then
        assertThat(ex.getErrorCode()).isEqualTo(CATEGORY_NAME_DUPLICATED);
        assertThat(ex.getMessage()).isEqualTo(CATEGORY_NAME_DUPLICATED.message());
    }

    @Test
    @DisplayName("생성시에 같은 이름의 카테고리가 없다면 통과한다.")
    void acceptsUniqueNameOnCreate() {
        // given
        String name = "Java";
        given(categoryRepository.existsByName(name)).willReturn(false);

        // when & then
        Assertions.assertDoesNotThrow(
                () -> categoryValidator.validateUniqueName(name)
        );
    }

    @Test
    @DisplayName("수정시에 같은 이름을 사용하는 다른 카테고리가 있다면 CATEGORY_NAME_DUPLICATED 오류로 거부한다.")
    void rejectsDuplicateNameOnUpdate() {
        // given
        long categoryId = 1L;
        String name = "Java";
        given(categoryRepository.existsByNameAndIdNot(name, categoryId)).willReturn(true);

        // when
        StudyDeckException ex = Assertions.assertThrows(
                StudyDeckException.class,
                () -> categoryValidator.validateUniqueName(categoryId, name)
        );

        // then
        assertThat(ex.getErrorCode()).isEqualTo(CATEGORY_NAME_DUPLICATED);
        assertThat(ex.getMessage()).isEqualTo(CATEGORY_NAME_DUPLICATED.message());
    }

    @Test
    @DisplayName("수정시 같은 이름을 사용하는 다른 카테고리가 없다면 통과한다.")
    void acceptsUniqueNameOnUpdate() {
        // given
        long categoryId = 1L;
        String name = "Java";
        given(categoryRepository.existsByNameAndIdNot(name, categoryId)).willReturn(false);

        // when & then
        Assertions.assertDoesNotThrow(
                () -> categoryValidator.validateUniqueName(categoryId, name)
        );
    }

    @Test
    @DisplayName("삭제시 하위 서브카테고리가 존재하면 CATEGORY_HAS_SUBCATEGORIES 예외로 실패한다.")
    void rejectsDeleteIfCategoryHasSubcategories() {
        // given
        long categoryId = 1L;
        given(subcategoryRepository.existsByCategoryId(categoryId)).willReturn(true);

        // when
        StudyDeckException ex = Assertions.assertThrows(
                StudyDeckException.class,
                () -> categoryValidator.validateDelete(categoryId)
        );

        // then
        assertThat(ex.getErrorCode()).isEqualTo(CATEGORY_HAS_SUBCATEGORIES);
        assertThat(ex.getMessage()).isEqualTo(CATEGORY_HAS_SUBCATEGORIES.message());
    }

    @Test
    @DisplayName("삭제시 하위 서브카테고리가 존재하지 않으면 통과한다.")
    void allowsDeletionWhenNoSubcategoriesExist() {
        // given
        long categoryId = 1L;
        given(subcategoryRepository.existsByCategoryId(categoryId)).willReturn(false);

        // when & then
        Assertions.assertDoesNotThrow(
                () -> categoryValidator.validateDelete(categoryId)
        );
    }
}