package edu.ncsu.csc326.wolfcafe.service.impl;

import java.util.HashMap;
import java.util.List;

import org.springframework.stereotype.Service;

import edu.ncsu.csc326.wolfcafe.dto.OrderDto;
import edu.ncsu.csc326.wolfcafe.dto.RecipeDto;
import edu.ncsu.csc326.wolfcafe.entity.Order;
import edu.ncsu.csc326.wolfcafe.entity.OrderStatus;
import edu.ncsu.csc326.wolfcafe.entity.Recipe;
import edu.ncsu.csc326.wolfcafe.entity.TaxRate;
import edu.ncsu.csc326.wolfcafe.entity.User;
import edu.ncsu.csc326.wolfcafe.mapper.OrderMapper;
import edu.ncsu.csc326.wolfcafe.mapper.RecipeMapper;
import edu.ncsu.csc326.wolfcafe.repository.IngredientRepository;
import edu.ncsu.csc326.wolfcafe.repository.OrderRepository;
import edu.ncsu.csc326.wolfcafe.repository.RecipeRepository;
import edu.ncsu.csc326.wolfcafe.repository.TaxRateRepository;
import edu.ncsu.csc326.wolfcafe.repository.UserRepository;
import edu.ncsu.csc326.wolfcafe.service.IngredientService;
import edu.ncsu.csc326.wolfcafe.service.MakeRecipeService;
import edu.ncsu.csc326.wolfcafe.service.OrderService;
import lombok.AllArgsConstructor;
import java.time.*;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class OrderServiceImpl implements OrderService{
    
    private  OrderRepository orderRepository;
    private  UserRepository userRepository;
    private  RecipeRepository recipeRepository;
    private MakeRecipeService makeRecipeService;
    private TaxRateRepository taxRateRepository;
    private IngredientRepository ingredientRepository;

    @Override
    public OrderDto createOrder(Long customerId, List<Long> recipeIds) {
        // Fetch the custumor
        User customer = userRepository.findById(customerId)
        .orElseThrow(()-> new IllegalArgumentException("Customer not found"));

        // Fetch the recipes
        List<Recipe> recipes = recipeIds.stream()
                .map(recipeId -> recipeRepository.findById(recipeId)
                        .orElseThrow(() -> new IllegalArgumentException("Recipe not found with ID: " + recipeId)))
                .collect(Collectors.toList());
        
        if (recipes.size() != recipeIds.size()) {
            throw new IllegalArgumentException("Some recipes not found");
        }
        
        long taxRateId = 1;
        TaxRate taxRate = taxRateRepository.findById(taxRateId)
                .orElseThrow(() -> new IllegalArgumentException("Tax rate not found"));

        // Check if there are enough ingredients to make the recipes
        HashMap<String, Integer> ingredientQuantities = new HashMap<>();
        ingredientRepository.findAll().forEach(ingredient -> {
            ingredientQuantities.put(ingredient.getIngredientType(), ingredient.getAmount());
        });

        for (Recipe recipe : recipes) {
            recipe.getIngredients().forEach((ingredientName, amountNeeded) -> {
                if (ingredientQuantities.get(ingredientName) == null || ingredientQuantities.get(ingredientName) < amountNeeded) {
                    throw new IllegalStateException("Not enough ingredients to make the recipe");
                }

                ingredientQuantities.put(ingredientName, ingredientQuantities.get(ingredientName) - amountNeeded);
            });
        }

        // Create the order
        Order order = new Order();
        order.setCustomer(customer);
        order.setRecipes(recipes);
        order.setSubtotal(recipes.stream().mapToDouble(Recipe::getPrice).sum());
        order.setTaxAmount(order.getSubtotal() * taxRate.getRate() / 100);
        order.setTipAmount(order.getTipAmount()); // No tip for now
        order.setTotal(order.getSubtotal() + order.getTaxAmount() + order.getTipAmount());
        order.setStatus(OrderStatus.PENDING);
        order.setCreatedDateTime(LocalDateTime.now());
        order.setFulfillmentTime(null); // Set when order is picked up

        Order savedOrder = orderRepository.save(order);
        return OrderMapper.mapToOrderDto(savedOrder);
    }

    @Override
    public void pickUpOrder(Long orderId) {
        // Fetch order
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found"));

        //Check if the order is already picked up or not
        //Check if the order is still pending because it can only be picked up if it's done
        if(order.getStatus() == OrderStatus.PICKED_UP || order.getStatus() == OrderStatus.PENDING){
            throw new IllegalStateException("Order has already been picked up");
        }

        //Set the status
        order.setStatus(OrderStatus.PICKED_UP);
        orderRepository.save(order);
    }

    @Override
    public void fulfillOrder(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found"));

        if (order.getStatus() != OrderStatus.PENDING) {
            throw new IllegalStateException("Order is not in the PENDING status");
        }
        //fullfill each recipe in the order
        for( Recipe recipe : order.getRecipes()){
            RecipeDto recipeDto = RecipeMapper.mapToRecipeDto(recipe);
            makeRecipeService.makeRecipe(recipeDto);
        }
        

        order.setStatus(OrderStatus.FULFILLED);
        order.setFulfillmentTime(LocalDateTime.now());
        orderRepository.save(order);
    }

    @Override
    public List<OrderDto> getAllOrders() {
        List<Order> orders = orderRepository.findAll();
        return orders.stream()
                .map(OrderMapper::mapToOrderDto)
                .collect(Collectors.toList());
    }

    @Override
    public OrderDto getOrderById(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found"));
        return OrderMapper.mapToOrderDto(order);
    }

    @Override
    public List<OrderDto> getOrdersByCustomerId(Long customerId) {
        User customer = userRepository.findById(customerId)
                .orElseThrow(() -> new IllegalArgumentException("Customer not found"));
        List<Order> orders = orderRepository.findAll().stream()
                .filter(order -> order.getCustomer().equals(customer))
                .collect(Collectors.toList());

        return orders.stream()
                .map(OrderMapper::mapToOrderDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<OrderDto> getOrdersByUsername(String username) {
        User customer = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("Customer not found"));
        List<Order> orders = orderRepository.findAll().stream()
                .filter(order -> order.getCustomer().equals(customer))
                .collect(Collectors.toList());

        return orders.stream()
                .map(OrderMapper::mapToOrderDto)
                .collect(Collectors.toList());
    }
    
}
