package edu.ncsu.csc326.wolfcafe.dto;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Item for tax rate .
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TaxRateDto {

    /** The id for the tax rate */
    private Long           id;
    /** The rate for the tax rate */ 
    private double rate;
    /** If the tax rate is currently being applied or not */
    private boolean active;
    
}
