package com.fridgefeast.backend.service;

import com.fridgefeast.backend.dto.IngredientSuggestionDto;
import com.fridgefeast.backend.repository.IngredientAliasRepository;
import com.fridgefeast.backend.repository.IngredientRepository;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class IngredientService {

    private static final int MAX_LIMIT = 20;

    private final IngredientRepository ingredientRepository;
    private final IngredientAliasRepository aliasRepository;

    public IngredientService(IngredientRepository ingredientRepository,
                             IngredientAliasRepository aliasRepository) {
        this.ingredientRepository = ingredientRepository;
        this.aliasRepository = aliasRepository;
    }

    @Transactional(readOnly = true)
    public List<IngredientSuggestionDto> suggest(String query, int limit){
        String q = query == null ? "" : query.trim().toLowerCase();
        if(q.isEmpty()) {
            return List.of();
        }
        int max = Math.max(1, Math.min(limit, MAX_LIMIT));

        List<IngredientSuggestionDto> all = new ArrayList<>();
        ingredientRepository.findTop20ByNameContainingIgnoreCaseOrderByName(q)
                .forEach(i -> all.add(new IngredientSuggestionDto(i.getName(), i.getName())));
        aliasRepository.findTop20ByAliasContainingIgnoreCaseOrderByAlias(q)
                .forEach(a -> all.add(new IngredientSuggestionDto(a.getAlias(), a.getIngredient().getName())));

        // names that start with what was typed come first, then alphabetical
        return all.stream()
                .sorted(Comparator
                        .comparing((IngredientSuggestionDto s) -> !s.name().toLowerCase().startsWith(q))
                        .thenComparing(IngredientSuggestionDto::name))
                .limit(max)
                .toList();
        }
    }

