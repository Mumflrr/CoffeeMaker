package edu.ncsu.csc326.coffee_maker.services.impl;

import java.util.List;
import java.util.stream.Collectors;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import edu.ncsu.csc326.coffee_maker.dto.RecipeDto;
import edu.ncsu.csc326.coffee_maker.entity.Ingredient;
import edu.ncsu.csc326.coffee_maker.exception.ResourceNotFoundException;
import edu.ncsu.csc326.coffee_maker.repositories.IngredientRepository;
import edu.ncsu.csc326.coffee_maker.repositories.InventoryRepository;
import edu.ncsu.csc326.coffee_maker.repositories.RecipeRepository;
import edu.ncsu.csc326.coffee_maker.services.MakeRecipeService;
import edu.ncsu.csc326.coffee_maker.services.RecipeService;

/**
 * Implementation of the MakeRecipeService interface.
 */
@Service
public class MakeRecipeServiceImpl implements MakeRecipeService {

    @Autowired
    private IngredientRepository ingredientRepository;

	/**
     * Removes the ingredients used to make the specified recipe. Assumes that
     * the user has checked that there are enough ingredients to make
     *
     * @param inventoryDto
     * 			  current inventory
     * @param recipeDto
     *            recipe to make
     * @return updated inventory 
     */
	@Override
	public boolean makeRecipe(RecipeDto recipeDto) {
		    Map<String, Integer> ingredientsNeeded = recipeDto.getIngredients();
        return enoughIngredients(ingredientsNeeded);
	}
	
    /**
     * Returns true if there are enough ingredients to make the beverage.
     *
     * @param inventory
     * 			  coffee maker inventory
     * @param recipe
     *            recipe to check if there are enough ingredients
     * @return true if enough ingredients to make the beverage
     */
    private boolean enoughIngredients (Map<String, Integer> ingredientsNeeded) {

        // Get all the ingredients from the database that are needed to make the recipe
        Map<String, Ingredient> ingredientsInDb = ingredientRepository.findAllByIngredientTypeIn(
                ingredientsNeeded.keySet().stream().collect(Collectors.toList())
        ).stream().collect(Collectors.toMap(Ingredient::getIngredientType, ingredient -> ingredient));

        // Check if there are enough ingredients in the inventory
        for (Map.Entry<String, Integer> entry : ingredientsNeeded.entrySet()) {
            Ingredient ingredient = ingredientsInDb.get(entry.getKey());
            // if (ingredient == null || ingredient.getAmount() < entry.getValue()) {
            //     return false;
            // }
            if (ingredient == null) {
                throw new ResourceNotFoundException("Ingredient does not exist with name " + entry.getKey());
            }
            if (ingredient.getAmount() < entry.getValue()) {
                throw new IllegalArgumentException("Not enough ingredients to make the recipe");
            }
        }

        // Update the inventory
        for (Map.Entry<String, Integer> entry : ingredientsNeeded.entrySet()) {
            Ingredient ingredient = ingredientsInDb.get(entry.getKey());
            ingredient.setAmount(ingredient.getAmount() - entry.getValue());
        }

        // Save the updated inventory
        ingredientRepository.saveAll(ingredientsInDb.values());

        return true;
    }

}