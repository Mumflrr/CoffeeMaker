package edu.ncsu.csc326.coffee_maker.dto;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.Set;

import edu.ncsu.csc326.coffee_maker.entity.Ingredient;

/**
 * Used to transfer Recipe data between the client and server. This class will
 * serve as the response in the REST API.
 */
public class RecipeDto {

    /** Recipe Id */
    private Long             id;

    /** Recipe name */
    private String           name;

    /** Recipe price */
    private Integer          price;

    /** Recipe ingredients */
    private Map<String, Integer> ingredients;

    /**
     * Default constructor for Recipe.
     */
    public RecipeDto () {

    }

    /**
     * Creates recipe from field values.
     *
     * @param id
     *            recipe's id
     * @param name
     *            recipe's name
     * @param price
     *            recipe's price
     */
    public RecipeDto ( final Long id, final String name, final Integer price ) {
        super();
        this.id = id;
        this.name = name;
        this.price = price;
        this.ingredients = new HashMap<>();
    }

    /**
     * Gets the recipe id.
     *
     * @return the id
     */
    public Long getId () {
        return id;
    }

    /**
     * Recipe id to set.
     *
     * @param id
     *            the id to set
     */
    public void setId ( final Long id ) {
        this.id = id;
    }

    /**
     * Gets recipe's name
     *
     * @return the name
     */
    public String getName () {
        return name;
    }

    /**
     * Recipe name to set.
     *
     * @param name
     *            the name to set
     */
    public void setName ( final String name ) {
        this.name = name;
    }

    /**
     * Gets the recipe's price
     *
     * @return the price
     */
    public Integer getPrice () {
        return price;
    }

    /**
     * Prices value to set.
     *
     * @param price
     *            the price to set
     */
    public void setPrice ( final Integer price ) {
        this.price = price;
    }

    /**
     * Returns the ingredients of the recipe.
     *
     * @return Returns the ingredients.
     */
    public Map<String, Integer> getIngredients () {
        return ingredients;
    }

    /**
     * Sets the ingredients of the recipe.
     *
     * @param ingredients
     *            The ingredients to set.
     */
    public void setIngredients ( final Map<String, Integer> ingredients ) {
        this.ingredients = new HashMap<>(ingredients);
    }

    /**
     * Adds an ingredient to the recipe.
     *
     * @param ingredient
     *            The ingredient to add.
     * @param amount
     *            The amount of the ingredient to add.
     */
    public void addIngredient ( final String ingredient, final Integer amount ) {
        ingredients.put( ingredient, amount );
    }

    /**
     * Removes an ingredient from the recipe.
     *
     * @param ingredient
     *            The ingredient to remove.
     */
    public void removeIngredient ( final String ingredient ) {
        ingredients.remove( ingredient );
    }

    /**
     * Get the name of all ingredients in the recipe
     * @return List of ingredient names
     */
    public Set<String> getIngredientNames () {
        return ingredients.keySet();
    }

    /**
     * Get the amount of all ingredients in the recipe
     * @return List of ingredient amounts
     */
    public List<Integer> getIngredientAmounts () {
        return new ArrayList<>(ingredients.values());
    }
}
