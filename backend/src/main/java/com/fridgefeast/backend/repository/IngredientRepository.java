package com.fridgefeast.backend.repository;

import com.fridgefeast.backend.entity.Ingredient;
import java.util.List;

import jakarta.persistence.criteria.CriteriaBuilder;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IngredientRepository extends JpaRepository<Ingredient, Long> {

    List<Ingredient> findTop20ByNameContainingIgnoreCaseOrderByName(String name);
}
