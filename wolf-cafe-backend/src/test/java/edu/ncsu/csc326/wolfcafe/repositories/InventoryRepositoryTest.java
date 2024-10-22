package edu.ncsu.csc326.wolfcafe.repositories;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase.Replace;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import edu.ncsu.csc326.wolfcafe.entity.Ingredient;
import edu.ncsu.csc326.wolfcafe.entity.Inventory;
import edu.ncsu.csc326.wolfcafe.repository.IngredientRepository;
import edu.ncsu.csc326.wolfcafe.repository.InventoryRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;

/**
 * Tests InventoryRepository.  Uses the real database - not an embedded one.
 */
@DataJpaTest
@AutoConfigureTestDatabase(replace = Replace.NONE)
public class InventoryRepositoryTest {
	
	/** Reference to inventory repository */
	@Autowired
	private InventoryRepository inventoryRepository;
	
	/** Reference to EntityManager */
	@Autowired
	private TestEntityManager testEntityManager;
	
	@Autowired
	private IngredientRepository ingredientRepository;
	
	/** Reference to inventory */
	private Inventory inventory;

	/**
	 * Sets up the test case.  We assume only one inventory row.
	 * @throws java.lang.Exception if error
	 */
	@BeforeEach
	public void setUp() throws Exception {
		ingredientRepository.deleteAll();
		EntityManager entityManager = testEntityManager.getEntityManager();
		Query query = entityManager.createNativeQuery("TRUNCATE TABLE inventory");
		query.executeUpdate();
		
		Ingredient water = new Ingredient("water", 6);
		Ingredient seaSalt = new Ingredient("sea salt", 9);
		Ingredient programmerTears = new Ingredient("programmer tears", 11);

		ingredientRepository.save(water);
		ingredientRepository.save(seaSalt);
		ingredientRepository.save(programmerTears);
		
		//Make sure that Inventory always has an id of 1L.
		inventory = new Inventory();
		inventoryRepository.save(inventory);
	}


	/**
	 * Test saving the inventory and retrieving from the repository.
	 * Mainly for coverage since we're not really worried about saving and getting inventories with
	 * our implementation
	 * 
	 */
	@Test
	public void testSaveAndGetInventory() {
		Inventory fetchedInventory = inventoryRepository.findById(1L).get();
		assertEquals(1L, fetchedInventory.getId());
	}
	
	/**
	 * Tests updating the inventory
	 */
	@Test
	public void testUpdateInventory() {
		Inventory fetchedInventory = inventoryRepository.findById(1L).get();
		fetchedInventory.setIngredientQuantity("water", 13);
		fetchedInventory.setIngredientQuantity("sea salt", 3);
		fetchedInventory.setIngredientQuantity("programmer tears", 4);
		
		Inventory updatedInventory = inventoryRepository.save(fetchedInventory);
		
		assertAll("Inventory contents",
				() -> assertEquals(1L, updatedInventory.getId()),
				() -> assertEquals(13, updatedInventory.getIngredientQuantity("water")),
				() -> assertEquals(3, updatedInventory.getIngredientQuantity("sea salt")),
				() -> assertEquals(4, updatedInventory.getIngredientQuantity("programmer tears")));
	}
}
