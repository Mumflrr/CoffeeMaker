/**
 *
 */
package edu.ncsu.csc326.wolfcafe.repositories;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase.Replace;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import edu.ncsu.csc326.wolfcafe.entity.Ingredient;
import edu.ncsu.csc326.wolfcafe.entity.Recipe;
import edu.ncsu.csc326.wolfcafe.repository.RecipeRepository;

/**
 * Tests Recipe repository
 */
@DataJpaTest
@AutoConfigureTestDatabase ( replace = Replace.NONE )
class RecipeRepositoryTest {

    /** Reference to recipe repository */
    @Autowired
    private RecipeRepository recipeRepository;

    /**
     * Sets up the test case.
     *
     * @throws java.lang.Exception
     *             if error
     */
    @BeforeEach
    public void setUp () throws Exception {
        recipeRepository.deleteAll();

        final Recipe recipe1 = new Recipe( 1L, "Coffee", 50 );
        final Recipe recipe2 = new Recipe( 2L, "Latte", 100 );

        recipeRepository.save( recipe1 );
        recipeRepository.save( recipe2 );
    }

    @Test
    public void testGetRecipeByName1 () {
        final Optional<Recipe> recipe = recipeRepository.findByName( "Coffee" );
        final Recipe actualRecipe = recipe.get();
        assertAll( "Recipe contents", () -> assertEquals( "Coffee", actualRecipe.getName() ) );
    }

    @Test
    public void testGetRecipeByName2 () {
        final Optional<Recipe> recipe = recipeRepository.findByName( "Latte" );
        final Recipe actualRecipe = recipe.get();
        assertAll( "Recipe contents", () -> assertEquals( "Latte", actualRecipe.getName() ),
                () -> assertEquals( 100, actualRecipe.getPrice() ) );
    }

    @Test
    public void testGetRecipeByNameInvalid () {
        final Optional<Recipe> recipe = recipeRepository.findByName( "Unknown" );
        assertTrue( recipe.isEmpty() );
    }

    @Test
    public void testAddIngredients () {
        final Recipe recipe1 = new Recipe( 1L, "Coffee", 500 );
        recipe1.addIngredient( new Ingredient( "Coffee", 3 ).getIngredientType(), 1 );
        recipe1.addIngredient( new Ingredient( "Pumpkin Spice", 2 ).getIngredientType(), 2 );
        recipe1.addIngredient( new Ingredient( "Milk", 1 ).getIngredientType(), 3 );

        final Recipe savedRecipe = recipeRepository.save( recipe1 );
        final Optional<Recipe> retrievedRecipe = recipeRepository.findById( savedRecipe.getId() );
        assertAll( "Recipe contents", () -> assertEquals( savedRecipe.getId(), retrievedRecipe.get().getId() ),
                () -> assertEquals( "Coffee", retrievedRecipe.get().getName() ),
                () -> assertEquals( 500, retrievedRecipe.get().getPrice() ),
                () -> assertEquals( 3, retrievedRecipe.get().getIngredients().size() ) );
        
        retrievedRecipe.get().getIngredients().forEach( ( k, v ) -> {
            if ( k.equals( "Coffee" ) ) {
                assertEquals( 1, v );
            } else if ( k.equals( "Pumpkin Spice" ) ) {
                assertEquals( 2, v );
            } else if ( k.equals( "Milk" ) ) {
                assertEquals( 3, v );
            }
        } );
    }

}
