package edu.ncsu.csc326.wolfcafe.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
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
import edu.ncsu.csc326.wolfcafe.dto.IngredientDto;
import edu.ncsu.csc326.wolfcafe.mapper.IngredientMapper;
import edu.ncsu.csc326.wolfcafe.repository.IngredientRepository;

@SpringBootTest
@AutoConfigureMockMvc
public class IngredientControllerTest {

    /** Mock MVC for testing controller */
    @Autowired
    private MockMvc mvc;

    @Autowired
    private IngredientRepository ingredientRepository;

    @BeforeEach
    void setUp () {
        // clear all ingredients
        ingredientRepository.deleteAll();
    }
    
    @Test
    @Transactional
    @WithMockUser(username = "admin", roles = "ADMIN")
    void testCreateIngredient () throws Exception {
        final IngredientDto ingredient1 = new IngredientDto( "Coffee", 5 );

        mvc.perform( post( "/api/ingredients" ).contentType( MediaType.APPLICATION_JSON )
                .content( TestUtils.asJsonString( ingredient1 ) ).accept( MediaType.APPLICATION_JSON ) )
                .andExpect( status().isOk() ).andExpect( jsonPath( "$.amount" ).value( "5" ) )
                .andExpect( jsonPath( "$.ingredientType" ).value( "coffee" ) );
    }

    @Test
    @Transactional
    @WithMockUser(username = "admin", roles = "ADMIN")
    void testCreateIngredientWithInvalidAmount () throws Exception {
        final IngredientDto ingredient1 = new IngredientDto( "Coffee", -5 );

        mvc.perform( post( "/api/ingredients" ).contentType( MediaType.APPLICATION_JSON )
                .content( TestUtils.asJsonString( ingredient1 ) ).accept( MediaType.APPLICATION_JSON ) )
                .andExpect( status().isBadRequest() );
    }

    @Test
    @Transactional
    @WithMockUser(username = "admin", roles = "ADMIN")
    void testCreatingDuplicateIngredient () throws Exception {
        final IngredientDto ingredient1 = new IngredientDto( "Coffee", 5 );

        mvc.perform( post( "/api/ingredients" ).contentType( MediaType.APPLICATION_JSON )
                .content( TestUtils.asJsonString( ingredient1 ) ).accept( MediaType.APPLICATION_JSON ) )
                .andExpect( status().isOk() ).andExpect( jsonPath( "$.amount" ).value( "5" ) )
                .andExpect( jsonPath( "$.ingredientType" ).value( "coffee" ) );

        mvc.perform( post( "/api/ingredients" ).contentType( MediaType.APPLICATION_JSON )
                .content( TestUtils.asJsonString( ingredient1 ) ).accept( MediaType.APPLICATION_JSON ) )
                .andExpect( status().isConflict() );
    }

    @Test
    @Transactional
    @WithMockUser(username = "staff", roles = "STAFF")
    void testUpdateIngredient () throws Exception {
        final IngredientDto ingredient1 = new IngredientDto( "Coffee", 5 );

        ingredientRepository.save( IngredientMapper.mapToIngredient(ingredient1) );

        final IngredientDto updatedIngredient = new IngredientDto( "Coffee", 10 );

        mvc.perform( put( "/api/ingredients/Coffee" ).contentType( MediaType.APPLICATION_JSON )
                .content( TestUtils.asJsonString( updatedIngredient ) ).accept( MediaType.APPLICATION_JSON ) )
                .andExpect( status().isOk() ).andExpect( jsonPath( "$.amount" ).value( "10" ) )
                .andExpect( jsonPath( "$.ingredientType" ).value( "coffee" ) );
    }

    @Test
    @Transactional
    @WithMockUser(username = "admin", roles = "ADMIN")
    void testUpdateIngredientWithInvalidAmount () throws Exception {
        final IngredientDto ingredient1 = new IngredientDto( "Coffee", 5 );

        ingredientRepository.save( IngredientMapper.mapToIngredient(ingredient1) );

        final IngredientDto updatedIngredient = new IngredientDto( "Coffee", -10 );

        mvc.perform( put( "/api/ingredients/Coffee" ).contentType( MediaType.APPLICATION_JSON )
                .content( TestUtils.asJsonString( updatedIngredient ) ).accept( MediaType.APPLICATION_JSON ) )
                .andExpect( status().isBadRequest() );
    }

    @Test
    @Transactional
    @WithMockUser(username = "admin", roles = "ADMIN")
    void testUpdateNonExistingIngredient () throws Exception {
        final IngredientDto updatedIngredient = new IngredientDto( "Coffee", 10 );

        mvc.perform( put( "/api/ingredients/Coffee" ).contentType( MediaType.APPLICATION_JSON )
                .content( TestUtils.asJsonString( updatedIngredient ) ).accept( MediaType.APPLICATION_JSON ) )
                .andExpect( status().isNotFound() );
    }

