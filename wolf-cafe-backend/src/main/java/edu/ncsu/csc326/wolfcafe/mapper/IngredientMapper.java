package edu.ncsu.csc326.wolfcafe.mapper;

import edu.ncsu.csc326.wolfcafe.dto.IngredientDto;
import edu.ncsu.csc326.wolfcafe.entity.Ingredient;

public class IngredientMapper {

    public static IngredientDto mapToIngredientDto ( final Ingredient ingredient ) {
        final IngredientDto ingredientDto = new IngredientDto();
        ingredientDto.setId( ingredient.getId() );
        ingredientDto.setIngredientType( ingredient.getIngredientType() );
        ingredientDto.setAmount( ingredient.getAmount() );
        return ingredientDto;
    }

    public static Ingredient mapToIngredient ( final IngredientDto ingredientDto ) {
        final Ingredient ingredient = new Ingredient();
        ingredient.setId( ingredientDto.getId() );
        ingredient.setIngredientType( ingredientDto.getIngredientType() );
        ingredient.setAmount( ingredientDto.getAmount() );
        return ingredient;
    }

}
