package edu.ncsu.csc326.wolfcafe.repositories;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase.Replace;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import edu.ncsu.csc326.wolfcafe.entity.Ingredient;
import edu.ncsu.csc326.wolfcafe.repository.IngredientRepository;
import jakarta.transaction.Transactional;

@DataJpaTest
@AutoConfigureTestDatabase ( replace = Replace.NONE )
class IngredientRepositoryTest {

    @Autowired
    private IngredientRepository ingredientRepository;

    private Long                 ingredient1Id;
    private Long                 ingredient2Id;

    @BeforeEach
    public void setUp () throws Exception {
        ingredientRepository.deleteAll();

        final Ingredient ingredient1 = new Ingredient( "Coffee", 5 );
        final Ingredient ingredient2 = new Ingredient( "Pumpkin Spice", 10 );

        ingredient1Id = ingredientRepository.save( ingredient1 ).getId();
        ingredient2Id = ingredientRepository.save( ingredient2 ).getId();

        System.out.println( ingredient1Id + " " + ingredient2Id );
    }

    @Test
    @Transactional
    public void testAddIngredients () {
        final Ingredient i1 = ingredientRepository.findById( ingredient1Id ).get();
        assertAll( "Ingredient contents", () -> assertEquals( ingredient1Id, i1.getId() ),
                () -> assertEquals( "coffee", i1.getIngredientType() ),
                () -> assertEquals( 5, i1.getAmount() ) );

        final Ingredient i2 = ingredientRepository.findById( ingredient2Id ).get();
        assertAll( "Ingredient contents", () -> assertEquals( ingredient2Id, i2.getId() ),
                () -> assertEquals( "pumpkin spice", i2.getIngredientType() ),
                () -> assertEquals( 10, i2.getAmount() ) );
    }

    @Test
    @Transactional
    public void testUpdateIngredients () {
        final Ingredient i1 = ingredientRepository.findById( ingredient1Id ).get();
        i1.setAmount( 10 );
        ingredientRepository.save( i1 );

        final Ingredient i2 = ingredientRepository.findById(ingredient2Id).get();
        i2.setAmount( 20 );

        final Ingredient i2Updated = ingredientRepository.save( i2 );

        assertAll( "Ingredient contents", () -> assertEquals( 10, i1.getAmount() ),
                () -> assertEquals( 20, i2Updated.getAmount() ) );
    }
}
