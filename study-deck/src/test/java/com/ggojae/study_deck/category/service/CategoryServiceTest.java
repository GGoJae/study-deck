package com.ggojae.study_deck.category.service;

import com.ggojae.study_deck.category.domain.entity.Category;
import com.ggojae.study_deck.category.domain.service.CategoryValidator;
import com.ggojae.study_deck.category.exception.CategoryErrorCode;
import com.ggojae.study_deck.category.repository.CategoryRepository;
import com.ggojae.study_deck.global.exception.StudyDeckException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static com.ggojae.study_deck.category.exception.CategoryErrorCode.CATEGORY_HAS_SUBCATEGORIES;
import static com.ggojae.study_deck.category.exception.CategoryErrorCode.CATEGORY_NAME_DUPLICATED;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.*;

@ExtendWith(MockitoExtension.class)
class CategoryServiceTest {

    @Mock
    CategoryValidator validator;

    @Mock
    CategoryRepository repository;

    @InjectMocks
    CategoryService service;


    @Test
    @DisplayName("이름이 중복되면 카테고리를 저장하지 않는다.")
    void doesNotSaveWhenNameIsDuplicated() {
        // given
        String name = "Java";
        willThrow(new StudyDeckException(CATEGORY_NAME_DUPLICATED))
                .given(validator).validateUniqueName(name);

        // when
        StudyDeckException ex = Assertions.assertThrows(
                StudyDeckException.class,
                () -> service.createCategory(name)
        );

        // then
        assertThat(ex.getErrorCode()).isEqualTo(CATEGORY_NAME_DUPLICATED);
        then(repository).should(never()).save(any());
    }

    @Test
    @DisplayName("중복 검증을 통과하면 요청한 이름으로 저장하고 저장된 ID 를 반환한다.")
    void savesCategoryAndReturnsId() {
        // given
        String name = "Java";
        Category savedCategory = mock(Category.class);
        given(savedCategory.getId()).willReturn(1L);
        given(repository.save(any(Category.class))).willReturn(savedCategory);

        // when
        Long result = service.createCategory(name);

        // then
        ArgumentCaptor<Category> captor = ArgumentCaptor.forClass(Category.class);
        then(repository).should().save(captor.capture());

        assertThat(captor.getValue().getName()).isEqualTo(name);
        assertThat(result).isEqualTo(1L);
    }

    @Test
    @DisplayName("카테고리 이름 수정 정책이 거부하면 카테고리를 수정하지 않는다.")
    void doesNotUpdateWhenValidationFails() {
        // given
        long id = 1L;
        String originalName = "Java";
        Category category = Category.create(originalName);
        String newName = "Spring";

        given(repository.findById(id)).willReturn(Optional.of(category));
        willThrow(new StudyDeckException(CATEGORY_NAME_DUPLICATED))
                .given(validator).validateUniqueName(id, newName);

        // when
        StudyDeckException ex = Assertions.assertThrows(
                StudyDeckException.class,
                () -> service.updateCategory(id, newName)
        );

        // then
        assertThat(ex.getErrorCode()).isEqualTo(CATEGORY_NAME_DUPLICATED);
        assertThat(category.getName()).isEqualTo(originalName);
    }

    @Test
    @DisplayName("이름 수정 정책을 통과하면 이름을 수정한다.")
    void updatesCategoryName() {
        // given
        long id = 1L;
        String newName = "Spring";
        Category category = Category.create("Java");
        given(repository.findById(id)).willReturn(Optional.of(category));

        // when
        service.updateCategory(id, newName);

        // then
        assertThat(category.getName()).isEqualTo(newName);
    }

    @Test
    @DisplayName("삭제 정책이 거부하면 카테고리를 삭제하지 않는다.")
    void doesNotDeleteWhenValidationFails() {
        // given
        long id = 1L;
        Category category = Category.create("Java");

        given(repository.findById(id)).willReturn(Optional.of(category));
        willThrow(new StudyDeckException(CATEGORY_HAS_SUBCATEGORIES))
                .given(validator).validateDelete(id);

        // when
        StudyDeckException ex = Assertions.assertThrows(
                StudyDeckException.class,
                () -> service.deleteCategory(id)
        );

        // then
        assertThat(ex.getErrorCode()).isEqualTo(CATEGORY_HAS_SUBCATEGORIES);
        then(repository).should(never()).delete(any(Category.class));
    }

    @Test
    @DisplayName("삭제 정책을 통과하면 조회한 카테고리를 삭제한다.")
    void deletesCategoryWhenValidationPasses() {
        // given
        long id = 1L;
        Category category = Category.create("Java");
        given(repository.findById(id)).willReturn(Optional.of(category));

        // when
        service.deleteCategory(id);

        // then
        then(repository).should().delete(category);
    }

    @Test
    @DisplayName("삭제할 카테고리가 없으면 CATEGORY_NOT_FOUND 예외를 던지고 삭제하지 않는다.")
    void rejectsDeletionWhenCategoryNotFound() {
        // given
        long id = 1L;
        given(repository.findById(id)).willReturn(Optional.empty());

        // when
        StudyDeckException ex = Assertions.assertThrows(
                StudyDeckException.class,
                () -> service.deleteCategory(id)
        );

        // then
        assertThat(ex.getErrorCode()).isEqualTo(CategoryErrorCode.CATEGORY_NOT_FOUND);
        then(repository).should(never()).delete(any(Category.class));
    }

}