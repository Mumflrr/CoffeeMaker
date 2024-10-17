package edu.ncsu.csc326.coffee_maker.entity;

import java.util.HashMap;
import java.util.Map;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Transient;

/**
 * Inventory for the coffee maker. Inventory is a Data Access Object (DAO) is tied to the database using
 * Hibernate libraries. InventoryRepository provides the methods for database CRUD operations.
 */
@Entity
public class Inventory {
	
	/** id for inventory entry */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long    id;
    /** Map to store ingredient names and their quantities */
    @Transient
    private Map<String, Integer> ingredients;
    
    /** 
     * Default InventoryDto constructor.
     */
    public Inventory() {
        this.ingredients = new HashMap<>();
    }
    
    /**
     * Constructs an InventoryDto object with an id and initial ingredients.
     * @param id inventory id
     * @param initialIngredients initial map of ingredients and their quantities
     */
    public Inventory(Long id, Map<String, Integer> initialIngredients) {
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
    
    public void setId(Long id) {
    	this.id = id;
    }

    /**
     * Gets all ingredients and their quantities.
     * @return map of ingredients and their quantities
     */
    public Map<String, Integer> getIngredients() {
        return new HashMap<>(ingredients);
    }

    /**
     * Sets all ingredients and their quantities.
     * @param ingredients map of ingredients and their quantities
     */
    public void setIngredients(Map<String, Integer> ingredients) {
        this.ingredients = new HashMap<>(ingredients);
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

    /**
     * Removes an ingredient from the inventory.
     * @param ingredient name of the ingredient to remove
     */
    public void removeIngredient(String ingredient) {
        ingredients.remove(ingredient);
    }
}
