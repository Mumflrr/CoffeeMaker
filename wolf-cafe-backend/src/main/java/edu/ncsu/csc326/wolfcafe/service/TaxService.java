package edu.ncsu.csc326.wolfcafe.service;

import edu.ncsu.csc326.wolfcafe.dto.TaxRateDto;

public interface TaxService {

    /**
     * Sets the current tax rate can only be done by the admin
     * @param taxRateDto the tax rate dto
     * @return the taxratedto
     */
    TaxRateDto setTaxRate(TaxRateDto taxRateDto);


    /**
     * Get the current tax rate
     * @return the current tax rate as a double
     */
    double getCurrentTaxRate();
    
}
