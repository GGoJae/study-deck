package com.ggojae.study_deck.subcategory.domain.entity;

import com.ggojae.study_deck.category.domain.entity.Category;
import com.ggojae.study_deck.global.exception.StudyDeckException;
import com.ggojae.study_deck.subcategory.exception.SubcategoryErrorCode;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.util.StringUtils;

@Entity
@Table(name = "subcategory")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
public class Subcategory {

    private static final int MAX_NAME_LENGTH = 100;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @Column(nullable = false, length = MAX_NAME_LENGTH)
    private String name;

    private Subcategory(Category category, String name) {
        validateParentCategory(category);
        validateName(name);

        this.category = category;
        this.name = name;
    }

    public static Subcategory create(Category category, String name) {
        return new Subcategory(category, name);
    }

    public void rename(String name) {
        validateName(name);
        this.name = name;
    }

    public void moveTo(Category targetCategory) {
        validateParentCategory(targetCategory);
        this.category = targetCategory;
    }

    private static void validateName(String name) {
        if (!StringUtils.hasText(name)) {
            throw new StudyDeckException(
                    SubcategoryErrorCode.SUBCATEGORY_NAME_INVALID,
                    "서브카테고리 이름은 비어있을 수 없습니다."
            );
        }

        if (name.length() > MAX_NAME_LENGTH) {
            throw new StudyDeckException(
                    SubcategoryErrorCode.SUBCATEGORY_NAME_INVALID,
                    "서브카테고리 이름은 " + MAX_NAME_LENGTH + "자 이하여야 합니다."
            );
        }
    }

    private static void validateParentCategory(Category category) {
        if (category == null) {
            throw new StudyDeckException(
                    SubcategoryErrorCode.SUBCATEGORY_PARENT_REQUIRED
            );
        }
    }
}
