package com.fridgefeast.backend.service;
import com.fridgefeast.backend.dto.RecipeMatchDto;
import com.fridgefeast.backend.dto.RecipeMatchDto.SwapGroup;
import com.fridgefeast.backend.dto.RecipeMatchDto.SwapOption;
import com.fridgefeast.backend.entity.IngredientAlias;
import com.fridgefeast.backend.entity.Recipe;
import com.fridgefeast.backend.repository.IngredientAliasRepository;
import com.fridgefeast.backend.repository.IngredientRepository;
import com.fridgefeast.backend.repository.RecipeRepository;
import com.fridgefeast.backend.repository.SubstituteRepository;
import com.fridgefeast.backend.repository.SubstituteRepository.SubstituteRow;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RecipeSearchService {
    //willing to buy a few = up to this many missing required
    //keep this equal to MAX_MISSING in the frontend's lib/match
    public static final int MAX_MISSING = 3;
    private static final int MAX_INGREDIENTS = 30;

    private final RecipeRepository recipeRepository;
    private final IngredientAliasRepository aliasRepository;
    private final SubstituteRepository substituteRepository;

    public RecipeSearchService(RecipeRepository recipeRepository,
                               IngredientAliasRepository aliasRepository,
                               SubstituteRepository substituteRepository) {
        this.recipeRepository = recipeRepository;
        this.aliasRepository = aliasRepository;
        this.substituteRepository = substituteRepository;
    }

    @Transactional(readOnly = true)
    public List<RecipeMatchDto> search(List<String> rawIngredients, String cuisine, String mode) {}
        List<Recipe> pool = (cuisine == null || cuisine.isBlank())
                ? recipeRepository.findAll()
                : recipeRepository.findByCuisineIgnoreCase(cuisine.trim());
    //1.convert what was typed into consistent ingredient names
    Set<String> have = normalize(rawIngredients);

    //no ingredient : just list the recipes, unscored
    if(have.isEmpty()) {
        return pool.stream()
                .map(RecipeMatchDto::unscored)
                .sorted(Comparator.comparing(RecipeMatchDto::id))
                .toList();
    }
    Map<String, List<SubstituteRow>> swapsByIngredient = substituteRepository.findAll().stream()
            .collect(Collectors.groupingBy(SubstituteRepository.SubtituteRow::ingredient));
    //2-3  compare and score, 4 rank
    return pool.stream()
            .map(r -> score(r, have, swapsByIngredient))
            .filter(m -> m.haveCount() > 0)
            .filter(m -> "have-only".equals(mode)
                        ? m.missing().isEmpty()
                        : m.missing().size() <= MAX_MISSING)
            .sorted(Comparator.comparingInt(RecipeMatchDto::score).reversed()
                        .thenComparingInt(RecipeMatchDto::cookMinutes))
            .toList();
}

private Set<String> normalize(List<String> raw) {
    if(raw == null) {
        return Set.of();

    }
    Map<String, String> aliases = new HashMap<>();
    aliasRepository.findAll()
            .forEach(a -> aliases.put(a.getAlias(). toLowerCase(),a.getIngredient().getName()));
    return raw.stream()
            .map(s -> s.trim().toLowerCase())
            .filter(s -> !s.isEmpty())
            .map(s -> aliases.getOrDefault(s, s))
            .limit(MAX_INGREDIENTS)
            .collect(Collectors.toCollection(LinkedHashSet::new));
}

private RecipeMatchDto score(Recipe recipe, Set<String> have,
                             Mao<String>, List<SubstituteRow> swapsByIngredient) {
    //optional ingredient (like a sesame oil drizzle) never count against the score
    List<String> required = recipe.getIngredients().stream()
            .filter(i -> !i.isOptional())
            .map(i -> i.getIngredient().getName())
            .toList();

    //5.missing ingredient are listed separately
    List<String> missing = required.stream().filter(n -> !have.contains(n)).toList();
    int total = required.size();
    int owned = total - missing.size();
    int score = total == 0 ? 100 : (int) Match.round(owned * 100.0 / total);

    List<SwapGroup> swaps = missing.stream()
            .map(name -> new SwapGroup(name, swapOptions(name, have, swapsByIngredient)))
            .filter(group -> !group.options(). isEmpty())
            .toList();
    return RecipeMatchDto.scored(recipe, score, owned, total, missing, swaps);
    // swaps the user already owns come first
    private List<SwapOption> swapOptions(String ingredient, Set<String> have,
                                        Map<String, List<SubstituteRow>> swapsByIngredient) {
        return swapsByIngredient.getOrDefault(ingredient, List.of()).stream()
                .map(s -> new SwapOption(s.substitute(), s.note(), have.contains(s.substitute())))
                .sorted(Comparator.comparing(SwapOption::owned).reversed())
                .toList();
    }
}
