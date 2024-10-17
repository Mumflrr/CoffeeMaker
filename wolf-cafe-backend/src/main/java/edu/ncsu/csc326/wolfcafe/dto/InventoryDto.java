package edu.ncsu.csc326.coffee_maker.dto;

import java.util.Map;


import java.util.HashMap;

/**
 * Used to transfer Inventory data between the client and server.  
 * This class will serve as the response in the REST API.
 */
public class InventoryDto {
    
    /** id for inventory entry */
    private Long id;
    
    /** Map to store ingredient names and their quantities */
    private Map<String, Integer> ingredients;
    
 
    /** Don't know why but this allows the JSON to be converted to a DTO */
    public InventoryDto() {
    	this.ingredients = new HashMap<>();
    }
    
    /**
     * Constructs an InventoryDto object with an id and initial ingredients.
     * @param id inventory id
     * @param initialIngredients initial map of ingredients and their quantities
     */
    public InventoryDto(Long id, Map<String, Integer> initialIngredients) {
        this.id = id;
        this.ingredients = new HashMap<>(initialIngredients);
    }

    /**
     * Gets the inventory id.
     * @return the id
     */
    public Long getId() {
        return id;
    }
    
    /**
     * Gets all ingredients and their quantities.
     * @return map of ingredients and their quantities
     */
    public Map<String, Integer> getIngredients() {
        return new HashMap<>(ingredients);
    }


    /**
     * Gets the quantity of a specific ingredient.
     * @param ingredient name of the ingredient
     * @return quantity of the ingredient, or null if not found
     */
    public Integer getIngredientQuantity(String ingredient) {
        return ingredients.get(ingredient);
    }

    /**
     * Sets the quantity of a specific ingredient.
     * @param ingredient name of the ingredient
     * @param quantity quantity of the ingredient
     */
    public void setIngredientQuantity(String ingredient, Integer quantity) {
        ingredients.put(ingredient, quantity);
    }
    
    /**
     * Sets all ingredients and their quantities.
     * @param ingredients map of ingredients and their quantities
     */
    public void addIngredients(String name, Integer amount) {
        ingredients.put(name, amount);
    }

}