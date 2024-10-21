package edu.ncsu.csc326.wolfcafe.services;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import edu.ncsu.csc326.wolfcafe.dto.IngredientDto;
import edu.ncsu.csc326.wolfcafe.dto.InventoryDto;
import edu.ncsu.csc326.wolfcafe.service.IngredientService;
import edu.ncsu.csc326.wolfcafe.service.InventoryService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;

/**
 * Tests InventoryServiceImpl.
 */
@SpringBootTest
public class InventoryServiceTest {
	
	/** Reference to InventoryService (and InventoryServiceImpl). */
	@Autowired
	private InventoryService inventoryService;
	
	@Autowired
	private IngredientService ingredientService;
	
	/** Reference to EntityManager */
	@Autowired
	private EntityManager entityManager;
	
	/**
	 * Sets up the test case.  We assume only one inventory row. Because inventory is
	 * treated as a singleton (only one row), we must truncate for 
	 * auto increment on the id to work correctly.
	 * @throws java.lang.Exception if error
	 */
	@BeforeEach
	public void setUp() throws Exception {
		ingredientService.deleteAllIngredients();
		Query query = entityManager.createNativeQuery("TRUNCATE TABLE inventory");
		query.executeUpdate();
	}
	
	/**
	 * Tests InventoryService.createInventory().
	 */
	@Test
	@Transactional
	public void testCreateInventory() {
		IngredientDto water = new IngredientDto("water", 6);
		IngredientDto seaSalt = new IngredientDto("sea salt", 9);
		IngredientDto programmerTears = new IngredientDto("programmer tears", 11);
		ingredientService.createIngredient(water);
		ingredientService.createIngredient(seaSalt);
		ingredientService.createIngredient(programmerTears);

		InventoryDto ivt = inventoryService.getInventory();
		//Check contents of returned InventoryDto
		assertAll("InventoryDto contents",
				() -> assertEquals(1L, ivt.getId()),
				() -> assertEquals(water.getAmount(), ivt.getIngredientQuantity(water.getIngredientType())),
				() -> assertEquals(seaSalt.getAmount(), ivt.getIngredientQuantity(seaSalt.getIngredientType())),
				() -> assertEquals(programmerTears.getAmount(), ivt.getIngredientQuantity(programmerTears.getIngredientType())));
	}
	
	/**
	 * Tests InventoryService.updateInventory()
	 */
	@Test
	@Transactional
	public void testUpdateInventory() {
	    // Set up initial ingredients
	    IngredientDto water = new IngredientDto("water", 10);
	    IngredientDto coffee = new IngredientDto("coffee", 5);
	    ingredientService.createIngredient(water);
	    ingredientService.createIngredient(coffee);

	    // Get the initial inventory
	    InventoryDto initialInventory = inventoryService.getInventory();

	    // Update the inventory
	    initialInventory.setIngredientQuantity("water", 15);
	    initialInventory.setIngredientQuantity("coffee", 8);
	    inventoryService.updateInventory(initialInventory);

	    // Retrieve the updated inventory
	    InventoryDto updatedInventory = inventoryService.getInventory();

	    // Assert the updated quantities
	    assertAll("Updated inventory contents",
	        () -> assertEquals(1L, updatedInventory.getId(), "Inventory ID should be 1"),
	        () -> assertEquals(15, updatedInventory.getIngredientQuantity("water"), "Water quantity should be 15"),
	        () -> assertEquals(8, updatedInventory.getIngredientQuantity("coffee"), "Coffee quantity should be 8")
	    );
	}
}
