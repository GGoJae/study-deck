package com.ggojae.study_deck.subcategory.domain.entity;

import com.ggojae.study_deck.category.domain.entity.Category;
import com.ggojae.study_deck.global.exception.StudyDeckException;
import org.jspecify.annotations.NonNull;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static com.ggojae.study_deck.subcategory.exception.SubcategoryErrorCode.SUBCATEGORY_NAME_INVALID;
import static com.ggojae.study_deck.subcategory.exception.SubcategoryErrorCode.SUBCATEGORY_PARENT_REQUIRED;
import static org.assertj.core.api.Assertions.assertThat;

class SubcategoryTest {


    @Test
    @DisplayName("부모 카테고리 없이 서브카테고리를 생성할 수 없다.")
    void rejectsCreationWithoutParent() {
        // given
        Category category = null;

        // when
        StudyDeckException ex = Assertions.assertThrows(
                StudyDeckException.class,
                () -> Subcategory.create(category, "Java")
        );

        // then
        assertThat(ex.getErrorCode()).isEqualTo(SUBCATEGORY_PARENT_REQUIRED);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\t", "\n"})
    @DisplayName("이름이 null이거나 비어 있거나 공백뿐이면 서브카테고리를 생성할 수 없다.")
    void rejectsNullOrBlankNameOnCreate(String name) {
        // given
        Category category = createParentCategory();

        // when
        StudyDeckException ex = Assertions.assertThrows(
                StudyDeckException.class,
                () -> Subcategory.create(category, name)
        );

        // then
        assertThat(ex.getErrorCode()).isEqualTo(SUBCATEGORY_NAME_INVALID);
        assertThat(ex.getMessage()).isEqualTo("서브카테고리 이름은 비어있을 수 없습니다.");
    }


    @ParameterizedTest
    @ValueSource(ints = {1, 100})
    @DisplayName("1자 또는 100자 이름으로 서브카테고리를 생성할 수 있다.")
    void createsSubcategoryAtNameLengthBoundaries(int length) {
        // given
        String name = "a".repeat(length);
        Category parent = createParentCategory();

        // when
        Subcategory subcategory = Subcategory.create(parent, name);

        // then
        assertThat(subcategory.getName()).isEqualTo(name);
        assertThat(subcategory.getCategory()).isSameAs(parent);
    }


    @Test
    @DisplayName("이름이 100자를 초과하면 생성할 수 없다.")
    void rejectsOverlongNameOnCreate() {
        // given
        String name = "a".repeat(101);
        Category parent = createParentCategory();

        // when
        StudyDeckException ex = Assertions.assertThrows(
                StudyDeckException.class,
                () -> Subcategory.create(parent, name)
        );

        // then
        assertThat(ex.getErrorCode()).isEqualTo(SUBCATEGORY_NAME_INVALID);
        assertThat(ex.getMessage()).isEqualTo("서브카테고리 이름은 100자 이하여야 합니다.");
    }


    @ParameterizedTest
    @ValueSource(ints = {1, 100})
    @DisplayName("서브카테고리 이름을 1자 또는 100자로 변경할 수 있다.")
    void renamesSubcategoryAtNameLengthBoundaries(int length) {
        // given
        Subcategory subcategory = Subcategory.create(createParentCategory(), "Java");
        String newName = "a".repeat(length);

        // when
        subcategory.rename(newName);

        // then
        assertThat(subcategory.getName()).isEqualTo(newName);
    }


    @Test
    @DisplayName("새 이름이 100자를 초과하면 변경을 거부하고 기존 이름을 유지한다.")
    void rejectsOverlongNameOnRename() {
        // given
        String originalName = "Java";
        Subcategory subcategory = Subcategory.create(createParentCategory(), originalName);
        String newName = "a".repeat(101);

        // when
        StudyDeckException ex = Assertions.assertThrows(
                StudyDeckException.class,
                () -> subcategory.rename(newName)
        );

        // then
        assertThat(ex.getErrorCode()).isEqualTo(SUBCATEGORY_NAME_INVALID);
        assertThat(ex.getMessage()).isEqualTo("서브카테고리 이름은 100자 이하여야 합니다.");
        assertThat(subcategory.getName()).isEqualTo(originalName);
    }


    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\n", "\t"})
    @DisplayName("새 이름이 null이거나 비어 있거나 공백뿐이면 이름 변경에 실패하고 기존 이름을 유지한다.")
    void rejectsNullOrBlankNameOnRename(String newName) {
        // given
        String originalName = "Java";
        Subcategory subcategory = Subcategory.create(createParentCategory(), originalName);

        // when
        StudyDeckException ex = Assertions.assertThrows(
                StudyDeckException.class,
                () -> subcategory.rename(newName)
        );

        // then
        assertThat(ex.getErrorCode()).isEqualTo(SUBCATEGORY_NAME_INVALID);
        assertThat(ex.getMessage()).isEqualTo("서브카테고리 이름은 비어있을 수 없습니다.");
        assertThat(subcategory.getName()).isEqualTo(originalName);
    }

    @Test
    @DisplayName("대상 카테고리가 없으면 이동을 거부하고 기존 부모를 유지한다.")
    void rejectsMoveWithoutTargetCategory() {
        // given
        Category originalCategory = createParentCategory();
        Subcategory subcategory = Subcategory.create(originalCategory, "Java");

        // when
        StudyDeckException ex = Assertions.assertThrows(
                StudyDeckException.class,
                () -> subcategory.moveTo(null)
        );

        // then
        assertThat(ex.getErrorCode()).isEqualTo(SUBCATEGORY_PARENT_REQUIRED);
        assertThat(subcategory.getCategory()).isSameAs(originalCategory);
    }



    @Test
    @DisplayName("다른 카테고리로 이동하면 대상 카테고리가 새 부모가 된다.")
    void movesToTargetCategory() {
        // given
        Category originalCategory = Category.create("Java");
        Category targetCategory = Category.create("Spring");
        Subcategory subcategory = Subcategory.create(originalCategory, "기초");

        // when
        subcategory.moveTo(targetCategory);

        // then
        assertThat(subcategory.getCategory()).isSameAs(targetCategory);
    }



    private static @NonNull Category createParentCategory() {

        return Category.create("Java");
    }

}