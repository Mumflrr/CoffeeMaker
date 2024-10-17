package edu.ncsu.csc326.coffee_maker.services.impl;

import java.util.List;
import java.util.stream.Collectors;
import java.util.Collection;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import edu.ncsu.csc326.coffee_maker.dto.IngredientDto;
import edu.ncsu.csc326.coffee_maker.entity.Ingredient;
import edu.ncsu.csc326.coffee_maker.exception.DuplicateResourceException;
import edu.ncsu.csc326.coffee_maker.exception.ResourceNotFoundException;
import edu.ncsu.csc326.coffee_maker.mapper.IngredientMapper;
import edu.ncsu.csc326.coffee_maker.repositories.IngredientRepository;
import edu.ncsu.csc326.coffee_maker.services.IngredientService;

@Service
public class IngredientServiceImpl implements IngredientService {

    /** Connection to the repository to work with the DAO + database */
    @Autowired
    private IngredientRepository ingredientRepository;

    @Override
    public IngredientDto createIngredient ( final IngredientDto ingredientDto ) {
        final Ingredient ingredient = IngredientMapper.mapToIngredient( ingredientDto );

        // check if the ingredient already exists
        ingredientRepository.findByIngredientType( ingredient.getIngredientType() ).ifPresent(
                ( existingIngredient ) -> {
                    throw new DuplicateResourceException(
                            "Ingredient already exists with name " + existingIngredient.getIngredientType() );
                }
        );

        if ( ingredient.getAmount() < 0 ) {
            throw new IllegalArgumentException( "Amount cannot be negative" );
        }
 
        final Ingredient savedIngredient = ingredientRepository.save( ingredient );
        return IngredientMapper.mapToIngredientDto( savedIngredient );
    }

    @Override
    public IngredientDto getIngredientById ( final Long ingredientId ) {
        final Ingredient ingredient = ingredientRepository.findById( ingredientId ).orElseThrow(
                () -> new ResourceNotFoundException( "Ingredient does not exist with id " + ingredientId ) );
        return IngredientMapper.mapToIngredientDto( ingredient );
    }

    @Override
    public IngredientDto getIngredientByIngredientType ( final String ingredientType ) {
        final Ingredient ingredient = ingredientRepository.findByIngredientType( ingredientType ).orElseThrow(
                () -> new ResourceNotFoundException( "Ingredient does not exist with name " + ingredientType ) );
        return IngredientMapper.mapToIngredientDto( ingredient );
    }

    @Override
    public List<IngredientDto> getAllIngredients () {
        final List<Ingredient> ingredients = ingredientRepository.findAll();
        return ingredients.stream().map( ( ingredient ) -> IngredientMapper.mapToIngredientDto( ingredient ) )
                .collect( Collectors.toList() );
    }

    @Override
    public void deleteIngredient ( final Long ingredientId ) {
        final Ingredient ingredient = ingredientRepository.findById( ingredientId ).orElseThrow(
                () -> new ResourceNotFoundException( "Ingredient does not exist with id " + ingredientId ) );
        ingredientRepository.delete( ingredient );
    }

    @Override
    public void deleteAllIngredients () {
        ingredientRepository.deleteAll();
    }

    /**
     * Update an ingredient
     * @param ingredientId the id of the ingredient to update
     * @param ingredientDto the new ingredient data
     * 
     * @return the updated ingredient
     */
    @Override
    public IngredientDto updateIngredientById ( final Long ingredientId, final IngredientDto ingredientDto ) {
        final Ingredient ingredient = ingredientRepository.findById( ingredientId ).orElseThrow(
                () -> new ResourceNotFoundException( "Ingredient does not exist with id " + ingredientId ) );
        
        if ( ingredientDto.getAmount() < 0 ) {
            throw new IllegalArgumentException( "Amount cannot be negative" );
        }

        if ( !ingredientDto.getIngredientType().equals(ingredient.getIngredientType()) ) {
            throw new IllegalArgumentException( "Ingredient type cannot be changed" );
        }

        ingredient.setAmount( ingredientDto.getAmount() );
        final Ingredient savedIngredient = ingredientRepository.save( ingredient );
        return IngredientMapper.mapToIngredientDto( savedIngredient );
    }

    /**
     * Update an ingredient by its type
     * @param ingredientType the type of the ingredient to update
     * @param ingredientDto the new ingredient data
     * 
     * @return the updated ingredient
     */
    @Override
    public IngredientDto updateIngredientByIngredientType ( final String ingredientType, final IngredientDto ingredientDto ) {
        final Ingredient ingredient = ingredientRepository.findByIngredientType( ingredientType ).orElseThrow(
                () -> new ResourceNotFoundException( "Ingredient does not exist with name " + ingredientType ) );

        if ( ingredientDto.getAmount() < 0 ) {
            throw new IllegalArgumentException( "Amount cannot be negative" );
        }

        ingredient.setAmount( ingredientDto.getAmount() );
        final Ingredient savedIngredient = ingredientRepository.save( ingredient );
        return IngredientMapper.mapToIngredientDto( savedIngredient );
    }

    /**
     * Bulk update many ingredients at once
     * @param ingredientDtos the list of ingredients to update
     * 
     * @return the updated ingredients
     */
    @Override
    public IngredientDto[] updateMultipleIngredients ( final List<IngredientDto> ingredientDtos ) {
        // Check if the new ingredient amount is negative
        ingredientDtos.forEach(
            ( ingredientDto ) -> {
                if ( ingredientDto.getAmount() < 0 ) {
                    throw new IllegalArgumentException( "Amount cannot be negative" );
                }
            }
        );

        // Get all ingredients by ingredient type from the database and store them in a map with the ingredient type as the key
        // and the ingredient as the value
        final Map<String, Ingredient> ingredientMap = ingredientRepository.findAllByIngredientTypeIn(
            // Get the ingredient types from the ingredientDtos list
            ingredientDtos.stream().map( IngredientDto::getIngredientType ).collect( Collectors.toList() )
        ).stream().collect( Collectors.toMap( Ingredient::getIngredientType, ( ingredient ) -> ingredient ) );

        // Check if the ingredient type exists in the database
        ingredientDtos.forEach(
            ( ingredientDto ) -> {
                if ( !ingredientMap.containsKey( ingredientDto.getIngredientType() ) ) {
                    throw new ResourceNotFoundException( "Ingredient does not exist with name " + ingredientDto.getIngredientType() );
                }
            }
        );

        // Update the amount of the ingredients in the database
        ingredientDtos.forEach(
            ( ingredientDto ) -> {
                final Ingredient ingredient = ingredientMap.get( ingredientDto.getIngredientType() );
                ingredient.setAmount( ingredientDto.getAmount() );
            }
        );

        // Save the updated ingredients to the database
        final Collection<Ingredient> savedIngredients = ingredientRepository.saveAll( ingredientMap.values() );
        return savedIngredients.stream().map( IngredientMapper::mapToIngredientDto ).toArray( IngredientDto[]::new );
    }

    @Override
    public void deleteIngredientByIngredientType(String ingredientType) {
        final Ingredient ingredient = ingredientRepository.findByIngredientType( ingredientType ).orElseThrow(
                () -> new ResourceNotFoundException( "Ingredient does not exist with name " + ingredientType ) );
        ingredientRepository.delete( ingredient );
    }
}
