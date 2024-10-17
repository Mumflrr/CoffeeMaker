package edu.ncsu.csc326.wolfcafe.services;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import edu.ncsu.csc326.wolfcafe.dto.RecipeDto;
import edu.ncsu.csc326.wolfcafe.exception.ResourceNotFoundException;
import edu.ncsu.csc326.wolfcafe.repository.IngredientRepository;
import edu.ncsu.csc326.wolfcafe.repository.RecipeRepository;
import edu.ncsu.csc326.wolfcafe.service.RecipeService;

@SpringBootTest
class RecipeServiceTest {

  @Autowired
  private RecipeService recipeService;

  @Autowired
  private RecipeRepository recipeRepository;

  @Autowired
  private IngredientRepository ingredientRepository;

	@BeforeEach
	void setUp() throws Exception {
    recipeRepository.deleteAll();
    ingredientRepository.deleteAll();
	}

	@Test
	void testCreateRecipe() {
    RecipeDto recipeDto = new RecipeDto(0L, "Coffee", 50);	
    RecipeDto savedRecipe = recipeService.createRecipe(recipeDto);
    assertAll("Recipe contents",
      () -> assertTrue(savedRecipe.getId() > 1L),
      () -> assertEquals("Coffee", savedRecipe.getName()),
      () -> assertEquals(50, savedRecipe.getPrice()));
    
    RecipeDto retrievedRecipe = recipeService.getRecipeById(savedRecipe.getId());
    assertAll("Recipe contents",
      () -> assertEquals(savedRecipe.getId(), retrievedRecipe.getId()),
      () -> assertEquals("Coffee", retrievedRecipe.getName()),
      () -> assertEquals(50, retrievedRecipe.getPrice()));

	}

  @Test
	void testGetRecipeById() {
    RecipeDto recipeDto = new RecipeDto(0L, "Coffee", 50);
    RecipeDto savedRecipe = recipeService.createRecipe(recipeDto);
    RecipeDto retrievedRecipe = recipeService.getRecipeById(savedRecipe.getId());
    assertAll("Recipe contents",
      () -> assertEquals(savedRecipe.getId(), retrievedRecipe.getId()),
      () -> assertEquals("Coffee", retrievedRecipe.getName()),
      () -> assertEquals(50, retrievedRecipe.getPrice()));
	}

	@Test
	void testGetRecipeByName() {
    RecipeDto recipeDto = new RecipeDto(0L, "Coffee", 50);
    recipeService.createRecipe(recipeDto);
    RecipeDto recipe = recipeService.getRecipeByName("Coffee");
    assertEquals("Coffee", recipe.getName());
	}

  @Test
  void testIsDuplicateName() {
    RecipeDto recipeDto = new RecipeDto(0L, "Coffee", 50);
    recipeService.createRecipe(recipeDto);
    boolean isDuplicate = recipeService.isDuplicateName("Coffee");
    assertTrue(isDuplicate);

    boolean isDuplicate2 = recipeService.isDuplicateName("Tea");
    assertFalse(isDuplicate2);
  }

	@Test
	void testGetAllRecipes() {
    RecipeDto recipeDto = new RecipeDto(0L, "Coffee", 50);
    recipeService.createRecipe(recipeDto);
    assertEquals(1, recipeService.getAllRecipes().size());

    RecipeDto recipeDto2 = new RecipeDto(0L, "Tea", 50);
    recipeService.createRecipe(recipeDto2);
    assertEquals(2, recipeService.getAllRecipes().size());

    RecipeDto recipeDto3 = new RecipeDto(0L, "Milk", 50);
    recipeService.createRecipe(recipeDto3);
    assertEquals(3, recipeService.getAllRecipes().size());

    List<RecipeDto> recipes = recipeService.getAllRecipes();
    assertEquals("Coffee", recipes.get(0).getName());
    assertEquals("Tea", recipes.get(1).getName());
    assertEquals("Milk", recipes.get(2).getName());
	}

	@Test
	void testUpdateRecipe() {
    RecipeDto recipeDto = new RecipeDto(0L, "Coffee", 50);
    RecipeDto recipeAdded = recipeService.createRecipe(recipeDto);

    RecipeDto updatedRecipeDto = new RecipeDto(0L, "Tea", 100);
    recipeService.updateRecipe(recipeAdded.getId(), updatedRecipeDto);

    RecipeDto recipe = recipeService.getRecipeById(recipeAdded.getId());
    assertEquals("Tea", recipe.getName());
    assertEquals(100, recipe.getPrice());

    // Test that the recipe with the old name is no longer present by catching an exception and checking the message
    try {
      recipeService.getRecipeByName("Coffee");
      fail("Expected ResourceNotFoundException");
    } catch (ResourceNotFoundException e) {
      assertEquals("Recipe does not exist with name Coffee", e.getMessage());
    }

    // Try updating a recipe that doesn't exist
    try {
      recipeService.updateRecipe(1000L, updatedRecipeDto);
      fail("Expected ResourceNotFoundException");
    } catch (ResourceNotFoundException e) {
      assertEquals("Recipe does not exist with id 1000", e.getMessage());
    }
	}

