package edu.ncsu.csc326.wolfcafe.mapper;

import edu.ncsu.csc326.wolfcafe.dto.RecipeDto;
import edu.ncsu.csc326.wolfcafe.entity.Recipe;

/**
 * Converts between RecipeDto and Recipe entity
 */
public class RecipeMapper {

    /**
     * Converts a Recipe entity to RecipeDto
     *
     * @param recipe
     *            Recipe to convert
     * @return RecipeDto object
     */
    public static RecipeDto mapToRecipeDto ( final Recipe recipe ) {
        final RecipeDto r = new RecipeDto( recipe.getId(), recipe.getName(), recipe.getPrice() );
        for ( final String ingredient : recipe.getIngredients().keySet() ) {
            r.addIngredient( ingredient, recipe.getIngredients().get( ingredient ) );
        }
        return r;
    }

    /**
     * Converts a RecipeDto object to a Recipe entity.
     *
     * @param recipeDto
     *            RecipeDto to convert
     * @return Recipe entity
     */
    public static Recipe mapToRecipe ( final RecipeDto recipeDto ) {
        final Recipe r = new Recipe( recipeDto.getId(), recipeDto.getName(), recipeDto.getPrice() );
        for ( final String ingredient : recipeDto.getIngredients().keySet() ) {
            r.addIngredient( ingredient, recipeDto.getIngredients().get( ingredient ) );
        }
        return r;
    }

}
