package edu.ncsu.csc326.wolfcafe.services;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import edu.ncsu.csc326.wolfcafe.dto.IngredientDto;
import edu.ncsu.csc326.wolfcafe.exception.DuplicateResourceException;
import edu.ncsu.csc326.wolfcafe.service.IngredientService;

@SpringBootTest
public class IngredientServiceTest {
	
    @Autowired
    private IngredientService ingredientService;

    @BeforeEach
    public void setUp () throws Exception {
        ingredientService.deleteAllIngredients();
    }

    @Test
    @Transactional
    public void testCreateIngredient () {

        final IngredientDto ingredient1 = new IngredientDto( "CoFfEe", 5 );

        final IngredientDto createdIngredient1 = ingredientService.createIngredient( ingredient1 );
        
        assertThrows(DuplicateResourceException.class, () -> ingredientService.createIngredient(ingredient1));
        assertAll( "Ingredient contents",
                () -> assertEquals( "coffee", createdIngredient1.getIngredientType() ),
                () -> assertEquals( 5, createdIngredient1.getAmount() ) );

        final IngredientDto ingredient2 = new IngredientDto( "PUMPKIN spice", 10 );
        final IngredientDto createdIngredient2 = ingredientService.createIngredient( ingredient2 );
        assertAll( "Ingredient contents",
                () -> assertEquals( "pumpkin spice", createdIngredient2.getIngredientType() ),
                () -> assertEquals( 10, createdIngredient2.getAmount() ) );
    }

    @Test
    @Transactional
    public void testGetIngredientById () {

        final IngredientDto ingredient1 = new IngredientDto( "coffee", 5 );

        final IngredientDto createdIngredient1 = ingredientService.createIngredient( ingredient1 );
        final IngredientDto fetchedIngredient1 = ingredientService.getIngredientById( createdIngredient1.getId() );
        assertAll( "Ingredient contents",
                () -> assertEquals( "coffee", fetchedIngredient1.getIngredientType() ),
                () -> assertEquals( 5, fetchedIngredient1.getAmount() ) );

        final IngredientDto ingredient2 = new IngredientDto( "pumpkin spice", 10 );
        final IngredientDto createdIngredient2 = ingredientService.createIngredient( ingredient2 );
        final IngredientDto fetchedIngredient2 = ingredientService.getIngredientById( createdIngredient2.getId() );
        assertAll( "Ingredient contents",
                () -> assertEquals( "pumpkin spice", fetchedIngredient2.getIngredientType() ),
                () -> assertEquals( 10, fetchedIngredient2.getAmount() ) );
        
        List<IngredientDto> ingredients = ingredientService.getAllIngredients();
        assertAll( "Ingredient contents",
        		() -> assertEquals( "coffee", ingredients.get(0).getIngredientType() ),
        		() -> assertEquals( "pumpkin spice", ingredients.get(1).getIngredientType()));
    }
    
    @Test
    @Transactional
    public void testGetAllIngredientsAndDelete () {
        final IngredientDto ingredient1 = new IngredientDto( "coffee", 5 );
        final IngredientDto ingredient2 = new IngredientDto( "pumpkin spice", 10 );

        Long ingredient1Id = ingredientService.createIngredient( ingredient1 ).getId();
        ingredientService.createIngredient( ingredient2 ).getId();
        
        final List<IngredientDto> ingredients1 = ingredientService.getAllIngredients();
        
        assertAll( "Ingredient contents",
        		() -> assertEquals(2, ingredients1.size()),
        		() -> assertEquals( "coffee", ingredients1.get(0).getIngredientType() ),
        		() -> assertEquals( 5, ingredients1.get(0).getAmount() ),
        		() -> assertEquals( "pumpkin spice", ingredients1.get(1).getIngredientType() ),
        		() -> assertEquals( 10, ingredients1.get(1).getAmount() ));
        
        ingredientService.deleteIngredient(ingredient1Id);
        
        final List<IngredientDto> ingredients2 = ingredientService.getAllIngredients();
        assertAll( "Ingredient contents",
        		() -> assertEquals(1, ingredients2.size()),
        		() -> assertEquals( "pumpkin spice", ingredients2.get(0).getIngredientType() ),
        		() -> assertEquals( 10, ingredients2.get(0).getAmount() ));
        
        ingredientService.createIngredient( ingredient1 );
        
        ingredientService.deleteAllIngredients();
        final List<IngredientDto> ingredients3 = ingredientService.getAllIngredients();
        assertTrue(ingredients3.isEmpty());
        
        
        
    }

