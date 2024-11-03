package edu.ncsu.csc326.wolfcafe.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.hamcrest.Matchers;

import com.fasterxml.jackson.databind.ObjectMapper;

import edu.ncsu.csc326.wolfcafe.dto.TaxRateDto;
import edu.ncsu.csc326.wolfcafe.exception.ResourceNotFoundException;
import edu.ncsu.csc326.wolfcafe.service.TaxService;

@SpringBootTest
@AutoConfigureMockMvc
public class TaxRateControllerTest {

    @Autowired
    private MockMvc mvc;

    @MockBean
    private TaxService taxService;

    private static final ObjectMapper mapper = new ObjectMapper();
    private static final String API_PATH = "/api/tax";
    private static final String ENCODING = "utf-8";
    private static final double TAX_RATE = 0.07;

    private TaxRateDto taxRateDto;

    @BeforeEach
    void setUp() {
        taxRateDto = new TaxRateDto();
        taxRateDto.setRate(TAX_RATE);
        taxRateDto.setActive(true);
    }

    // Tests for setTaxRate endpoint
    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    public void testSetTaxRate_Success() throws Exception {
        when(taxService.setTaxRate(any(TaxRateDto.class))).thenReturn(taxRateDto);

        mvc.perform(post(API_PATH + "/set")
                .contentType(MediaType.APPLICATION_JSON)
                .characterEncoding(ENCODING)
                .content(mapper.writeValueAsString(taxRateDto))
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rate", Matchers.equalTo(TAX_RATE)))
                .andExpect(jsonPath("$.active", Matchers.equalTo(true)));
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    public void testSetTaxRate_IllegalArgumentException() throws Exception {
        when(taxService.setTaxRate(any(TaxRateDto.class)))
                .thenThrow(new IllegalArgumentException("Invalid tax rate"));

        mvc.perform(post(API_PATH + "/set")
                .contentType(MediaType.APPLICATION_JSON)
                .characterEncoding(ENCODING)
                .content(mapper.writeValueAsString(taxRateDto))
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    public void testSetTaxRate_GeneralException() throws Exception {
        when(taxService.setTaxRate(any(TaxRateDto.class)))
                .thenThrow(new RuntimeException("Unexpected error"));

        mvc.perform(post(API_PATH + "/set")
                .contentType(MediaType.APPLICATION_JSON)
                .characterEncoding(ENCODING)
                .content(mapper.writeValueAsString(taxRateDto))
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isInternalServerError());
    }

    @Test
    @WithMockUser(username = "user", roles = "USER")
    public void testSetTaxRate_UnauthorizedAccess() throws Exception {
        mvc.perform(post(API_PATH + "/set")
                .contentType(MediaType.APPLICATION_JSON)
                .characterEncoding(ENCODING)
                .content(mapper.writeValueAsString(taxRateDto))
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isForbidden());
    }

    // Tests for getCurrentTaxRate endpoint
    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    public void testGetCurrentTaxRate_Success() throws Exception {
        when(taxService.getCurrentTaxRate()).thenReturn(TAX_RATE);

        mvc.perform(get(API_PATH + "/current")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", Matchers.equalTo(TAX_RATE)));
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    public void testGetCurrentTaxRate_GeneralException() throws Exception {
        // Use doThrow() instead of when().thenThrow() for cleaner syntax with void methods
        when(taxService.getCurrentTaxRate())
                .thenThrow(new ResourceNotFoundException("No active tax rate found"));

        mvc.perform(get(API_PATH + "/current")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }

    // Add this test for the internal server error case
    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    public void testGetCurrentTaxRate_InternalServerError() throws Exception {
        when(taxService.getCurrentTaxRate())
                .thenThrow(new RuntimeException("Unexpected database error"));

        mvc.perform(get(API_PATH + "/current")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isInternalServerError());
    }

    @Test
    @WithMockUser(username = "user", roles = "USER")
    public void testGetCurrentTaxRate_UnauthorizedAccess() throws Exception {
        mvc.perform(get(API_PATH + "/current")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isForbidden());
    }

    @Test
    public void testEndpoints_UnauthenticatedAccess() throws Exception {
        // Test set endpoint
        mvc.perform(post(API_PATH + "/set")
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(taxRateDto)))
                .andExpect(status().isUnauthorized());

        // Test get endpoint
        mvc.perform(get(API_PATH + "/current"))
                .andExpect(status().isUnauthorized());
    }
}