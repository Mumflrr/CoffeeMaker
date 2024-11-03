package edu.ncsu.csc326.wolfcafe.services;

import edu.ncsu.csc326.wolfcafe.dto.TaxRateDto;
import edu.ncsu.csc326.wolfcafe.entity.TaxRate;
import edu.ncsu.csc326.wolfcafe.exception.ResourceNotFoundException;
import edu.ncsu.csc326.wolfcafe.repository.TaxRateRepository;
import edu.ncsu.csc326.wolfcafe.service.TaxService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;

import java.util.Arrays;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@SpringBootTest
class TaxServiceImplTest {

    @MockBean
    private TaxRateRepository taxRateRepository;

    @Autowired
    private TaxService taxService;

    private TaxRate existingTaxRate;
    private TaxRateDto newTaxRateDto;

    @BeforeEach
    void setUp() {
        existingTaxRate = new TaxRate();
        existingTaxRate.setId(1L);
        existingTaxRate.setRate(8.0);
        existingTaxRate.setActive(true);

        newTaxRateDto = new TaxRateDto();
        newTaxRateDto.setRate(10.0);
    }

    @Test
    void setTaxRate_WithValidNewRate_ShouldCreateNewTaxRate() {
        // Arrange
        when(taxRateRepository.findAll()).thenReturn(Arrays.asList(existingTaxRate));
        when(taxRateRepository.findById(1L)).thenReturn(Optional.empty());
        when(taxRateRepository.save(any(TaxRate.class))).thenAnswer(invocation -> {
            TaxRate savedRate = invocation.getArgument(0);
            savedRate.setId(1L);
            return savedRate;
        });

        // Act
        TaxRateDto result = taxService.setTaxRate(newTaxRateDto);

        // Assert
        assertEquals(10.0, result.getRate());
        verify(taxRateRepository).findAll();
        verify(taxRateRepository).findById(1L);
        verify(taxRateRepository).save(any(TaxRate.class));
    }

    @Test
    void setTaxRate_WithValidUpdateRate_ShouldUpdateExistingTaxRate() {
        // Arrange
        when(taxRateRepository.findAll()).thenReturn(Arrays.asList(existingTaxRate));
        when(taxRateRepository.findById(1L)).thenReturn(Optional.of(existingTaxRate));
        when(taxRateRepository.save(any(TaxRate.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        TaxRateDto result = taxService.setTaxRate(newTaxRateDto);

        // Assert
        assertEquals(10.0, result.getRate());
        verify(taxRateRepository).findAll();
        verify(taxRateRepository).findById(1L);
        verify(taxRateRepository).save(any(TaxRate.class));
    }

    @Test
    void setTaxRate_WithInvalidRate_ShouldThrowIllegalArgumentException() {
        // Arrange
        TaxRateDto invalidTaxRateDto = new TaxRateDto();
        invalidTaxRateDto.setRate(101.0);

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> taxService.setTaxRate(invalidTaxRateDto));
        verify(taxRateRepository, never()).findAll();
        verify(taxRateRepository, never()).save(any());
    }

    @Test
    void setTaxRate_WithNegativeRate_ShouldThrowIllegalArgumentException() {
        // Arrange
        TaxRateDto invalidTaxRateDto = new TaxRateDto();
        invalidTaxRateDto.setRate(-1.0);

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> taxService.setTaxRate(invalidTaxRateDto));
        verify(taxRateRepository, never()).findAll();
        verify(taxRateRepository, never()).save(any());
    }

    @Test
    void getCurrentTaxRate_WithActiveTaxRate_ShouldReturnRate() {
        // Arrange
        when(taxRateRepository.findCurrentRate()).thenReturn(Optional.of(existingTaxRate));

        // Act
        double result = taxService.getCurrentTaxRate();

        // Assert
        assertEquals(8.0, result);
        verify(taxRateRepository).findCurrentRate();
    }

    @Test
    void getCurrentTaxRate_WithNoActiveTaxRate_ShouldThrowResourceNotFoundException() {
        // Arrange
        when(taxRateRepository.findCurrentRate()).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> taxService.getCurrentTaxRate());
        verify(taxRateRepository).findCurrentRate();
    }

    @Test
    void setTaxRate_ShouldDeactivateExistingTaxRates() {
        // Arrange
        TaxRate existingRate1 = new TaxRate();
        existingRate1.setId(1L);
        existingRate1.setRate(8.0);
        existingRate1.setActive(true);

        TaxRate existingRate2 = new TaxRate();
        existingRate2.setId(2L);
        existingRate2.setRate(9.0);
        existingRate2.setActive(true);

        when(taxRateRepository.findAll()).thenReturn(Arrays.asList(existingRate1, existingRate2));
        when(taxRateRepository.findById(1L)).thenReturn(Optional.of(existingRate1));
        when(taxRateRepository.save(any(TaxRate.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        taxService.setTaxRate(newTaxRateDto);

        // Assert
        verify(taxRateRepository).findAll();
        assertTrue(existingRate1.isActive());
        assertFalse(existingRate2.isActive());
    }
}