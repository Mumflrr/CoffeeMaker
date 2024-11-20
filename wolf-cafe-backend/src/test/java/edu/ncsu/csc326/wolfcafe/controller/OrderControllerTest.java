package edu.ncsu.csc326.wolfcafe.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import org.hamcrest.Matchers;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.ObjectMapper;

import edu.ncsu.csc326.wolfcafe.dto.OrderDto;
import edu.ncsu.csc326.wolfcafe.entity.OrderStatus;
import edu.ncsu.csc326.wolfcafe.service.OrderService;

@SpringBootTest
@AutoConfigureMockMvc
public class OrderControllerTest {

    @Autowired
    private MockMvc                   mvc;

    @MockBean
    private OrderService              orderService;

    private static final ObjectMapper mapper   = new ObjectMapper();
    private static final String       API_PATH = "/api/orders";
    private static final String       ENCODING = "utf-8";

    private OrderDto                  orderDto;
    private List<Long>                recipeIds;
    private Long                      customerId;

    @BeforeEach
    void setUp () {

        customerId = 1L;
        recipeIds = Arrays.asList( 1L, 2L );

        orderDto = new OrderDto();
        orderDto.setId( 1L );
        orderDto.setStatus( OrderStatus.PENDING );
        orderDto.setSubtotal( 100.0 );
        orderDto.setTaxAmount( 7.0 );
        orderDto.setTotal( 107.0 );
        orderDto.setCreatedDateTime( LocalDateTime.now() );
    }

    // Tests for createOrder endpoint
    @Test
    @WithMockUser ( username = "customer", roles = "CUSTOMER" )
    public void testCreateOrder_Success () throws Exception {
        when( orderService.createOrder( customerId, recipeIds ) ).thenReturn( orderDto );

        mvc.perform( post( API_PATH ).param( "customerId", customerId.toString() ).param( "recipeIds", "1,2" )
                .contentType( MediaType.APPLICATION_JSON ).characterEncoding( ENCODING )
                .accept( MediaType.APPLICATION_JSON ) ).andExpect( status().isOk() )
                .andExpect( jsonPath( "$.id", Matchers.equalTo( 1 ) ) )
                .andExpect( jsonPath( "$.status", Matchers.equalTo( OrderStatus.PENDING.toString() ) ) );
    }

    @Test
    @WithMockUser ( username = "customer", roles = "CUSTOMER" )
    public void testCreateOrder_CustomerNotFound () throws Exception {
        when( orderService.createOrder( any(), any() ) )
                .thenThrow( new IllegalArgumentException( "Customer not found" ) );

        mvc.perform( post( API_PATH ).param( "customerId", customerId.toString() ).param( "recipeIds", "1,2" )
                .contentType( MediaType.APPLICATION_JSON ).characterEncoding( ENCODING )
                .accept( MediaType.APPLICATION_JSON ) ).andExpect( status().isBadRequest() );
    }

    @Test
    @WithMockUser ( username = "customer", roles = "CUSTOMER" )
    public void testCreateOrder_GeneralException () throws Exception {
        when( orderService.createOrder( any(), any() ) ).thenThrow( new RuntimeException( "Unexpected error" ) );

        mvc.perform( post( API_PATH ).param( "customerId", customerId.toString() ).param( "recipeIds", "1,2" )
                .contentType( MediaType.APPLICATION_JSON ).characterEncoding( ENCODING )
                .accept( MediaType.APPLICATION_JSON ) ).andExpect( status().isInternalServerError() );
    }

    // Tests for pickUpOrder endpoint
    @Test
    @WithMockUser ( username = "customer", roles = "CUSTOMER" )
    public void testPickUpOrder_Success () throws Exception {
        doNothing().when( orderService ).pickUpOrder( 1L );

        mvc.perform( put( API_PATH + "/1/pickup" ).contentType( MediaType.APPLICATION_JSON )
                .characterEncoding( ENCODING ).accept( MediaType.APPLICATION_JSON ) ).andExpect( status().isOk() );
    }

    @Test
    @WithMockUser ( username = "customer", roles = "CUSTOMER" )
    public void testPickUpOrder_OrderNotFound () throws Exception {
        doThrow( new IllegalArgumentException( "Order not found" ) ).when( orderService ).pickUpOrder( any() );

        mvc.perform( put( API_PATH + "/999/pickup" ).contentType( MediaType.APPLICATION_JSON )
                .characterEncoding( ENCODING ).accept( MediaType.APPLICATION_JSON ) )
                .andExpect( status().isNotFound() );
    }

    @Test
    @WithMockUser ( username = "customer", roles = "CUSTOMER" )
    public void testPickUpOrder_IllegalState () throws Exception {
        doThrow( new IllegalStateException( "Order already picked up" ) ).when( orderService ).pickUpOrder( any() );

        mvc.perform( put( API_PATH + "/1/pickup" ).contentType( MediaType.APPLICATION_JSON )
                .characterEncoding( ENCODING ).accept( MediaType.APPLICATION_JSON ) )
                .andExpect( status().isBadRequest() );
    }

