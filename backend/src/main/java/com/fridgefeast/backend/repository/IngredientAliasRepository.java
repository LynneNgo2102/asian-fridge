package com.fridgefeast.backend.repository;

import com.fridgefeast.backend.entity.IngredientAlias;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IngredientAliasRepository extends JpaRepository<IngredientAlias, String> {

    List<IngredientAlias> findTop20ByAliasContainingIgnoreCaseOrderByAlias(String alias);
}