    @Test
    @Transactional
    @WithMockUser(username = "admin", roles = "ADMIN")
    void testUpdateMultipleIngredients () throws Exception {
        final IngredientDto ingredient1 = new IngredientDto( "Coffee", 5 );
        final IngredientDto ingredient2 = new IngredientDto( "Milk", 10 );

        ingredientRepository.save( IngredientMapper.mapToIngredient(ingredient1) );
        ingredientRepository.save( IngredientMapper.mapToIngredient(ingredient2) );

        final IngredientDto updatedIngredient1 = new IngredientDto( "Coffee", 10 );
        final IngredientDto updatedIngredient2 = new IngredientDto( "Milk", 20 );

        mvc.perform( put( "/api/ingredients" ).contentType( MediaType.APPLICATION_JSON )
                .content( TestUtils.asJsonString( new IngredientDto[] { updatedIngredient1, updatedIngredient2 } ) )
                .accept( MediaType.APPLICATION_JSON ) ).andExpect( status().isOk() )
                .andExpect( jsonPath( "$[0].amount" ).value( "10" ) ).andExpect( jsonPath( "$[0].ingredientType" ).value( "coffee" ) )
                .andExpect( jsonPath( "$[1].amount" ).value( "20" ) ).andExpect( jsonPath( "$[1].ingredientType" ).value( "milk" ) );
    }

    @Test
    @Transactional
    @WithMockUser(username = "admin", roles = "ADMIN")
    void testUpdateMultipleIngredientsWithInvalidAmount () throws Exception {
        final IngredientDto ingredient1 = new IngredientDto( "Coffee", 5 );
        final IngredientDto ingredient2 = new IngredientDto( "Milk", 10 );

        ingredientRepository.save( IngredientMapper.mapToIngredient(ingredient1) );
        ingredientRepository.save( IngredientMapper.mapToIngredient(ingredient2) );

        final IngredientDto updatedIngredient1 = new IngredientDto( "Coffee", -10 );
        final IngredientDto updatedIngredient2 = new IngredientDto( "Milk", 20 );

        mvc.perform( put( "/api/ingredients" ).contentType( MediaType.APPLICATION_JSON )
                .content( TestUtils.asJsonString( new IngredientDto[] { updatedIngredient1, updatedIngredient2 } ) )
                .accept( MediaType.APPLICATION_JSON ) ).andExpect( status().isBadRequest() );
    }

    @Test
    @Transactional
    @WithMockUser(username = "admin", roles = "ADMIN")
    void testUpdateMultipleIngredientsWithNonExistingIngredient () throws Exception {
        final IngredientDto ingredient1 = new IngredientDto( "Coffee", 5 );

        ingredientRepository.save( IngredientMapper.mapToIngredient(ingredient1) );

        final IngredientDto updatedIngredient1 = new IngredientDto( "Coffee", 10 );
        final IngredientDto updatedIngredient2 = new IngredientDto( "Milk", 20 );

        mvc.perform( put( "/api/ingredients" ).contentType( MediaType.APPLICATION_JSON )
                .content( TestUtils.asJsonString( new IngredientDto[] { updatedIngredient1, updatedIngredient2 } ) )
                .accept( MediaType.APPLICATION_JSON ) ).andExpect( status().isNotFound() );
    }

    @Test
    @Transactional
    @WithMockUser(username = "admin", roles = "ADMIN")
    void testGetIngredients () throws Exception {
        final IngredientDto ingredient1 = new IngredientDto( "Coffee", 5 );
        final IngredientDto ingredient2 = new IngredientDto( "Milk", 10 );

        ingredientRepository.save( IngredientMapper.mapToIngredient(ingredient1) );
        ingredientRepository.save( IngredientMapper.mapToIngredient(ingredient2) );

        mvc.perform( get( "/api/ingredients" ).accept( MediaType.APPLICATION_JSON ) ).andExpect( status().isOk() )
                .andExpect( jsonPath( "$[0].amount" ).value( "5" ) ).andExpect( jsonPath( "$[0].ingredientType" ).value( "coffee" ) )
                .andExpect( jsonPath( "$[1].amount" ).value( "10" ) ).andExpect( jsonPath( "$[1].ingredientType" ).value( "milk" ) );
    }

    @Test
    @Transactional
    @WithMockUser(username = "admin", roles = "ADMIN")
    void testDeleteIngredient () throws Exception {
        final IngredientDto ingredient1 = new IngredientDto( "Coffee", 5 );

        ingredientRepository.save( IngredientMapper.mapToIngredient(ingredient1) );

        mvc.perform( delete( "/api/ingredients/Coffee" ).accept( MediaType.APPLICATION_JSON ) ).andExpect( status().isOk() );

        mvc.perform( get( "/api/ingredients" ).accept( MediaType.APPLICATION_JSON ) ).andExpect( status().isOk() )
                .andExpect( jsonPath( "$" ).isEmpty() );
    }

    @Test
    @Transactional
    @WithMockUser(username = "admin", roles = "ADMIN")
    void testDeleteNonExistingIngredient () throws Exception {
        mvc.perform( delete( "/api/ingredients/Coffee" ).accept( MediaType.APPLICATION_JSON ) ).andExpect( status().isNotFound() );
    }
}
