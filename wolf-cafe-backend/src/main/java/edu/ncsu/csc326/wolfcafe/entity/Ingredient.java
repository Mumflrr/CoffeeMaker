package edu.ncsu.csc326.coffee_maker.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table ( name = "ingredients" )
public class Ingredient {

    /** Ingredient id */
    @Id
    @GeneratedValue ( strategy = GenerationType.IDENTITY )
    private Long           id;

    /** Ingredient type */
    //@Enumerated ( EnumType.STRING )
    private String ingredientType;

    /** Ingredient price */
    private Integer        amount;

    public Ingredient () {

    }

    public Ingredient ( final String ingredientType, final Integer amount ) {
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
