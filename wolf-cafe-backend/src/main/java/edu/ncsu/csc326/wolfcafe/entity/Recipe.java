package edu.ncsu.csc326.wolfcafe.entity;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.Set;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.MapKeyColumn;
import jakarta.persistence.Table;

/**
 * Recipe for the coffee maker. Recipe is a Data Access Object (DAO) is tied to
 * the database using Hibernate libraries. RecipeRepository provides the methods
 * for database CRUD operations.
 */
@Entity
@Table ( name = "recipes" )
public class Recipe {

    /** Recipe id */
    @Id
    @GeneratedValue ( strategy = GenerationType.IDENTITY )
    private Long             id;

    /** Recipe name */
    private String           name;

    /** Recipe price */
    private Integer          price;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "recipes_ingredients", joinColumns = @JoinColumn(name = "recipe_id"))
    @MapKeyColumn(name = "ingredient_name")
    @Column(name = "amount")
    private Map<String, Integer> ingredients = new HashMap<>();

    @ManyToMany(mappedBy = "recipes")
    private List<Order> orders;

    /**
     * Creates a default recipe for the coffee maker.
     */
    public Recipe () {
    }

    /**
     * Creates a recipe from all the fields
     */
    public Recipe ( final Long id, final String name, final Integer price ) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.ingredients = new HashMap<>();
    }

    /**
     * Get the ID of the Recipe
     *
     * @return the ID
     */
    public Long getId () {
        return id;
    }

    /**
     * Set the ID of the Recipe (Used by Hibernate)
     *
     * @param id
     *            the ID
     */
    @SuppressWarnings ( "unused" )
    private void setId ( final Long id ) {
        this.id = id;
    }

    /**
     * Returns name of the recipe.
     *
     * @return Returns the name.
     */
    public String getName () {
        return name;
    }

    /**
     * Sets the recipe name.
     *
     * @param name
     *            The name to set.
     */
    public void setName ( final String name ) {
        this.name = name;
    }

    /**
     * Returns the price of the recipe.
     *
     * @return Returns the price.
     */
    public Integer getPrice () {
        return price;
    }

    /**
     * Sets the recipe price.
     *
     * @param price
     *            The price to set.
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
