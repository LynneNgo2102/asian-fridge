package com.fridgefeast.backend.entity;
import jakarta.persistence.*;

@Entity
public class IngredientAlias {

    @Id
    private String alias;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ingredient_id")
    private Ingredient ingredient;

    protected IngredientAlias() {}

    public String getALias() { return alias; }
    public Ingredient getIngredient() {return ingredient;}


}
