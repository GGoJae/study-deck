package com.ggojae.study_deck.subcategory.repository;

import com.ggojae.study_deck.subcategory.domain.entity.Subcategory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SubcategoryRepository extends JpaRepository<Subcategory, Long> {

    boolean existsByCategoryId(long categoryId);

    Page<Subcategory> findByCategoryId(long categoryId, Pageable pageable);

    boolean existsByCategoryIdAndName(long categoryId, String name);

    boolean existsByCategoryIdAndNameAndIdNot(long categoryId, String name, long excludedSubcategoryId);
}
