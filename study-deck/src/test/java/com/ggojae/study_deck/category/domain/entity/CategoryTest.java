package com.ggojae.study_deck.category.domain.entity;

import com.ggojae.study_deck.category.exception.CategoryErrorCode;
import com.ggojae.study_deck.global.exception.StudyDeckException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.*;

class CategoryTest {

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\t", "\n"})
    @DisplayName("이름이 null이거나 공백이면 카테고리를 생성할 수 없다.")
    void rejectsBlankNameOnCreate(String name) {
        // given when
        StudyDeckException ex = Assertions.assertThrows(
                StudyDeckException.class,
                () -> Category.create(name)
        );

        // then
        assertThat(ex.getErrorCode()).isEqualTo(CategoryErrorCode.CATEGORY_NAME_INVALID);
        assertThat(ex).hasMessage("카테고리 이름은 비어 있을 수 없습니다.");
    }

    @Test
    @DisplayName("이름이 정확히 100자면 카테고리를 생성할 수 있다.")
    void acceptsNameAtLengthLimit() {
        // given
        String name = "가".repeat(100);

        // when
        Category category = Category.create(name);

        // then
        assertThat(category.getName()).isEqualTo(name);
    }

    @Test
    @DisplayName("이름이 101자면 카테고리를 생성할 수 없다.")
    void rejectsNameOverLengthLimit() {
        // given
        String name = "가".repeat(101);

        // when
        StudyDeckException ex = Assertions.assertThrows(
                StudyDeckException.class,
                () -> Category.create(name)
        );

        // then
        assertThat(ex.getErrorCode()).isEqualTo(CategoryErrorCode.CATEGORY_NAME_INVALID);
        assertThat(ex).hasMessage("카테고리 이름은 100자 이하여야 합니다.");
    }

    @Test
    @DisplayName("유효한 이름으로 변경하면 새 이름이 반영된다.")
    void updatesName() {
        // given
        Category category = Category.create("Java");
        String newName = "Spring";

        // when
        category.updateName(newName);

        // then
        assertThat(category.getName()).isEqualTo(newName);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\n", "\t"})
    @DisplayName("null 또는 공백으로 이름 변경에 실패하면 기존 이름을 유지한다.")
    void keepsOriginalNameWhenUpdateFails(String newName) {
        // given
        String originalName = "Java";
        Category category = Category.create(originalName);

        // when
        StudyDeckException ex = Assertions.assertThrows(
                StudyDeckException.class,
                () -> category.updateName(newName)
        );

        // then
        assertThat(ex.getErrorCode()).isEqualTo(CategoryErrorCode.CATEGORY_NAME_INVALID);
        assertThat(category.getName()).isEqualTo(originalName);
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 100})
    @DisplayName("카테고리 이름을 1자 또는 최대 길이인 100자로 변경할 수 있다.")
    void updatesNameWithinLengthLimit(int length) {
        // given
        Category category = Category.create("Java");
        String newName = "가".repeat(length);

        // when
        category.updateName(newName);

        // then
        assertThat(category.getName()).isEqualTo(newName);
    }

    @Test
    @DisplayName("101자로 이름을 변경하면 실패하고 기존 이름을 유지한다.")
    void keepsOriginalNameWhenNewNameExceedsLimit() {
        // given
        String originalName = "Java";
        Category category = Category.create(originalName);
        String newName = "가".repeat(101);

        // when
        StudyDeckException ex = Assertions.assertThrows(
                StudyDeckException.class,
                () -> category.updateName(newName)
        );

        // then
        assertThat(ex.getErrorCode()).isEqualTo(CategoryErrorCode.CATEGORY_NAME_INVALID);
        assertThat(category.getName()).isEqualTo(originalName);
    }

}