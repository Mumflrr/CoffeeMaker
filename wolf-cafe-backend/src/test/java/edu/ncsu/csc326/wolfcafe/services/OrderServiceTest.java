package edu.ncsu.csc326.wolfcafe.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;

import edu.ncsu.csc326.wolfcafe.dto.IngredientDto;
import edu.ncsu.csc326.wolfcafe.dto.OrderDto;
import edu.ncsu.csc326.wolfcafe.dto.RecipeDto;
import edu.ncsu.csc326.wolfcafe.entity.Ingredient;
import edu.ncsu.csc326.wolfcafe.entity.Order;
import edu.ncsu.csc326.wolfcafe.entity.OrderStatus;
import edu.ncsu.csc326.wolfcafe.entity.Recipe;
import edu.ncsu.csc326.wolfcafe.entity.TaxRate;
import edu.ncsu.csc326.wolfcafe.entity.User;
import edu.ncsu.csc326.wolfcafe.repository.IngredientRepository;
import edu.ncsu.csc326.wolfcafe.repository.OrderRepository;
import edu.ncsu.csc326.wolfcafe.repository.RecipeRepository;
import edu.ncsu.csc326.wolfcafe.repository.TaxRateRepository;
import edu.ncsu.csc326.wolfcafe.repository.UserRepository;
import edu.ncsu.csc326.wolfcafe.service.IngredientService;
import edu.ncsu.csc326.wolfcafe.service.MakeRecipeService;
import edu.ncsu.csc326.wolfcafe.service.OrderService;

@SpringBootTest
class OrderServiceTest {

    @MockBean
    private OrderRepository         orderRepository;

    @MockBean
    private UserRepository          userRepository;

    @MockBean
    private RecipeRepository        recipeRepository;

    @MockBean
    private IngredientRepository    ingredientRepository;

    @MockBean
    private MakeRecipeService       makeRecipeService;

    @MockBean
    private IngredientService       ingredientService;

    @Autowired
    private OrderService            orderService;

    @MockBean
    private TaxRateRepository taxRateRepository;

    private User customer;
    private List<Recipe> recipes;
    private Order order;
    private static final Long CUSTOMER_ID = 1L;
    private static final List<Long> RECIPE_IDS = Arrays.asList(1L, 2L);

    @BeforeEach
    void setUp () {
        customer = new User();
        customer.setId( CUSTOMER_ID );
        customer.setName( "John Doe" );
        customer.setUsername( "jdoe" );
        customer.setEmail( "jdoe@ncsu.edu" );

        // Create Recipe1
        final Recipe recipe1 = new Recipe();
        recipe1.setName( "Pizza" );
        recipe1.setPrice(9);
        final Ingredient ingredient = new Ingredient( "cheese", 100 );
        ingredientRepository.save( ingredient );
        final Ingredient ingredient2 = new Ingredient( "sauce", 100 );
        ingredientRepository.save( ingredient2 );
        recipe1.addIngredient( ingredient.getIngredientType(), 5 );
        recipe1.addIngredient( ingredient2.getIngredientType(), 5 );

        // Create Recipe2
        final Recipe recipe2 = new Recipe();
        recipe2.setName( "Mocha" );
        recipe2.setPrice(10);
        final Ingredient ingredient3 = new Ingredient( "coffee", 100 );
        ingredientRepository.save( ingredient3 );
        final Ingredient ingredient4 = new Ingredient( "milk", 100 );
        ingredientRepository.save( ingredient4 );
        recipe2.addIngredient( ingredient3.getIngredientType(), 5 );
        recipe2.addIngredient( ingredient4.getIngredientType(), 5 );

        recipes = Arrays.asList( recipe1, recipe2 );

        order = new Order();
        order.setId( 1L );
        order.setCustomer( customer );
        order.setRecipes( recipes );
        order.setSubtotal( 18.0 );
        order.setTaxAmount( 1.26 );
        order.setTipAmount( 0.0 );
        order.setTotal( 19.26 );
        order.setStatus( OrderStatus.PENDING );
        order.setCreatedDateTime( LocalDateTime.now() );
    }

    @Test
    void createOrder_Success() {
        when(userRepository.findById(CUSTOMER_ID)).thenReturn(Optional.of(customer));
        when(recipeRepository.findAllById(RECIPE_IDS)).thenReturn(recipes);
        when(orderRepository.save(any(Order.class))).thenReturn(order);

        TaxRate taxRate = new TaxRate();
        taxRate.setId(1L);
        taxRate.setRate(7.0);
        when(taxRateRepository.findById(1L)).thenReturn(Optional.of(taxRate));

        List<Long> recipeIds = recipeRepository.findAll().stream().map(Recipe::getId).toList();

        OrderDto result = orderService.createOrder(CUSTOMER_ID, recipeIds);

        assertNotNull(result);
        assertEquals(order.getId(), result.getId());
        assertEquals(order.getSubtotal(), result.getSubtotal());
        assertEquals(OrderStatus.PENDING, result.getStatus());
        verify(orderRepository).save(any(Order.class));
    }

