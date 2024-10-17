package edu.ncsu.csc326.coffee_maker.services;

import java.util.List;

import edu.ncsu.csc326.coffee_maker.dto.IngredientDto;

public interface IngredientService {

    /** 
     * Create a new ingredient
     * @param ingredientDto the ingredient to create
     * 
     * @return the created ingredient
     */
    IngredientDto createIngredient ( IngredientDto ingredientDto );

    /**
     * Get an ingredient by its id
     * @param ingredientId the id of the ingredient
     * 
     * @return the ingredient
     */
    IngredientDto getIngredientById ( Long ingredientId );

    /**
     * Get an ingredient by its type
     * @param ingredientType the type of the ingredient
     * 
     * @return the ingredient
     */
    IngredientDto getIngredientByIngredientType ( String ingredientType );

    /**
     * Get all ingredients
     * 
     * @return all ingredients
     */
    List<IngredientDto> getAllIngredients ();

    /**
     * Delete an ingredient by its id
     * @param ingredientId the id of the ingredient
     */
    void deleteIngredient ( Long ingredientId );

    /**
     * Delete all ingredients
     */
    void deleteAllIngredients ();

    /**
     * Update an ingredient
     * @param ingredientId the id of the ingredient to update
     * @param ingredientDto the new ingredient
     * 
     * @return the updated ingredient
     */
    IngredientDto updateIngredientById ( Long ingredientId, IngredientDto ingredientDto );

    /**
     * Update an ingredient by its type
     * @param ingredientType the type of the ingredient to update
     * @param ingredientDto the new ingredient
     * 
     * @return the updated ingredient
     */
    IngredientDto updateIngredientByIngredientType ( String ingredientType, IngredientDto ingredientDto );

    /**
     * Update multiple ingredients
     * @param ingredientDtos the ingredients to update
     * 
     * @return the updated ingredients
     */
    IngredientDto[] updateMultipleIngredients(List<IngredientDto> ingredientDtos);

    /**
     * Delete an ingredient by its type
     * 
     * @param ingredientType the type of the ingredient
     * 
     * @return the deleted ingredient
     */
    void deleteIngredientByIngredientType ( String ingredientType );
}
