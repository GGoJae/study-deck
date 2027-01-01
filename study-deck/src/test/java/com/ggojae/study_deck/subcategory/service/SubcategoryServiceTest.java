package com.ggojae.study_deck.subcategory.service;

import com.ggojae.study_deck.category.domain.entity.Category;
import com.ggojae.study_deck.category.exception.CategoryErrorCode;
import com.ggojae.study_deck.category.repository.CategoryRepository;
import com.ggojae.study_deck.global.exception.StudyDeckException;
import com.ggojae.study_deck.subcategory.domain.entity.Subcategory;
import com.ggojae.study_deck.subcategory.domain.service.SubcategoryValidator;
import com.ggojae.study_deck.subcategory.repository.SubcategoryRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static com.ggojae.study_deck.category.exception.CategoryErrorCode.*;
import static com.ggojae.study_deck.subcategory.exception.SubcategoryErrorCode.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.*;

@ExtendWith(MockitoExtension.class)
class SubcategoryServiceTest {

    @Mock
    SubcategoryValidator validator;

    @Mock
    SubcategoryRepository repository;

    @Mock
    CategoryRepository categoryRepository;

    @InjectMocks
    SubcategoryService service;


    @Test
    @DisplayName("중복 검증을 통과하면 요청한 이름으로 저장하고 ID 를 리턴한다.")
    void savesSubcategoryAndReturnsId() {
        // given
        Category parent = Category.create("Java");
        given(categoryRepository.findById(1L)).willReturn(Optional.of(parent));
        Subcategory savedSubcategory = mock(Subcategory.class);
        given(savedSubcategory.getId()).willReturn(10L);
        given(repository.save(any(Subcategory.class))).willReturn(savedSubcategory);
        String name = "기초";

        // when
        Long result = service.createSubcategory(1L, name);

        // then
        ArgumentCaptor<Subcategory> captor = ArgumentCaptor.forClass(Subcategory.class);
        then(repository).should().save(captor.capture());

        Subcategory captured = captor.getValue();
        assertThat(captured.getCategory()).isSameAs(parent);
        assertThat(captured.getName()).isEqualTo(name);
        assertThat(result).isEqualTo(10L);
    }


    @Test
    @DisplayName("부모 카테고리가 존재하지 않으면 서브카테고리를 저장하지 않는다.")
    void doesNotSaveWhenParentCategoryIsMissing() {
        // given
        given(categoryRepository.findById(2L)).willReturn(Optional.empty());

        // when
        StudyDeckException ex = Assertions.assertThrows(
                StudyDeckException.class,
                () -> service.createSubcategory(2L, "기초")
        );

        // then
        assertThat(ex.getErrorCode()).isEqualTo(CATEGORY_NOT_FOUND);
        then(repository).should(never()).save(any(Subcategory.class));
    }


    @Test
    @DisplayName("같은 카테고리 안에서 이름이 중복되면 서브카테고리를 저장하지 않는다.")
    void doesNotSaveWhenNameIsDuplicated() {
        // given
        long categoryId = 1L;
        String name = "기초";
        Category parent = Category.create("Java");

        given(categoryRepository.findById(categoryId)).willReturn(Optional.of(parent));
        willThrow(new StudyDeckException(SUBCATEGORY_NAME_DUPLICATED))
                .given(validator).validateUniqueName(categoryId, name);

        // when
        StudyDeckException ex = Assertions.assertThrows(
                StudyDeckException.class,
                () -> service.createSubcategory(categoryId, name)
        );

        // then
        assertThat(ex.getErrorCode()).isEqualTo(SUBCATEGORY_NAME_DUPLICATED);
        then(repository).should(never()).save(any());
    }


    @Test
    @DisplayName("수정 시 카테고리 안에서 이름이 중복되면 수정되지 않는다.")
    void keepsOriginalNameWhenNewNameIsDuplicated() {
        // given
        long categoryId = 1L;
        long subcategoryId = 2L;
        String originalName = "기초";
        String newName = "심화";

        Category parent = mock(Category.class);
        given(parent.getId()).willReturn(categoryId);

        Subcategory subcategory = Subcategory.create(parent, originalName);
        given(repository.findById(subcategoryId)).willReturn(Optional.of(subcategory));
        willThrow(new StudyDeckException(SUBCATEGORY_NAME_DUPLICATED))
                .given(validator).validateUniqueName(categoryId, newName, subcategoryId);

        // when
        StudyDeckException ex = Assertions.assertThrows(
                StudyDeckException.class,
                () -> service.renameSubcategory(subcategoryId, newName)
        );

        // then
        assertThat(ex.getErrorCode()).isEqualTo(SUBCATEGORY_NAME_DUPLICATED);
        assertThat(subcategory.getName()).isEqualTo(originalName);
    }


    @Test
    @DisplayName("대상 카테고리가 없으면 기존 부모를 유지한다.")
    void keepsOriginalParentWhenTargetCategoryMissing() {
        // given
        long subcategoryId = 10L;
        long targetCategoryId = 100L;
        Category originalParent = Category.create("Java");
        Subcategory subcategory = Subcategory.create(originalParent, "기초");

        given(repository.findById(subcategoryId)).willReturn(Optional.of(subcategory));
        given(categoryRepository.findById(targetCategoryId)).willReturn(Optional.empty());

        // when
        StudyDeckException ex = Assertions.assertThrows(
                StudyDeckException.class,
                () -> service.moveToCategory(subcategoryId, targetCategoryId)
        );

        // then
        assertThat(ex.getErrorCode()).isEqualTo(CATEGORY_NOT_FOUND);
        assertThat(subcategory.getCategory()).isSameAs(originalParent);
    }


    @Test
    @DisplayName("대상 카테고리에 같은 이름의 서브카테고리가 있으면 기존 부모를 유지한다.")
    void keepsOriginalParentWhenTargetAlreadyHasSameName() {
        // given
        long subcategoryId = 10L;
        long targetCategoryId = 100L;

        Category originalParent = Category.create("Java");
        Category target = Category.create("Spring");
        Subcategory subcategory = Subcategory.create(originalParent, "기초");

        given(repository.findById(subcategoryId)).willReturn(Optional.of(subcategory));
        given(categoryRepository.findById(targetCategoryId)).willReturn(Optional.of(target));
        willThrow(new StudyDeckException(SUBCATEGORY_NAME_DUPLICATED))
                .given(validator).validateUniqueName(targetCategoryId, "기초", subcategoryId);

        // when
        StudyDeckException ex = Assertions.assertThrows(
                StudyDeckException.class,
                () -> service.moveToCategory(subcategoryId, targetCategoryId)
        );

        // then
        assertThat(ex.getErrorCode()).isEqualTo(SUBCATEGORY_NAME_DUPLICATED);
        assertThat(subcategory.getCategory()).isSameAs(originalParent);
    }



}