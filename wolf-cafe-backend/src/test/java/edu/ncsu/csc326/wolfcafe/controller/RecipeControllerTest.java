package edu.ncsu.csc326.wolfcafe.controller;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import edu.ncsu.csc326.wolfcafe.TestUtils;
import edu.ncsu.csc326.wolfcafe.dto.RecipeDto;
import edu.ncsu.csc326.wolfcafe.entity.Ingredient;
import edu.ncsu.csc326.wolfcafe.entity.Recipe;
import edu.ncsu.csc326.wolfcafe.mapper.RecipeMapper;
import edu.ncsu.csc326.wolfcafe.repository.IngredientRepository;
import edu.ncsu.csc326.wolfcafe.repository.RecipeRepository;

/**
 * Tests the recipe controller
 *
 * @author Daniel Gartner
 */
@SpringBootTest
@AutoConfigureMockMvc
public class RecipeControllerTest {

    /** Mock MVC for testing controller */
    @Autowired
    private MockMvc          mvc;

    /** Reference to recipe repository */
    @Autowired
    private RecipeRepository recipeRepository;

    @Autowired
    private IngredientRepository ingredientRepository;

    /**
     * Delete recipes from repository before each test
     *
     * @throws Exception
     *             possibly
     */
    @BeforeEach
    public void setUp () throws Exception {
        recipeRepository.deleteAll();
        ingredientRepository.deleteAll();
    }

    /**
     * Tests creating a recipe
     *
     * @throws Exception
     *             possibly
     */
    @Test
    @Transactional
    @WithMockUser(username = "admin", roles = {"ADMIN", "STAFF"})
    public void testCreateRecipe () throws Exception {
        final RecipeDto recipeDto = new RecipeDto( 0L, "Mocha", 200 );

        mvc.perform( post( "/api/recipes" ).contentType( MediaType.APPLICATION_JSON )
                .content( TestUtils.asJsonString( recipeDto ) ).accept( MediaType.APPLICATION_JSON ) )
                .andExpect( status().isOk() ).andExpect( jsonPath( "$.name" ).value( "Mocha" ) )
                .andExpect( jsonPath( "$.price" ).value( "200" ) );

        final String recipe = mvc.perform( get( "/api/recipes" ) ).andDo( print() ).andExpect( status().isOk() )
                .andReturn().getResponse().getContentAsString();

        assertTrue( recipe.contains( "Mocha" ) );
    }

    @Test
    @Transactional
    @WithMockUser(username = "admin", roles = "ADMIN")
    public void testCreateRecipeWithInvalidPrice () throws Exception {
        final RecipeDto recipeDto = new RecipeDto( 0L, "Mocha", -200 );

        mvc.perform( post( "/api/recipes" ).contentType( MediaType.APPLICATION_JSON )
                .content( TestUtils.asJsonString( recipeDto ) ).accept( MediaType.APPLICATION_JSON ) )
                .andExpect( status().isBadRequest() );
    }

    @Test
    @Transactional
    @WithMockUser(username = "admin", roles = "ADMIN")
    public void testCreateRecipeThatAlreadyExists () throws Exception {
        final RecipeDto recipeDto = new RecipeDto( 0L, "Mocha", 200 );

        recipeRepository.save( RecipeMapper.mapToRecipe(recipeDto) );

        mvc.perform( post( "/api/recipes" ).contentType( MediaType.APPLICATION_JSON )
                .content( TestUtils.asJsonString( recipeDto ) ).accept( MediaType.APPLICATION_JSON ) )
                .andExpect( status().isConflict() );
    }

