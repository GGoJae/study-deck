package com.ggojae.study_deck.subcategory.repository;

import com.ggojae.study_deck.subcategory.entity.Subcategory;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SubcategoryRepository extends JpaRepository<Subcategory, Long> {

    boolean existsByCategoryId(long categoryId);
}