    @Test
    void createOrder_CustomerNotFound () {
        when( userRepository.findById( CUSTOMER_ID ) ).thenReturn( Optional.empty() );

        assertThrows( IllegalArgumentException.class, () -> orderService.createOrder( CUSTOMER_ID, RECIPE_IDS ) );
        verify( orderRepository, never() ).save( any( Order.class ) );
    }

    @Test
    void createOrder_RecipesNotFound () {
        when( userRepository.findById( CUSTOMER_ID ) ).thenReturn( Optional.of( customer ) );
        when( recipeRepository.findAllById( RECIPE_IDS ) ).thenReturn( Arrays.asList( recipes.get( 0 ) ) );

        assertThrows( IllegalArgumentException.class, () -> orderService.createOrder( CUSTOMER_ID, RECIPE_IDS ) );
        verify( orderRepository, never() ).save( any( Order.class ) );
    }

    @Test
    void pickUpOrder_Success () {
        // First set up the order to be fulfilled
        when( orderRepository.findById( 1L ) ).thenReturn( Optional.of( order ) );
        when( orderRepository.save( any( Order.class ) ) ).thenReturn( order );

        // Mock the makeRecipe call to return true instead of throwing exception
        when( makeRecipeService.makeRecipe( any( RecipeDto.class ) ) ).thenReturn( true );

        // Execute fulfillOrder first
        orderService.fulfillOrder( 1L );

        // Then pick up the order
        orderService.pickUpOrder( 1L );

        // Verify the results
        assertEquals( OrderStatus.PICKED_UP, order.getStatus() );
        verify( orderRepository, times( 2 ) ).save( order ); // Once for
                                                             // fulfill, once
                                                             // for pickup
        verify( makeRecipeService, times( 2 ) ).makeRecipe( any( RecipeDto.class ) ); // Once
                                                                                      // for
                                                                                      // each
                                                                                      // recipe
    }

    @Test
    void pickUpOrder_OrderNotFound () {
        when( orderRepository.findById( 999L ) ).thenReturn( Optional.empty() );

        assertThrows( IllegalArgumentException.class, () -> orderService.pickUpOrder( 999L ) );
        verify( orderRepository, never() ).save( any( Order.class ) );
    }

    @Test
    void pickUpOrder_AlreadyPickedUp () {
        order.setStatus( OrderStatus.PICKED_UP );
        when( orderRepository.findById( 1L ) ).thenReturn( Optional.of( order ) );

        assertThrows( IllegalStateException.class, () -> orderService.pickUpOrder( 1L ) );
        verify( orderRepository, never() ).save( any( Order.class ) );
    }

    @Test
    void pickUpOrder_NotFulfilled () {
        order.setStatus( OrderStatus.PENDING );
        when( orderRepository.findById( 1L ) ).thenReturn( Optional.of( order ) );

        assertThrows( IllegalStateException.class, () -> orderService.pickUpOrder( 1L ) );
        verify( orderRepository, never() ).save( any( Order.class ) );
    }

    @Test
    void fulfillOrder_Success () {
        when( orderRepository.findById( 1L ) ).thenReturn( Optional.of( order ) );
        when( orderRepository.save( any( Order.class ) ) ).thenReturn( order );

        orderService.fulfillOrder( 1L );

        assertEquals( OrderStatus.FULFILLED, order.getStatus() );
        // Mock ingredient service calls to check inventory
        final IngredientDto cheeseDto = new IngredientDto();
        cheeseDto.setIngredientType( "cheese" );
        cheeseDto.setAmount( 95 ); // 100 - 5 (amount used in recipe)

        final IngredientDto sauceDto = new IngredientDto();
        sauceDto.setIngredientType( "sauce" );
        sauceDto.setAmount( 95 ); // 100 - 5

        final IngredientDto coffeeDto = new IngredientDto();
        coffeeDto.setIngredientType( "coffee" );
        coffeeDto.setAmount( 95 ); // 100 - 5

        final IngredientDto milkDto = new IngredientDto();
        milkDto.setIngredientType( "milk" );
        milkDto.setAmount( 95 ); // 100 - 5

        // Mock the ingredient service to return updated amounts after
        // fulfillment
        when( ingredientService.getIngredientByIngredientType( "cheese" ) ).thenReturn( cheeseDto );
        when( ingredientService.getIngredientByIngredientType( "sauce" ) ).thenReturn( sauceDto );
        when( ingredientService.getIngredientByIngredientType( "coffee" ) ).thenReturn( coffeeDto );
        when( ingredientService.getIngredientByIngredientType( "milk" ) ).thenReturn( milkDto );
        verify( orderRepository ).save( order );
    }

