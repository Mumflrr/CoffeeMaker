package edu.ncsu.csc326.wolfcafe.repository;

import java.util.Optional;
import java.util.Collection;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import edu.ncsu.csc326.wolfcafe.entity.Ingredient;

@Repository
public interface IngredientRepository extends JpaRepository<Ingredient, Long> {
    Optional<Ingredient> findByIngredientType ( String ingredientType );

    // Find all by ingredient type
    Collection<Ingredient> findAllByIngredientTypeIn( List<String> ingredientType );
}
