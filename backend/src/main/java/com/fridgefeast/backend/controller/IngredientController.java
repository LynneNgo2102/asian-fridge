package com.fridgefeast.backend.controller;

import com.fridgefeast.backend.dto.IngredientSuggestionDto;
import com.fridgefeast.backend.service.IngredientService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("api/ingredients")
public class IngredientController {

    private final IngredientService service;

    public IngredientController(IngredientService service){
        this.service = service;
    }

    @GetMapping
    public List<IngredientSuggestionDto> suggest(
            @RequestParam(defaultValue = "") String q,
            @RequestParam(defaultValue = "8") int limit) {
        return service.suggest(q,limit);
    }

}