    @Test
    @Transactional
    public void testUpdateIngredientByIngredientType () {
        final IngredientDto ingredient1 = new IngredientDto( "coffee", 5 );
        final IngredientDto createdIngredient1 = ingredientService.createIngredient( ingredient1 );

        final IngredientDto updatedIngredient1 = new IngredientDto( "coffee", 10 );
        final IngredientDto updatedIngredientDto1 = ingredientService.updateIngredientByIngredientType( "coffee", updatedIngredient1 );
        assertAll( "Ingredient contents",
                () -> assertEquals( "coffee", updatedIngredientDto1.getIngredientType() ),
                () -> assertEquals( 10, updatedIngredientDto1.getAmount() ) );

        final IngredientDto ingredient2 = new IngredientDto( "pumpkin spice", 10 );
        final IngredientDto createdIngredient2 = ingredientService.createIngredient( ingredient2 );

        final IngredientDto updatedIngredient2 = new IngredientDto( "pumpkin spice", 20 );
        final IngredientDto updatedIngredientDto2 = ingredientService.updateIngredientByIngredientType( "pumpkin spice", updatedIngredient2 );
        assertAll( "Ingredient contents",
                () -> assertEquals( "pumpkin spice", updatedIngredientDto2.getIngredientType() ),
                () -> assertEquals( 20, updatedIngredientDto2.getAmount() ) );
    }

    @Test
    @Transactional
    public void testUpdateIngredientById () {
        final IngredientDto ingredient1 = new IngredientDto( "coffee", 5 );
        final IngredientDto createdIngredient1 = ingredientService.createIngredient( ingredient1 );

        final IngredientDto updatedIngredient1 = new IngredientDto( "coffee", 10 );
        final IngredientDto updatedIngredientDto1 = ingredientService.updateIngredientById( createdIngredient1.getId(), updatedIngredient1 );
        assertAll( "Ingredient contents",
                () -> assertEquals( "coffee", updatedIngredientDto1.getIngredientType() ),
                () -> assertEquals( 10, updatedIngredientDto1.getAmount() ) );

        final IngredientDto ingredient2 = new IngredientDto( "pumpkin spice", 10 );
        final IngredientDto createdIngredient2 = ingredientService.createIngredient( ingredient2 );

        final IngredientDto updatedIngredient2 = new IngredientDto( "pumpkin spice", 20 );
        final IngredientDto updatedIngredientDto2 = ingredientService.updateIngredientById( createdIngredient2.getId(), updatedIngredient2 );
        assertAll( "Ingredient contents",
                () -> assertEquals( "pumpkin spice", updatedIngredientDto2.getIngredientType() ),
                () -> assertEquals( 20, updatedIngredientDto2.getAmount() ) );
    }
    
    @Test
    @Transactional
    public void testGetAllIngredients() {
        final IngredientDto ingredient1 = new IngredientDto( "coffee", 5 );
        final IngredientDto ingredient2 = new IngredientDto( "pumpkin spice", 10 );

        ingredientService.createIngredient( ingredient1 );
        ingredientService.createIngredient( ingredient2 );
        
        List<IngredientDto> ingredients = ingredientService.getAllIngredients();
        assertAll( "Ingredient contents",
        		() -> assertEquals( "coffee", ingredients.get(0).getIngredientType() ),
        		() -> assertEquals( "pumpkin spice", ingredients.get(1).getIngredientType()));
    }
}
