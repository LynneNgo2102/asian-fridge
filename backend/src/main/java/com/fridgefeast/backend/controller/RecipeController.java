package com.fridgefeast.backend.controller;
import com.fridgefeast.backend.dto.RecipeDto;
import com.fridgefeast.backend.service.RecipeService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/recipes")
public class RecipeController {

    private final RecipeService service;

    public RecipeController(RecipeService service) {
        this.service = service;
    }

    @GetMapping("/{id}")
    public RecipeDto getRecipe(@PathVariable long id) {
        return service.getRecipe(id);
    }
}
