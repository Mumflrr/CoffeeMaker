
package edu.ncsu.csc326.coffee_maker.services.impl;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import edu.ncsu.csc326.coffee_maker.dto.InventoryDto;
import edu.ncsu.csc326.coffee_maker.entity.Ingredient;
import edu.ncsu.csc326.coffee_maker.entity.Inventory;
import edu.ncsu.csc326.coffee_maker.mapper.InventoryMapper;
import edu.ncsu.csc326.coffee_maker.repositories.IngredientRepository;
import edu.ncsu.csc326.coffee_maker.services.InventoryService;

/**
 * Implementation of the InventoryService interface.
 */
@Service
public class InventoryServiceImpl implements InventoryService {
	
	@Autowired
	private IngredientRepository ingredientRepository;

	/**
	 * Creates the inventory.
	 * @param inventoryDto inventory to create
	 * @return updated inventory after creation
	 */
	@Override
	public InventoryDto createInventory(InventoryDto inventoryDto) {
		return getInventory();
	}

	/**
	 * Returns the single inventory.
	 * @return the single inventory
	 */
	@Override
	public InventoryDto getInventory() {
		Inventory inventory = new Inventory();
		List<Ingredient> ingredients = ingredientRepository.findAll();
		
		if (ingredients.size() > 0) {
			for(Ingredient ing: ingredients) {
				inventory.addIngredients(ing.getIngredientType().toLowerCase(), ing.getAmount());
			}
		}
		inventory.setId(1L);
		
		return InventoryMapper.mapToInventoryDto(inventory);
	}

	/**
	 * Updates the contents of the inventory.
	 * @param inventoryDto values to update
	 * @return updated inventory
	 */
	@Override
	public InventoryDto updateInventory(InventoryDto inventoryDto) {
		Inventory inventory = InventoryMapper.mapToInventory(inventoryDto);
		Map<String, Integer> ingredients = inventory.getIngredients();
		
		for(Map.Entry<String, Integer> entry: ingredients.entrySet()) {
			Optional<Ingredient> ingredient = ingredientRepository.findByIngredientType(entry.getKey());
			
			if (ingredient.isPresent()) {
				ingredient.get().setAmount(entry.getValue());
				ingredientRepository.save(ingredient.get());
			}
		}
		
		return getInventory();
	}


}
