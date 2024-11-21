package edu.ncsu.csc326.wolfcafe.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import edu.ncsu.csc326.wolfcafe.dto.TaxRateDto;
import edu.ncsu.csc326.wolfcafe.exception.ResourceNotFoundException;
import edu.ncsu.csc326.wolfcafe.service.TaxService;
import lombok.AllArgsConstructor;

/**
 * Controller for TaxRate.
 */
@CrossOrigin ( "*" )
@RestController
@AllArgsConstructor
@RequestMapping ( "/api/tax" )
public class TaxRateController {

    private TaxService taxService;


    /**
     * Sets the tax rate if the user is an admin role
     * @param taxRateDto the new TaxRateDto
     * @return ResponseEntity
     */
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/set")
    public ResponseEntity<TaxRateDto> setTaxRate(@RequestBody TaxRateDto taxRateDto) {
        try {
            TaxRateDto savedRate = taxService.setTaxRate(taxRateDto);
            return ResponseEntity.ok(savedRate);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * Gets the current active tax rate
     * @return the current tax rate
     */
    @GetMapping("/current")
    @PreAuthorize("hasAnyRole('ADMIN', 'CUSTOMER', 'STAFF')")
    public ResponseEntity<Double> getCurrentTaxRate() {
        try {
            double currentRate = taxService.getCurrentTaxRate();
            return ResponseEntity.ok(currentRate);
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
    
}