    @Test
    @WithMockUser ( username = "customer", roles = "CUSTOMER" )
    public void testPickUpOrder_InternalServerError () throws Exception {
        doThrow( new RuntimeException( "Unexpected server error" ) ).when( orderService ).pickUpOrder( any() );

        mvc.perform( put( API_PATH + "/1/pickup" ).contentType( MediaType.APPLICATION_JSON )
                .characterEncoding( ENCODING ).accept( MediaType.APPLICATION_JSON ) )
                .andExpect( status().isInternalServerError() );
    }

    // Tests for getAllOrders endpoint
    @Test
    @WithMockUser ( username = "staff", roles = "STAFF" )
    public void testGetAllOrders_Success () throws Exception {
        final List<OrderDto> orders = Arrays.asList( orderDto );
        when( orderService.getAllOrders() ).thenReturn( orders );

        mvc.perform( get( API_PATH ).accept( MediaType.APPLICATION_JSON ) ).andExpect( status().isOk() )
                .andExpect( jsonPath( "$[0].id", Matchers.equalTo( 1 ) ) )
                .andExpect( jsonPath( "$[0].status", Matchers.equalTo( OrderStatus.PENDING.toString() ) ) );
    }

    @Test
    @WithMockUser ( username = "staff", roles = "STAFF" )
    public void testGetAllOrders_GeneralException () throws Exception {
        when( orderService.getAllOrders() ).thenThrow( new RuntimeException( "Unexpected error" ) );

        mvc.perform( get( API_PATH ).accept( MediaType.APPLICATION_JSON ) )
                .andExpect( status().isInternalServerError() );
    }

    // Tests for getOrderById endpoint
    @Test
    @WithMockUser ( username = "staff", roles = "STAFF" )
    public void testGetOrderById_Success () throws Exception {
        when( orderService.getOrderById( 1L ) ).thenReturn( orderDto );

        mvc.perform( get( API_PATH + "/1" ).accept( MediaType.APPLICATION_JSON ) ).andExpect( status().isOk() )
                .andExpect( jsonPath( "$.id", Matchers.equalTo( 1 ) ) )
                .andExpect( jsonPath( "$.status", Matchers.equalTo( OrderStatus.PENDING.toString() ) ) );
    }

    @Test
    @WithMockUser ( username = "staff", roles = "STAFF" )
    public void testGetOrderById_NotFound () throws Exception {
        when( orderService.getOrderById( 999L ) ).thenThrow( new IllegalArgumentException( "Order not found" ) );

        mvc.perform( get( API_PATH + "/999" ).accept( MediaType.APPLICATION_JSON ) ).andExpect( status().isNotFound() );
    }

    @Test
    @WithMockUser ( username = "staff", roles = "STAFF" )
    public void testGetOrderById_InternalServerError () throws Exception {
        when( orderService.getOrderById( any() ) ).thenThrow( new RuntimeException( "Unexpected server error" ) );

        mvc.perform( get( API_PATH + "/1" ).accept( MediaType.APPLICATION_JSON ) )
                .andExpect( status().isInternalServerError() );
    }

    // Tests for fulfillOrder endpoint
    @Test
    @WithMockUser ( username = "staff", roles = "STAFF" )
    public void testFulfillOrder_Success () throws Exception {
        doNothing().when( orderService ).fulfillOrder( 1L );

        mvc.perform( put( API_PATH + "/1/fulfill" ).contentType( MediaType.APPLICATION_JSON )
                .characterEncoding( ENCODING ).accept( MediaType.APPLICATION_JSON ) ).andExpect( status().isOk() );
    }

    @Test
    @WithMockUser ( username = "staff", roles = "STAFF" )
    public void testFulfillOrder_OrderNotFound () throws Exception {
        doThrow( new IllegalArgumentException( "Order not found" ) ).when( orderService ).fulfillOrder( any() );

        mvc.perform( put( API_PATH + "/999/fulfill" ).contentType( MediaType.APPLICATION_JSON )
                .characterEncoding( ENCODING ).accept( MediaType.APPLICATION_JSON ) )
                .andExpect( status().isNotFound() );
    }

    @Test
    @WithMockUser ( username = "staff", roles = "STAFF" )
    public void testFulfillOrder_IllegalState () throws Exception {
        doThrow( new IllegalStateException( "Order already fulfilled" ) ).when( orderService ).fulfillOrder( any() );

        mvc.perform( put( API_PATH + "/1/fulfill" ).contentType( MediaType.APPLICATION_JSON )
                .characterEncoding( ENCODING ).accept( MediaType.APPLICATION_JSON ) )
                .andExpect( status().isBadRequest() );
    }

    @Test
    @WithMockUser ( username = "staff", roles = "STAFF" )
    public void testFulfillOrder_InternalServerError () throws Exception {
        doThrow( new RuntimeException( "Unexpected error" ) ).when( orderService ).fulfillOrder( any() );

        mvc.perform( put( API_PATH + "/1/fulfill" ).contentType( MediaType.APPLICATION_JSON )
                .characterEncoding( ENCODING ).accept( MediaType.APPLICATION_JSON ) )
                .andExpect( status().isInternalServerError() );
    }

