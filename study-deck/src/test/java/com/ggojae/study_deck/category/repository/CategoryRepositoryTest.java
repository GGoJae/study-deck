package com.ggojae.study_deck.category.repository;

import com.ggojae.study_deck.category.domain.entity.Category;
import jakarta.persistence.EntityManager;
import org.hibernate.exception.ConstraintViolationException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
@Testcontainers
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class CategoryRepositoryTest {

    @Container
    @ServiceConnection
    static final PostgreSQLContainer postgres =
            new PostgreSQLContainer("postgres:18.7");

    @Autowired
    CategoryRepository categoryRepository;


    @Test
    @DisplayName("같은 이름의 카테고리를 저장하면 이름 UNIQUE 제약을 위반한다.")
    void rejectsDuplicateCategoryName() {
        // given
        String name = "same";
        categoryRepository.saveAndFlush(Category.create(name));

        // when
        DataIntegrityViolationException ex = Assertions.assertThrows(
                DataIntegrityViolationException.class,
                () -> categoryRepository.saveAndFlush(Category.create(name))
        );

        // then
        assertThat(ex.getCause()).isInstanceOfSatisfying(
                ConstraintViolationException.class,
                violation -> {
                    assertThat(violation.getConstraintName()).isEqualTo("uk_category_name");
                    assertThat(violation.getSQLState()).isEqualTo("23505");
                }
        );

    }

    @Test
    @DisplayName("카테고리 이름이 존재하는지 확인할 수 있다.")
    void checkWhetherCategoryNameExists() {
        // given
        categoryRepository.saveAndFlush(Category.create("Java"));

        // when & then
        assertThat(categoryRepository.existsByName("Java")).isTrue();
        assertThat(categoryRepository.existsByName("Spring")).isFalse();
    }


    @Test
    @DisplayName("이름 중복 검사에서 수정 대상 자신은 제외하고 다른 카테고리는 포함한다.")
    void excludesCurrentCategoryWhenCheckingDuplicateName() {
        // given
        Category javaCategory = categoryRepository.saveAndFlush(Category.create("Java"));
        categoryRepository.saveAndFlush(Category.create("Spring"));
        Long id = javaCategory.getId();

        // when & then
        assertThat(categoryRepository.existsByNameAndIdNot("Java", id)).isFalse();

        assertThat(categoryRepository.existsByNameAndIdNot("Spring", id)).isTrue();

        assertThat(categoryRepository.existsByNameAndIdNot("Kotlin", id)).isFalse();
    }


}