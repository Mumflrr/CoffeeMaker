package edu.ncsu.csc326.coffee_maker.controllers;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import edu.ncsu.csc326.coffee_maker.dto.IngredientDto;
import edu.ncsu.csc326.coffee_maker.exception.DuplicateResourceException;
import edu.ncsu.csc326.coffee_maker.exception.ResourceNotFoundException;
import edu.ncsu.csc326.coffee_maker.services.IngredientService;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PathVariable;

@CrossOrigin ( "*" )
@RestController
@RequestMapping ( "/api/ingredients" )
public class IngredientController {

    /** Connection to RecipeService */
    @Autowired
    private IngredientService ingredientService;

    @GetMapping
    public ResponseEntity<?> getIngredients () {
        final List<IngredientDto> ingredientDtos = ingredientService.getAllIngredients();
        return ResponseEntity.ok( ingredientDtos );
    }
  
    @PostMapping
    public ResponseEntity<?> createIngredient ( @RequestBody final IngredientDto ingredientDto ) {
        try {
            final IngredientDto savedIngredientDto = ingredientService.createIngredient( ingredientDto );
            return ResponseEntity.ok( savedIngredientDto );
        } catch (DuplicateResourceException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body( e.getMessage() );
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body( e.getMessage() );
        }
    }

    @PutMapping ( "/{type}" )
    public ResponseEntity<?> updateIngredientByType ( @PathVariable final String type, @RequestBody final IngredientDto ingredientDto ) {
        try {
            final IngredientDto updatedIngredientDto = ingredientService.updateIngredientByIngredientType( type, ingredientDto );
            return ResponseEntity.ok( updatedIngredientDto );
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body( e.getMessage() );
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body( e.getMessage() );
        }
    }

    /**
     * Bulk update many ingredients at once
     */
    @PutMapping
    public ResponseEntity<?> updateIngredients ( @RequestBody final IngredientDto[] ingredientDtos ) {
        try {
            final IngredientDto[] updatedIngredientDtos = ingredientService.updateMultipleIngredients( List.of( ingredientDtos ) );
            return ResponseEntity.ok( updatedIngredientDtos );
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body( e.getMessage() );
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body( e.getMessage() );
        }
    }

    /**
     * Delete an ingredient by its type
     * @param type the type of the ingredient
     * @return the deleted ingredient
     */
    @DeleteMapping ( "/{type}" )
    public ResponseEntity<?> deleteIngredientByType ( @PathVariable final String type ) {
        try {
            ingredientService.deleteIngredientByIngredientType( type );
            return ResponseEntity.ok().build();
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body( e.getMessage() );
        }
    }
}
