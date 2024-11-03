package edu.ncsu.csc326.wolfcafe.mapper;

import edu.ncsu.csc326.wolfcafe.dto.TaxRateDto;
import edu.ncsu.csc326.wolfcafe.entity.TaxRate;

/**
 * Converts between TaxRateDto and TaxRate entity
 */
public class TaxRateMapper {

    /**
     * Converts a TaxRate entity to TaxRateDto
     * @param taxRate TaxRate to convert
     * @return TaxRateDto
     */
    public static TaxRateDto mapToTaxRateDto(TaxRate taxRate ){
        return new TaxRateDto(taxRate.getId(), taxRate.getRate(), taxRate.isActive());
        
    }

    public static TaxRate mapToTaxRate(TaxRateDto taxRateDto){
        return new TaxRate(taxRateDto.getId(), taxRateDto.getRate(), taxRateDto.isActive());

    }
    
}
