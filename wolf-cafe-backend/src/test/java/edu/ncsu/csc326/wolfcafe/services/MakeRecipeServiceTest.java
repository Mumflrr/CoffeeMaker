package edu.ncsu.csc326.coffee_maker.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import edu.ncsu.csc326.coffee_maker.entity.Ingredient;
import edu.ncsu.csc326.coffee_maker.entity.Recipe;
import edu.ncsu.csc326.coffee_maker.mapper.RecipeMapper;
import edu.ncsu.csc326.coffee_maker.repositories.IngredientRepository;
import edu.ncsu.csc326.coffee_maker.repositories.InventoryRepository;
import edu.ncsu.csc326.coffee_maker.repositories.RecipeRepository;

@SpringBootTest
public class MakeRecipeServiceTest {

  @Autowired
  private MakeRecipeService makeRecipeService;

  @Autowired
  private RecipeService recipeService;

  @Autowired
  private RecipeRepository recipeRepository;

  @Autowired
  private IngredientRepository ingredientRepository;


  @BeforeEach
  void setUp() {
    recipeRepository.deleteAll();
    ingredientRepository.deleteAll();
  }
  
  @Test
  void testMakeRecipe() {
    // Create ingredients
    Ingredient ingredient = new Ingredient("Coffee", 100);
    ingredientRepository.save(ingredient);

    // Create recipe
    Recipe recipe = new Recipe(1L, "MakeRecipeTest", 100);
    recipe.addIngredient(ingredient.getIngredientType(), 1);
    recipeRepository.save(recipe);

    // Make recipe
    assertTrue(makeRecipeService.makeRecipe(RecipeMapper.mapToRecipeDto(recipe)));

    // Check if the recipe was made
    recipeRepository.findByName(recipe.getName()).get();
    assertEquals(99, ingredientRepository.findByIngredientType(ingredient.getIngredientType()).get().getAmount());

    // Create another recipe to test persistence
    Recipe recipe2 = new Recipe(2L, "MakeRecipeTest2", 100);
    recipe2.addIngredient(ingredient.getIngredientType(), 1);
    recipeRepository.save(recipe2);

    // Make recipe
    assertTrue(makeRecipeService.makeRecipe(RecipeMapper.mapToRecipeDto(recipe2)));

    // Check if the recipe was made
    recipeRepository.findByName(recipe2.getName()).get();
    assertEquals(98, ingredientRepository.findByIngredientType(ingredient.getIngredientType()).get().getAmount());
  }
}
