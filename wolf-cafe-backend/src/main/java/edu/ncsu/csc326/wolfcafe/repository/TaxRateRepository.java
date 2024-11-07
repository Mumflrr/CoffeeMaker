package edu.ncsu.csc326.wolfcafe.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import edu.ncsu.csc326.wolfcafe.entity.TaxRate;


/**
 * Repository interface for TaxRate.
 */
public interface TaxRateRepository extends JpaRepository<TaxRate, Long>{

    @Query("SELECT t FROM TaxRate t WHERE t.active = true")
    Optional<TaxRate> findCurrentRate();

    
}
