package edu.ncsu.csc326.wolfcafe.service.impl;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import edu.ncsu.csc326.wolfcafe.dto.TaxRateDto;
import edu.ncsu.csc326.wolfcafe.entity.TaxRate;
import edu.ncsu.csc326.wolfcafe.exception.ResourceNotFoundException;
import edu.ncsu.csc326.wolfcafe.mapper.TaxRateMapper;
import edu.ncsu.csc326.wolfcafe.repository.TaxRateRepository;
import edu.ncsu.csc326.wolfcafe.service.TaxService;

public class TaxServiceImpl implements TaxService{

    @Autowired
    private TaxRateRepository taxRateRepository;
    @Autowired
    private TaxRateMapper taxRateMapper;

    @Override
    public TaxRateDto setTaxRate(TaxRateDto taxRateDto) {
        validateTaxRate(taxRateDto.getRate());
        
        // Deactivate all existing tax rates
        taxRateRepository.findAll().forEach(tr -> tr.setActive(false));
        
        // Create new tax rate or update existing one
        TaxRate taxRate = taxRateRepository.findById(1L)
                .orElse(new TaxRate());
        
        taxRate.setId(1L); // Force ID to be 1
        taxRate.setRate(taxRateDto.getRate());
        taxRate.setActive(true);
        
        TaxRate savedTaxRate = taxRateRepository.save(taxRate);
        return taxRateMapper.mapToTaxRateDto(savedTaxRate);
    }

    @Override
    @Transactional(readOnly = true)
    public double getCurrentTaxRate() {
        // Get the current tax rate from repository
        return taxRateRepository.findCurrentRate()
                .map(TaxRate::getRate)
                .orElseThrow(() -> new ResourceNotFoundException("No active tax rate found"));
    }

    private void validateTaxRate(double rate) {
        if (rate < 0 || rate > 100) {
            throw new IllegalArgumentException("Tax rate must be between 0 and 100");
        }
    }
    
}
