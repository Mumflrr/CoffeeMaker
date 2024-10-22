/**
 * 
 */
package edu.ncsu.csc326.wolfcafe.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.util.HashMap;
import java.util.Map;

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
import edu.ncsu.csc326.wolfcafe.dto.InventoryDto;
import edu.ncsu.csc326.wolfcafe.entity.Ingredient;
import edu.ncsu.csc326.wolfcafe.repository.IngredientRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;

/**
 * 
 */
@SpringBootTest
@AutoConfigureMockMvc
public class InventoryControllerTest {
		
	/** Mock MVC for testing controller */
	@Autowired
	private MockMvc mvc;
	
	/** Reference to EntityManager */
	@Autowired
	private EntityManager entityManager;
	
	@Autowired
	private IngredientRepository ingredientRepository;

	/**
	 * Sets up the test case.  We assume only one inventory row. Because inventory is
	 * treated as a singleton (only one row), we must truncate for 
	 * auto increment on the id to work correctly.
	 * @throws java.lang.Exception if error
	 */
	@BeforeEach
	public void setUp() throws Exception {
		ingredientRepository.deleteAll();
		Query query = entityManager.createNativeQuery("TRUNCATE TABLE inventory");
		query.executeUpdate();
	}

	/**
	 * Tests the GET /api/inventory endpoint.
	 * @throws Exception if issue when running the test.
	 */
	@Test
	@Transactional
	@WithMockUser(username = "admin", roles = "ADMIN")
	public void testGetInventory() throws Exception {
		Ingredient water = new Ingredient("water", 6);
		Ingredient seaSalt = new Ingredient("sea salt", 9);
		Ingredient programmerTears = new Ingredient("programmer tears", 11);

		ingredientRepository.save(water);
		ingredientRepository.save(seaSalt);
		ingredientRepository.save(programmerTears);
		
		Map<String, Integer> ivtMap = new HashMap<String, Integer>();
		ivtMap.put("water", Integer.valueOf(6));
		ivtMap.put("sea salt", Integer.valueOf(9));
		ivtMap.put("programmer tears", Integer.valueOf(11));
		InventoryDto expectedInventory = new InventoryDto(1L, ivtMap);
		
		mvc.perform(get("/api/inventory"))
			.andExpect(status().isOk())
			.andExpect(content().string(TestUtils.asJsonString(expectedInventory)));
			
	}

	/**
	 * Tests the PUT /api/inventory endpoint.
	 * @throws Exception if issue when running the test.
	 */
	@Test
	@Transactional
	@WithMockUser(username = "admin", roles = "ADMIN")
	public void testUpdateInventory() throws Exception {
		Ingredient water = new Ingredient("water", 6);
		Ingredient seaSalt = new Ingredient("sea salt", 9);
		Ingredient programmerTears = new Ingredient("programmer tears", 11);

		ingredientRepository.save(water);
		ingredientRepository.save(seaSalt);
		ingredientRepository.save(programmerTears);
		
		Map<String, Integer> ivtMap = new HashMap<String, Integer>();
		ivtMap.put("water", 6);
		ivtMap.put("sea salt", 9);
		ivtMap.put("programmer tears", 11);
		InventoryDto expectedInventory = new InventoryDto(1L, ivtMap);
		
		mvc.perform(get("/api/inventory"))
				.andExpect(status().isOk())
				.andExpect(content().string(TestUtils.asJsonString(expectedInventory)));

		
		Map<String, Integer> ivtMapNew = new HashMap<String, Integer>();
		ivtMapNew.put("water", 13);
		ivtMapNew.put("sea salt", 14);
		ivtMapNew.put("programmer tears", 15);

		InventoryDto updatedInventory = new InventoryDto(1L, ivtMapNew);
		
		mvc.perform(put("/api/inventory")
				.contentType(MediaType.APPLICATION_JSON)
				.content(TestUtils.asJsonString(updatedInventory))
				.accept(MediaType.APPLICATION_JSON))
				.andExpect(status().isOk());
		
		mvc.perform(get("/api/inventory"))
		.andExpect(content().string(TestUtils.asJsonString(updatedInventory)))
		.andExpect(status().isOk());

				
	}
	
}