    /**
     * Test getting recipes
     *
     * @throws Exception
     *             possibly
     */
    @Test
    @Transactional
    @WithMockUser(username = "staff", roles = {"ADMIN", "STAFF"})
    public void testGetRecipes () throws Exception {
        final RecipeDto recipeDto = new RecipeDto( 0L, "Mocha", 200 );

        String recipe = mvc.perform( get( "/api/recipes" ) ).andDo( print() ).andExpect( status().isOk() ).andReturn()
                .getResponse().getContentAsString();

        assertFalse( recipe.contains( "Mocha" ) );

        mvc.perform( post( "/api/recipes" ).contentType( MediaType.APPLICATION_JSON )
                .content( TestUtils.asJsonString( recipeDto ) ).accept( MediaType.APPLICATION_JSON ) )
                .andExpect( status().isOk() ).andExpect( jsonPath( "$.name" ).value( "Mocha" ) )
                .andExpect( jsonPath( "$.price" ).value( "200" ) );

        recipe = mvc.perform( get( "/api/recipes/{name}", "Mocha" ) ).andDo( print() ).andExpect( status().isOk() )
                .andReturn().getResponse().getContentAsString();
        assertTrue( recipe.contains( "Mocha" ) );

    }
    
    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    public void testUpdateRecipe() throws Exception {
        final RecipeDto recipeDto = new RecipeDto( 0L, "Mocha", 200 );

        mvc.perform( post( "/api/recipes" ).contentType( MediaType.APPLICATION_JSON )
                .content( TestUtils.asJsonString( recipeDto ) ).accept( MediaType.APPLICATION_JSON ) )
                .andExpect( status().isOk() ).andExpect( jsonPath( "$.name" ).value( "Mocha" ) )
                .andExpect( jsonPath( "$.price" ).value( "200" ) );

        Recipe recipe = recipeRepository.findAll().get( 0 );

        final RecipeDto updatedRecipeDto = new RecipeDto( recipe.getId() , "Mocha", 300 );

        mvc.perform( put( "/api/recipes/{id}", recipe.getId() ).contentType( MediaType.APPLICATION_JSON )
                .content( TestUtils.asJsonString( updatedRecipeDto ) ).accept( MediaType.APPLICATION_JSON ) )
                .andExpect( status().isOk() ).andExpect( jsonPath( "$.name" ).value( "Mocha" ) )
                .andExpect( jsonPath( "$.price" ).value( "300" ) );
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    public void testUpdateRecipeWithInvalidPrice() throws Exception {
        final RecipeDto recipeDto = new RecipeDto( 0L, "Mocha", 200 );

        mvc.perform( post( "/api/recipes" ).contentType( MediaType.APPLICATION_JSON )
                .content( TestUtils.asJsonString( recipeDto ) ).accept( MediaType.APPLICATION_JSON ) )
                .andExpect( status().isOk() ).andExpect( jsonPath( "$.name" ).value( "Mocha" ) )
                .andExpect( jsonPath( "$.price" ).value( "200" ) );

        Recipe recipe = recipeRepository.findAll().get( 0 );

        final RecipeDto updatedRecipeDto = new RecipeDto( recipe.getId() , "Mocha", -300 );

        mvc.perform( put( "/api/recipes/{id}", recipe.getId() ).contentType( MediaType.APPLICATION_JSON )
                .content( TestUtils.asJsonString( updatedRecipeDto ) ).accept( MediaType.APPLICATION_JSON ) )
                .andExpect( status().isBadRequest() );
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    public void testUpdateRecipeWithIngredientWithNegativeAmount() throws Exception {
        final RecipeDto recipeDto = new RecipeDto( 0L, "Mocha", 200 );

        mvc.perform( post( "/api/recipes" ).contentType( MediaType.APPLICATION_JSON )
                .content( TestUtils.asJsonString( recipeDto ) ).accept( MediaType.APPLICATION_JSON ) )
                .andExpect( status().isOk() ).andExpect( jsonPath( "$.name" ).value( "Mocha" ) )
                .andExpect( jsonPath( "$.price" ).value( "200" ) );

        Recipe recipe = recipeRepository.findAll().get( 0 );

        final RecipeDto updatedRecipeDto = new RecipeDto( recipe.getId() , "Mocha", 300 );

        Ingredient Coffee = ingredientRepository.save(new Ingredient("Coffee", 100));
        Ingredient Milk = ingredientRepository.save(new Ingredient("Milk", 100));
        Ingredient Sugar = ingredientRepository.save(new Ingredient("Sugar", 100));

        updatedRecipeDto.addIngredient(Coffee.getIngredientType(), 1);
        updatedRecipeDto.addIngredient(Milk.getIngredientType(), 2);
        updatedRecipeDto.addIngredient(Sugar.getIngredientType(), -3);

        mvc.perform( put( "/api/recipes/{id}", recipe.getId() ).contentType( MediaType.APPLICATION_JSON )
                .content( TestUtils.asJsonString( updatedRecipeDto ) ).accept( MediaType.APPLICATION_JSON ) )
                .andExpect( status().isBadRequest() );
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    public void testUpdateRecipeThatDoesNotExist() throws Exception {
        final RecipeDto recipeDto = new RecipeDto( 0L, "Mocha", 200 );

        mvc.perform( put( "/api/recipes/{id}", 1 ).contentType( MediaType.APPLICATION_JSON )
                .content( TestUtils.asJsonString( recipeDto ) ).accept( MediaType.APPLICATION_JSON ) )
                .andExpect( status().isNotFound() );
    }

    /**
     * Tests deleting a recipe
     *
     * @throws Exception
     *             possibly
     */
    @Test
    // @Transactional
    @WithMockUser(username = "admin", roles = {"ADMIN", "STAFF"})
    public void testDeleteRecipe () throws Exception {
        final RecipeDto recipeDto = new RecipeDto( 0L, "Mocha", 200 );

        // Create the recipe
        mvc.perform( post( "/api/recipes" ).contentType( MediaType.APPLICATION_JSON )
                .content( TestUtils.asJsonString( recipeDto ) ).accept( MediaType.APPLICATION_JSON ) )
                .andExpect( status().isOk() ).andExpect( jsonPath( "$.name" ).value( "Mocha" ) )
                .andExpect( jsonPath( "$.price" ).value( 200 ) );

        String recipeList = mvc.perform( get( "/api/recipes" ) ).andExpect( status().isOk() ).andReturn().getResponse()
                .getContentAsString();

        assertTrue( recipeList.contains( "Mocha" ) );

        final Long recipeId = recipeRepository.findAll().get( 0 ).getId();
        // Delete the recipe
        mvc.perform( delete( "/api/recipes/{id}", recipeId ) ).andExpect( status().isOk() );

        // Verify the recipe has been deleted
        recipeList = mvc.perform( get( "/api/recipes" ) ).andExpect( status().isOk() ).andReturn().getResponse()
                .getContentAsString();

        assertFalse( recipeList.contains( "Mocha" ) );
    }
   
}
