package com.fridgefeast.backend.repository;
import com.fridgefeast.backend.entity.Recipe;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RecipeRepository extends JpaRepository<Recipe, Long> {

    List<Recipe> findByCuisineIgnoreCase(String cuisine);

}