    @Test
    void fulfillOrder_OrderNotFound () {
        when( orderRepository.findById( 999L ) ).thenReturn( Optional.empty() );

        assertThrows( IllegalArgumentException.class, () -> orderService.fulfillOrder( 999L ) );
        verify( orderRepository, never() ).save( any( Order.class ) );
    }

    @Test
    void fulfillOrder_AlreadyFulfilled () {
        order.setStatus( OrderStatus.FULFILLED );
        when( orderRepository.findById( 1L ) ).thenReturn( Optional.of( order ) );

        assertThrows( IllegalStateException.class, () -> orderService.fulfillOrder( 1L ) );
        verify( orderRepository, never() ).save( any( Order.class ) );
    }

    @Test
    void getAllOrders_Success () {
        final List<Order> orders = Arrays.asList( order );
        when( orderRepository.findAll() ).thenReturn( orders );

        final List<OrderDto> result = orderService.getAllOrders();

        assertNotNull( result );
        assertEquals( 1, result.size() );
        assertEquals( order.getId(), result.get( 0 ).getId() );
        verify( orderRepository ).findAll();
    }

    @Test
    void getAllOrders_EmptyList () {
        when( orderRepository.findAll() ).thenReturn( Arrays.asList() );

        final List<OrderDto> result = orderService.getAllOrders();

        assertNotNull( result );
        assertTrue( result.isEmpty() );
        verify( orderRepository ).findAll();
    }

    @Test
    void getOrderById_Success () {
        when( orderRepository.findById( 1L ) ).thenReturn( Optional.of( order ) );

        final OrderDto result = orderService.getOrderById( 1L );

        assertNotNull( result );
        assertEquals( order.getId(), result.getId() );
        verify( orderRepository ).findById( 1L );
    }

    @Test
    void getOrderById_NotFound () {
        when( orderRepository.findById( 999L ) ).thenReturn( Optional.empty() );

        assertThrows( IllegalArgumentException.class, () -> orderService.getOrderById( 999L ) );
        verify( orderRepository ).findById( 999L );
    }

    // Test getOrdersByCustomerId
    @Test
    void getOrdersByCustomerId_Success () {
        when( userRepository.findById( CUSTOMER_ID ) ).thenReturn( Optional.of( customer ) );
        when( orderRepository.findAll() ).thenReturn( Arrays.asList( order ) );

        final List<OrderDto> result = orderService.getOrdersByCustomerId( CUSTOMER_ID );

        assertNotNull( result );
        assertEquals( 1, result.size() );
        assertEquals( order.getId(), result.get( 0 ).getId() );
        verify( userRepository ).findById( CUSTOMER_ID );
        verify( orderRepository ).findAll();
    }

    @Test
    void getOrdersByCustomerId_CustomerNotFound () {
        when( userRepository.findById( 999L ) ).thenReturn( Optional.empty() );

        assertThrows( IllegalArgumentException.class, () -> orderService.getOrdersByCustomerId( 999L ) );
        verify( userRepository ).findById( 999L );
        verify( orderRepository, never() ).findAll();
    }

    // Test getOrdersByUsername
    @Test
    void getOrdersByUsername_Success () {
        when( userRepository.findByUsername( "jdoe" ) ).thenReturn( Optional.of( customer ) );
        when( orderRepository.findAll() ).thenReturn( Arrays.asList( order ) );

        final List<OrderDto> result = orderService.getOrdersByUsername( "jdoe" );

        assertNotNull( result );
        assertEquals( 1, result.size() );
        assertEquals( order.getId(), result.get( 0 ).getId() );
        verify( userRepository ).findByUsername( "jdoe" );
        verify( orderRepository ).findAll();
    }

    @Test
    void getOrdersByUsername_CustomerNotFound () {
        when( userRepository.findByUsername( "NA" ) ).thenReturn( Optional.empty() );

        assertThrows( IllegalArgumentException.class, () -> orderService.getOrdersByUsername( "NA" ) );
        verify( userRepository ).findByUsername( "NA" );
        verify( orderRepository, never() ).findAll();
    }
}
