package com.ggojae.study_deck.card.repository;

import com.ggojae.study_deck.card.entity.Card;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CardRepository extends JpaRepository<Card, Long> {

    boolean existsBySubcategoryId(long subcategoryId);
}