	@Test
	void testDeleteRecipe() {
    RecipeDto recipeDto = new RecipeDto(0L, "Coffee", 50);
    RecipeDto recipeAdded = recipeService.createRecipe(recipeDto);
    assertEquals(1, recipeService.getAllRecipes().size());

    recipeService.deleteRecipe(recipeAdded.getId());
    assertEquals(0, recipeService.getAllRecipes().size());

    // Test that the recipe is no longer present by catching an exception and checking the message
    try {
      recipeService.getRecipeById(recipeAdded.getId());
      fail("Expected ResourceNotFoundException");
    } catch (ResourceNotFoundException e) {
      assertEquals("Recipe does not exist with id " + recipeAdded.getId(), e.getMessage());
    }

    // Try deleting a recipe that doesn't exist
    try {
      recipeService.deleteRecipe(1000L);
      fail("Expected ResourceNotFoundException");
    } catch (ResourceNotFoundException e) {
      assertEquals("Recipe does not exist with id 1000", e.getMessage());
    }
	}

  @Test
  void testAddingIngredientsToRecipe() {
    RecipeDto recipeDto = new RecipeDto(0L, "Coffee", 50);
    RecipeDto savedRecipe = recipeService.createRecipe(recipeDto);
    recipeService.addIngredientToRecipe(savedRecipe.getId(), "Coffee", 10);
    RecipeDto recipe = recipeService.getRecipeById(savedRecipe.getId());
    assertEquals(10, recipe.getIngredients().get("Coffee"));
  }

  @Test
  void testAddNonExistentIngredientToRecipe() {
    RecipeDto recipeDto = new RecipeDto(0L, "Coffee", 50);
    RecipeDto savedRecipe = recipeService.createRecipe(recipeDto);
    recipeService.addIngredientToRecipe(savedRecipe.getId(), "Tea", 10);
    RecipeDto recipe = recipeService.getRecipeById(savedRecipe.getId());
    assertEquals(0, ingredientRepository.findByIngredientType("Tea").get().getAmount());
  }

  @Test
  void testAddDuplicateIngredientToRecipe() {
    RecipeDto recipeDto = new RecipeDto(0L, "Coffee", 50);
    RecipeDto savedRecipe = recipeService.createRecipe(recipeDto);
    recipeService.addIngredientToRecipe(savedRecipe.getId(), "Coffee", 10);
    recipeService.addIngredientToRecipe(savedRecipe.getId(), "Coffee", 20);
    RecipeDto recipe = recipeService.getRecipeById(savedRecipe.getId());
    assertEquals(30, recipe.getIngredients().get("Coffee"));
  }

  @Test
  void testAddNegativeQuantityIngredientToRecipe() {
    RecipeDto recipeDto = new RecipeDto(0L, "Coffee", 50);
    RecipeDto savedRecipe = recipeService.createRecipe(recipeDto);
    try {
      recipeService.addIngredientToRecipe(savedRecipe.getId(), "Coffee", -10);
      fail("Expected IllegalArgumentException");
    } catch (IllegalArgumentException e) {
      assertEquals("Quantity must be greater than 0", e.getMessage());
    }
  }

  @Test
  void testRemoveIngredientFromRecipe() {
    RecipeDto recipeDto = new RecipeDto(0L, "Coffee", 50);
    RecipeDto savedRecipe = recipeService.createRecipe(recipeDto);
    recipeService.addIngredientToRecipe(savedRecipe.getId(), "Coffee", 10);
    recipeService.removeIngredientFromRecipe(savedRecipe.getId(), "Coffee");
    RecipeDto recipe = recipeService.getRecipeById(savedRecipe.getId());
    assertNull(recipe.getIngredients().get("Coffee"));
  }

  @Test
  void testRemoveNonExistentIngredientFromRecipe() {
    RecipeDto recipeDto = new RecipeDto(0L, "Coffee", 50);
    RecipeDto savedRecipe = recipeService.createRecipe(recipeDto);
    try {
      recipeService.removeIngredientFromRecipe(savedRecipe.getId(), "Tea");
      fail("Expected IllegalArgumentException");
    } catch (ResourceNotFoundException e) {
      assertEquals("Ingredient does not exist in recipe", e.getMessage());
    }
  }

  @Test
  void testUpdateIngredientAmountNeededInRecipe() {
    RecipeDto recipeDto = new RecipeDto(0L, "Coffee", 50);
    RecipeDto savedRecipe = recipeService.createRecipe(recipeDto);
    recipeService.addIngredientToRecipe(savedRecipe.getId(), "Coffee", 10);
    recipeService.updateIngredientAmountNeededInRecipe(savedRecipe.getId(), "Coffee", 20);
    RecipeDto recipe = recipeService.getRecipeById(savedRecipe.getId());
    assertEquals(20, recipe.getIngredients().get("Coffee"));
  }

  @Test
  void testUpdateNonExistentIngredientAmountNeededInRecipe() {
    RecipeDto recipeDto = new RecipeDto(0L, "Coffee", 50);
    RecipeDto savedRecipe = recipeService.createRecipe(recipeDto);
    try {
      recipeService.updateIngredientAmountNeededInRecipe(savedRecipe.getId(), "Tea", 20);
      fail("Expected IllegalArgumentException");
    } catch (ResourceNotFoundException e) {
      assertEquals("Ingredient does not exist in recipe", e.getMessage());
    }
  }

  @Test
  void testUpdateNegativeQuantityIngredientAmountNeededInRecipe() {
    RecipeDto recipeDto = new RecipeDto(0L, "Coffee", 50);
    RecipeDto savedRecipe = recipeService.createRecipe(recipeDto);
    recipeService.addIngredientToRecipe(savedRecipe.getId(), "Coffee", 10);
    try {
      recipeService.updateIngredientAmountNeededInRecipe(savedRecipe.getId(), "Coffee", -20);
      fail("Expected IllegalArgumentException");
    } catch (IllegalArgumentException e) {
      assertEquals("Quantity must be greater than 0", e.getMessage());
    }
  }
}
