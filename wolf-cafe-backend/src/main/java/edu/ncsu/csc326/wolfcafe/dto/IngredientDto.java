package edu.ncsu.csc326.coffee_maker.dto;

public class IngredientDto {

    /** The id for the Ingredient */
    private Long           id;

    /** Ingredient type */
    private String ingredientType;

    /** Ingredient price */
    private Integer        amount;

    public IngredientDto () {

    }

    public IngredientDto ( final String ingredientType, final Integer amount ) {
        super();
        this.ingredientType = ingredientType.toLowerCase();
        this.amount = amount;
    }

    public String getIngredientType () {
        return ingredientType;
    }

    public Integer getAmount () {
        return amount;
    }

    public void setIngredientType ( final String ingredientType ) {
        this.ingredientType = ingredientType;
    }

    public void setAmount ( final Integer amount ) {
        this.amount = amount;
    }

    public Long getId () {
        return this.id;
    }

    public void setId ( final Long id2 ) {
        this.id = id2;

    }
}
