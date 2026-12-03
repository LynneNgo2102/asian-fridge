package com.fridgefeast.backend.dto;
import com.fridgefeast.backend.entity.Recipe;
import com.fridgefeast.backend.entity.RecipeStep;

import java.util.List;
public record RecipeDto (
    Long id,
    String title,
    String cuisine,
    String mealType,
    int cookMinutes,
    int servings,
    Macros macros,
    List<IngredientLine> ingredients,
    List<String> steps,
    String note,
    List <Image> images
    )
{
    public record Macros(int calories, double protein, double carbs, double fat, double fibre) { }
    public record IngredientLine(String name, String amount, boolean optional) {}
    public record Image(String src, String alt) { }

    public static RecipeDto from(Recipe r) {
        return new RecipeDto(
                r.getId(), r.getTitle(), r.getCuisine(), r.getMealType(),
                r.getCookMinutes(), r.getServings(),
                new Macros(r.getCalories(), r.getProteinG(), r.getCarbsG(), r.getFatG(), r.getFibreG()),
                r.getIngredients().stream()
                        .map(i-> new IngredientLine(i.getIngredient().getName(), i.getAmount(), i.isOptional()))
                        .toList(),
                r.getSteps().stream().map(RecipeStep::getInstruction).toList(),
                r.getNote(),
                r.getImages().stream().map(i -> new Image(i.getSrc(), i.getAlt())).toList());

    }
}
