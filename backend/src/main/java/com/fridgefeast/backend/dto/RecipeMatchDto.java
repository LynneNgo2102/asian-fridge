package com.fridgefeast.backend.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fridgefeast.backend.entity.Recipe;
import java.util.List;

//null fields(The match infor unscored results) are left out
@JsonInclude(JsonInclude.Include.NON_NULL)
public record RecipeMatchDto (
    Long id,
    String title,
    String cuisine,
    String mealType,
    int cookMinutes,
    int servings,
    RecipeDto.Macros macros,
    List<RecipeDto.Image> images,
    Integer score,
    Integer haveCount,
    Integer totalCount,
    List<String> missing,
    List<SwapGroup> swaps) {

    public record SwapGroup(String ingredient, List<SwapOption> option) {}

    public record SwapOption(String name, String note, boolean owned) {}

    public static RecipeMatchDto unscored(Recipe r) {
        return new RecipeMatchDto(r.getId(), r.getTitle(), r.getCuisine(), r.getMealType(),
                r.getCookMinutes(), r.getServings(), macros(r), images(r),
                null, null, null, null, null);
    }

    public static RecipeMatchDto scored(Recipe r, int score, int haveCount, int totalCount,
                                        List<String> missing, List<SwapGroup> swaps) {
        return new RecipeMatchDto(r.getId(), r.getTitle(), r.getCuisine(), r.getMealType(),
                r.getCookMinutes(), r.getServings(), macros(r), images(r),
                score, haveCount, totalCount, missing, swaps);
    }

    private static RecipeDto.Macros macros(Recipe r) {
        return new RecipeDto.Macros(r.getCalories(), r.getProteinG(), r.getCarbsG(), r.getFatG(), r.getFibreG());

    }

    private static List<RecipeDto.Image> images(Recipe r) {
        return r.getImages().stream().map(i -> new RecipeDto.Image(i.getSrc(), i.getAlt())).toList();
    }
}
