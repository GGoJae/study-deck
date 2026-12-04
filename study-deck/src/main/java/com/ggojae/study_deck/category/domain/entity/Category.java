package com.ggojae.study_deck.category.domain.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.util.StringUtils;

@Entity
@Table(name = "category")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
public class Category {

    private static final int MAX_NAME_LENGTH = 100;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = MAX_NAME_LENGTH, unique = true)
    private String name;

    private Category(String name) {
        validateName(name);
        this.name = name;
    }

    public static Category create(String name) {
        return new Category(name);
    }

    public void updateName(String name) {
        validateName(name);
        this.name = name;
    }

    private static void validateName(String name) {
        if (!StringUtils.hasText(name)) {
            throw new IllegalArgumentException(
                    "카테고리 이름은 비어 있을 수 없습니다."
            );
        }

        if (name.length() > MAX_NAME_LENGTH) {
            throw new IllegalArgumentException(
                    "카테고리 이름이 최대 길이를 초과했습니다."
            );
        }
    }
}