    @Test
    @WithMockUser ( username = "user", roles = "USER" )
    public void testEndpoints_UnauthorizedAccess () throws Exception {
        // Test create endpoint
        mvc.perform( post( API_PATH ).param( "customerId", "1" ).param( "recipeIds", "1,2" )
                .contentType( MediaType.APPLICATION_JSON ) ).andExpect( status().isForbidden() );

        // Test pickup endpoint
        mvc.perform( put( API_PATH + "/1/pickup" ).contentType( MediaType.APPLICATION_JSON ) )
                .andExpect( status().isForbidden() );

        // Test get all endpoint
        mvc.perform( get( API_PATH ) ).andExpect( status().isForbidden() );

        // Test get by id endpoint
        mvc.perform( get( API_PATH + "/1" ) ).andExpect( status().isForbidden() );
    }

    @Test
    public void testEndpoints_UnauthenticatedAccess () throws Exception {
        // Test create endpoint
        mvc.perform( post( API_PATH ).param( "customerId", "1" ).param( "recipeIds", "1,2" )
                .contentType( MediaType.APPLICATION_JSON ) ).andExpect( status().isUnauthorized() );

        // Test pickup endpoint
        mvc.perform( put( API_PATH + "/1/pickup" ).contentType( MediaType.APPLICATION_JSON ) )
                .andExpect( status().isUnauthorized() );

        // Test get all endpoint
        mvc.perform( get( API_PATH ) ).andExpect( status().isUnauthorized() );

        // Test get by id endpoint
        mvc.perform( get( API_PATH + "/1" ) ).andExpect( status().isUnauthorized() );
    }

    // Test getOrdersByCustomerId endpoint
    @Test
    @WithMockUser ( username = "customer", roles = "CUSTOMER" )
    public void testGetOrdersByCustomerId_Success () throws Exception {
        final List<OrderDto> orders = Arrays.asList( orderDto );
        when( orderService.getOrdersByCustomerId( 1L ) ).thenReturn( orders );

        mvc.perform( get( API_PATH + "/customer/1" ).accept( MediaType.APPLICATION_JSON ) ).andExpect( status().isOk() )
                .andExpect( jsonPath( "$[0].id", Matchers.equalTo( 1 ) ) )
                .andExpect( jsonPath( "$[0].status", Matchers.equalTo( OrderStatus.PENDING.toString() ) ) );
    }

    @Test
    @WithMockUser ( username = "customer", roles = "CUSTOMER" )
    public void testGetOrdersByCustomerId_NotFound () throws Exception {
        when( orderService.getOrdersByCustomerId( 999L ) )
                .thenThrow( new IllegalArgumentException( "Customer not found" ) );

        mvc.perform( get( API_PATH + "/customer/999" ).accept( MediaType.APPLICATION_JSON ) )
                .andExpect( status().isNotFound() );
    }

    @Test
    @WithMockUser ( username = "customer", roles = "CUSTOMER" )
    public void testGetOrdersByCustomerId_InternalServerError () throws Exception {
        when( orderService.getOrdersByCustomerId( any() ) )
                .thenThrow( new RuntimeException( "Unexpected server error" ) );

        mvc.perform( get( API_PATH + "/customer/1" ).accept( MediaType.APPLICATION_JSON ) )
                .andExpect( status().isInternalServerError() );
    }

    // Tests for getOrdersByUsername endpoint
    @Test
    @WithMockUser ( username = "customer", roles = "CUSTOMER" )
    public void testGetOrdersByUsername_Success () throws Exception {
        final List<OrderDto> orders = Arrays.asList( orderDto );
        when( orderService.getOrdersByUsername( "testuser" ) ).thenReturn( orders );

        mvc.perform( get( API_PATH + "/customer/username/testuser" ).accept( MediaType.APPLICATION_JSON ) )
                .andExpect( status().isOk() ).andExpect( jsonPath( "$[0].id", Matchers.equalTo( 1 ) ) )
                .andExpect( jsonPath( "$[0].status", Matchers.equalTo( OrderStatus.PENDING.toString() ) ) );
    }

    @Test
    @WithMockUser ( username = "customer", roles = "CUSTOMER" )
    public void testGetOrdersByUsername_NotFound () throws Exception {
        when( orderService.getOrdersByUsername( "nonexistent" ) )
                .thenThrow( new IllegalArgumentException( "User not found" ) );

        mvc.perform( get( API_PATH + "/customer/username/nonexistent" ).accept( MediaType.APPLICATION_JSON ) )
                .andExpect( status().isNotFound() );
    }

    @Test
    @WithMockUser ( username = "customer", roles = "CUSTOMER" )
    public void testGetOrdersByUsername_InternalServerError () throws Exception {
        when( orderService.getOrdersByUsername( any() ) )
                .thenThrow( new RuntimeException( "Unexpected server error" ) );

        mvc.perform( get( API_PATH + "/customer/username/testuser" ).accept( MediaType.APPLICATION_JSON ) )
                .andExpect( status().isInternalServerError() );
    }
}
