package edu.ncsu.csc326.coffee_maker.controllers;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import edu.ncsu.csc326.coffee_maker.dto.IngredientDto;
import edu.ncsu.csc326.coffee_maker.dto.InventoryDto;
import edu.ncsu.csc326.coffee_maker.dto.RecipeDto;
import edu.ncsu.csc326.coffee_maker.entity.Ingredient;
import edu.ncsu.csc326.coffee_maker.repositories.IngredientRepository;
import edu.ncsu.csc326.coffee_maker.services.InventoryService;
import edu.ncsu.csc326.coffee_maker.services.MakeRecipeService;
import edu.ncsu.csc326.coffee_maker.services.RecipeService;

/**
 * MakeRecipeController provides the endpoint for making a recipe.
 */
@CrossOrigin("*")
@RestController
@RequestMapping("/api/makerecipe")
public class MakeRecipeController {

	/** Connection to RecipeService */
	@Autowired
	private RecipeService recipeService;
	
	/** Connection to MakeRecipeService */
	@Autowired
	private MakeRecipeService makeRecipeService;

	
		/**
		 * REST API method to make coffee by completing a POST request with the ID
		 * of the recipe as the path variable and the amount that has been paid as
		 * the body of the response
		 *
		 * @param name
		 *            recipe name
		 * @param amtPaid
		 *            amount paid
		 * @return The change the customer is due if successful
		 */
	@PostMapping("/{name}")
	public ResponseEntity<?> makeRecipe(@PathVariable("name") String recipeName, @RequestBody Integer amtPaid) {
		// Get the recipe
		RecipeDto toPurchase = recipeService.getRecipeByName(recipeName);
		if (toPurchase == null) {
			return new ResponseEntity<String>(
				"Recipe with name " + toPurchase.getName() + " does not exist", HttpStatus.NOT_FOUND
			);
		}

		int change = amtPaid - toPurchase.getPrice();

		// Check if the amount paid is enough
		if (change < 0) {
			return new ResponseEntity<String>(
				toPurchase.getName() + " costs " + toPurchase.getPrice() + ". You paid " + amtPaid,
				HttpStatus.BAD_REQUEST
			);
		}

		// Check if there are enough ingredients
		// boolean success = makeRecipeService.makeRecipe(toPurchase);

		// if (success) {
		// 	return new ResponseEntity<>(amtPaid - toPurchase.getPrice(), HttpStatus.OK);
		// } else {
		// 	return new ResponseEntity<>(amtPaid, HttpStatus.BAD_REQUEST);
		// }
		try {
			makeRecipeService.makeRecipe(toPurchase);
			return new ResponseEntity<Integer>(amtPaid - toPurchase.getPrice(), HttpStatus.OK);
		} catch (Exception e) {
			return new ResponseEntity<String>(e.getMessage(), HttpStatus.BAD_REQUEST);
		}
	}
}
